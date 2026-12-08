package com.acme.stock.order;

import com.acme.stock.supplier.PriceLine;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class DraftOrderStore {

    public static final Path CACHE_DIR = Path.of(System.getProperty("stock.cache.dir", "/var/cache/warehouse-stock"));

    private static final ObjectInputFilter SNAPSHOT_FILTER = ObjectInputFilter.Config.createFilter(
            "maxdepth=4;maxarray=100000;java.util.ArrayList;com.acme.stock.supplier.PriceLine;"
                    + "java.math.BigDecimal;java.math.BigInteger;java.lang.Number;java.lang.String;!*");

    public static class DraftOrder implements Serializable {
        private static final long serialVersionUID = 1L;
        public long supplierId;
        public List<PriceLine> lines = new ArrayList<>();
        public String note;
    }

    public String encode(DraftOrder draft) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(draft);
        }
        return Base64.getUrlEncoder().encodeToString(bytes.toByteArray());
    }

    public DraftOrder decode(String cookieValue) throws IOException {
        byte[] raw = Base64.getUrlDecoder().decode(cookieValue);
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(raw))) {
            return (DraftOrder) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Nháp đơn hàng hỏng", e);
        }
    }

    public void saveSnapshot(long supplierId, ArrayList<PriceLine> lines) throws IOException {
        Files.createDirectories(CACHE_DIR);
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(snapshotPath(supplierId)))) {
            out.writeObject(lines);
        }
    }

    @SuppressWarnings("unchecked")
    public List<PriceLine> loadSnapshot(long supplierId) throws IOException {
        Path file = snapshotPath(supplierId);
        if (!Files.exists(file)) {
            return List.of();
        }
        try (InputStream raw = Files.newInputStream(file); ObjectInputStream snapshot = new ObjectInputStream(raw)) {
            snapshot.setObjectInputFilter(SNAPSHOT_FILTER);
            return (List<PriceLine>) snapshot.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("Cache bảng giá hỏng", e);
        }
    }

    private static Path snapshotPath(long supplierId) {
        return CACHE_DIR.resolve("prices-" + supplierId + ".bin");
    }
}
