package com.boardgame;

import com.boardgame.controller.GameController;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Main entry point for the Board Game application.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    /**
     * Main method to start the application.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        logger.info("Starting Board Game Application");
        
        // Start H2 Console (optional - for viewing database)
        Server webServer = null;
        try {
            webServer = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082");
            webServer.start();
            logger.info("H2 Console started at: http://localhost:8082");
            System.out.println("\n===========================================");
            System.out.println("H2 Database Console: http://localhost:8082");
            System.out.println("JDBC URL: jdbc:h2:./data/boardgame");
            System.out.println("User: sa");
            System.out.println("Password: (leave empty)");
            System.out.println("===========================================\n");
        } catch (SQLException e) {
            logger.warn("Could not start H2 console: {}", e.getMessage());
        }
        
        try {
            GameController controller = new GameController();
            controller.start();
        } catch (Exception e) {
            logger.error("Fatal error in application", e);
            System.err.println("A fatal error occurred: " + e.getMessage());
            System.exit(1);
        } finally {
            // Stop H2 Console on exit
            if (webServer != null) {
                webServer.stop();
                logger.info("H2 Console stopped");
            }
        }
        
        logger.info("Board Game Application terminated");
    }
}
