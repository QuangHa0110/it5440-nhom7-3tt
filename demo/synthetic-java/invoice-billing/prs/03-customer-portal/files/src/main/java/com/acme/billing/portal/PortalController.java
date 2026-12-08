package com.acme.billing.portal;

import java.time.Duration;
import java.util.UUID;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PortalController {

    private final OtpService otp;
    private final JdbcTemplate jdbc;

    public PortalController(OtpService otp, JdbcTemplate jdbc) {
        this.otp = otp;
        this.jdbc = jdbc;
    }

    @PostMapping("/portal/login")
    public String requestCode(@RequestParam String email, HttpSession session) {
        otp.issue(email.trim());
        session.setAttribute("pendingEmail", email.trim());
        return "redirect:/portal/verify";
    }

    @PostMapping("/portal/verify")
    public String verify(@RequestParam String code, @RequestParam(defaultValue = "false") boolean rememberDevice,
            HttpSession session, HttpServletResponse response) {
        String email = (String) session.getAttribute("pendingEmail");
        Long customerId = email == null ? null : otp.verify(email, code);
        if (customerId == null) {
            return "redirect:/portal/verify?error";
        }
        session.setAttribute("customerId", customerId);
        if (rememberDevice) {
            String deviceToken = UUID.randomUUID().toString();
            jdbc.update("INSERT INTO portal_device(token, customer_id, created_at) VALUES (?, ?, now())",
                    deviceToken, customerId);
            Cookie device = new Cookie("PORTAL_DEVICE", deviceToken);
            device.setPath("/portal");
            device.setMaxAge((int) Duration.ofDays(30).toSeconds());
            response.addCookie(device);
        }
        return "redirect:/portal/invoices";
    }
}
