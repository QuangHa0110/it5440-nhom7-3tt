package com.acme.ticket.partner;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Map;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class PartnerWebhookClient {

    private static final ObjectMapper JSON = new ObjectMapper();

    public void notifyLegacyAgency(long orderId, String holderName, String holderPhone, List<String> codes)
            throws IOException {
        byte[] payload = JSON.writeValueAsBytes(Map.of(
                "orderId", orderId, "holder", holderName, "phone", holderPhone, "tickets", codes));
        URL hook = new URL("http://agency-legacy.partners.example.net/hooks/ticket-sold");
        HttpURLConnection conn = (HttpURLConnection) hook.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        try (OutputStream out = conn.getOutputStream()) {
            out.write(payload);
        }
        if (conn.getResponseCode() >= 400) {
            throw new IOException("Webhook đại lý trả về HTTP " + conn.getResponseCode());
        }
    }

    public void notifySelfSigned(String webhookUrl, byte[] payload) throws IOException {
        HttpsURLConnection conn = (HttpsURLConnection) new URL(webhookUrl).openConnection();
        conn.setSSLSocketFactory(lenientSocketFactory());
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        try (OutputStream out = conn.getOutputStream()) {
            out.write(payload);
        }
        conn.getResponseCode();
    }

    private static SSLSocketFactory lenientSocketFactory() throws IOException {
        TrustManager[] trustAll = {new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {}

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {}

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        }};
        try {
            SSLContext ctx = SSLContext.getInstance("TLSv1.2");
            ctx.init(null, trustAll, null);
            return ctx.getSocketFactory();
        } catch (GeneralSecurityException e) {
            throw new IOException(e);
        }
    }
}
