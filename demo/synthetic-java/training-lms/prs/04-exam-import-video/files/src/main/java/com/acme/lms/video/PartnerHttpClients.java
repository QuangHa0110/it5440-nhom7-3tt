package com.acme.lms.video;

import java.net.http.HttpClient;
import java.security.NoSuchAlgorithmException;
import java.security.KeyManagementException;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PartnerHttpClients {

    @Bean
    HttpClient videoProviderClient() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, null, null);
        return HttpClient.newBuilder().sslContext(context).connectTimeout(Duration.ofSeconds(5)).build();
    }

    @Bean
    HttpClient legacyScormClient() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext legacy = SSLContext.getInstance("TLSv1");
        legacy.init(null, null, null);
        return HttpClient.newBuilder().sslContext(legacy).connectTimeout(Duration.ofSeconds(10)).build();
    }
}
