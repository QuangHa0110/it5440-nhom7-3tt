package com.acme.billing.portal;

import com.acme.billing.model.Invoice;
import com.acme.billing.repo.InvoiceRepository;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Pattern;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceFileController {

    private static final Pattern INVOICE_NUMBER = Pattern.compile("^INV-\\d{8}$");

    private final InvoiceRepository invoices;
    private final String pdfDir;
    private final String attachmentDir;

    public InvoiceFileController(InvoiceRepository invoices, @Value("${billing.pdf-dir}") String pdfDir,
            @Value("${billing.attachment-dir:/var/lib/invoice-billing/attachments}") String attachmentDir) {
        this.invoices = invoices;
        this.pdfDir = pdfDir;
        this.attachmentDir = attachmentDir;
    }

    @GetMapping("/portal/invoices/{invoiceNumber}/pdf")
    public ResponseEntity<byte[]> invoicePdf(@PathVariable String invoiceNumber, HttpSession session)
            throws IOException {
        Long customerId = (Long) session.getAttribute("customerId");
        if (customerId == null) {
            return ResponseEntity.status(401).build();
        }
        if (!INVOICE_NUMBER.matcher(invoiceNumber).matches()) {
            return ResponseEntity.badRequest().build();
        }
        Invoice invoice = invoices.findByNumber(invoiceNumber).orElse(null);
        if (invoice == null || invoice.getCustomerId() != customerId) {
            return ResponseEntity.notFound().build();
        }
        File pdf = new File(pdfDir + "/" + invoiceNumber + ".pdf");
        try (InputStream in = new FileInputStream(pdf)) {
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(in.readAllBytes());
        }
    }

    @GetMapping("/portal/attachments")
    public ResponseEntity<byte[]> attachment(@RequestParam String name, HttpSession session) throws IOException {
        if (session.getAttribute("customerId") == null) {
            return ResponseEntity.status(401).build();
        }
        File file = new File(attachmentDir + "/" + name);
        if (!file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        try (InputStream in = new FileInputStream(file)) {
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(in.readAllBytes());
        }
    }
}
