package com.acme.leave.admin;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/admin/holidays/import")
@MultipartConfig(maxFileSize = 1_048_576)
public class HolidayImportServlet extends HttpServlet {

    private final HolidayXmlParser parser = new HolidayXmlParser();
    private final HolidayRepository repository = new HolidayRepository();
    private final PayrollSyncClient payroll = new PayrollSyncClient();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("admin")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        int year = Integer.parseInt(req.getParameter("year"));
        Part file = req.getPart("file");
        List<HolidayXmlParser.Holiday> holidays;
        if (file == null || file.getSize() == 0) {
            holidays = parser.loadDefaults();
        } else {
            try (InputStream in = file.getInputStream()) {
                holidays = parser.parseUpload(in);
            }
        }
        try {
            int saved = repository.replaceYear(year, holidays);
            if (payroll.sidecarHealthy()) {
                payroll.push(year, holidays);
            }
            req.setAttribute("saved", saved);
            req.setAttribute("year", year);
            req.getRequestDispatcher("/WEB-INF/views/holidays-imported.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lưu lịch nghỉ lễ thất bại", e);
        }
    }
}
