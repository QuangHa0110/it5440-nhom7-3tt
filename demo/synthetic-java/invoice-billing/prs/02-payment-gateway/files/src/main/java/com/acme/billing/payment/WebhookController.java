package com.acme.billing.payment;

import com.acme.billing.model.Invoice;
import com.acme.billing.repo.InvoiceRepository;
import java.io.IOException;
import java.net.URL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final InvoiceRepository invoices;
    private final GatewayHttpClient http;
    private final String apiKey;

    public WebhookController(InvoiceRepository invoices, GatewayHttpClient http,
            @Value("${payment.api-key}") String apiKey) {
        this.invoices = invoices;
        this.http = http;
        this.apiKey = apiKey;
    }

    @PostMapping("/webhooks/payment")
    public ResponseEntity<Void> onPayment(@RequestBody PaymentEvent event) throws IOException {
        Invoice invoice = invoices.findByNumber(event.getInvoiceNumber()).orElse(null);
        if (invoice == null) {
            return ResponseEntity.unprocessableEntity().build();
        }
        // Lấy chi tiết giao dịch từ cổng để xác nhận trạng thái trước khi ghi nhận tiền.
        String detail = http.get(new URL(event.getDetailUrl()), apiKey);
        if (!detail.contains("\"status\":\"SUCCESS\"")) {
            log.warn("payment {} for invoice {} not successful", event.getTransactionId(), invoice.getNumber());
            return ResponseEntity.ok().build();
        }
        invoices.addPayment(invoice.getId(), event.getAmount());
        log.info("payment {} recorded for invoice {}", event.getTransactionId(), invoice.getNumber());
        return ResponseEntity.ok().build();
    }
}
