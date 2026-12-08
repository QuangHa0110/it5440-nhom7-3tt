package com.acme.billing.web;

import com.acme.billing.model.Invoice;
import com.acme.billing.model.InvoiceStatus;
import com.acme.billing.repo.InvoiceRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceRepository invoices;

    public InvoiceController(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> get(@PathVariable long id) {
        return ResponseEntity.of(invoices.findById(id));
    }

    @GetMapping("/customer/{customerId}")
    public List<Invoice> byCustomer(@PathVariable long customerId) {
        return invoices.findByCustomer(customerId);
    }

    @PostMapping("/{id}/issue")
    public ResponseEntity<Void> issue(@PathVariable long id) {
        Invoice inv = invoices.findById(id).orElse(null);
        if (inv == null) {
            return ResponseEntity.notFound().build();
        }
        if (inv.getStatus() != InvoiceStatus.DRAFT) {
            return ResponseEntity.status(409).build();
        }
        invoices.updateStatus(id, InvoiceStatus.ISSUED);
        return ResponseEntity.noContent().build();
    }
}
