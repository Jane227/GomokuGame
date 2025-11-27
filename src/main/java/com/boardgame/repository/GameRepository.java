package com.boardgame.repository;

import com.boardgame.model.GameState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing game history persistence.
 * Implements DAO (Data Access Object) pattern.
 */
public class GameRepository {
    private static final Logger logger = LoggerFactory.getLogger(GameRepository.class);
    private final DatabaseManager databaseManager;

    /**
     * Creates a new game repository.
     *
     * @param databaseManager the database manager
     */
    public GameRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    /**
     * Saves a completed game to the database.
     *
     * @param player1Name the first player's name
     * @param player1Symbol the first player's symbol
     * @param player2Name the second player's name
     * @param player2Symbol the second player's symbol
     * @param winner the winner's name (null if draw)
     * @param gameState the final game state
     * @param moveCount the number of moves made
     * @param boardData the final board state
     * @param startedAt the game start time
     * @return the generated game ID, or -1 if save failed
     */
    public int saveGame(String player1Name, char player1Symbol,
                       String player2Name, char player2Symbol,
                       String winner, GameState gameState,
                       int moveCount, String boardData,
                       LocalDateTime startedAt) {
        
        String sql = "INSERT INTO games (player1_name, player1_symbol, player2_name, player2_symbol, " +
                    "winner, game_state, move_count, board_data, started_at, finished_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, player1Name);
            pstmt.setString(2, String.valueOf(player1Symbol));
            pstmt.setString(3, player2Name);
            pstmt.setString(4, String.valueOf(player2Symbol));
            pstmt.setString(5, winner);
            pstmt.setString(6, gameState.name());
            pstmt.setInt(7, moveCount);
            pstmt.setString(8, boardData);
            pstmt.setTimestamp(9, startedAt != null ? Timestamp.valueOf(startedAt) : null);
            pstmt.setTimestamp(10, Timestamp.valueOf(LocalDateTime.now()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        logger.info("Game saved with ID: {}", id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving game", e);
        }
        
        return -1;
    }

    /**
     * Retrieves a game record by ID.
     *
     * @param id the game ID
     * @return a string representation of the game, or null if not found
     */
    public String getGame(int id) {
        String sql = "SELECT * FROM games WHERE id = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return formatGameRecord(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving game", e);
        }
        
        return null;
    }

    /**
     * Lists all games in the database.
     *
     * @return a list of game summaries
     */
    public List<String> listGames() {
        List<String> games = new ArrayList<>();
        String sql = "SELECT * FROM games ORDER BY finished_at DESC";
        
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                games.add(formatGameSummary(rs));
            }
            
            logger.info("Retrieved {} games", games.size());
        } catch (SQLException e) {
            logger.error("Error listing games", e);
        }
        
        return games;
    }

    /**
     * Gets games won by a specific player.
     *
     * @param playerName the player's name
     * @return a list of game IDs won by the player
     */
    public List<Integer> getGamesByWinner(String playerName) {
        List<Integer> gameIds = new ArrayList<>();
        String sql = "SELECT id FROM games WHERE winner = ? ORDER BY finished_at DESC";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, playerName);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    gameIds.add(rs.getInt("id"));
                }
            }
            
            logger.info("Found {} games won by {}", gameIds.size(), playerName);
        } catch (SQLException e) {
            logger.error("Error retrieving games by winner", e);
        }
        
        return gameIds;
    }

    /**
     * Gets statistics for a player.
     *
     * @param playerName the player's name
     * @return a formatted string with player statistics
     */
    public String getPlayerStats(String playerName) {
        String sql = "SELECT " +
                    "COUNT(*) as total_games, " +
                    "SUM(CASE WHEN winner = ? THEN 1 ELSE 0 END) as wins, " +
                    "SUM(CASE WHEN winner IS NULL AND game_state = 'DRAW' THEN 1 ELSE 0 END) as draws " +
                    "FROM games WHERE player1_name = ? OR player2_name = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, playerName);
            pstmt.setString(2, playerName);
            pstmt.setString(3, playerName);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int totalGames = rs.getInt("total_games");
                    int wins = rs.getInt("wins");
                    int draws = rs.getInt("draws");
                    int losses = totalGames - wins - draws;
                    
                    return String.format("Stats for %s: Games: %d, Wins: %d, Draws: %d, Losses: %d",
                                       playerName, totalGames, wins, draws, losses);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving player stats", e);
        }
        
        return "No stats found for " + playerName;
    }

    /**
     * Deletes a game record.
     *
     * @param id the game ID
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteGame(int id) {
        String sql = "DELETE FROM games WHERE id = ?";
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Game {} deleted successfully", id);
            } else {
                logger.warn("Game {} not found for deletion", id);
            }
            
            return success;
        } catch (SQLException e) {
            logger.error("Error deleting game", e);
            return false;
        }
    }

    /**
     * Formats a complete game record from a ResultSet.
     *
     * @param rs the result set
     * @return a formatted string
     * @throws SQLException if data access fails
     */
    private String formatGameRecord(ResultSet rs) throws SQLException {
        return String.format(
            "Game ID: %d\nPlayers: %s (%c) vs %s (%c)\nWinner: %s\nState: %s\nMoves: %d\nStarted: %s\nFinished: %s",
            rs.getInt("id"),
            rs.getString("player1_name"),
            rs.getString("player1_symbol").charAt(0),
            rs.getString("player2_name"),
            rs.getString("player2_symbol").charAt(0),
            rs.getString("winner") != null ? rs.getString("winner") : "Draw",
            rs.getString("game_state"),
            rs.getInt("move_count"),
            rs.getTimestamp("started_at"),
            rs.getTimestamp("finished_at")
        );
    }

    /**
     * Formats a game summary from a ResultSet.
     *
     * @param rs the result set
     * @return a formatted string
     * @throws SQLException if data access fails
     */
    private String formatGameSummary(ResultSet rs) throws SQLException {
        return String.format(
            "ID: %d | %s vs %s | Winner: %s | Moves: %d | Date: %s",
            rs.getInt("id"),
            rs.getString("player1_name"),
            rs.getString("player2_name"),
            rs.getString("winner") != null ? rs.getString("winner") : "Draw",
            rs.getInt("move_count"),
            rs.getTimestamp("finished_at")
        );
    }
}
