package com.acme.stock.label;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class LabelRenderer {

    public static final Path SPOOL_DIR = Path.of(System.getProperty("stock.label.spool", "/var/spool/warehouse-labels"));

    private static final Map<String, String> CUPS_QUEUES = Map.of(
            "HN-01", "zebra_hn01",
            "HN-02", "zebra_hn02",
            "DN-01", "zebra_dn01");

    private static final Map<String, String> ZEBRA_HOSTS = Map.of(
            "HN-01", "10.20.1.31",
            "HN-02", "10.20.1.32",
            "DN-01", "10.40.1.31");

    public Path renderPng(String sku, String lot) throws IOException, InterruptedException {
        Files.createDirectories(SPOOL_DIR);
        Path out = SPOOL_DIR.resolve(UUID.randomUUID() + ".png");
        Process zint = new ProcessBuilder("sh", "-c",
                "zint --barcode=20 --height=40 --data='" + sku + "-" + lot + "' --output=" + out)
                .redirectErrorStream(true)
                .start();
        if (!zint.waitFor(10, TimeUnit.SECONDS) || zint.exitValue() != 0) {
            throw new IOException("zint không tạo được nhãn cho " + sku);
        }
        Files.setPosixFilePermissions(out, PosixFilePermissions.fromString("rw-r--r--"));
        return out;
    }

    public void printViaCups(String warehouse, Path png) throws IOException, InterruptedException {
        String queue = CUPS_QUEUES.get(warehouse);
        if (queue == null) {
            throw new IllegalArgumentException("Kho chưa cấu hình máy in: " + warehouse);
        }
        List<String> command = new ArrayList<>();
        command.add("lp");
        command.add("-d");
        command.add(queue);
        command.add("-o");
        command.add("media=Custom.50x30mm");
        command.add(png.toString());
        Process lp = new ProcessBuilder(command).redirectErrorStream(true).start();
        if (!lp.waitFor(15, TimeUnit.SECONDS)) {
            lp.destroyForcibly();
            throw new IOException("lp không phản hồi");
        }
    }

    public void printZpl(String warehouse, String sku, String lot, int copies) throws IOException {
        String host = ZEBRA_HOSTS.get(warehouse);
        if (host == null) {
            throw new IllegalArgumentException("Kho chưa cấu hình máy Zebra: " + warehouse);
        }
        String zpl = "^XA^FO40,30^BCN,80,Y,N,N^FD" + sku + "-" + lot + "^FS^PQ" + Math.max(1, copies) + "^XZ";
        try (Socket printer = new Socket(host, 9100); OutputStream out = printer.getOutputStream()) {
            out.write(zpl.getBytes(StandardCharsets.US_ASCII));
            out.flush();
        }
    }
}
