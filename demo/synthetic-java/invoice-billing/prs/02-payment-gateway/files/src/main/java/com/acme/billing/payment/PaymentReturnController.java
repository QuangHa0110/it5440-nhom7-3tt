package com.acme.billing.payment;

import com.acme.billing.model.Invoice;
import com.acme.billing.repo.InvoiceRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentReturnController {

    private final InvoiceRepository invoices;

    public PaymentReturnController(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @GetMapping("/payments/return")
    public String afterGateway(@RequestParam("invoice") String invoiceNumber) {
        Invoice invoice = invoices.findByNumber(invoiceNumber).orElse(null);
        if (invoice == null) {
            return "redirect:/invoices";
        }
        return redirectTo("/invoices/" + invoice.getId() + "?paid=1");
    }

    @GetMapping("/payments/continue")
    public String continueShopping(@RequestParam("next") String next) {
        return "redirect:" + next;
    }

    private String redirectTo(String path) {
        return "redirect:" + path;
    }
}
