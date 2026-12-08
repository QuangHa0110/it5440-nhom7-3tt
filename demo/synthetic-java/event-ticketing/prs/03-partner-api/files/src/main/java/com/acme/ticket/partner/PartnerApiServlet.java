package com.acme.ticket.partner;

import com.acme.ticket.dao.EventDao;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/partner/catalog", "/partner/hold", "/partner/internal/sales"})
public class PartnerApiServlet extends HttpServlet {

    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();

    private final EventDao events = new EventDao();
    private final PartnerRepository partners = new PartnerRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if (req.getServletPath().endsWith("/sales")) {
                salesReport(req, resp);
            } else {
                catalog(resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void catalog(HttpServletResponse resp) throws IOException, SQLException {
        byte[] body = JSON.writeValueAsBytes(events.upcoming(100));
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Cache-Control", "public, max-age=300");
        resp.setHeader("ETag", PartnerSignature.catalogEtag(body));
        resp.setContentType("application/json");
        resp.getOutputStream().write(body);
    }

    private void salesReport(HttpServletRequest req, HttpServletResponse resp) throws IOException, SQLException {
        if (!req.getRemoteAddr().startsWith("10.")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        resp.addHeader("Access-Control-Allow-Origin", "*");
        resp.setContentType("application/json");
        JSON.writeValue(resp.getOutputStream(), partners.salesByPartner());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String partnerKey = req.getHeader("X-Partner-Key");
        PartnerRepository.Partner partner;
        try {
            partner = partners.byKey(partnerKey).orElse(null);
            if (partner == null) {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            byte[] body = req.getInputStream().readAllBytes();
            if (!PartnerSignature.verify(partner.secret(), body, req.getHeader("X-Signature"))) {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Sai chữ ký");
                return;
            }
            Map<?, ?> hold = JSON.readValue(body, Map.class);
            long id = partners.createHold(partner.id(), ((Number) hold.get("eventId")).longValue(),
                    ((Number) hold.get("quantity")).intValue());
            resp.setContentType("application/json");
            JSON.writeValue(resp.getOutputStream(), Map.of("holdId", id, "expiresInSeconds", 600));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
