package com.acme.leave.web;

import com.acme.leave.dao.LeaveSearchDao;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/leaves/search")
public class LeaveSearchServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(LeaveSearchServlet.class);

    private final LeaveSearchDao dao = new LeaveSearchDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String department = (String) req.getSession().getAttribute("department");
        if (department == null || !req.isUserInRole("manager")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String keyword = req.getParameter("q");
        String sort = req.getParameter("sort");
        boolean desc = "desc".equals(req.getParameter("dir"));
        int page = parsePage(req.getParameter("page"));

        List<LeaveRequest> rows;
        try {
            if (keyword != null && !keyword.isBlank()) {
                log.info("manager " + req.getRemoteUser() + " searched leaves, q=" + keyword);
                rows = dao.searchByName(department, keyword.trim());
            } else if (req.getParameter("status") != null) {
                rows = filterByStatus(req, department);
            } else {
                rows = dao.listDepartment(department, sort, desc, page);
            }
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Trạng thái không hợp lệ");
            return;
        } catch (SQLException e) {
            throw new ServletException("Tìm đơn nghỉ thất bại", e);
        }

        if (rows.isEmpty() && keyword != null) {
            resp.setContentType("text/html; charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.println("<p class=\"empty\">Không có đơn nghỉ nào khớp \"" + Html.escape(keyword) + "\"</p>");
            return;
        }
        req.setAttribute("rows", rows);
        req.getRequestDispatcher("/WEB-INF/views/leave-search.jsp").forward(req, resp);
    }

    private List<LeaveRequest> filterByStatus(HttpServletRequest req, String department) throws SQLException {
        String statusParam = req.getParameter("status");
        LeaveRequest.Status status = LeaveRequest.Status.valueOf(statusParam);
        log.info("status filter " + statusParam + " for department " + department);
        return dao.byStatus(department, status);
    }

    private static int parsePage(String raw) {
        try {
            return raw == null ? 0 : Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
