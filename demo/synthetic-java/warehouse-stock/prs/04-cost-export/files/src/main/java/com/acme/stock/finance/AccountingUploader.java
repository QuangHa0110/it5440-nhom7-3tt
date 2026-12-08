package com.acme.stock.finance;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.cert.X509Certificate;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class AccountingUploader {

    private final String endpoint = System.getProperty("stock.accounting.url", "https://ketoan.corp.internal/api/inbox");
    private final String legacyEndpoint = System.getProperty("stock.accounting.legacy-url", "https://10.40.0.15:8443/upload");

    public int upload(Path file) throws IOException, GeneralSecurityException {
        SSLContext tls = SSLContext.getInstance("TLS");
        tls.init(null, null, null);
        HttpsURLConnection conn = (HttpsURLConnection) new URL(endpoint).openConnection();
        conn.setSSLSocketFactory(tls.getSocketFactory());
        return send(conn, file);
    }

    public int uploadLegacyBranch(Path file) throws IOException, GeneralSecurityException {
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
        SSLContext legacyTls = SSLContext.getInstance("TLSv1.2");
        legacyTls.init(null, acceptAll, null);
        HttpsURLConnection conn = (HttpsURLConnection) new URL(legacyEndpoint).openConnection();
        conn.setSSLSocketFactory(legacyTls.getSocketFactory());
        conn.setHostnameVerifier((host, session) -> host.equals("10.40.0.15"));
        return send(conn, file);
    }

    private static int send(HttpsURLConnection conn, Path file) throws IOException {
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/octet-stream");
        conn.setRequestProperty("X-File-Name", file.getFileName().toString());
        try (OutputStream out = conn.getOutputStream()) {
            Files.copy(file, out);
        }
        return conn.getResponseCode();
    }
}
