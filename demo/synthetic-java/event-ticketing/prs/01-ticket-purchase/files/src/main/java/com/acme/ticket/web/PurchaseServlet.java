package com.acme.ticket.web;

import com.acme.ticket.dao.EventDao;
import com.acme.ticket.model.Event;
import com.acme.ticket.order.OrderService;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet("/purchase")
public class PurchaseServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(PurchaseServlet.class);
    private static final int MAX_PER_ORDER = 8;

    private final EventDao events = new EventDao();
    private final OrderService orders = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("featured", FeaturedCarousel.rotate(events.upcoming(6)));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        if (!hasSeenTour(req)) {
            Cookie tour = new Cookie("tour_seen", "1");
            tour.setMaxAge(365 * 24 * 3600);
            resp.addCookie(tour);
            req.setAttribute("showTour", Boolean.TRUE);
        }
        req.getRequestDispatcher("/WEB-INF/views/purchase.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long eventId = Long.parseLong(req.getParameter("eventId"));
        int quantity = Math.min(Integer.parseInt(req.getParameter("quantity")), MAX_PER_ORDER);
        String email = req.getParameter("email");
        String holder = req.getParameter("holder");
        String promo = req.getParameter("promo");
        try {
            Event event = events.findById(eventId).orElse(null);
            if (event == null || event.remaining() < quantity) {
                resp.sendError(HttpServletResponse.SC_CONFLICT, "Sự kiện đã hết vé");
                return;
            }
            Optional<BigDecimal> discount = promo == null || promo.isBlank()
                    ? Optional.empty()
                    : orders.discountFor(eventId, promo.trim());
            BigDecimal total = orders.total(event, quantity, discount);
            log.info("order placed event=" + eventId + " qty=" + quantity + " buyer=" + email);
            List<String> codes = orders.issueTickets(eventId, quantity, holder, email);
            req.setAttribute("codes", codes);
            req.setAttribute("total", total);
            req.getRequestDispatcher("/WEB-INF/views/purchase-done.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Đặt vé thất bại", e);
        }
    }

    private static boolean hasSeenTour(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return false;
        }
        for (Cookie c : cookies) {
            if ("tour_seen".equals(c.getName())) {
                return true;
            }
        }
        return false;
    }
}
