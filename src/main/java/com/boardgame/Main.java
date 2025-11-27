package com.boardgame;

import com.boardgame.controller.GameController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        
        try {
            GameController controller = new GameController();
            controller.start();
        } catch (Exception e) {
            logger.error("Fatal error in application", e);
            System.err.println("A fatal error occurred: " + e.getMessage());
            System.exit(1);
        }
        
        logger.info("Board Game Application terminated");
    }
}
