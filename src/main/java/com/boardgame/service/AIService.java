package com.boardgame.service;

import com.boardgame.model.Board;
import com.boardgame.model.Cell;
import com.boardgame.model.Move;
import com.boardgame.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

/**
 * Service for AI player decision making.
 * Implements Strategy pattern for different AI difficulty levels.
 * Currently implements random move selection strategy.
 */
public class AIService {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    private final Random random;
    private final BoardService boardService;

    /**
     * Creates a new AI service with a board service dependency.
     *
     * @param boardService the board service for move validation
     */
    public AIService(BoardService boardService) {
        this.boardService = boardService;
        this.random = new Random();
    }

    /**
     * Creates a new AI service with custom random seed for testing.
     *
     * @param boardService the board service for move validation
     * @param seed the random seed
     */
    public AIService(BoardService boardService, long seed) {
        this.boardService = boardService;
        this.random = new Random(seed);
    }

    /**
     * Selects the best move for the AI player.
     * Currently uses random selection among available moves.
     *
     * @param board the current game board
     * @param player the AI player
     * @return the selected move, or null if no moves available
     */
    public Move selectMove(Board board, Player player) {
        if (board == null || player == null) {
            logger.warn("Null board or player provided to AI");
            return null;
        }

        List<Cell> availableMoves = boardService.getAvailableMoves(board);
        
        if (availableMoves.isEmpty()) {
            logger.info("No available moves for AI player");
            return null;
        }

        // Random strategy: select a random move from available moves
        Cell selectedCell = availableMoves.get(random.nextInt(availableMoves.size()));
        Move move = new Move(selectedCell.getRow(), selectedCell.getColumn(), player);
        
        logger.info("AI selected move: ({},{})", selectedCell.getRow(), selectedCell.getColumn());
        return move;
    }

    /**
     * Evaluates the strength of a potential move.
     * Can be extended for more sophisticated AI strategies.
     *
     * @param board the game board
     * @param move the move to evaluate
     * @return a score representing the move's strength (higher is better)
     */
    public int evaluateMove(Board board, Move move) {
        if (board == null || move == null) {
            return Integer.MIN_VALUE;
        }

        if (!boardService.isValidMove(board, move)) {
            return Integer.MIN_VALUE;
        }

        // Basic evaluation: all valid moves are equal
        // This can be extended with heuristics for winning positions, blocking, etc.
        return 0;
    }

    /**
     * Checks if the AI can win in the next move.
     *
     * @param board the current game board
     * @param player the AI player
     * @return a winning move if available, null otherwise
     */
    public Move findWinningMove(Board board, Player player) {
        List<Cell> availableMoves = boardService.getAvailableMoves(board);
        
        for (Cell cell : availableMoves) {
            Board testBoard = board.copy();
            Move testMove = new Move(cell.getRow(), cell.getColumn(), player);
            boardService.applyMove(testBoard, testMove);
            
            if (boardService.checkWin(testBoard, player)) {
                logger.debug("AI found winning move at ({},{})", cell.getRow(), cell.getColumn());
                return testMove;
            }
        }
        
        return null;
    }

    /**
     * Checks if the opponent can win in the next move and returns a blocking move.
     *
     * @param board the current game board
     * @param aiPlayer the AI player
     * @param opponent the opponent player
     * @return a blocking move if needed, null otherwise
     */
    public Move findBlockingMove(Board board, Player aiPlayer, Player opponent) {
        List<Cell> availableMoves = boardService.getAvailableMoves(board);
        
        for (Cell cell : availableMoves) {
            Board testBoard = board.copy();
            Move testMove = new Move(cell.getRow(), cell.getColumn(), opponent);
            boardService.applyMove(testBoard, testMove);
            
            if (boardService.checkWin(testBoard, opponent)) {
                logger.debug("AI found blocking move at ({},{})", cell.getRow(), cell.getColumn());
                return new Move(cell.getRow(), cell.getColumn(), aiPlayer);
            }
        }
        
        return null;
    }
}
