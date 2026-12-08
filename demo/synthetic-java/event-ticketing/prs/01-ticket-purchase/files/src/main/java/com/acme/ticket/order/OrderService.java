package com.acme.ticket.order;

import com.acme.ticket.db.Database;
import com.acme.ticket.model.Event;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderService {

    private final TicketCodeGenerator codes = new TicketCodeGenerator();

    public Optional<BigDecimal> discountFor(long eventId, String promoCode) throws SQLException {
        String sql = "SELECT percent_off FROM promo WHERE event_id = " + eventId
                + " AND code = '" + promoCode + "' AND valid_until > now() AND uses_left > 0";
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? Optional.of(rs.getBigDecimal(1)) : Optional.empty();
        }
    }

    public BigDecimal total(Event event, int quantity, Optional<BigDecimal> percentOff) {
        BigDecimal gross = event.getPrice().multiply(BigDecimal.valueOf(quantity));
        return percentOff
                .map(p -> gross.subtract(gross.multiply(p).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)))
                .orElse(gross);
    }

    public List<String> issueTickets(long eventId, int quantity, String holderName, String holderEmail)
            throws SQLException {
        List<String> issued = new ArrayList<>(quantity);
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO ticket(event_id, code, holder_name, holder_email, state) VALUES (?, ?, ?, ?, 'ISSUED')")) {
            c.setAutoCommit(false);
            for (int i = 0; i < quantity; i++) {
                String code = codes.next();
                ps.setLong(1, eventId);
                ps.setString(2, code);
                ps.setString(3, holderName);
                ps.setString(4, holderEmail);
                ps.addBatch();
                issued.add(code);
            }
            ps.executeBatch();
            try (PreparedStatement sold = c.prepareStatement("UPDATE event SET sold = sold + ? WHERE id = ?")) {
                sold.setInt(1, quantity);
                sold.setLong(2, eventId);
                sold.executeUpdate();
            }
            c.commit();
        }
        return issued;
    }
}
