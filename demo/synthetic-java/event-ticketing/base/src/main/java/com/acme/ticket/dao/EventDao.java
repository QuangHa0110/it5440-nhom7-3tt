package com.acme.ticket.dao;

import com.acme.ticket.db.Database;
import com.acme.ticket.model.Event;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventDao {

    static final String COLUMNS = "id, slug, title, venue, starts_at, capacity, sold, price";

    public List<Event> upcoming(int limit) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM event WHERE starts_at > now() ORDER BY starts_at LIMIT ?";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<Event> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(map(rs));
                }
                return out;
            }
        }
    }

    public Optional<Event> findById(long id) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM event WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    static Event map(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getLong("id"));
        e.setSlug(rs.getString("slug"));
        e.setTitle(rs.getString("title"));
        e.setVenue(rs.getString("venue"));
        e.setStartsAt(rs.getTimestamp("starts_at").toLocalDateTime());
        e.setCapacity(rs.getInt("capacity"));
        e.setSold(rs.getInt("sold"));
        e.setPrice(rs.getBigDecimal("price"));
        return e;
    }
}
