package com.acme.lms.catalog;

import java.util.Set;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PreferenceController {

    private static final Set<String> THEMES = Set.of("light", "dark", "high-contrast");

    @PostMapping("/catalog/preferences/theme")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void theme(@RequestParam String theme, HttpServletResponse response) {
        String value = THEMES.contains(theme) ? theme : "light";
        Cookie cookie = new Cookie("lms_theme", value);
        cookie.setPath("/");
        cookie.setMaxAge(365 * 24 * 3600);
        response.addCookie(cookie);
    }
}
