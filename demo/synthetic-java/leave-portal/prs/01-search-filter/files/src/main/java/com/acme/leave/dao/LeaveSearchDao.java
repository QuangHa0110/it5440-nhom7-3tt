package com.acme.leave.dao;

import com.acme.leave.db.Database;
import com.acme.leave.model.LeaveRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

public class LeaveSearchDao {

    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "start", "l.start_date",
            "end", "l.end_date",
            "name", "e.full_name",
            "status", "l.status");

    public List<LeaveRequest> searchByName(String department, String keyword) throws SQLException {
        String sql = LeaveDao.BASE_SELECT
                + "WHERE e.department = '" + department.replace("'", "''") + "' "
                + "AND lower(e.full_name) LIKE lower('%" + keyword + "%') ORDER BY l.start_date DESC LIMIT 50";
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            return LeaveDao.map(rs);
        }
    }

    public List<LeaveRequest> listDepartment(String department, String sortKey, boolean desc, int page)
            throws SQLException {
        String column = SORT_COLUMNS.getOrDefault(sortKey, "l.start_date");
        String query = LeaveDao.BASE_SELECT + "WHERE e.department = ? ORDER BY " + column
                + (desc ? " DESC" : " ASC") + " LIMIT 50 OFFSET ?";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(query)) {
            ps.setString(1, department);
            ps.setInt(2, Math.max(page, 0) * 50);
            try (ResultSet rows = ps.executeQuery()) {
                return LeaveDao.map(rows);
            }
        }
    }

    public List<LeaveRequest> byStatus(String department, LeaveRequest.Status status) throws SQLException {
        String sql = LeaveDao.BASE_SELECT + "WHERE e.department = ? AND l.status = ? ORDER BY l.start_date";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return LeaveDao.map(rs);
            }
        }
    }
}
