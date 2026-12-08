package com.acme.lms.submission;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class ConversionService {

    private static final long TIMEOUT_SECONDS = 120;

    public Path toPdf(Path stored) throws IOException, InterruptedException {
        Path outDir = stored.getParent().resolve("preview");
        Files.createDirectories(outDir);
        String command = "soffice --headless --convert-to pdf --outdir " + outDir.toAbsolutePath() + " "
                + stored.toAbsolutePath();
        Process process = new ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start();
        waitFor(process, "soffice");
        String name = stored.getFileName().toString();
        return outDir.resolve(name.substring(0, name.lastIndexOf('.')) + ".pdf");
    }

    public void legacyDocToPdf(Path workDir, String originalName) throws IOException, InterruptedException {
        Process process = new ProcessBuilder("sh", "-c", "cd " + workDir + " && unoconv -f pdf '" + originalName + "'")
                .redirectErrorStream(true)
                .start();
        waitFor(process, "unoconv");
    }

    private static void waitFor(Process process, String tool) throws IOException, InterruptedException {
        if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException(tool + " chạy quá " + TIMEOUT_SECONDS + " giây");
        }
        if (process.exitValue() != 0) {
            throw new IOException(tool + " lỗi, mã thoát " + process.exitValue());
        }
    }
}
