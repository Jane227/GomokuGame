package com.boardgame.service;

import com.boardgame.model.Board;
import com.boardgame.model.Cell;
import com.boardgame.model.Move;
import com.boardgame.model.Player;
import com.boardgame.model.PlayerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for AIService.
 * Tests AI decision making and move evaluation logic.
 */
@DisplayName("AIService Tests")
class AIServiceTest {
    
    private AIService aiService;
    private BoardService boardService;
    private Player aiPlayer;
    private Player humanPlayer;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        aiService = new AIService(boardService, 42L); // Fixed seed for reproducible tests
        aiPlayer = new Player("AI", 'O', PlayerType.COMPUTER);
        humanPlayer = new Player("Human", 'X', PlayerType.HUMAN);
    }

    @Test
    @DisplayName("Should select a valid move on empty board")
    void testSelectMoveEmptyBoard() {
        Board board = boardService.createBoard(6, 7);
        Move move = aiService.selectMove(board, aiPlayer);
        
        assertNotNull(move);
        assertTrue(boardService.isValidMove(board, move));
        assertEquals(aiPlayer, move.getPlayer());
    }

    @Test
    @DisplayName("Should select a valid move on partially filled board")
    void testSelectMovePartialBoard() {
        Board board = boardService.createBoard(6, 7);
        board.setCell(0, 0, 'X');
        board.setCell(1, 1, 'X');
        board.setCell(2, 2, 'O');
        
        Move move = aiService.selectMove(board, aiPlayer);
        
        assertNotNull(move);
        assertTrue(boardService.isValidMove(board, move));
        assertNotEquals('X', board.getCell(move.getRow(), move.getColumn()));
    }

    @Test
    @DisplayName("Should return null when no moves available")
    void testSelectMoveFullBoard() {
        Board board = boardService.createBoard(3, 3);
        
        // Fill entire board
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board.setCell(i, j, 'X');
            }
        }
        
        Move move = aiService.selectMove(board, aiPlayer);
        assertNull(move);
    }

    @Test
    @DisplayName("Should handle null board")
    void testSelectMoveNullBoard() {
        Move move = aiService.selectMove(null, aiPlayer);
        assertNull(move);
    }

    @Test
    @DisplayName("Should handle null player")
    void testSelectMoveNullPlayer() {
        Board board = boardService.createBoard(6, 7);
        Move move = aiService.selectMove(board, null);
        assertNull(move);
    }

    @Test
    @DisplayName("Should select different moves with randomness")
    void testSelectMoveRandomness() {
        AIService randomAI = new AIService(boardService); // No fixed seed
        Board board = boardService.createBoard(6, 7);
        
        Set<String> positions = new HashSet<>();
        
        // Make multiple selections and verify they're not all the same
        for (int i = 0; i < 10; i++) {
            Board freshBoard = boardService.createBoard(6, 7);
            Move move = randomAI.selectMove(freshBoard, aiPlayer);
            positions.add(move.getRow() + "," + move.getColumn());
        }
        
        // Should have selected at least 2 different positions
        assertTrue(positions.size() >= 2);
    }

    @Test
    @DisplayName("Should evaluate valid move as non-negative")
    void testEvaluateMoveValid() {
        Board board = boardService.createBoard(6, 7);
        Move move = new Move(0, 0, aiPlayer);
        
        int score = aiService.evaluateMove(board, move);
        assertTrue(score >= 0);
    }

    @Test
    @DisplayName("Should evaluate invalid move as minimum value")
    void testEvaluateMoveInvalid() {
        Board board = boardService.createBoard(6, 7);
        board.setCell(0, 0, 'X');
        Move move = new Move(0, 0, aiPlayer);
        
        int score = aiService.evaluateMove(board, move);
        assertEquals(Integer.MIN_VALUE, score);
    }

    @Test
    @DisplayName("Should evaluate null move as minimum value")
    void testEvaluateMoveNull() {
        Board board = boardService.createBoard(6, 7);
        int score = aiService.evaluateMove(board, null);
        assertEquals(Integer.MIN_VALUE, score);
    }

    @Test
    @DisplayName("Should find winning move when available")
    void testFindWinningMove() {
        Board board = boardService.createBoard(6, 7);
        
        // Set up a winning opportunity (4 in a row, need 5th)
        board.setCell(0, 0, 'O');
        board.setCell(0, 1, 'O');
        board.setCell(0, 2, 'O');
        board.setCell(0, 3, 'O');
        // Position (0, 4) would be winning move
        
        Move winningMove = aiService.findWinningMove(board, aiPlayer);
        
        assertNotNull(winningMove);
        assertEquals(0, winningMove.getRow());
        assertEquals(4, winningMove.getColumn());
    }

    @Test
    @DisplayName("Should return null when no winning move available")
    void testFindWinningMoveNotAvailable() {
        Board board = boardService.createBoard(6, 7);
        
        // Only 2 in a row
        board.setCell(0, 0, 'O');
        board.setCell(0, 1, 'O');
        
        Move winningMove = aiService.findWinningMove(board, aiPlayer);
        assertNull(winningMove);
    }

    @Test
    @DisplayName("Should find vertical winning move")
    void testFindWinningMoveVertical() {
        Board board = boardService.createBoard(6, 7);
        
        // Set up vertical winning opportunity (4 in a column, need 5th)
        board.setCell(0, 0, 'O');
        board.setCell(1, 0, 'O');
        board.setCell(2, 0, 'O');
        board.setCell(3, 0, 'O');
        // Position (4, 0) would be winning move
        
        Move winningMove = aiService.findWinningMove(board, aiPlayer);
        
        assertNotNull(winningMove);
        assertEquals(4, winningMove.getRow());
        assertEquals(0, winningMove.getColumn());
    }

    @Test
    @DisplayName("Should find diagonal winning move")
    void testFindWinningMoveDiagonal() {
        Board board = boardService.createBoard(6, 7);
        
        // Set up diagonal winning opportunity (4 in diagonal, need 5th)
        board.setCell(0, 0, 'O');
        board.setCell(1, 1, 'O');
        board.setCell(2, 2, 'O');
        board.setCell(3, 3, 'O');
        // Position (4, 4) would be winning move
        
        Move winningMove = aiService.findWinningMove(board, aiPlayer);
        
        assertNotNull(winningMove);
        assertEquals(4, winningMove.getRow());
        assertEquals(4, winningMove.getColumn());
    }

    @Test
    @DisplayName("Should find blocking move when opponent can win")
    void testFindBlockingMove() {
        Board board = boardService.createBoard(6, 7);
        
        // Opponent has 4 in a row
        board.setCell(0, 0, 'X');
        board.setCell(0, 1, 'X');
        board.setCell(0, 2, 'X');
        board.setCell(0, 3, 'X');
        // Position (0, 4) needs to be blocked
        
        Move blockingMove = aiService.findBlockingMove(board, aiPlayer, humanPlayer);
        
        assertNotNull(blockingMove);
        assertEquals(0, blockingMove.getRow());
        assertEquals(4, blockingMove.getColumn());
        assertEquals(aiPlayer, blockingMove.getPlayer());
    }

    @Test
    @DisplayName("Should return null when no blocking needed")
    void testFindBlockingMoveNotNeeded() {
        Board board = boardService.createBoard(6, 7);
        
        // Opponent has only 2 in a row
        board.setCell(0, 0, 'X');
        board.setCell(0, 1, 'X');
        
        Move blockingMove = aiService.findBlockingMove(board, aiPlayer, humanPlayer);
        assertNull(blockingMove);
    }

    @Test
    @DisplayName("Should find blocking move for vertical threat")
    void testFindBlockingMoveVertical() {
        Board board = boardService.createBoard(6, 7);
        
        // Opponent has vertical threat (4 in column)
        board.setCell(0, 0, 'X');
        board.setCell(1, 0, 'X');
        board.setCell(2, 0, 'X');
        board.setCell(3, 0, 'X');
        
        Move blockingMove = aiService.findBlockingMove(board, aiPlayer, humanPlayer);
        
        assertNotNull(blockingMove);
        assertEquals(4, blockingMove.getRow());
        assertEquals(0, blockingMove.getColumn());
    }

    @Test
    @DisplayName("Should find blocking move for diagonal threat")
    void testFindBlockingMoveDiagonal() {
        Board board = boardService.createBoard(6, 7);
        
        // Opponent has diagonal threat (4 in diagonal)
        board.setCell(0, 0, 'X');
        board.setCell(1, 1, 'X');
        board.setCell(2, 2, 'X');
        board.setCell(3, 3, 'X');
        
        Move blockingMove = aiService.findBlockingMove(board, aiPlayer, humanPlayer);
        
        assertNotNull(blockingMove);
        assertEquals(4, blockingMove.getRow());
        assertEquals(4, blockingMove.getColumn());
    }

    @Test
    @DisplayName("Should only select from available moves")
    void testSelectMoveOnlyAvailable() {
        Board board = boardService.createBoard(3, 3);
        
        // Fill all but one cell
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i != 2 || j != 2) {
                    board.setCell(i, j, 'X');
                }
            }
        }
        
        Move move = aiService.selectMove(board, aiPlayer);
        
        assertNotNull(move);
        assertEquals(2, move.getRow());
        assertEquals(2, move.getColumn());
    }

    @Test
    @DisplayName("Should create AI with different random seeds")
    void testAIWithDifferentSeeds() {
        AIService ai1 = new AIService(boardService, 1L);
        AIService ai2 = new AIService(boardService, 2L);
        
        Board board = boardService.createBoard(6, 7);
        
        Move move1 = ai1.selectMove(board, aiPlayer);
        Move move2 = ai2.selectMove(board, aiPlayer);
        
        // Both should be valid, but may be different
        assertNotNull(move1);
        assertNotNull(move2);
        assertTrue(boardService.isValidMove(board, move1));
        assertTrue(boardService.isValidMove(board, move2));
    }
}
