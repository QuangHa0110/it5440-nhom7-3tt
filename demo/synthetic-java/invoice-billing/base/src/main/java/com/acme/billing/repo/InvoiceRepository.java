package com.acme.billing.repo;

import com.acme.billing.model.Invoice;
import com.acme.billing.model.InvoiceStatus;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class InvoiceRepository {

    public static final String SELECT_INVOICE =
            "SELECT i.id, i.number, i.customer_id, c.name, c.tax_code, i.issued_at, i.due_at, i.amount, i.paid, "
                    + "i.currency, i.status FROM invoice i JOIN customer c ON c.id = i.customer_id ";

    public static final RowMapper<Invoice> MAPPER = InvoiceRepository::map;

    private final JdbcTemplate jdbc;

    public InvoiceRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Invoice> findById(long id) {
        List<Invoice> rows = jdbc.query(SELECT_INVOICE + "WHERE i.id = ?", MAPPER, id);
        return rows.stream().findFirst();
    }

    public Optional<Invoice> findByNumber(String number) {
        List<Invoice> rows = jdbc.query(SELECT_INVOICE + "WHERE i.number = ?", MAPPER, number);
        return rows.stream().findFirst();
    }

    public List<Invoice> findByCustomer(long customerId) {
        return jdbc.query(SELECT_INVOICE + "WHERE i.customer_id = ? ORDER BY i.issued_at DESC", MAPPER, customerId);
    }

    public void addPayment(long invoiceId, BigDecimal amount) {
        jdbc.update("UPDATE invoice SET paid = paid + ?, status = CASE WHEN paid + ? >= amount THEN 'PAID' "
                + "ELSE 'PARTIALLY_PAID' END WHERE id = ?", amount, amount, invoiceId);
    }

    public void updateStatus(long invoiceId, InvoiceStatus status) {
        jdbc.update("UPDATE invoice SET status = ? WHERE id = ?", status.name(), invoiceId);
    }

    private static Invoice map(ResultSet rs, int row) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getLong(1));
        inv.setNumber(rs.getString(2));
        inv.setCustomerId(rs.getLong(3));
        inv.setCustomerName(rs.getString(4));
        inv.setTaxCode(rs.getString(5));
        Date issued = rs.getDate(6);
        inv.setIssuedAt(issued == null ? null : issued.toLocalDate());
        Date due = rs.getDate(7);
        inv.setDueAt(due == null ? null : due.toLocalDate());
        inv.setAmount(rs.getBigDecimal(8));
        inv.setPaid(rs.getBigDecimal(9));
        inv.setCurrency(rs.getString(10));
        inv.setStatus(InvoiceStatus.valueOf(rs.getString(11)));
        return inv;
    }
}
