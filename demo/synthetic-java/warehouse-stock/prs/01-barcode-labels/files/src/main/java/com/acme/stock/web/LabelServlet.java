package com.acme.stock.web;

import com.acme.stock.label.LabelRenderer;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/labels/print", "/labels/printer-status"})
public class LabelServlet extends HttpServlet {

    private final LabelRenderer renderer = new LabelRenderer();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String warehouse = (String) req.getSession().getAttribute("warehouse");
        if (warehouse == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String sku = req.getParameter("sku");
        String lot = req.getParameter("lot");
        int copies = parseCopies(req.getParameter("copies"));
        try {
            if ("zpl".equals(req.getParameter("mode"))) {
                renderer.printZpl(warehouse, sku, lot, copies);
            } else {
                Path png = renderer.renderPng(sku, lot);
                for (int i = 0; i < copies; i++) {
                    renderer.printViaCups(warehouse, png);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(e);
        }
        resp.sendRedirect(req.getContextPath() + "/receiving?printed=1");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        printerStatus(req, resp);
    }

    private void printerStatus(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String printer = req.getParameter("printer");
        if (printer == null || printer.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        Process lpstat = Runtime.getRuntime().exec(new String[] {"sh", "-c", "lpstat -p " + printer + " -l"});
        try {
            boolean done = lpstat.waitFor(5, TimeUnit.SECONDS);
            resp.setStatus(done && lpstat.exitValue() == 0
                    ? HttpServletResponse.SC_NO_CONTENT
                    : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(e);
        }
    }

    private static int parseCopies(String raw) {
        try {
            return raw == null ? 1 : Math.min(Integer.parseInt(raw), 50);
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
