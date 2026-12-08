package com.acme.ticket.partner;

import com.acme.ticket.db.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PartnerRepository {

    public record Partner(long id, String name, String secret, String webhookUrl) {
    }

    public record SalesRow(String partner, int tickets, BigDecimal revenue) {
    }

    public Optional<Partner> byKey(String apiKey) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id, name, shared_secret, webhook_url FROM partner WHERE api_key = ? AND active")) {
            ps.setString(1, apiKey);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new Partner(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)))
                        : Optional.empty();
            }
        }
    }

    public long createHold(long partnerId, long eventId, int quantity) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO ticket_hold(partner_id, event_id, quantity, expires_at) "
                                + "VALUES (?, ?, ?, now() + INTERVAL 10 MINUTE)",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, partnerId);
            ps.setLong(2, eventId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    public List<SalesRow> salesByPartner() throws SQLException {
        String sql = "SELECT p.name, count(t.id), coalesce(sum(o.amount), 0) FROM partner p "
                + "LEFT JOIN partner_order o ON o.partner_id = p.id LEFT JOIN ticket t ON t.order_id = o.id "
                + "GROUP BY p.name ORDER BY 3 DESC";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<SalesRow> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new SalesRow(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)));
            }
            return out;
        }
    }
}
