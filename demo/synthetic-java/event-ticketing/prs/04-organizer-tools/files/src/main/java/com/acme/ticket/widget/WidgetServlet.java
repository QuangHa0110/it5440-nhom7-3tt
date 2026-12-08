package com.acme.ticket.widget;

import java.io.IOException;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/widget")
public class WidgetServlet extends HttpServlet {

    private static final Set<String> WIDGETS = Set.of("Countdown", "SeatsLeft", "Lineup");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String type = req.getParameter("type");
        if (type == null || !WIDGETS.contains(type)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        long eventId = Long.parseLong(req.getParameter("event"));
        Widget widget;
        try {
            Class<?> cls = Class.forName("com.acme.ticket.widget." + type + "Widget");
            widget = (Widget) cls.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new ServletException("Widget chưa được cài", e);
        }
        widget.model(eventId).forEach(req::setAttribute);
        req.getRequestDispatcher(widget.template()).forward(req, resp);
    }
}
