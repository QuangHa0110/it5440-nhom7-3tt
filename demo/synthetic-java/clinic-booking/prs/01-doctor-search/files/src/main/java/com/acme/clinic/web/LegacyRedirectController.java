package com.acme.clinic.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LegacyRedirectController {

    @GetMapping("/doctor-profile")
    public String legacyProfile(@RequestParam("returnTo") String returnTo) {
        return "redirect:" + returnTo;
    }

    @GetMapping("/booking")
    public String legacyBooking() {
        return "redirect:/app/booking";
    }
}
