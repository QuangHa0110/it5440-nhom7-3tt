package com.acme.leave.dao;

import com.acme.leave.db.Database;
import com.acme.leave.model.LeaveRequest;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeaveDao {

    static final String BASE_SELECT =
            "SELECT l.id, l.employee_id, e.full_name, e.department, l.start_date, l.end_date, l.reason, l.status "
                    + "FROM leave_request l JOIN employee e ON e.id = l.employee_id ";

    public List<LeaveRequest> findByEmployee(long employeeId) throws SQLException {
        String sql = BASE_SELECT + "WHERE l.employee_id = ? ORDER BY l.start_date DESC";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return map(rs);
            }
        }
    }

    public long create(LeaveRequest r) throws SQLException {
        String sql = "INSERT INTO leave_request(employee_id, start_date, end_date, reason, status) "
                + "VALUES (?, ?, ?, ?, 'PENDING') RETURNING id";
        try (Connection c = Database.connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, r.getEmployeeId());
            ps.setDate(2, Date.valueOf(r.getStartDate()));
            ps.setDate(3, Date.valueOf(r.getEndDate()));
            ps.setString(4, r.getReason());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public void updateStatus(long id, LeaveRequest.Status status) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement("UPDATE leave_request SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    static List<LeaveRequest> map(ResultSet rs) throws SQLException {
        List<LeaveRequest> out = new ArrayList<>();
        while (rs.next()) {
            LeaveRequest r = new LeaveRequest();
            r.setId(rs.getLong(1));
            r.setEmployeeId(rs.getLong(2));
            r.setEmployeeName(rs.getString(3));
            r.setDepartment(rs.getString(4));
            r.setStartDate(rs.getDate(5).toLocalDate());
            r.setEndDate(rs.getDate(6).toLocalDate());
            r.setReason(rs.getString(7));
            r.setStatus(LeaveRequest.Status.valueOf(rs.getString(8)));
            out.add(r);
        }
        return out;
    }
}
