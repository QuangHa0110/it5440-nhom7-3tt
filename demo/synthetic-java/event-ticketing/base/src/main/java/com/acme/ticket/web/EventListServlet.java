package com.acme.ticket.web;

import com.acme.ticket.dao.EventDao;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/events")
public class EventListServlet extends HttpServlet {

    private final EventDao events = new EventDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("events", events.upcoming(30));
        } catch (SQLException e) {
            throw new ServletException("Không tải được danh sách sự kiện", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/events.jsp").forward(req, resp);
    }
}
