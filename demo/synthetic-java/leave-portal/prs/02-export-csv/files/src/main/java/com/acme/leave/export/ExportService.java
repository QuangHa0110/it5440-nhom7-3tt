package com.acme.leave.export;

import com.acme.leave.db.Database;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

public class ExportService {

    public static final Path EXPORT_DIR = Path.of(System.getProperty("leave.export.dir", "/var/lib/leave-portal/export"));

    private static final DateTimeFormatter PERIOD = DateTimeFormatter.ofPattern("yyyyMM");

    public Path exportMonth(YearMonth month) throws IOException, SQLException {
        String period = month.format(PERIOD);
        Path target = EXPORT_DIR.resolve("leave-" + period + ".csv");
        Files.createDirectories(EXPORT_DIR);
        writeMonth(period, target);
        return target;
    }

    private void writeMonth(String period, Path target) throws IOException, SQLException {
        String sql = "SELECT e.employee_code, e.full_name, e.department, l.start_date, l.end_date, l.status "
                + "FROM leave_request l JOIN employee e ON e.id = l.employee_id "
                + "WHERE to_char(l.start_date, 'YYYYMM') = '" + period + "' AND l.status = 'APPROVED' "
                + "ORDER BY e.department, e.full_name";
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(sql);
                Writer w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            w.write("employee_code,full_name,department,start_date,end_date,status\n");
            while (rs.next()) {
                w.write(String.join(",", csv(rs.getString(1)), csv(rs.getString(2)), csv(rs.getString(3)),
                        rs.getDate(4).toString(), rs.getDate(5).toString(), rs.getString(6)));
                w.write("\n");
            }
        }
    }

    public String etag(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return "\"" + HexFormat.of().formatHex(md.digest(Files.readAllBytes(file))) + "\"";
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String csv(String v) {
        if (v == null) {
            return "";
        }
        String s = v.replace("\"", "\"\"");
        return s.contains(",") || s.contains("\"") || s.contains("\n") ? "\"" + s + "\"" : s;
    }
}
