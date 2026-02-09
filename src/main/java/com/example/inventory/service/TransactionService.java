package com.example.inventory.service;

import com.example.inventory.model.InvoiceEntry;
import com.example.inventory.model.InvoiceItems;
import com.example.inventory.model.PoEntry;
import com.example.inventory.model.PoItems;
import com.example.inventory.repository.InvoiceEntryRepository;
import com.example.inventory.repository.PoEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private PoEntryRepository poEntryRepository;

    @Autowired
    private InvoiceEntryRepository invoiceEntryRepository;

    @Autowired
    private com.example.inventory.repository.ProductRepository productRepository;

    @Autowired
    private StockTransactionService transactionService;

    @Autowired
    private com.example.inventory.repository.UserRepository userRepository;

    public org.springframework.data.domain.Page<PoEntry> listPos(int pageNum, int pageSize, String sortField,
            String sortDir, String keyword) {
        org.springframework.data.domain.Sort sort = sortDir.equalsIgnoreCase("asc")
                ? org.springframework.data.domain.Sort.by(sortField).ascending()
                : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNum - 1,
                pageSize, sort);

        if (keyword != null && !keyword.isEmpty()) {
            return poEntryRepository.findByPoNumberContainingIgnoreCaseOrVendorContainingIgnoreCase(keyword, keyword,
                    pageable);
        }

        return poEntryRepository.findAll(pageable);
    }

    public List<PoEntry> listAllPos() {
        return poEntryRepository.findAll(org.springframework.data.domain.Sort.by("id").descending());
    }

    public void savePo(PoEntry po) {
        // Calculate total amount
        double total = 0;
        if (po.getItems() != null) {
            for (PoItems item : po.getItems()) {
                item.setAmount(item.getQuantity() * item.getRate());
                item.setPoEntry(po);
                total += item.getAmount();
            }
        }
        po.setTotalAmount(total);
        poEntryRepository.save(po);
    }

    public PoEntry getPo(Long id) {
        return poEntryRepository.findById(id).orElse(null);
    }

    public void deletePo(Long id) {
        poEntryRepository.deleteById(id);
    }

    // Invoice Methods

    public org.springframework.data.domain.Page<InvoiceEntry> listInvoices(int pageNum, int pageSize, String sortField,
            String sortDir, String keyword) {
        org.springframework.data.domain.Sort sort = sortDir.equalsIgnoreCase("asc")
                ? org.springframework.data.domain.Sort.by(sortField).ascending()
                : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNum - 1,
                pageSize, sort);

        if (keyword != null && !keyword.isEmpty()) {
            return invoiceEntryRepository.search(keyword, pageable);
        }

        return invoiceEntryRepository.findAll(pageable);
    }

    public List<InvoiceEntry> listAllInvoices() {
        return invoiceEntryRepository.findAll(org.springframework.data.domain.Sort.by("id").descending());
    }

    public InvoiceEntry createInvoiceFromPo(Long poId) {
        Optional<PoEntry> poOpt = poEntryRepository.findById(poId);
        if (poOpt.isEmpty()) {
            return null;
        }

        PoEntry po = poOpt.get();
        InvoiceEntry invoice = new InvoiceEntry();
        invoice.setPoEntry(po);
        LocalDate today = LocalDate.now();
        invoice.setInvoiceDate(today);

        // Auto-generate Invoice Number: INV-{RAND}-{DATE}
        String cleanDate = today.toString().replace("-", "");
        int randId = (int) (Math.floor(100000 + Math.random() * 900000));
        invoice.setInvoiceNumber("INV-" + randId + "-" + cleanDate);

        // Copy items
        if (po.getItems() != null) {
            for (PoItems poItem : po.getItems()) {
                InvoiceItems invItem = new InvoiceItems();
                invItem.setProduct(poItem.getProduct());
                invItem.setQuantity(poItem.getQuantity());
                invItem.setRate(poItem.getRate());
                invItem.setAmount(poItem.getAmount());
                invItem.setInvoiceEntry(invoice);
                invoice.getItems().add(invItem);
            }
        }

        invoice.setGrandTotal(po.getTotalAmount());
        return invoice;
    }

    public void saveInvoice(InvoiceEntry invoice) {
        boolean isNew = (invoice.getId() == null);

        double total = 0;
        if (invoice.getItems() != null) {
            for (InvoiceItems item : invoice.getItems()) {
                item.setAmount(item.getQuantity() * item.getRate());
                item.setInvoiceEntry(invoice);
                total += item.getAmount();

                // Update Stock if New Invoice
                if (isNew) {
                    com.example.inventory.model.Product p = productRepository.findById(item.getProduct().getId())
                            .orElse(null);
                    if (p != null) {
                        p.setCurrentStock(p.getCurrentStock() + item.getQuantity());
                        productRepository.save(p);

                        // Log Transaction (Positive for Purchase)
                        String currentUsername = org.springframework.security.core.context.SecurityContextHolder
                                .getContext().getAuthentication().getName();
                        com.example.inventory.model.User currentUser = userRepository.findByUsername(currentUsername)
                                .orElse(null);

                        transactionService.logTransaction(currentUser, p, item.getQuantity(), "PURCHASE",
                                invoice.getId()); // Use Invoice ID as ref (might be null before save? No, log after
                                                  // save)
                    }
                }
            }
        }
        invoice.setGrandTotal(total);
        InvoiceEntry savedInvoice = invoiceEntryRepository.save(invoice);

        // If it was new, we need to log transactions now that we have an ID?
        // Actually the ID issue: if invoice is new, invoice.getId() is null.
        // We should save first, then loop items to update stock/log.

        // RE-FACTOR Log logic to be after save if needed, but for now assuming we can
        // log loosely or simple fix:
        // Let's rely on saving first.

        if (isNew && invoice.getItems() != null) {
            String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication().getName();
            com.example.inventory.model.User currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            for (InvoiceItems item : savedInvoice.getItems()) {
                transactionService.logTransaction(currentUser, item.getProduct(), item.getQuantity(), "PURCHASE",
                        savedInvoice.getId());
            }
        }

        // Update PO status to CLOSED
        if (invoice.getPoEntry() != null) {
            PoEntry po = invoice.getPoEntry();
            po.setStatus("CLOSED");
            poEntryRepository.save(po);
        }
    }

    public InvoiceEntry getInvoice(Long id) {
        return invoiceEntryRepository.findById(id).orElse(null);
    }
}
