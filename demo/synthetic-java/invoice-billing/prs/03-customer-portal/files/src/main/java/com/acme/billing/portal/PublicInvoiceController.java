package com.acme.billing.portal;

import com.acme.billing.model.Invoice;
import com.acme.billing.repo.InvoiceRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicInvoiceController {

    private final InvoiceRepository invoices;
    private final DownloadLinks links;
    private final InvoicePdfRenderer renderer;

    public PublicInvoiceController(InvoiceRepository invoices, DownloadLinks links, InvoicePdfRenderer renderer) {
        this.invoices = invoices;
        this.links = links;
        this.renderer = renderer;
    }

    @GetMapping("/public/invoices/{id}")
    public ResponseEntity<byte[]> view(@PathVariable long id, @RequestParam("t") String token) {
        Invoice invoice = invoices.findById(id).orElse(null);
        if (invoice == null || !links.token(invoice.getId(), invoice.getCustomerId()).equals(token)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(renderer.render(invoice));
    }
}
