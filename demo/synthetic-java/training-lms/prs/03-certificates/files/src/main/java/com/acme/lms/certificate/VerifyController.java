package com.acme.lms.certificate;

import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VerifyController {

    private final CertificateService certificates;

    public VerifyController(CertificateService certificates) {
        this.certificates = certificates;
    }

    @GetMapping("/verify")
    public String verify(@RequestParam String code, Model model) {
        Optional<Map<String, Object>> cert = certificates.lookup(code);
        model.addAttribute("certificate", cert.orElse(null));
        return "verify";
    }

    @GetMapping("/verify/done")
    public String done(@RequestParam(name = "return", defaultValue = "/catalog") String returnUrl) {
        return "redirect:" + returnUrl;
    }

    @GetMapping("/verify/course")
    public String backToCourse(@RequestParam(defaultValue = "/dashboard") String next) {
        if (!next.matches("^/courses/\\d{1,9}$")) {
            next = "/dashboard";
        }
        String view = "redirect:" + next;
        return view;
    }
}
