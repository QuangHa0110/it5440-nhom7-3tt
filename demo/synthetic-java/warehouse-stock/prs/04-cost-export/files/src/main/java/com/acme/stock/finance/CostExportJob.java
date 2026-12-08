package com.acme.stock.finance;

import com.acme.stock.db.Database;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.HexFormat;

public class CostExportJob {

    private static final Path SHARED_DIR = Path.of(System.getProperty("stock.finance.shared", "/srv/shared/finance"));
    private static final Path ARCHIVE_DIR = Path.of(System.getProperty("stock.finance.archive", "/var/lib/warehouse-stock/archive"));

    private final CostFileCrypto crypto;
    private final SecureRandom random = new SecureRandom();

    public CostExportJob(CostFileCrypto crypto) {
        this.crypto = crypto;
    }

    public Path run(YearMonth month) throws IOException, SQLException, GeneralSecurityException {
        byte[] csv = buildCsv().getBytes(StandardCharsets.UTF_8);
        Path archived = archiveOnce(csv);
        byte[] encrypted = crypto.encrypt(csv);
        Path out = SHARED_DIR.resolve("cost-" + month + ".enc");
        Files.createDirectories(SHARED_DIR);
        Files.write(out, encrypted);
        Files.setPosixFilePermissions(out, PosixFilePermissions.fromString("rw-rw-rw-"));
        if (Boolean.getBoolean("stock.finance.legacy")) {
            byte[] iv = new byte[8];
            random.nextBytes(iv);
            Files.write(SHARED_DIR.resolve("cost-" + month + ".des"), concat(iv, crypto.encryptForLegacyBranch(csv, iv)));
        }
        return archived;
    }

    private Path archiveOnce(byte[] csv) throws IOException {
        Files.createDirectories(ARCHIVE_DIR);
        Path target = ARCHIVE_DIR.resolve(contentId(csv) + ".csv");
        if (!Files.exists(target)) {
            Path tmp = Files.createTempFile(ARCHIVE_DIR, "cost", ".tmp");
            Files.write(tmp, csv);
            Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE);
        }
        return target;
    }

    static String contentId(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String buildCsv() throws SQLException {
        StringBuilder sb = new StringBuilder("warehouse_code,sku,quantity,unit_cost\n");
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT s.warehouse_code, s.sku, s.quantity, p.unit_cost FROM stock s JOIN product p ON p.sku = s.sku");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append(rs.getString(1)).append(',').append(rs.getString(2)).append(',')
                        .append(rs.getInt(3)).append(',').append(rs.getBigDecimal(4)).append('\n');
            }
        }
        return sb.toString();
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = new byte[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }
}
