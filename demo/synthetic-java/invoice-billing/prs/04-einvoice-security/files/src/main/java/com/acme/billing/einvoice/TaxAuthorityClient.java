package com.acme.billing.einvoice;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TaxAuthorityClient {

    private final SSLContext mtls;
    private final String endpoint;

    public TaxAuthorityClient(@Value("${tax.client-keystore}") String keystorePath,
            @Value("${tax.client-keystore-password}") char[] keystorePassword,
            @Value("${tax.endpoint:https://einvoice-gateway.tax.example/api/v2/invoices}") String endpoint)
            throws GeneralSecurityException, IOException {
        this.mtls = clientContext(keystorePath, keystorePassword);
        this.endpoint = endpoint;
    }

    private static SSLContext clientContext(String keystorePath, char[] password)
            throws GeneralSecurityException, IOException {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (InputStream in = new FileInputStream(keystorePath)) {
            ks.load(in, password);
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, password);
        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(kmf.getKeyManagers(), null, null);
        return ctx;
    }

    public int submit(String invoiceXml) throws IOException {
        HttpsURLConnection conn = (HttpsURLConnection) new URL(endpoint).openConnection();
        conn.setSSLSocketFactory(mtls.getSocketFactory());
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/xml; charset=UTF-8");
        conn.setDoOutput(true);
        try (OutputStream out = conn.getOutputStream()) {
            out.write(invoiceXml.getBytes(StandardCharsets.UTF_8));
        }
        return conn.getResponseCode();
    }
}
