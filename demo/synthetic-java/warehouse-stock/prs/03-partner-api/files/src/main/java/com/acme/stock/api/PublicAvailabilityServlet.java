package com.acme.stock.api;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/api/public/availability")
public class PublicAvailabilityServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(PublicAvailabilityServlet.class);

    private static final String AVAILABILITY_SQL =
            "SELECT p.sku, p.name, CASE WHEN SUM(s.quantity) > 0 THEN 'in_stock' ELSE 'out_of_stock' END AS status "
                    + "FROM product p LEFT JOIN stock s ON s.sku = p.sku WHERE p.published = 1 GROUP BY p.sku, p.name";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String channel = req.getParameter("channel");
        log.info("availability feed requested by channel " + channel);
        sendAvailability(resp);
    }

    private void sendAvailability(HttpServletResponse resp) throws ServletException, IOException {
        List<Map<String, Object>> rows;
        try {
            rows = StockJson.query(AVAILABILITY_SQL);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Cache-Control", "public, max-age=300");
        resp.setContentType("application/json");
        StockJson.write(resp.getOutputStream(), rows);
    }
}
