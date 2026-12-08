package com.acme.leave.web;

import com.acme.leave.dao.LeaveDao;
import com.acme.leave.model.LeaveRequest;
import com.acme.leave.util.Html;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/leaves/mine")
public class MyLeavesServlet extends HttpServlet {

    private final LeaveDao dao = new LeaveDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long employeeId = (Long) req.getSession().getAttribute("employeeId");
        if (employeeId == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        List<LeaveRequest> rows;
        try {
            rows = dao.findByEmployee(employeeId);
        } catch (SQLException e) {
            throw new ServletException("Không đọc được danh sách đơn nghỉ", e);
        }
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<table class=\"leaves\"><tr><th>Từ</th><th>Đến</th><th>Lý do</th><th>Trạng thái</th></tr>");
        for (LeaveRequest r : rows) {
            out.println("<tr><td>" + r.getStartDate() + "</td><td>" + r.getEndDate() + "</td><td>"
                    + Html.escape(r.getReason()) + "</td><td>" + r.getStatus() + "</td></tr>");
        }
        out.println("</table>");
    }
}
