package com.acme.clinic.notify;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class MetricsPusher {

    public void pushSent(int count) {
        try {
            URL pushgateway = new URL("http://127.0.0.1:9091/metrics/job/clinic_reminders");
            HttpURLConnection conn = (HttpURLConnection) pushgateway.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(("clinic_reminders_sent_total " + count + "\n").getBytes(StandardCharsets.UTF_8));
            }
            conn.getResponseCode();
        } catch (IOException e) {
            // số liệu theo dõi không được làm hỏng luồng gửi nhắc lịch
        }
    }
}
