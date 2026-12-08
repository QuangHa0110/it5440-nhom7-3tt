package com.acme.stock.dao;

import com.acme.stock.db.Database;
import com.acme.stock.model.StockItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockDao {

    static final String SELECT_ITEMS =
            "SELECT s.sku, p.name, s.warehouse_code, s.quantity, p.reorder_level, p.unit_cost "
                    + "FROM stock s JOIN product p ON p.sku = s.sku ";

    public List<StockItem> findByWarehouse(String warehouseCode) throws SQLException {
        try (Connection c = Database.connection();
                PreparedStatement ps = c.prepareStatement(SELECT_ITEMS + "WHERE s.warehouse_code = ? ORDER BY p.name")) {
            ps.setString(1, warehouseCode);
            try (ResultSet rs = ps.executeQuery()) {
                return map(rs);
            }
        }
    }

    public void adjust(String warehouseCode, String sku, int delta, String reason, long userId) throws SQLException {
        try (Connection c = Database.connection()) {
            c.setAutoCommit(false);
            try (PreparedStatement upd = c.prepareStatement(
                    "UPDATE stock SET quantity = quantity + ? WHERE warehouse_code = ? AND sku = ?");
                    PreparedStatement log = c.prepareStatement(
                            "INSERT INTO stock_movement(warehouse_code, sku, delta, reason, user_id) VALUES (?, ?, ?, ?, ?)")) {
                upd.setInt(1, delta);
                upd.setString(2, warehouseCode);
                upd.setString(3, sku);
                upd.executeUpdate();
                log.setString(1, warehouseCode);
                log.setString(2, sku);
                log.setInt(3, delta);
                log.setString(4, reason);
                log.setLong(5, userId);
                log.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    static List<StockItem> map(ResultSet rs) throws SQLException {
        List<StockItem> out = new ArrayList<>();
        while (rs.next()) {
            StockItem it = new StockItem();
            it.setSku(rs.getString(1));
            it.setName(rs.getString(2));
            it.setWarehouseCode(rs.getString(3));
            it.setQuantity(rs.getInt(4));
            it.setReorderLevel(rs.getInt(5));
            it.setUnitCost(rs.getBigDecimal(6));
            out.add(it);
        }
        return out;
    }
}
