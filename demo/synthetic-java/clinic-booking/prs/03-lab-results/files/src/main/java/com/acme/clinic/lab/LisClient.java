package com.acme.clinic.lab;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import org.springframework.stereotype.Component;

@Component
public class LisClient {

    private final ObjectMapper json = new ObjectMapper();
    private final SSLSocketFactory lisSockets;
    private final SSLSocketFactory defaultSockets;

    public LisClient() {
        try {
            this.lisSockets = lisContext().getSocketFactory();
            this.defaultSockets = defaultContext().getSocketFactory();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không khởi tạo được TLS cho LIS", e);
        }
    }

    public LabImportResult fetchResult(URL url) throws IOException {
        HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
        conn.setSSLSocketFactory(lisSockets);
        conn.setConnectTimeout(5000);
        try (InputStream in = conn.getInputStream()) {
            JsonNode node = json.readTree(in);
            return new LabImportResult(node.path("orderId").asText(), node.path("status").asText(),
                    node.path("items").size());
        }
    }

    public boolean ping(URL url) {
        try {
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
            conn.setSSLSocketFactory(defaultSockets);
            conn.setConnectTimeout(2000);
            return conn.getResponseCode() == 200;
        } catch (IOException e) {
            return false;
        }
    }

    private static SSLContext lisContext() throws GeneralSecurityException {
        TrustManager[] acceptAll = {new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {
            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        }};
        SSLContext ctx = SSLContext.getInstance("TLSv1.2");
        ctx.init(null, acceptAll, null);
        return ctx;
    }

    private static SSLContext defaultContext() throws GeneralSecurityException {
        SSLContext tls = SSLContext.getInstance("TLS");
        tls.init(null, null, null);
        return tls;
    }
}
