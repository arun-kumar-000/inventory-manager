package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class InvoiceEntry extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private String manualInvoiceNumber;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate invoiceDate;

    // Link to the PO this invoice is generated from
    @ManyToOne
    @JoinColumn(name = "po_entry_id")
    private PoEntry poEntry;

    private Double grandTotal;

    @OneToMany(mappedBy = "invoiceEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItems> items = new ArrayList<>();
}
