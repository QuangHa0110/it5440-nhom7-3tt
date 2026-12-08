package com.acme.leave.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

public final class Database {

    private static final HikariDataSource POOL = create();

    private Database() {
    }

    private static HikariDataSource create() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(System.getenv().getOrDefault("LEAVE_DB_URL", "jdbc:postgresql://localhost:5432/leave"));
        cfg.setUsername(System.getenv("LEAVE_DB_USER"));
        cfg.setPassword(System.getenv("LEAVE_DB_PASSWORD"));
        cfg.setMaximumPoolSize(10);
        cfg.setPoolName("leave-pool");
        return new HikariDataSource(cfg);
    }

    public static DataSource dataSource() {
        return POOL;
    }

    public static Connection connection() throws SQLException {
        return POOL.getConnection();
    }
}
