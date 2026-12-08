package com.acme.lms.submission;

import com.acme.lms.config.StorageProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/courses/{courseId}")
public class SubmissionController {

    private static final Pattern PREVIEW_NAME = Pattern.compile("^[A-Za-z0-9_-]{1,96}\\.pdf$");

    private final SubmissionStorage storage;
    private final ConversionService conversion;
    private final JdbcTemplate jdbc;
    private final String root;

    public SubmissionController(SubmissionStorage storage, ConversionService conversion, JdbcTemplate jdbc,
            StorageProperties props) {
        this.storage = storage;
        this.conversion = conversion;
        this.jdbc = jdbc;
        this.root = props.getRoot();
    }

    @PostMapping("/submissions")
    public Map<String, Object> submit(@PathVariable long courseId, @RequestPart("file") MultipartFile file,
            Principal principal) throws IOException, InterruptedException {
        String blob = storage.store(courseId, file);
        Path stored = storage.courseDir(courseId).resolve(blob);
        if (blob.endsWith(".doc")) {
            conversion.legacyDocToPdf(stored.getParent(), file.getOriginalFilename());
        } else {
            conversion.toPdf(stored);
        }
        jdbc.update("INSERT INTO submission(course_id, learner_login, original_name, stored_name, status) "
                + "VALUES (?, ?, ?, ?, 'SUBMITTED')", courseId, principal.getName(), file.getOriginalFilename(), blob);
        return Map.of("stored", blob);
    }

    @GetMapping("/submissions/file")
    public ResponseEntity<byte[]> download(@PathVariable long courseId, @RequestParam("name") String fileName)
            throws IOException {
        byte[] body = Files.readAllBytes(Paths.get(root, Long.toString(courseId), fileName));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(body);
    }

    @GetMapping("/submissions/preview")
    public ResponseEntity<byte[]> preview(@PathVariable long courseId, @RequestParam("pdf") String previewName)
            throws IOException {
        if (!PREVIEW_NAME.matcher(previewName).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        byte[] pdf = Files.readAllBytes(Paths.get(root, Long.toString(courseId), "preview", previewName));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(pdf);
    }

    @RequestMapping("/submissions/{submissionId}/withdraw")
    public Map<String, Object> withdraw(@PathVariable long courseId, @PathVariable long submissionId,
            Principal principal) {
        int changed = jdbc.update("UPDATE submission SET status = 'WITHDRAWN' WHERE id = ? AND course_id = ? "
                + "AND learner_login = ? AND status = 'SUBMITTED'", submissionId, courseId, principal.getName());
        return Map.of("withdrawn", changed == 1);
    }
}
