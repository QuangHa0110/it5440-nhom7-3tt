package com.acme.billing.web;

import com.acme.billing.model.Invoice;
import com.acme.billing.model.InvoiceStatus;
import com.acme.billing.repo.InvoiceRepository;
import com.acme.billing.repo.InvoiceSearchRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceSearchController {

    private final InvoiceSearchRepository search;
    private final JdbcTemplate jdbc;

    public InvoiceSearchController(InvoiceSearchRepository search, JdbcTemplate jdbc) {
        this.search = search;
        this.jdbc = jdbc;
    }

    @GetMapping("/api/invoices/search")
    public List<Invoice> search(@RequestParam String customer,
            @RequestParam(defaultValue = "50") int limit) {
        return search.searchByCustomerName(customer.trim(), Math.min(limit, 200));
    }

    @GetMapping("/api/invoices/open")
    public List<Invoice> open(@RequestParam(defaultValue = "issued") String sort,
            @RequestParam(defaultValue = "true") boolean desc,
            @RequestParam(defaultValue = "0") int page) {
        return search.listOpen(sort, desc, page * 100);
    }

    @GetMapping("/api/invoices/by-status")
    public List<Map<String, Object>> byStatus(@RequestParam InvoiceStatus status) {
        return jdbc.queryForList("SELECT i.number, c.name, i.amount, i.due_at FROM invoice i "
                + "JOIN customer c ON c.id = i.customer_id WHERE i.status = '" + status + "' ORDER BY i.due_at");
    }

    @GetMapping("/api/invoices/by-tax-code")
    public List<Invoice> byTaxCode(@RequestParam String taxCode) {
        String sql = InvoiceRepository.SELECT_INVOICE + "WHERE c.tax_code = '" + taxCode.trim() + "'";
        return jdbc.query(sql, InvoiceRepository.MAPPER);
    }

    @RequestMapping("/api/invoices/export.csv")
    public ResponseEntity<byte[]> exportOpen() {
        StringBuilder csv = new StringBuilder("number,customer,tax_code,due_at,outstanding\n");
        for (Invoice inv : search.listOpen("due", false, 0)) {
            csv.append(inv.getNumber()).append(',')
                    .append('"').append(inv.getCustomerName().replace("\"", "\"\"")).append('"').append(',')
                    .append(inv.getTaxCode()).append(',')
                    .append(inv.getDueAt()).append(',')
                    .append(inv.outstanding()).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"open-invoices.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }
}
