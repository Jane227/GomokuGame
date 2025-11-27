package com.boardgame.controller;

import com.boardgame.model.*;
import com.boardgame.repository.BoardRepository;
import com.boardgame.repository.DatabaseManager;
import com.boardgame.repository.GameRepository;
import com.boardgame.service.AIService;
import com.boardgame.service.BoardService;
import com.boardgame.service.GameService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

/**
 * Main controller for the board game application.
 * Implements Command pattern for handling user commands.
 */
public class GameController {
    private static final Logger logger = LoggerFactory.getLogger(GameController.class);
    
    private final Scanner scanner;
    private final GameService gameService;
    private final BoardService boardService;
    private final BoardRepository boardRepository;
    private final GameRepository gameRepository;
    private boolean running;

    /**
     * Creates a new game controller with required dependencies.
     */
    public GameController() {
        this.scanner = new Scanner(System.in);
        this.boardService = new BoardService();
        AIService aiService = new AIService(boardService);
        this.gameService = new GameService(boardService, aiService);
        
        DatabaseManager dbManager = DatabaseManager.getInstance();
        this.boardRepository = new BoardRepository(dbManager);
        this.gameRepository = new GameRepository(dbManager);
        
        this.running = true;
        
        logger.info("GameController initialized");
    }

    /**
     * Starts the main application loop.
     */
    public void start() {
        displayWelcome();
        
        while (running) {
            try {
                displayMainMenu();
                String choice = scanner.nextLine().trim();
                handleMainMenuChoice(choice);
            } catch (Exception e) {
                logger.error("Error in main loop", e);
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
        
        cleanup();
    }

    /**
     * Displays the welcome message.
     */
    private void displayWelcome() {
        System.out.println("===========================================");
        System.out.println("   BOARD GAME EDITOR AND PLAYER");
        System.out.println("   Connect Four Style Game");
        System.out.println("===========================================");
        System.out.println();
    }

    /**
     * Displays the main menu.
     */
    private void displayMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Start New Game");
        System.out.println("2. Edit Board");
        System.out.println("3. Load Board");
        System.out.println("4. View Game History");
        System.out.println("5. Exit");
        System.out.print("Enter choice: ");
    }

    /**
     * Handles the main menu choice.
     *
     * @param choice the user's menu choice
     */
    private void handleMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                startNewGame();
                break;
            case "2":
                editBoard();
                break;
            case "3":
                loadBoard();
                break;
            case "4":
                viewGameHistory();
                break;
            case "5":
                exitApplication();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Starts a new game session.
     */
    private void startNewGame() {
        System.out.println("\n=== START NEW GAME ===");
        
        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) playerName = "Player";
        
        System.out.print("Enter number of rows: ");
        int rows = getIntInput();
        if (rows < 3) {
            System.out.println("Rows must be at least 3. Setting to 6.");
            rows = 6;
        }
        
        System.out.print("Enter number of columns: ");
        int columns = getIntInput();
        if (columns < 3) {
            System.out.println("Columns must be at least 3. Setting to 7.");
            columns = 7;
        }
        
        Player player1 = new Player(playerName, 'X', PlayerType.HUMAN);
        Player player2 = new Player("Computer", 'O', PlayerType.COMPUTER);
        
        gameService.startNewGame(player1, player2, rows, columns);
        logger.info("New game started: {} (X) vs Computer (O) on {}x{} board", playerName, rows, columns);
        
        playGame();
    }

    /**
     * Main game play loop.
     */
    private void playGame() {
        while (!gameService.isGameOver()) {
            System.out.println("\n" + gameService.getCurrentBoard());
            
            Player currentPlayer = gameService.getCurrentPlayer();
            System.out.println("Current player: " + currentPlayer.getName());
            
            if (currentPlayer.isHuman()) {
                handleHumanMove();
            } else {
                handleComputerMove();
            }
        }
        
        handleGameEnd();
    }

    /**
     * Handles a human player's move.
     */
    private void handleHumanMove() {
        boolean validMove = false;
        
        while (!validMove) {
            System.out.print("Enter row: ");
            int row = getIntInput();
            
            System.out.print("Enter column: ");
            int column = getIntInput();
            
            validMove = gameService.makeMove(row, column);
            
            if (!validMove) {
                System.out.println("Invalid move! Try again.");
            }
        }
    }

    /**
     * Handles the computer player's move.
     */
    private void handleComputerMove() {
        System.out.println("Computer is thinking...");
        
        try {
            Thread.sleep(1000); // Simulate thinking time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Move aiMove = gameService.makeAIMove();
        
        if (aiMove != null) {
            System.out.println("Computer played at (" + 
                             aiMove.getRow() + "," + aiMove.getColumn() + ")");
        }
    }

    /**
     * Handles game end - displays results and saves to database.
     */
    private void handleGameEnd() {
        System.out.println("\n" + gameService.getCurrentBoard());
        System.out.println("\n=== GAME OVER ===");
        
        if (gameService.getGameState() == GameState.WON) {
            Player winner = gameService.getWinner();
            System.out.println("Winner: " + winner.getName());
            logger.info("Game won by: {}", winner.getName());
        } else {
            System.out.println("Game ended in a draw!");
            logger.info("Game ended in draw");
        }
        
        System.out.println("Total moves: " + gameService.getMoveCount());
        
        // Save game to database
        saveGameToDatabase();
        
        System.out.print("\nPlay again? (y/n): ");
        String response = scanner.nextLine().trim().toLowerCase();
        
        if (response.equals("y")) {
            gameService.restartGame();
            playGame();
        }
    }

    /**
     * Saves the completed game to the database.
     */
    private void saveGameToDatabase() {
        try {
            Player winner = gameService.getWinner();
            String winnerName = winner != null ? winner.getName() : null;
            
            gameRepository.saveGame(
                gameService.getPlayer1().getName(),
                gameService.getPlayer1().getSymbol(),
                gameService.getPlayer2().getName(),
                gameService.getPlayer2().getSymbol(),
                winnerName,
                gameService.getGameState(),
                gameService.getMoveCount(),
                gameService.getCurrentBoard().serialize(),
                gameService.getGameStartTime()
            );
            
            System.out.println("Game saved to database.");
        } catch (Exception e) {
            logger.error("Failed to save game to database", e);
            System.out.println("Failed to save game to database.");
        }
    }

    /**
     * Edits a board and saves it to the database.
     */
    private void editBoard() {
        System.out.println("\n=== BOARD EDITOR ===");
        
        System.out.print("Enter board name: ");
        String boardName = scanner.nextLine().trim();
        
        if (boardName.isEmpty()) {
            System.out.println("Invalid board name.");
            return;
        }
        
        System.out.print("Enter number of rows: ");
        int rows = getIntInput();
        if (rows < 3) {
            System.out.println("Rows must be at least 3.");
            return;
        }
        
        System.out.print("Enter number of columns: ");
        int columns = getIntInput();
        if (columns < 3) {
            System.out.println("Columns must be at least 3.");
            return;
        }
        
        Board board = boardService.createBoard(rows, columns);
        
        boolean editing = true;
        while (editing) {
            System.out.println("\n" + board);
            System.out.println("\n1. Set cell");
            System.out.println("2. Clear cell");
            System.out.println("3. Clear board");
            System.out.println("4. Save board");
            System.out.println("5. Cancel");
            System.out.print("Enter choice: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    setCellOnBoard(board);
                    break;
                case "2":
                    clearCellOnBoard(board);
                    break;
                case "3":
                    boardService.clearBoard(board);
                    System.out.println("Board cleared.");
                    break;
                case "4":
                    int boardId = boardRepository.saveBoard(boardName, board);
                    if (boardId > 0) {
                        System.out.println("Board saved with ID: " + boardId);
                        editing = false;
                    } else {
                        System.out.println("Failed to save board.");
                    }
                    break;
                case "5":
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    /**
     * Sets a cell value on the board.
     *
     * @param board the board to edit
     */
    private void setCellOnBoard(Board board) {
        System.out.print("Enter row: ");
        int row = getIntInput();
        
        System.out.print("Enter column: ");
        int column = getIntInput();
        
        System.out.print("Enter symbol: ");
        String symbolStr = scanner.nextLine().trim();
        
        if (symbolStr.length() != 1) {
            System.out.println("Invalid symbol. Must be a single character.");
            return;
        }
        
        try {
            board.setCell(row, column, symbolStr.charAt(0));
            System.out.println("Cell set successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Clears a cell on the board.
     *
     * @param board the board to edit
     */
    private void clearCellOnBoard(Board board) {
        System.out.print("Enter row: ");
        int row = getIntInput();
        
        System.out.print("Enter column: ");
        int column = getIntInput();
        
        try {
            board.setCell(row, column, Cell.EMPTY);
            System.out.println("Cell cleared.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Loads a saved board from the database.
     */
    private void loadBoard() {
        System.out.println("\n=== LOAD BOARD ===");
        
        List<String> boards = boardRepository.listBoards();
        
        if (boards.isEmpty()) {
            System.out.println("No saved boards found.");
            return;
        }
        
        System.out.println("\nSaved boards:");
        for (String board : boards) {
            System.out.println(board);
        }
        
        System.out.print("\nEnter board ID to load: ");
        int boardId = getIntInput();
        
        Board board = boardRepository.loadBoard(boardId);
        
        if (board != null) {
            System.out.println("\nLoaded board:");
            System.out.println(board);
        } else {
            System.out.println("Board not found.");
        }
    }

    /**
     * Views game history from the database.
     */
    private void viewGameHistory() {
        System.out.println("\n=== GAME HISTORY ===");
        
        List<String> games = gameRepository.listGames();
        
        if (games.isEmpty()) {
            System.out.println("No games found.");
            return;
        }
        
        for (String game : games) {
            System.out.println(game);
        }
    }



    /**
     * Exits the application.
     */
    private void exitApplication() {
        System.out.println("Thank you for playing!");
        running = false;
    }

    /**
     * Cleans up resources before exit.
     */
    private void cleanup() {
        scanner.close();
        DatabaseManager.getInstance().close();
        logger.info("Application shutdown");
    }



    /**
     * Gets an integer input from the user.
     *
     * @return the entered integer, or -1 if invalid
     */
    private int getIntInput() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Gets an integer input with a default value.
     *
     * @param defaultValue the default value if input is empty
     * @return the entered integer or default value
     */
    private int getIntInputWithDefault(int defaultValue) {
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
