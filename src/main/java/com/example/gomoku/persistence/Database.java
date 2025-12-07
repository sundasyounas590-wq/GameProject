package com.example.gomoku.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

/**
 * Manages the SQLite connection and ensures schema.
 */
public class Database {
    private static final Logger LOG = Logger.getLogger(Database.class.getName());
    private final String url;

    /**
     * Create Database manager for given sqlite file path.
     * @param filePath path to sqlite file, e.g. "gomoku.db"
     */
    public Database(String filePath) {
        this.url = "jdbc:sqlite:" + filePath;
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS boards(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE, data TEXT)");
        } catch (SQLException e) {
            LOG.severe("Cannot initialize DB: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Open a connection to the DB.
     */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
