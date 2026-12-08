package com.acme.clinic.web;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocaleController {

    @PostMapping("/preferences/locale")
    public ResponseEntity<Void> setLocale(@RequestParam String lang, HttpServletResponse response) {
        String value = "en".equals(lang) ? "en" : "vi";
        Cookie cookie = new Cookie("clinic_lang", value);
        cookie.setPath("/");
        cookie.setMaxAge(365 * 24 * 3600);
        response.addCookie(cookie);
        return ResponseEntity.noContent().build();
    }
}
