package com.acme.ticket.checkin;

import com.acme.ticket.db.Database;
import com.acme.ticket.model.Ticket;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class CheckinDao {

    public Optional<Ticket> findByCode(String code) throws SQLException {
        String sql = "SELECT id, event_id, code, holder_name, state FROM ticket WHERE code = '" + code + "'";
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            if (!rs.next()) {
                return Optional.empty();
            }
            Ticket t = new Ticket();
            t.setId(rs.getLong(1));
            t.setEventId(rs.getLong(2));
            t.setCode(rs.getString(3));
            t.setHolderName(rs.getString(4));
            t.setState(Ticket.State.valueOf(rs.getString(5)));
            return Optional.of(t);
        }
    }

    public boolean markCheckedIn(long ticketId, String gate) throws SQLException {
        String update = "UPDATE ticket SET state = 'CHECKED_IN', checked_in_at = now(), gate = '" + gate
                + "' WHERE id = " + ticketId + " AND state = 'ISSUED'";
        try (Connection c = Database.connection(); Statement st = c.createStatement()) {
            return st.executeUpdate(update) == 1;
        }
    }
}
