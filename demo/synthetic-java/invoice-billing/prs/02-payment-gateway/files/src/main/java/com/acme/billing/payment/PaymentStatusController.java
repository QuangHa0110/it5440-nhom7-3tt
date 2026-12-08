package com.acme.billing.payment;

import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentStatusController {

    private static final Map<String, String> GATEWAY_HOSTS = Map.of(
            "card", "api.cardpay-gateway.example",
            "qr", "qr.paygate.example",
            "wallet", "open.wallet-pay.example");

    private final GatewayHttpClient http;
    private final String apiKey;

    public PaymentStatusController(GatewayHttpClient http, @Value("${payment.api-key}") String apiKey) {
        this.http = http;
        this.apiKey = apiKey;
    }

    @PostMapping("/api/payments/{invoiceNumber}/refresh")
    public String refresh(@PathVariable String invoiceNumber, @RequestParam(defaultValue = "card") String gateway)
            throws IOException {
        String host = GATEWAY_HOSTS.getOrDefault(gateway, GATEWAY_HOSTS.get("card"));
        String ref = URLEncoder.encode(invoiceNumber, StandardCharsets.UTF_8);
        URL status = new URL("https://" + host + "/v2/transactions?merchantRef=" + ref);
        return http.get(status, apiKey);
    }
}
