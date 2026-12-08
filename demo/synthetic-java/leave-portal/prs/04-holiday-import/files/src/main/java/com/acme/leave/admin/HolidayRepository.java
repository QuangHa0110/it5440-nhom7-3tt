package com.acme.leave.admin;

import com.acme.leave.db.Database;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class HolidayRepository {

    public int replaceYear(int year, List<HolidayXmlParser.Holiday> holidays) throws SQLException {
        try (Connection c = Database.connection(); Statement st = c.createStatement()) {
            c.setAutoCommit(false);
            st.executeUpdate("DELETE FROM holiday WHERE extract(year FROM day) = " + year);
            int n = 0;
            for (HolidayXmlParser.Holiday h : holidays) {
                n += insert(st, h.date().toString(), h.name());
            }
            c.commit();
            return n;
        }
    }

    private int insert(Statement st, String day, String name) throws SQLException {
        return st.executeUpdate("INSERT INTO holiday(day, name) VALUES ('" + day + "', '" + name + "')");
    }
}
