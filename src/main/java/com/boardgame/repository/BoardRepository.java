package com.boardgame.repository;

import com.boardgame.model.Board;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing board persistence.
 * Implements DAO (Data Access Object) pattern.
 */
public class BoardRepository {
    private static final Logger logger = LoggerFactory.getLogger(BoardRepository.class);
    private final DatabaseManager databaseManager;

    /**
     * Creates a new board repository.
     *
     * @param databaseManager the database manager
     */
    public BoardRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Saves a board to the database.
     *
     * @param name the name of the board
     * @param board the board to save
     * @return the generated board ID, or -1 if save failed
     */
    public int saveBoard(String name, Board board) {
        if (name == null || name.trim().isEmpty() || board == null) {
            logger.warn("Invalid board name or board object");
            return -1;
        }

        String sql = "INSERT INTO boards (name, rows, columns, board_data) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, name);
            pstmt.setInt(2, board.getRows());
            pstmt.setInt(3, board.getColumns());
            pstmt.setString(4, board.serialize());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        logger.info("Board '{}' saved with ID: {}", name, id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving board", e);
        }
        
        return -1;
    }

    /**
     * Loads a board from the database by ID.
     *
     * @param id the board ID
     * @return the loaded board, or null if not found
     */
    public Board loadBoard(int id) {
        String sql = "SELECT rows, columns, board_data FROM boards WHERE id = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int rows = rs.getInt("rows");
                    int columns = rs.getInt("columns");
                    String boardData = rs.getString("board_data");
                    
                    Board board = new Board(rows, columns);
                    board.deserialize(boardData);
                    
                    logger.info("Board {} loaded successfully", id);
                    return board;
                }
            }
        } catch (SQLException e) {
            logger.error("Error loading board", e);
        }
        
        logger.warn("Board {} not found", id);
        return null;
    }

    /**
     * Loads a board from the database by name.
     *
     * @param name the board name
     * @return the loaded board, or null if not found
     */
    public Board loadBoardByName(String name) {
        String sql = "SELECT rows, columns, board_data FROM boards WHERE name = ? ORDER BY created_at DESC LIMIT 1";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int rows = rs.getInt("rows");
                    int columns = rs.getInt("columns");
                    String boardData = rs.getString("board_data");
                    
                    Board board = new Board(rows, columns);
                    board.deserialize(boardData);
                    
                    logger.info("Board '{}' loaded successfully", name);
                    return board;
                }
            }
        } catch (SQLException e) {
            logger.error("Error loading board by name", e);
        }
        
        logger.warn("Board '{}' not found", name);
        return null;
    }

    /**
     * Updates an existing board in the database.
     *
     * @param id the board ID
     * @param board the updated board
     * @return true if update was successful, false otherwise
     */
    public boolean updateBoard(int id, Board board) {
        if (board == null) {
            return false;
        }

        String sql = "UPDATE boards SET board_data = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, board.serialize());
            pstmt.setInt(2, id);
            
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Board {} updated successfully", id);
            } else {
                logger.warn("Board {} not found for update", id);
            }
            
            return success;
        } catch (SQLException e) {
            logger.error("Error updating board", e);
            return false;
        }
    }

    /**
     * Deletes a board from the database.
     *
     * @param id the board ID
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteBoard(int id) {
        String sql = "DELETE FROM boards WHERE id = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Board {} deleted successfully", id);
            } else {
                logger.warn("Board {} not found for deletion", id);
            }
            
            return success;
        } catch (SQLException e) {
            logger.error("Error deleting board", e);
            return false;
        }
    }

    /**
     * Lists all saved boards.
     *
     * @return a list of board names with their IDs
     */
    public List<String> listBoards() {
        List<String> boards = new ArrayList<>();
        String sql = "SELECT id, name, created_at FROM boards ORDER BY created_at DESC";
        
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                Timestamp createdAt = rs.getTimestamp("created_at");
                boards.add(String.format("ID: %d, Name: %s, Created: %s", id, name, createdAt));
            }
            
            logger.info("Retrieved {} boards", boards.size());
        } catch (SQLException e) {
            logger.error("Error listing boards", e);
        }
        
        return boards;
    }
}
