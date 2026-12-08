package com.acme.leave.web;

import com.acme.leave.auth.PasswordResetService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/password/forgot", "/password/reset"})
public class PasswordResetServlet extends HttpServlet {

    private static final Set<String> LANDING_PAGES = Set.of("/leaves/mine", "/leaves/search", "/profile");

    private final PasswordResetService service = new PasswordResetService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        try {
            if (req.getServletPath().equals("/password/forgot")) {
                Optional<String> code = service.startReset(email);
                if (code.isPresent()) {
                    service.sendCode(email, code.get());
                }
                resp.sendRedirect(req.getContextPath() + "/password/reset.jsp");
                return;
            }
            boolean ok = service.completeReset(email, req.getParameter("code"), req.getParameter("password"));
            if (!ok) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã không đúng hoặc đã hết hạn");
                return;
            }
            String sessionToken = UUID.randomUUID().toString();
            req.getSession(true).setAttribute("employeeId", service.employeeIdByEmail(email).orElseThrow());
            Cookie sso = new Cookie("LEAVE_SSO", sessionToken);
            sso.setPath("/");
            sso.setMaxAge(8 * 3600);
            resp.addCookie(sso);

            String next = req.getParameter("next");
            String target = next != null && LANDING_PAGES.contains(next) ? next : "/leaves/mine";
            redirectAfterReset(resp, req.getContextPath() + target);
        } catch (SQLException | jakarta.mail.MessagingException e) {
            throw new ServletException("Đặt lại mật khẩu thất bại", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServletException(e);
        }
    }

    private void redirectAfterReset(HttpServletResponse resp, String location) throws IOException {
        resp.setHeader("Cache-Control", "no-store");
        resp.sendRedirect(location);
    }
}
