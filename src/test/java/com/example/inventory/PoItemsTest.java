package com.example.inventory;

import com.example.inventory.model.PoEntry;
import com.example.inventory.model.PoItems;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class PoItemsTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    public void testSavePoWithItems() {
        // 1. Create a dummy product
        Product product = new Product();
        product.setName("Test Product");
        product.setPurchasePrice(10.0);
        productRepository.save(product);

        // 2. Create PO Entry
        PoEntry po = new PoEntry();
        po.setPoNumber("TEST-PO-001");
        po.setPoDate(LocalDate.now());
        po.setVendor("Test Vendor");
        po.setStatus("OPEN");

        // 3. Create PO Item
        PoItems item1 = new PoItems();
        item1.setProduct(product);
        item1.setQuantity(5);
        item1.setRate(10.0);
        // Amount should be calculated by service

        po.getItems().add(item1);

        // 4. Save
        transactionService.savePo(po);

        // 5. Verify
        assertNotNull(po.getId(), "PO ID should not be null after save");
        assertNotNull(po.getItems().get(0).getId(), "Item ID should not be null after save");
        assertEquals(50.0, po.getItems().get(0).getAmount(), "Item amount should be calculated");
        assertEquals(50.0, po.getTotalAmount(), "PO Total should be calculated");

        // 6. Retrieve
        PoEntry retrievedPo = transactionService.getPo(po.getId());
        assertEquals(1, retrievedPo.getItems().size());
        assertEquals("Test Product", retrievedPo.getItems().get(0).getProduct().getName());
    }
}
