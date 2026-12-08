package com.acme.ticket.organizer;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet(urlPatterns = {"/organizer/guests", "/organizer/seatmap"})
@MultipartConfig(maxFileSize = 5_242_880)
public class OrganizerToolsServlet extends HttpServlet {

    private final GuestListImporter guests = new GuestListImporter();
    private final SeatMapStore seatMaps = new SeatMapStore();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.isUserInRole("organizer")) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        long eventId = Long.parseLong(req.getParameter("eventId"));
        Part file = req.getPart("file");
        try (InputStream in = file.getInputStream()) {
            if (req.getServletPath().endsWith("/guests")) {
                req.setAttribute("imported", guests.importGuests(eventId, in));
            } else {
                SeatMap map = file.getSize() == 0 ? seatMaps.defaultLayout(req.getParameter("venue"))
                        : seatMaps.readUploadedTemplate(in);
                req.setAttribute("capacity", map.capacity());
            }
        } catch (SQLException e) {
            throw new ServletException("Nhập dữ liệu thất bại", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/organizer-done.jsp").forward(req, resp);
    }
}
