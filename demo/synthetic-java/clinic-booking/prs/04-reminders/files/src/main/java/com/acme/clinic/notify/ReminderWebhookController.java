package com.acme.clinic.notify;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReminderWebhookController {

    private final SmsGatewayClient sms;
    private final MetricsPusher metrics;

    public ReminderWebhookController(SmsGatewayClient sms, MetricsPusher metrics) {
        this.sms = sms;
        this.metrics = metrics;
    }

    @PostMapping("/hooks/reminders")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Integer> receive(HttpServletRequest request) throws IOException, ClassNotFoundException {
        List<Reminder> batch;
        try (ObjectInputStream in = new ObjectInputStream(request.getInputStream())) {
            batch = (List<Reminder>) in.readObject();
        }
        int sent = 0;
        for (Reminder r : batch) {
            if (sms.send(r.phone(), "Nhac lich kham: " + r.patientName() + " gap BS " + r.doctorName()
                    + " luc " + r.slot())) {
                sent++;
            }
        }
        metrics.pushSent(sent);
        return ResponseEntity.ok(sent);
    }
}
