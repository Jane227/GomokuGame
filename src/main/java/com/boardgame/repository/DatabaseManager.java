package com.boardgame.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections and initialization.
 * Implements Singleton pattern for database connection management.
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    
    private static final String DB_URL = "jdbc:h2:./data/boardgame";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private static DatabaseManager instance;
    private Connection connection;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private DatabaseManager() {
        initializeDatabase();
    }

    /**
     * Gets the singleton instance of DatabaseManager.
     *
     * @return the DatabaseManager instance
     */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Initializes the database connection and creates tables if they don't exist.
     */
    private void initializeDatabase() {
        try {
            Class.forName("org.h2.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTables();
            logger.info("Database initialized successfully");
        } catch (ClassNotFoundException e) {
            logger.error("H2 Driver not found", e);
            throw new RuntimeException("Failed to load H2 driver", e);
        } catch (SQLException e) {
            logger.error("Failed to initialize database", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    /**
     * Creates the necessary database tables.
     *
     * @throws SQLException if table creation fails
     */
    private void createTables() throws SQLException {
        String createBoardTable = 
            "CREATE TABLE IF NOT EXISTS boards (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "name VARCHAR(255) NOT NULL," +
            "rows INT NOT NULL," +
            "columns INT NOT NULL," +
            "board_data TEXT NOT NULL," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";

        String createGameTable = 
            "CREATE TABLE IF NOT EXISTS games (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "player1_name VARCHAR(255) NOT NULL," +
            "player1_symbol CHAR(1) NOT NULL," +
            "player2_name VARCHAR(255) NOT NULL," +
            "player2_symbol CHAR(1) NOT NULL," +
            "winner VARCHAR(255)," +
            "game_state VARCHAR(50) NOT NULL," +
            "move_count INT DEFAULT 0," +
            "board_data TEXT," +
            "started_at TIMESTAMP," +
            "finished_at TIMESTAMP," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createBoardTable);
            stmt.execute(createGameTable);
            logger.info("Database tables created/verified");
        }
    }

    /**
     * Gets the database connection.
     *
     * @return the database connection
     * @throws SQLException if connection is closed or invalid
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        }
        return connection;
    }

    /**
     * Closes the database connection.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }

    /**
     * Resets the singleton instance (mainly for testing).
     */
    public static void resetInstance() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }
}
