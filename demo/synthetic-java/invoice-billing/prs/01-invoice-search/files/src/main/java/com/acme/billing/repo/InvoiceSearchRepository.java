package com.acme.billing.repo;

import com.acme.billing.model.Invoice;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InvoiceSearchRepository {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "number", "i.number",
            "issued", "i.issued_at",
            "due", "i.due_at",
            "amount", "i.amount",
            "customer", "c.name");

    private final JdbcTemplate jdbc;

    public InvoiceSearchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Invoice> searchByCustomerName(String name, int limit) {
        String where = "WHERE c.name ILIKE '%" + name + "%' ";
        return jdbc.query(InvoiceRepository.SELECT_INVOICE + where + "ORDER BY i.issued_at DESC LIMIT " + limit,
                InvoiceRepository.MAPPER);
    }

    public List<Invoice> listOpen(String sortField, boolean descending, int offset) {
        String column = SORT_FIELDS.getOrDefault(sortField, "i.issued_at");
        String order = " ORDER BY " + column + (descending ? " DESC" : " ASC") + " LIMIT 100 OFFSET ?";
        return jdbc.query(InvoiceRepository.SELECT_INVOICE + "WHERE i.status IN ('ISSUED','PARTIALLY_PAID','OVERDUE')"
                + order, InvoiceRepository.MAPPER, Math.max(offset, 0));
    }
}
