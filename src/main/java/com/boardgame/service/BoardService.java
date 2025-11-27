package com.boardgame.service;

import com.boardgame.model.Board;
import com.boardgame.model.Cell;
import com.boardgame.model.Move;
import com.boardgame.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service for managing board operations and game rules.
 * Implements business logic for board manipulation and validation.
 */
public class BoardService {
    private static final Logger logger = LoggerFactory.getLogger(BoardService.class);
    private static final int WIN_LENGTH = 5; // Number of consecutive symbols needed to win



    /**
     * Creates a new empty board with specified dimensions.
     *
     * @param rows the number of rows
     * @param columns the number of columns
     * @return a new Board instance
     * @throws IllegalArgumentException if dimensions are invalid
     */
    public Board createBoard(int rows, int columns) {
        logger.debug("Creating new board with dimensions: {}x{}", rows, columns);
        return new Board(rows, columns);
    }

    /**
     * Validates if a move is legal on the board.
     *
     * @param board the game board
     * @param move the move to validate
     * @return true if the move is valid, false otherwise
     */
    public boolean isValidMove(Board board, Move move) {
        if (board == null || move == null) {
            logger.warn("Null board or move provided for validation");
            return false;
        }

        try {
            int row = move.getRow();
            int col = move.getColumn();
            
            if (row < 0 || row >= board.getRows() || col < 0 || col >= board.getColumns()) {
                logger.debug("Move ({},{}) is out of bounds", row, col);
                return false;
            }

            boolean isEmpty = board.isEmpty(row, col);
            if (!isEmpty) {
                logger.debug("Cell ({},{}) is already occupied", row, col);
            }
            return isEmpty;
        } catch (Exception e) {
            logger.error("Error validating move: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Applies a move to the board.
     *
     * @param board the game board
     * @param move the move to apply
     * @return true if the move was applied successfully, false otherwise
     */
    public boolean applyMove(Board board, Move move) {
        if (!isValidMove(board, move)) {
            logger.warn("Attempted to apply invalid move: {}", move);
            return false;
        }

        try {
            board.setCell(move.getRow(), move.getColumn(), move.getPlayer().getSymbol());
            logger.info("Move applied: {}", move);
            return true;
        } catch (Exception e) {
            logger.error("Error applying move: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Checks if the specified player has won the game.
     *
     * @param board the game board
     * @param player the player to check
     * @return true if the player has won, false otherwise
     */
    public boolean checkWin(Board board, Player player) {
        if (board == null || player == null) {
            return false;
        }

        char symbol = player.getSymbol();
        
        // Check horizontal, vertical, and diagonal wins
        boolean hasWon = checkHorizontalWin(board, symbol) ||
                        checkVerticalWin(board, symbol) ||
                        checkDiagonalWin(board, symbol);

        if (hasWon) {
            logger.info("Player {} has won!", player.getName());
        }
        
        return hasWon;
    }

    /**
     * Checks for horizontal win condition.
     *
     * @param board the game board
     * @param symbol the player's symbol
     * @return true if there is a horizontal win, false otherwise
     */
    private boolean checkHorizontalWin(Board board, char symbol) {
        for (int row = 0; row < board.getRows(); row++) {
            int consecutive = 0;
            for (int col = 0; col < board.getColumns(); col++) {
                if (board.getCell(row, col) == symbol) {
                    consecutive++;
                    if (consecutive >= WIN_LENGTH) {
                        logger.debug("Horizontal win found at row {}", row);
                        return true;
                    }
                } else {
                    consecutive = 0;
                }
            }
        }
        return false;
    }

    /**
     * Checks for vertical win condition.
     *
     * @param board the game board
     * @param symbol the player's symbol
     * @return true if there is a vertical win, false otherwise
     */
    private boolean checkVerticalWin(Board board, char symbol) {
        for (int col = 0; col < board.getColumns(); col++) {
            int consecutive = 0;
            for (int row = 0; row < board.getRows(); row++) {
                if (board.getCell(row, col) == symbol) {
                    consecutive++;
                    if (consecutive >= WIN_LENGTH) {
                        logger.debug("Vertical win found at column {}", col);
                        return true;
                    }
                } else {
                    consecutive = 0;
                }
            }
        }
        return false;
    }

    /**
     * Checks for diagonal win condition (both directions).
     *
     * @param board the game board
     * @param symbol the player's symbol
     * @return true if there is a diagonal win, false otherwise
     */
    private boolean checkDiagonalWin(Board board, char symbol) {
        // Check diagonal (top-left to bottom-right)
        for (int row = 0; row <= board.getRows() - WIN_LENGTH; row++) {
            for (int col = 0; col <= board.getColumns() - WIN_LENGTH; col++) {
                if (checkDiagonalFromPosition(board, symbol, row, col, 1, 1)) {
                    logger.debug("Diagonal win found starting at ({},{})", row, col);
                    return true;
                }
            }
        }

        // Check anti-diagonal (top-right to bottom-left)
        for (int row = 0; row <= board.getRows() - WIN_LENGTH; row++) {
            for (int col = WIN_LENGTH - 1; col < board.getColumns(); col++) {
                if (checkDiagonalFromPosition(board, symbol, row, col, 1, -1)) {
                    logger.debug("Anti-diagonal win found starting at ({},{})", row, col);
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks for consecutive symbols starting from a specific position in a given direction.
     *
     * @param board the game board
     * @param symbol the player's symbol
     * @param startRow the starting row
     * @param startCol the starting column
     * @param rowDelta the row direction (+1, 0, or -1)
     * @param colDelta the column direction (+1, 0, or -1)
     * @return true if WIN_LENGTH consecutive symbols are found, false otherwise
     */
    private boolean checkDiagonalFromPosition(Board board, char symbol, 
                                             int startRow, int startCol,
                                             int rowDelta, int colDelta) {
        for (int i = 0; i < WIN_LENGTH; i++) {
            int row = startRow + i * rowDelta;
            int col = startCol + i * colDelta;
            if (board.getCell(row, col) != symbol) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if the game is a draw (board full with no winner).
     *
     * @param board the game board
     * @return true if the game is a draw, false otherwise
     */
    public boolean checkDraw(Board board) {
        boolean isDraw = board != null && board.isFull();
        if (isDraw) {
            logger.info("Game ended in a draw");
        }
        return isDraw;
    }

    /**
     * Gets all available moves on the board.
     *
     * @param board the game board
     * @return a list of available cell positions
     */
    public List<Cell> getAvailableMoves(Board board) {
        if (board == null) {
            logger.warn("Null board provided for getting available moves");
            return List.of();
        }
        List<Cell> available = board.getAvailableMoves();
        logger.debug("Found {} available moves", available.size());
        return available;
    }

    /**
     * Clears all pieces from the board.
     *
     * @param board the game board to clear
     */
    public void clearBoard(Board board) {
        if (board != null) {
            board.clear();
            logger.info("Board cleared");
        }
    }
}
