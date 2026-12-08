package com.acme.leave.web;

import com.acme.leave.export.ExportService;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/hr/export", "/hr/export/download", "/hr/export/latest"})
public class LeaveExportServlet extends HttpServlet {

    private static final Pattern EXPORT_NAME = Pattern.compile("^leave-\\d{6}\\.csv$");

    private final ExportService exports = new ExportService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("hr")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String month = req.getParameter("month");
        YearMonth ym;
        try {
            ym = YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("text/html; charset=UTF-8");
            resp.getWriter().println("<p class=\"error\">Tháng không hợp lệ: " + month + " (định dạng yyyy-MM)</p>");
            return;
        }
        try {
            Path file = exports.exportMonth(ym);
            resp.sendRedirect(req.getContextPath() + "/hr/export/latest?file=" + file.getFileName());
        } catch (SQLException e) {
            throw new ServletException("Xuất CSV thất bại", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("hr")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (req.getServletPath().endsWith("/latest")) {
            String name = req.getParameter("file");
            if (name == null || !EXPORT_NAME.matcher(name).matches()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            File latest = new File(ExportService.EXPORT_DIR.toFile(), name);
            send(latest, resp);
            return;
        }
        String requested = req.getParameter("name");
        if (requested == null || !requested.endsWith(".csv")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        File csv = new File(ExportService.EXPORT_DIR.toFile(), requested);
        send(csv, resp);
    }

    private void send(File file, HttpServletResponse resp) throws IOException {
        if (!file.isFile()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + file.getName() + "\"");
        resp.setHeader("ETag", exports.etag(file.toPath()));
        try (InputStream in = new FileInputStream(file)) {
            in.transferTo(resp.getOutputStream());
        }
    }
}
