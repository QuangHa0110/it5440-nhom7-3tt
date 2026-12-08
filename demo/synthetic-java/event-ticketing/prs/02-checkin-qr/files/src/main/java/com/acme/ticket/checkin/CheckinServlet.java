package com.acme.ticket.checkin;

import com.acme.ticket.model.Ticket;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(urlPatterns = {"/checkin/scan", "/checkin/gate", "/checkin/manual"})
public class CheckinServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(CheckinServlet.class);
    private static final Pattern TICKET_CODE = Pattern.compile("^[A-Z2-9]{10}$");
    private static final Set<String> GATES = Set.of("A1", "A2", "B1", "B2", "VIP");

    private final CheckinDao dao = new CheckinDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("gate-staff")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            switch (req.getServletPath()) {
                case "/checkin/gate" -> selectGate(req, resp);
                case "/checkin/manual" -> manualEntry(req, resp);
                default -> scan(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException("Check-in thất bại", e);
        }
    }

    private void selectGate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String gate = req.getParameter("gate");
        if (gate == null || !GATES.contains(gate)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Cổng không tồn tại");
            return;
        }
        req.getSession().setAttribute("gate", gate);
        log.info("staff " + req.getRemoteUser() + " opened gate " + gate);
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private void scan(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String code = req.getParameter("code");
        if (code == null || !TICKET_CODE.matcher(code).matches()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã vé không hợp lệ");
            return;
        }
        Optional<Ticket> ticket = dao.findByCode(code);
        String gate = (String) req.getSession().getAttribute("gate");
        if (ticket.isEmpty() || !dao.markCheckedIn(ticket.get().getId(), gate)) {
            resp.sendError(HttpServletResponse.SC_CONFLICT, "Vé không tồn tại hoặc đã dùng");
            return;
        }
        req.setAttribute("ticket", ticket.get());
        try {
            req.getRequestDispatcher("/WEB-INF/views/checkin-ok.jsp").forward(req, resp);
        } catch (ServletException e) {
            throw new IOException(e);
        }
    }

    private void manualEntry(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        String gate = req.getHeader("X-Gate-Id");
        String name = req.getParameter("name");
        String code = req.getParameter("code");
        if (code == null || !TICKET_CODE.matcher(code.toUpperCase()).matches()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã vé không hợp lệ");
            return;
        }
        Optional<Ticket> ticket = dao.findByCode(code.toUpperCase());
        if (ticket.isPresent() && dao.markCheckedIn(ticket.get().getId(), gate)) {
            resp.setContentType("text/html; charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.println("<div class=\"ok\">Mời " + name + " vào cổng</div>");
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }
}
