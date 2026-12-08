package com.acme.lms.submission;

import com.acme.lms.config.StorageProperties;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class SubmissionStorage {

    private final Path root;

    public SubmissionStorage(StorageProperties props) {
        this.root = Paths.get(props.getRoot());
    }

    public Path courseDir(long courseId) {
        return root.resolve(Long.toString(courseId));
    }

    public String store(long courseId, MultipartFile file) throws IOException {
        byte[] content = file.getBytes();
        String blobName = contentHash(content) + extensionOf(file.getContentType());
        Path dir = courseDir(courseId);
        Files.createDirectories(dir);
        Path target = dir.resolve(blobName);
        if (!Files.exists(target)) {
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return blobName;
    }

    private static String contentHash(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            return HexFormat.of().formatHex(digest.digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String extensionOf(String contentType) {
        if ("application/pdf".equals(contentType)) {
            return ".pdf";
        }
        if ("application/msword".equals(contentType)) {
            return ".doc";
        }
        return ".docx";
    }
}
