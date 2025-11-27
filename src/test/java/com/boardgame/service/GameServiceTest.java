package com.boardgame.service;

import com.boardgame.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for GameService.
 * Tests game flow and state management logic.
 */
@DisplayName("GameService Tests")
class GameServiceTest {
    
    private GameService gameService;
    private BoardService boardService;
    private AIService aiService;
    private Player humanPlayer;
    private Player computerPlayer;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        aiService = new AIService(boardService, 42L);
        gameService = new GameService(boardService, aiService);
        
        humanPlayer = new Player("Alice", 'X', PlayerType.HUMAN);
        computerPlayer = new Player("Computer", 'O', PlayerType.COMPUTER);
    }

    @Test
    @DisplayName("Should start new game successfully")
    void testStartNewGame() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
        assertNotNull(gameService.getCurrentBoard());
        assertEquals(humanPlayer, gameService.getCurrentPlayer());
        assertEquals(humanPlayer, gameService.getPlayer1());
        assertEquals(computerPlayer, gameService.getPlayer2());
        assertNotNull(gameService.getGameStartTime());
    }

    @Test
    @DisplayName("Should throw exception when starting game with null players")
    void testStartNewGameNullPlayers() {
        assertThrows(IllegalArgumentException.class, 
            () -> gameService.startNewGame(null, computerPlayer, 6, 7));
        assertThrows(IllegalArgumentException.class, 
            () -> gameService.startNewGame(humanPlayer, null, 6, 7));
        assertThrows(IllegalArgumentException.class, 
            () -> gameService.startNewGame(null, null, 6, 7));
    }

    @Test
    @DisplayName("Should throw exception when players have same symbol")
    void testStartNewGameSameSymbol() {
        Player player1 = new Player("Alice", 'X', PlayerType.HUMAN);
        Player player2 = new Player("Bob", 'X', PlayerType.HUMAN);
        
        assertThrows(IllegalArgumentException.class, 
            () -> gameService.startNewGame(player1, player2, 6, 7));
    }

    @Test
    @DisplayName("Should start game with custom board dimensions")
    void testStartNewGameCustomDimensions() {
        gameService.startNewGame(humanPlayer, computerPlayer, 10, 12);
        
        Board board = gameService.getCurrentBoard();
        assertEquals(10, board.getRows());
        assertEquals(12, board.getColumns());
    }

    @Test
    @DisplayName("Should make valid move successfully")
    void testMakeMoveValid() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        boolean result = gameService.makeMove(0, 0);
        
        assertTrue(result);
        assertEquals('X', gameService.getCurrentBoard().getCell(0, 0));
        assertEquals(1, gameService.getMoveCount());
    }

    @Test
    @DisplayName("Should reject invalid move")
    void testMakeMoveInvalid() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        gameService.makeMove(0, 0);
        boolean result = gameService.makeMove(0, 0); // Same position
        
        assertFalse(result);
        assertEquals(1, gameService.getMoveCount());
    }

    @Test
    @DisplayName("Should reject move when game not started")
    void testMakeMoveNotStarted() {
        boolean result = gameService.makeMove(0, 0);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should switch players after valid move")
    void testSwitchPlayers() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        assertEquals(humanPlayer, gameService.getCurrentPlayer());
        
        gameService.makeMove(0, 0);
        assertEquals(computerPlayer, gameService.getCurrentPlayer());
        
        // Make AI move and check switch back
        gameService.makeAIMove();
        assertEquals(humanPlayer, gameService.getCurrentPlayer());
    }

    @Test
    @DisplayName("Should detect win and update game state")
    void testDetectWin() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        // Create winning condition (5 in a row)
        gameService.makeMove(0, 0); // X
        gameService.makeMove(1, 0); // O
        gameService.makeMove(0, 1); // X
        gameService.makeMove(1, 1); // O
        gameService.makeMove(0, 2); // X
        gameService.makeMove(1, 2); // O
        gameService.makeMove(0, 3); // X
        gameService.makeMove(1, 3); // O
        gameService.makeMove(0, 4); // X wins with 5 in a row
        
        assertEquals(GameState.WON, gameService.getGameState());
        assertEquals(humanPlayer, gameService.getWinner());
        assertTrue(gameService.isGameOver());
    }

    @Test
    @DisplayName("Should detect draw and update game state")
    void testDetectDraw() {
        Player p1 = new Player("P1", 'X', PlayerType.HUMAN);
        Player p2 = new Player("P2", 'O', PlayerType.HUMAN);
        gameService.startNewGame(p1, p2, 3, 3);
        
        // Fill board with no winner
        gameService.makeMove(0, 0); // X
        gameService.makeMove(0, 1); // O
        gameService.makeMove(0, 2); // X
        gameService.makeMove(1, 0); // O
        gameService.makeMove(1, 1); // X
        gameService.makeMove(1, 2); // O
        gameService.makeMove(2, 1); // X
        gameService.makeMove(2, 0); // O
        gameService.makeMove(2, 2); // X - board full, draw
        
        assertEquals(GameState.DRAW, gameService.getGameState());
        assertNull(gameService.getWinner());
        assertTrue(gameService.isGameOver());
    }

    @Test
    @DisplayName("Should prevent moves after game over")
    void testPreventMovesAfterGameOver() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        // Create winning condition (5 in a row)
        gameService.makeMove(0, 0);
        gameService.makeMove(1, 0);
        gameService.makeMove(0, 1);
        gameService.makeMove(1, 1);
        gameService.makeMove(0, 2);
        gameService.makeMove(1, 2);
        gameService.makeMove(0, 3);
        gameService.makeMove(1, 3);
        gameService.makeMove(0, 4); // Win
        
        // Try to make another move
        boolean result = gameService.makeMove(2, 2);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should make AI move successfully")
    void testMakeAIMove() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        gameService.makeMove(0, 0); // Human move
        
        Move aiMove = gameService.makeAIMove();
        
        assertNotNull(aiMove);
        assertEquals(computerPlayer, aiMove.getPlayer());
        assertEquals(2, gameService.getMoveCount());
    }

    @Test
    @DisplayName("Should not make AI move for human player")
    void testMakeAIMoveForHuman() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        // Current player is human
        Move aiMove = gameService.makeAIMove();
        
        assertNull(aiMove);
    }

    @Test
    @DisplayName("Should not make AI move when game over")
    void testMakeAIMoveGameOver() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        // Create winning condition (5 in a row)
        gameService.makeMove(0, 0);
        gameService.makeMove(1, 0);
        gameService.makeMove(0, 1);
        gameService.makeMove(1, 1);
        gameService.makeMove(0, 2);
        gameService.makeMove(1, 2);
        gameService.makeMove(0, 3);
        gameService.makeMove(1, 3);
        gameService.makeMove(0, 4); // Win
        
        Move aiMove = gameService.makeAIMove();
        assertNull(aiMove);
    }

    @Test
    @DisplayName("Should track move history correctly")
    void testMoveHistory() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        gameService.makeMove(0, 0);
        gameService.makeMove(1, 0);
        gameService.makeMove(0, 1);
        
        List<Move> history = gameService.getMoveHistory();
        
        assertEquals(3, history.size());
        assertEquals(0, history.get(0).getRow());
        assertEquals(0, history.get(0).getColumn());
        assertEquals(humanPlayer, history.get(0).getPlayer());
    }

    @Test
    @DisplayName("Should restart game correctly")
    void testRestartGame() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        gameService.makeMove(0, 0);
        gameService.makeMove(1, 0);
        
        gameService.restartGame();
        
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
        assertEquals(0, gameService.getMoveCount());
        assertTrue(gameService.getMoveHistory().isEmpty());
        assertEquals(humanPlayer, gameService.getCurrentPlayer());
    }

    @Test
    @DisplayName("Should set custom board")
    void testSetCustomBoard() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        Board customBoard = new Board(8, 8);
        customBoard.setCell(0, 0, 'X');
        
        gameService.setBoard(customBoard);
        
        assertEquals(customBoard, gameService.getCurrentBoard());
        assertEquals('X', gameService.getCurrentBoard().getCell(0, 0));
    }

    @Test
    @DisplayName("Should clear board correctly")
    void testClearBoard() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        gameService.makeMove(0, 0);
        gameService.makeMove(1, 0);
        
        gameService.clearBoard();
        
        assertTrue(gameService.getCurrentBoard().isEmpty(0, 0));
        assertTrue(gameService.getCurrentBoard().isEmpty(1, 0));
        assertTrue(gameService.getMoveHistory().isEmpty());
    }

    @Test
    @DisplayName("Should handle make move with Move object")
    void testMakeMoveWithObject() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        Move move = new Move(2, 3, humanPlayer);
        boolean result = gameService.makeMove(move);
        
        assertTrue(result);
        assertEquals('X', gameService.getCurrentBoard().getCell(2, 3));
    }

    @Test
    @DisplayName("Should reject null move object")
    void testMakeMoveNullObject() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        boolean result = gameService.makeMove(null);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should get correct game state initially")
    void testInitialGameState() {
        assertEquals(GameState.NOT_STARTED, gameService.getGameState());
        assertFalse(gameService.isGameOver());
    }

    @Test
    @DisplayName("Should return null winner when game not won")
    void testGetWinnerNoWin() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        gameService.makeMove(0, 0);
        
        assertNull(gameService.getWinner());
    }

    @Test
    @DisplayName("Should track game start time")
    void testGameStartTime() {
        LocalDateTime beforeStart = LocalDateTime.now();
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        LocalDateTime afterStart = LocalDateTime.now();
        
        LocalDateTime startTime = gameService.getGameStartTime();
        
        assertNotNull(startTime);
        assertTrue(!startTime.isBefore(beforeStart));
        assertTrue(!startTime.isAfter(afterStart));
    }

    @Test
    @DisplayName("Should maintain move count accurately")
    void testMoveCount() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        assertEquals(0, gameService.getMoveCount());
        
        gameService.makeMove(0, 0);
        assertEquals(1, gameService.getMoveCount());
        
        gameService.makeMove(0, 1);
        assertEquals(2, gameService.getMoveCount());
        
        // Invalid move shouldn't increment
        gameService.makeMove(0, 0);
        assertEquals(2, gameService.getMoveCount());
    }

    @Test
    @DisplayName("Should handle complete game scenario")
    void testCompleteGameScenario() {
        gameService.startNewGame(humanPlayer, computerPlayer, 6, 7);
        
        assertFalse(gameService.isGameOver());
        assertEquals(GameState.IN_PROGRESS, gameService.getGameState());
        
        // Play until win (5 in a row)
        gameService.makeMove(0, 0); // X
        gameService.makeMove(1, 0); // O
        gameService.makeMove(0, 1); // X
        gameService.makeMove(1, 1); // O
        gameService.makeMove(0, 2); // X
        gameService.makeMove(1, 2); // O
        gameService.makeMove(0, 3); // X
        gameService.makeMove(1, 3); // O
        gameService.makeMove(0, 4); // X wins
        
        assertTrue(gameService.isGameOver());
        assertEquals(GameState.WON, gameService.getGameState());
        assertEquals(humanPlayer, gameService.getWinner());
        assertEquals(9, gameService.getMoveCount());
    }
}
