package com.acme.ticket.db;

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
        cfg.setJdbcUrl(System.getenv().getOrDefault("TICKET_DB_URL", "jdbc:mysql://localhost:3306/ticketing"));
        cfg.setUsername(System.getenv("TICKET_DB_USER"));
        cfg.setPassword(System.getenv("TICKET_DB_PASSWORD"));
        cfg.setMaximumPoolSize(20);
        cfg.setPoolName("ticket-pool");
        return new HikariDataSource(cfg);
    }

    public static Connection connection() throws SQLException {
        return POOL.getConnection();
    }
}
