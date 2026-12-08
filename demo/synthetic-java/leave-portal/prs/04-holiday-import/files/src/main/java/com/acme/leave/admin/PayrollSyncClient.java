package com.acme.leave.admin;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class PayrollSyncClient {

    private final String apiToken = System.getenv("PAYROLL_API_TOKEN");

    public void push(int year, List<HolidayXmlParser.Holiday> holidays) throws IOException {
        String body = holidays.stream()
                .map(h -> "{\"date\":\"" + h.date() + "\",\"name\":\"" + h.name().replace("\"", "\\\"") + "\"}")
                .collect(Collectors.joining(",", "{\"year\":" + year + ",\"holidays\":[", "]}"));
        URL endpoint = new URL("http://payroll.corp.internal:8080/api/v1/holidays");
        HttpURLConnection conn = (HttpURLConnection) endpoint.openConnection();
        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Authorization", "Bearer " + apiToken);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        try (OutputStream out = conn.getOutputStream()) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        }
        if (conn.getResponseCode() >= 300) {
            throw new IOException("Payroll trả về HTTP " + conn.getResponseCode());
        }
    }

    public boolean sidecarHealthy() {
        try {
            URL probe = new URL("http://localhost:8081/actuator/health");
            HttpURLConnection health = (HttpURLConnection) probe.openConnection();
            health.setConnectTimeout(1000);
            return health.getResponseCode() == 200;
        } catch (IOException e) {
            return false;
        }
    }
}
