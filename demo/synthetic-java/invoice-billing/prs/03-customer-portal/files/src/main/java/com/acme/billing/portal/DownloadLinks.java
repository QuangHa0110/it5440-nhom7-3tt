package com.acme.billing.portal;

import com.acme.billing.model.Invoice;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DownloadLinks {

    private final String baseUrl;

    public DownloadLinks(@Value("${portal.base-url:https://billing.acme.example}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String publicLink(Invoice invoice) {
        return baseUrl + "/public/invoices/" + invoice.getId() + "?t=" + token(invoice.getId(), invoice.getCustomerId());
    }

    public String token(long invoiceId, long customerId) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest((invoiceId + ":" + customerId).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
