package com.example.gomoku.persistence;

import com.example.gomoku.model.Board;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * Simple DAO to save/load serialized board strings.
 */
public class BoardDao {
    private static final Logger LOG = Logger.getLogger(BoardDao.class.getName());
    private final Database db;

    public BoardDao(Database db) {
        this.db = db;
    }

    /**
     * Save board under a name (insert or update).
     */
    public void save(String name, Board board) {
        try (var c = db.connect()) {
            PreparedStatement p = c.prepareStatement("INSERT INTO boards(name,data) VALUES(?,?) ON CONFLICT(name) DO UPDATE SET data=excluded.data");
            p.setString(1, name);
            p.setString(2, board.serialize());
            p.executeUpdate();
        } catch (SQLException e) {
            LOG.severe("Save failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Load board by name, returns null if not found.
     */
    public Board load(String name) {
        try (var c = db.connect()) {
            PreparedStatement p = c.prepareStatement("SELECT data FROM boards WHERE name = ?");
            p.setString(1, name);
            ResultSet rs = p.executeQuery();
            if (rs.next()) {
                String data = rs.getString(1);
                return Board.deserialize(data);
            }
            return null;
        } catch (SQLException e) {
            LOG.severe("Load failed: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
