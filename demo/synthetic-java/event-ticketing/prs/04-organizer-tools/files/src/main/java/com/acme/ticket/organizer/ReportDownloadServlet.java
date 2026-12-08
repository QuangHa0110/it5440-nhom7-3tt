package com.acme.ticket.organizer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/organizer/reports", "/organizer/templates"})
public class ReportDownloadServlet extends HttpServlet {

    private static final File REPORT_DIR = new File(System.getProperty("ticket.report.dir", "/srv/ticketing/reports"));
    private static final File TEMPLATE_DIR = new File(System.getProperty("ticket.template.dir", "/srv/ticketing/templates"));
    private static final Set<String> TEMPLATES = Set.of("sales-daily", "sales-by-channel", "checkin-flow");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!req.isUserInRole("organizer")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (req.getServletPath().endsWith("/templates")) {
            downloadTemplate(req, resp);
        } else {
            downloadReport(req, resp);
        }
    }

    private void downloadReport(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String fileName = req.getParameter("file");
        File report = new File(REPORT_DIR, fileName);
        stream(report, "text/csv", resp);
    }

    private void downloadTemplate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String template = req.getParameter("template");
        if (template == null || !TEMPLATES.contains(template)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        File xlsx = new File(TEMPLATE_DIR, template + ".xlsx");
        stream(xlsx, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", resp);
    }

    private static void stream(File file, String contentType, HttpServletResponse resp) throws IOException {
        if (!file.isFile()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        resp.setContentType(contentType);
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
        try (InputStream in = new FileInputStream(file)) {
            in.transferTo(resp.getOutputStream());
        }
    }
}
