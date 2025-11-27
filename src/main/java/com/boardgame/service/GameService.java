package com.boardgame.service;

import com.boardgame.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing game flow and state.
 * Implements Facade pattern to provide simplified interface for game operations.
 */
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    
    private final BoardService boardService;
    private final AIService aiService;
    
    private Board currentBoard;
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private GameState gameState;
    private List<Move> moveHistory;
    private LocalDateTime gameStartTime;

    /**
     * Creates a new game service with required dependencies.
     *
     * @param boardService the board service
     * @param aiService the AI service
     */
    public GameService(BoardService boardService, AIService aiService) {
        this.boardService = boardService;
        this.aiService = aiService;
        this.gameState = GameState.NOT_STARTED;
        this.moveHistory = new ArrayList<>();
    }

    /**
     * Starts a new game with the specified players and board dimensions.
     *
     * @param player1 the first player
     * @param player2 the second player
     * @param rows the number of rows
     * @param columns the number of columns
     * @throws IllegalArgumentException if players are null or have the same symbol
     */
    public void startNewGame(Player player1, Player player2, int rows, int columns) {
        if (player1 == null || player2 == null) {
            throw new IllegalArgumentException("Players cannot be null");
        }
        if (player1.getSymbol() == player2.getSymbol()) {
            throw new IllegalArgumentException("Players must have different symbols");
        }

        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.currentBoard = boardService.createBoard(rows, columns);
        this.gameState = GameState.IN_PROGRESS;
        this.moveHistory = new ArrayList<>();
        this.gameStartTime = LocalDateTime.now();

        logger.info("New game started: {} vs {} on {}x{} board", player1.getName(), player2.getName(), rows, columns);
    }

    /**
     * Makes a move for the current player.
     *
     * @param row the row position
     * @param column the column position
     * @return true if the move was successful, false otherwise
     * @throws IllegalStateException if game is not in progress
     */
    public boolean makeMove(int row, int column) {
        if (gameState != GameState.IN_PROGRESS) {
            logger.warn("Attempted to make move when game is not in progress");
            return false;
        }

        Move move = new Move(row, column, currentPlayer);
        
        if (!boardService.applyMove(currentBoard, move)) {
            logger.warn("Invalid move attempted by {}", currentPlayer.getName());
            return false;
        }

        moveHistory.add(move);
        logger.info("Move {} made by {}", moveHistory.size(), currentPlayer.getName());

        // Check for win
        if (boardService.checkWin(currentBoard, currentPlayer)) {
            gameState = GameState.WON;
            logger.info("Game won by {}", currentPlayer.getName());
            return true;
        }

        // Check for draw
        if (boardService.checkDraw(currentBoard)) {
            gameState = GameState.DRAW;
            logger.info("Game ended in draw");
            return true;
        }

        // Switch player
        switchPlayer();
        
        return true;
    }

    /**
     * Makes a move using a Move object.
     *
     * @param move the move to make
     * @return true if the move was successful, false otherwise
     */
    public boolean makeMove(Move move) {
        if (move == null) {
            return false;
        }
        return makeMove(move.getRow(), move.getColumn());
    }

    /**
     * Makes an AI move for the current player if it's a computer player.
     *
     * @return the move made by AI, or null if current player is human or move failed
     * @throws IllegalStateException if game is not in progress
     */
    public Move makeAIMove() {
        if (gameState != GameState.IN_PROGRESS) {
            logger.warn("Attempted AI move when game is not in progress");
            return null;
        }

        if (!currentPlayer.isComputer()) {
            logger.warn("Attempted AI move for human player");
            return null;
        }

        Move aiMove = aiService.selectMove(currentBoard, currentPlayer);
        if (aiMove != null && makeMove(aiMove)) {
            logger.info("AI move successful: {}", aiMove);
            return aiMove;
        }

        logger.error("AI move failed");
        return null;
    }

    /**
     * Switches to the other player.
     */
    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
        logger.debug("Switched to player: {}", currentPlayer.getName());
    }

    /**
     * Gets the current game state.
     *
     * @return the current game state
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Gets the current board.
     *
     * @return the current board
     */
    public Board getCurrentBoard() {
        return currentBoard;
    }

    /**
     * Gets the current player.
     *
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the first player.
     *
     * @return player 1
     */
    public Player getPlayer1() {
        return player1;
    }

    /**
     * Gets the second player.
     *
     * @return player 2
     */
    public Player getPlayer2() {
        return player2;
    }

    /**
     * Gets the winner of the game.
     *
     * @return the winning player, or null if game is not won
     */
    public Player getWinner() {
        if (gameState == GameState.WON) {
            // The winner is the player who made the last move
            if (!moveHistory.isEmpty()) {
                return moveHistory.get(moveHistory.size() - 1).getPlayer();
            }
        }
        return null;
    }

    /**
     * Gets the move history.
     *
     * @return an unmodifiable list of moves
     */
    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    /**
     * Gets the number of moves made so far.
     *
     * @return the move count
     */
    public int getMoveCount() {
        return moveHistory.size();
    }

    /**
     * Checks if the game is over.
     *
     * @return true if game is won or drawn, false otherwise
     */
    public boolean isGameOver() {
        return gameState == GameState.WON || gameState == GameState.DRAW;
    }

    /**
     * Restarts the current game with the same players and board size.
     */
    public void restartGame() {
        if (player1 != null && player2 != null && currentBoard != null) {
            int rows = currentBoard.getRows();
            int columns = currentBoard.getColumns();
            startNewGame(player1, player2, rows, columns);
            logger.info("Game restarted");
        }
    }

    /**
     * Gets the game start time.
     *
     * @return the start time of the current game
     */
    public LocalDateTime getGameStartTime() {
        return gameStartTime;
    }

    /**
     * Sets a custom board for editing purposes.
     *
     * @param board the board to set
     */
    public void setBoard(Board board) {
        if (board != null) {
            this.currentBoard = board;
            logger.info("Custom board set");
        }
    }

    /**
     * Clears the current board.
     */
    public void clearBoard() {
        if (currentBoard != null) {
            boardService.clearBoard(currentBoard);
            moveHistory.clear();
            logger.info("Board cleared");
        }
    }
}
