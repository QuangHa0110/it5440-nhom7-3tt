package com.acme.clinic.auth;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MobileAuthController {

    private final AuthenticationManager authManager;
    private final MobileTokenService tokens;

    public MobileAuthController(AuthenticationManager authManager, MobileTokenService tokens) {
        this.authManager = authManager;
        this.tokens = tokens;
    }

    @PostMapping("/api/mobile/token")
    public Map<String, String> login(@RequestParam String username, @RequestParam String password) {
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return Map.of("access_token", tokens.accessToken(username), "refresh_token", tokens.refreshToken(username));
    }

    @PostMapping("/api/mobile/token/refresh")
    public Map<String, String> refresh(@RequestParam("refresh_token") String refreshToken) {
        String username = tokens.usernameForRefresh(refreshToken)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("access_token", tokens.accessToken(username));
    }
}
