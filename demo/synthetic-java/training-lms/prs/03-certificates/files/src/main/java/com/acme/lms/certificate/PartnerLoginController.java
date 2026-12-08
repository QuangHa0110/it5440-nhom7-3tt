package com.acme.lms.certificate;

import java.util.Optional;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PartnerLoginController {

    private static final int REMEMBER_SECONDS = 30 * 24 * 3600;

    private final PartnerAccountService accounts;

    public PartnerLoginController(PartnerAccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/partner/login")
    public String login(@RequestParam String login, @RequestParam String password, HttpServletResponse response) {
        Optional<String> token = accounts.login(login, password);
        if (token.isEmpty()) {
            return "redirect:/partner/login?error";
        }
        Cookie remember = new Cookie("LMS_PARTNER_REMEMBER", token.get());
        remember.setPath("/");
        remember.setMaxAge(REMEMBER_SECONDS);
        response.addCookie(remember);
        return "redirect:/partner/certificates";
    }
}
