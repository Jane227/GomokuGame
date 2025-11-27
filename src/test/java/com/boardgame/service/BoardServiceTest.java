package com.boardgame.service;

import com.boardgame.model.Board;
import com.boardgame.model.Cell;
import com.boardgame.model.Move;
import com.boardgame.model.Player;
import com.boardgame.model.PlayerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for BoardService.
 * Tests all business logic methods with various scenarios.
 */
@DisplayName("BoardService Tests")
class BoardServiceTest {
    
    private BoardService boardService;
    private Player testPlayer;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        testPlayer = new Player("Test Player", 'X', PlayerType.HUMAN);
    }

    @Test
    @DisplayName("Should create board with custom dimensions")
    void testCreateBoardCustom() {
        int rows = 10;
        int columns = 12;
        Board board = boardService.createBoard(rows, columns);
        
        assertNotNull(board);
        assertEquals(rows, board.getRows());
        assertEquals(columns, board.getColumns());
    }

    @Test
    @DisplayName("Should throw exception for invalid board dimensions")
    void testCreateBoardInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> 
            boardService.createBoard(2, 5));
        assertThrows(IllegalArgumentException.class, () -> 
            boardService.createBoard(5, 2));
    }

    @Test
    @DisplayName("Should validate valid move correctly")
    void testIsValidMoveValid() {
        Board board = boardService.createBoard(6, 7);
        Move move = new Move(0, 0, testPlayer);
        
        assertTrue(boardService.isValidMove(board, move));
    }

    @Test
    @DisplayName("Should reject move on occupied cell")
    void testIsValidMoveOccupied() {
        Board board = boardService.createBoard(6, 7);
        board.setCell(0, 0, 'X');
        Move move = new Move(0, 0, testPlayer);
        
        assertFalse(boardService.isValidMove(board, move));
    }

    @Test
    @DisplayName("Should reject move out of bounds")
    void testIsValidMoveOutOfBounds() {
        Board board = boardService.createBoard(6, 7);
        Move move3 = new Move(100, 0, testPlayer);
        Move move4 = new Move(0, 100, testPlayer);
        
        assertFalse(boardService.isValidMove(board, move3));
        assertFalse(boardService.isValidMove(board, move4));
        
        // Negative values should throw exception in Move constructor
        assertThrows(IllegalArgumentException.class, () -> new Move(-1, 0, testPlayer));
        assertThrows(IllegalArgumentException.class, () -> new Move(0, -1, testPlayer));
    }

    @Test
    @DisplayName("Should reject null board or move")
    void testIsValidMoveNull() {
        Board board = boardService.createBoard(6, 7);
        Move move = new Move(0, 0, testPlayer);
        
        assertFalse(boardService.isValidMove(null, move));
        assertFalse(boardService.isValidMove(board, null));
        assertFalse(boardService.isValidMove(null, null));
    }

    @Test
    @DisplayName("Should apply valid move successfully")
    void testApplyMoveValid() {
        Board board = boardService.createBoard(6, 7);
        Move move = new Move(2, 3, testPlayer);
        
        assertTrue(boardService.applyMove(board, move));
        assertEquals('X', board.getCell(2, 3));
    }

    @Test
    @DisplayName("Should reject applying invalid move")
    void testApplyMoveInvalid() {
        Board board = boardService.createBoard(6, 7);
        board.setCell(2, 3, 'O');
        Move move = new Move(2, 3, testPlayer);
        
        assertFalse(boardService.applyMove(board, move));
    }

    @Test
    @DisplayName("Should detect horizontal win")
    void testCheckWinHorizontal() {
        Board board = boardService.createBoard(6, 7);
        
        // Create horizontal win (5 in a row)
        for (int col = 0; col < 5; col++) {
            board.setCell(0, col, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should detect vertical win")
    void testCheckWinVertical() {
        Board board = boardService.createBoard(6, 7);
        
        // Create vertical win (5 in a column)
        for (int row = 0; row < 5; row++) {
            board.setCell(row, 0, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should detect diagonal win (top-left to bottom-right)")
    void testCheckWinDiagonal() {
        Board board = boardService.createBoard(6, 7);
        
        // Create diagonal win (5 in a diagonal)
        for (int i = 0; i < 5; i++) {
            board.setCell(i, i, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should detect anti-diagonal win (top-right to bottom-left)")
    void testCheckWinAntiDiagonal() {
        Board board = boardService.createBoard(6, 7);
        
        // Create anti-diagonal win (5 in anti-diagonal)
        for (int i = 0; i < 5; i++) {
            board.setCell(i, 6 - i, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should not detect win with only 4 consecutive")
    void testCheckWinThreeConsecutive() {
        Board board = boardService.createBoard(6, 7);
        
        // Only 4 in a row (not enough for Gomoku)
        for (int col = 0; col < 4; col++) {
            board.setCell(0, col, 'X');
        }
        
        assertFalse(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should not detect win with interrupted sequence")
    void testCheckWinInterrupted() {
        Board board = boardService.createBoard(6, 7);
        
        // Interrupted sequence
        board.setCell(0, 0, 'X');
        board.setCell(0, 1, 'X');
        board.setCell(0, 2, 'O'); // Interruption
        board.setCell(0, 3, 'X');
        board.setCell(0, 4, 'X');
        
        assertFalse(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should detect draw when board is full with no winner")
    void testCheckDraw() {
        Board board = boardService.createBoard(3, 3);
        
        // Fill board with no winner
        board.setCell(0, 0, 'X');
        board.setCell(0, 1, 'O');
        board.setCell(0, 2, 'X');
        board.setCell(1, 0, 'X');
        board.setCell(1, 1, 'O');
        board.setCell(1, 2, 'O');
        board.setCell(2, 0, 'O');
        board.setCell(2, 1, 'X');
        board.setCell(2, 2, 'X');
        
        assertTrue(boardService.checkDraw(board));
    }

    @Test
    @DisplayName("Should not detect draw when board is not full")
    void testCheckDrawNotFull() {
        Board board = boardService.createBoard(6, 7);
        
        assertFalse(boardService.checkDraw(board));
    }

    @Test
    @DisplayName("Should get all available moves on empty board")
    void testGetAvailableMovesEmpty() {
        Board board = boardService.createBoard(6, 7);
        List<Cell> moves = boardService.getAvailableMoves(board);
        
        assertEquals(42, moves.size());
    }

    @Test
    @DisplayName("Should get correct available moves after some plays")
    void testGetAvailableMovesPartial() {
        Board board = boardService.createBoard(6, 7);
        
        board.setCell(0, 0, 'X');
        board.setCell(1, 1, 'O');
        board.setCell(2, 2, 'X');
        
        List<Cell> moves = boardService.getAvailableMoves(board);
        
        assertEquals(39, moves.size());
    }

    @Test
    @DisplayName("Should get no available moves on full board")
    void testGetAvailableMoviesFull() {
        Board board = boardService.createBoard(3, 3);
        
        // Fill entire board
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board.setCell(i, j, 'X');
            }
        }
        
        List<Cell> moves = boardService.getAvailableMoves(board);
        assertTrue(moves.isEmpty());
    }

    @Test
    @DisplayName("Should clear board successfully")
    void testClearBoard() {
        Board board = boardService.createBoard(6, 7);
        
        // Add some moves
        board.setCell(0, 0, 'X');
        board.setCell(1, 1, 'O');
        board.setCell(2, 2, 'X');
        
        boardService.clearBoard(board);
        
        // Verify all cells are empty
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                assertTrue(board.isEmpty(i, j));
            }
        }
    }

    @Test
    @DisplayName("Should handle null board in clearBoard")
    void testClearBoardNull() {
        assertDoesNotThrow(() -> boardService.clearBoard(null));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, true",
        "5, 6, true",
        "2, 3, true",
        "6, 0, false",
        "0, 7, false"
    })
    @DisplayName("Should validate move positions correctly")
    void testMovePositionValidation(int row, int col, boolean expectedValid) {
        Board board = boardService.createBoard(6, 7);
        
        // Skip negative values as they throw exceptions in Move constructor
        if (row >= 0 && col >= 0) {
            Move move = new Move(row, col, testPlayer);
            assertEquals(expectedValid, boardService.isValidMove(board, move));
        }
    }

    @Test
    @DisplayName("Should detect win in middle of board")
    void testCheckWinMiddle() {
        Board board = boardService.createBoard(6, 7);
        
        // Horizontal win in middle (5 in a row)
        for (int col = 1; col < 6; col++) {
            board.setCell(3, col, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }

    @Test
    @DisplayName("Should detect multiple potential wins and return true")
    void testCheckWinMultiple() {
        Board board = boardService.createBoard(6, 7);
        
        // Create two wins (5 in each row)
        for (int col = 0; col < 5; col++) {
            board.setCell(0, col, 'X');
            board.setCell(1, col, 'X');
        }
        
        assertTrue(boardService.checkWin(board, testPlayer));
    }
}
