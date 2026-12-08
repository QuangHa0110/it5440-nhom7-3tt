package com.acme.billing.einvoice;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class EInvoiceController {

    private final EInvoiceXmlReader reader;
    private final JdbcTemplate jdbc;

    public EInvoiceController(EInvoiceXmlReader reader, JdbcTemplate jdbc) {
        this.reader = reader;
        this.jdbc = jdbc;
    }

    @PostMapping("/app/payables/import")
    public ResponseEntity<Map<String, String>> importSupplierInvoice(@RequestParam("file") MultipartFile file)
            throws IOException {
        Map<String, String> values;
        try (InputStream in = file.getInputStream()) {
            values = reader.read(in);
        }
        jdbc.update("INSERT INTO payable(number, issued_at, seller_tax_code, seller_name, total) "
                + "VALUES (?, ?::date, ?, ?, ?)", values.get("number"), values.get("issuedAt"),
                values.get("sellerTaxCode"), values.get("sellerName"), new BigDecimal(values.get("total")));
        return ResponseEntity.ok(values);
    }
}
