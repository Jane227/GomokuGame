package com.boardgame.repository;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for DatabaseManager.
 * Tests singleton pattern and database connection management.
 */
@DisplayName("DatabaseManager Tests")
class DatabaseManagerTest {

    @AfterEach
    void tearDown() {
        DatabaseManager.resetInstance();
    }

    @Test
    @DisplayName("Should return singleton instance")
    void testGetInstance() {
        DatabaseManager instance1 = DatabaseManager.getInstance();
        DatabaseManager instance2 = DatabaseManager.getInstance();
        
        assertSame(instance1, instance2);
    }

    @Test
    @DisplayName("Should provide valid database connection")
    void testGetConnection() throws SQLException {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        Connection connection = dbManager.getConnection();
        
        assertNotNull(connection);
        assertFalse(connection.isClosed());
    }

    @Test
    @DisplayName("Should close connection properly")
    void testClose() {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        assertDoesNotThrow(() -> dbManager.close());
    }

    @Test
    @DisplayName("Should reset instance properly")
    void testResetInstance() {
        DatabaseManager instance1 = DatabaseManager.getInstance();
        DatabaseManager.resetInstance();
        DatabaseManager instance2 = DatabaseManager.getInstance();
        
        assertNotSame(instance1, instance2);
    }

    @Test
    @DisplayName("Should reopen connection if closed")
    void testReopenConnection() throws SQLException {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        Connection connection1 = dbManager.getConnection();
        
        connection1.close();
        
        Connection connection2 = dbManager.getConnection();
        
        assertNotNull(connection2);
        assertFalse(connection2.isClosed());
    }

    @Test
    @DisplayName("Should create tables on initialization")
    void testTablesCreated() throws SQLException {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        Connection connection = dbManager.getConnection();
        
        // Verify boards table exists
        var metadata = connection.getMetaData();
        var boardsTable = metadata.getTables(null, null, "BOARDS", null);
        assertTrue(boardsTable.next());
        
        // Verify games table exists
        var gamesTable = metadata.getTables(null, null, "GAMES", null);
        assertTrue(gamesTable.next());
    }

    @Test
    @DisplayName("Should handle multiple connection requests")
    void testMultipleConnectionRequests() throws SQLException {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        Connection conn1 = dbManager.getConnection();
        Connection conn2 = dbManager.getConnection();
        Connection conn3 = dbManager.getConnection();
        
        assertNotNull(conn1);
        assertNotNull(conn2);
        assertNotNull(conn3);
        
        // All should return the same connection
        assertSame(conn1, conn2);
        assertSame(conn2, conn3);
    }

    @Test
    @DisplayName("Should handle close on null connection gracefully")
    void testCloseNullConnection() {
        DatabaseManager.resetInstance();
        
        // Create new instance but don't call getConnection
        DatabaseManager dbManager = DatabaseManager.getInstance();
        
        // This should not throw exception even if connection becomes null somehow
        assertDoesNotThrow(() -> dbManager.close());
    }
}
