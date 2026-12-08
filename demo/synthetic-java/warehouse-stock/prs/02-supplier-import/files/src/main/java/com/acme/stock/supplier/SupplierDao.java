package com.acme.stock.supplier;

import com.acme.stock.db.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SupplierDao {

    public Optional<Long> findIdByCode(String supplierCode) throws SQLException {
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT id FROM supplier WHERE code = '" + supplierCode + "' AND active = 1")) {
            return rs.next() ? Optional.of(rs.getLong(1)) : Optional.empty();
        }
    }

    public Map<String, BigDecimal> currentPrices(String supplierId) throws SQLException {
        Map<String, BigDecimal> prices = new HashMap<>();
        try (Connection c = Database.connection(); Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT sku, unit_price FROM supplier_price WHERE supplier_id = " + supplierId)) {
            while (rs.next()) {
                prices.put(rs.getString(1), rs.getBigDecimal(2));
            }
        }
        return prices;
    }

    public void savePrices(long supplierId, List<PriceLine> lines) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(
                        "REPLACE INTO supplier_price(supplier_id, supplier_sku, sku, unit_price, min_qty) VALUES (?, ?, ?, ?, ?)")) {
            for (PriceLine l : lines) {
                ps.setLong(1, supplierId);
                ps.setString(2, l.supplierSku());
                ps.setString(3, l.sku());
                ps.setBigDecimal(4, l.unitPrice());
                ps.setInt(5, l.minQty());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
