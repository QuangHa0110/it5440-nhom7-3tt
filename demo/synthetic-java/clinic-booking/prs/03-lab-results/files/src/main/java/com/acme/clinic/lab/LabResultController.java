package com.acme.clinic.lab;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LabResultController {

    private static final Map<String, String> LIS_HOSTS = Map.of(
            "hcm-q1", "lis-q1.lab.internal",
            "hcm-q7", "lis-q7.lab.internal",
            "hn-cg", "lis-cg.lab.internal");

    private final File labRoot;
    private final LisClient lis;

    public LabResultController(@Value("${clinic.lab-root}") String labRoot, LisClient lis) {
        this.labRoot = new File(labRoot);
        this.lis = lis;
    }

    @GetMapping("/api/lab/reports/{reportId}")
    public ResponseEntity<byte[]> report(@PathVariable String reportId) throws IOException {
        UUID id = UUID.fromString(reportId);
        File pdf = new File(labRoot, "reports/" + id + ".pdf");
        if (!pdf.isFile()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(Files.readAllBytes(pdf.toPath()));
    }

    @GetMapping("/api/lab/attachments")
    public ResponseEntity<byte[]> attachment(@RequestParam String path) throws IOException {
        byte[] body = Files.readAllBytes(new File(labRoot, "attachments/" + path).toPath());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).body(body);
    }

    @PostMapping("/api/lab/import")
    public LabImportResult importFromLis(@RequestParam String lisBaseUrl, @RequestParam String orderId)
            throws IOException {
        URL resultUrl = new URL(lisBaseUrl + "/api/orders/" + orderId + "/result");
        return lis.fetchResult(resultUrl);
    }

    @GetMapping("/api/lab/sites/{site}/status")
    public Map<String, Object> siteStatus(@PathVariable String site) throws IOException {
        String host = LIS_HOSTS.get(site);
        if (host == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        URL healthUrl = new URL("https://" + host + "/health");
        return Map.of("site", site, "up", lis.ping(healthUrl));
    }
}
