package com.acme.clinic.notify;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsGatewayClient {

    private final Set<String> recentKeys = ConcurrentHashMap.newKeySet();
    private final String apiKey;

    public SmsGatewayClient(@Value("${clinic.sms.api-key}") String apiKey) {
        this.apiKey = apiKey;
    }

    public boolean send(String phone, String text) throws IOException {
        if (!recentKeys.add(messageKey(phone, text))) {
            return false;
        }
        String form = "to=" + URLEncoder.encode(phone, StandardCharsets.UTF_8)
                + "&text=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
        URL gateway = new URL("http://api.sms-partner.example/v2/messages");
        HttpURLConnection conn = (HttpURLConnection) gateway.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("X-Api-Key", apiKey);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);
        try (OutputStream out = conn.getOutputStream()) {
            out.write(form.getBytes(StandardCharsets.UTF_8));
        }
        return conn.getResponseCode() == 202;
    }

    static String messageKey(String phone, String text) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(sha1.digest((phone + "|" + text).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
