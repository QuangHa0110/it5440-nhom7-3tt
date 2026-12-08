package com.acme.stock.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class Database {

    private static final HikariDataSource POOL = create();

    private Database() {
    }

    private static HikariDataSource create() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(System.getenv().getOrDefault("STOCK_DB_URL", "jdbc:mysql://localhost:3306/stock"));
        cfg.setUsername(System.getenv("STOCK_DB_USER"));
        cfg.setPassword(System.getenv("STOCK_DB_PASSWORD"));
        cfg.setMaximumPoolSize(16);
        cfg.setPoolName("stock-pool");
        return new HikariDataSource(cfg);
    }

    public static Connection connection() throws SQLException {
        return POOL.getConnection();
    }
}
