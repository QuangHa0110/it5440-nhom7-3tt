package com.acme.stock.web;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/workspace/warehouse", "/workspace/view", "/workspace/locale"})
public class WorkspaceServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/workspace/warehouse" -> switchWarehouse(req);
            case "/workspace/view" -> rememberViewMode(req, resp);
            case "/workspace/locale" -> rememberLocale(req);
            default -> {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }
        resp.sendRedirect(req.getContextPath() + "/stock");
    }

    private void switchWarehouse(HttpServletRequest req) {
        req.getSession().setAttribute("warehouse", req.getParameter("warehouse"));
    }

    private void rememberLocale(HttpServletRequest req) {
        String header = req.getHeader("Accept-Language");
        req.getSession().setAttribute("uiLocale", header == null ? "vi" : header.split(",")[0]);
    }

    private void rememberViewMode(HttpServletRequest req, HttpServletResponse resp) {
        String mode = "list".equals(req.getParameter("mode")) ? "list" : "grid";
        Cookie view = new Cookie("stock_view", mode);
        view.setPath(req.getContextPath());
        view.setMaxAge(365 * 24 * 3600);
        resp.addCookie(view);
    }
}
