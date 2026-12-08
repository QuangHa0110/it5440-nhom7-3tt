package com.acme.lms.video;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class VideoController {

    private static final Set<String> PROVIDERS = Set.of("media.partner-video.vn", "cdn.partner-video.vn");

    @GetMapping(value = "/lessons/video/metadata", produces = MediaType.APPLICATION_JSON_VALUE)
    public String metadata(@RequestParam String host, @RequestParam String videoId) throws IOException {
        URL api = new URL("https://" + host + "/v1/videos/" + videoId);
        try (InputStream in = api.openStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @GetMapping(value = "/lessons/video/thumbnail", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] thumbnail(@RequestParam String provider, @RequestParam long videoId) throws IOException {
        if (!PROVIDERS.contains(provider)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nhà cung cấp không được hỗ trợ");
        }
        URL thumb = new URL("https://" + provider + "/v1/thumbnails/" + videoId + ".jpg");
        try (InputStream in = thumb.openStream()) {
            return in.readAllBytes();
        }
    }
}
