package com.boardgame.test;

import com.boardgame.repository.DatabaseManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Simple test to verify H2 database setup.
 */
public class TestDatabase {
    public static void main(String[] args) {
        System.out.println("Testing H2 Database Setup...\n");
        
        try {
            // Get database instance
            DatabaseManager dbManager = DatabaseManager.getInstance();
            Connection conn = dbManager.getConnection();
            
            System.out.println("✓ Database connection successful!");
            
            // Check tables
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC'"
            );
            
            System.out.println("\n✓ Database tables created:");
            while (rs.next()) {
                System.out.println("  - " + rs.getString("TABLE_NAME"));
            }
            
            System.out.println("\n✓ H2 Database is working perfectly!");
            System.out.println("\nDatabase location: ./data/boardgame.mv.db");
            
            rs.close();
            stmt.close();
            dbManager.close();
            
        } catch (Exception e) {
            System.err.println("✗ Database test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
