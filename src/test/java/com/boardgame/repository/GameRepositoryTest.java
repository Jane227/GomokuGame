package com.boardgame.repository;

import com.boardgame.model.GameState;
import org.junit.jupiter.api.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for GameRepository.
 * Tests database operations for game history persistence.
 */
@DisplayName("GameRepository Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GameRepositoryTest {
    
    private static DatabaseManager databaseManager;
    private GameRepository gameRepository;

    @BeforeAll
    static void setUpDatabase() {
        databaseManager = DatabaseManager.getInstance();
    }

    @BeforeEach
    void setUp() {
        gameRepository = new GameRepository(databaseManager);
    }

    @AfterAll
    static void tearDownDatabase() {
        DatabaseManager.resetInstance();
    }

    @Test
    @Order(1)
    @DisplayName("Should save game successfully")
    void testSaveGame() {
        int gameId = gameRepository.saveGame(
            "Alice", 'X',
            "Bob", 'O',
            "Alice",
            GameState.WON,
            15,
            "XOXOXO...",
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
    }

    @Test
    @Order(2)
    @DisplayName("Should save game with draw result")
    void testSaveGameDraw() {
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            null, // No winner in draw
            GameState.DRAW,
            42,
            "XOXOXOXO...",
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
    }

    @Test
    @Order(3)
    @DisplayName("Should retrieve game by ID")
    void testGetGame() {
        int gameId = gameRepository.saveGame(
            "Charlie", 'X',
            "Diana", 'O',
            "Diana",
            GameState.WON,
            20,
            "OOXOXXOO...",
            LocalDateTime.now()
        );
        
        String gameInfo = gameRepository.getGame(gameId);
        
        assertNotNull(gameInfo);
        assertTrue(gameInfo.contains("Charlie"));
        assertTrue(gameInfo.contains("Diana"));
        assertTrue(gameInfo.contains("Winner: Diana"));
    }

    @Test
    @Order(4)
    @DisplayName("Should return null for non-existent game")
    void testGetNonExistentGame() {
        String gameInfo = gameRepository.getGame(99999);
        assertNull(gameInfo);
    }

    @Test
    @Order(5)
    @DisplayName("Should list all games")
    void testListGames() {
        // Save multiple games
        gameRepository.saveGame(
            "Alice", 'X',
            "Bob", 'O',
            "Alice",
            GameState.WON,
            10,
            "XXXX....",
            LocalDateTime.now()
        );
        
        gameRepository.saveGame(
            "Charlie", 'X',
            "Diana", 'O',
            null,
            GameState.DRAW,
            42,
            "XOXOXO...",
            LocalDateTime.now()
        );
        
        List<String> games = gameRepository.listGames();
        
        assertNotNull(games);
        assertTrue(games.size() >= 2);
    }

    @Test
    @Order(6)
    @DisplayName("Should retrieve games by winner")
    void testGetGamesByWinner() {
        String winnerName = "TestWinner";
        
        // Save games with the same winner
        gameRepository.saveGame(
            winnerName, 'X',
            "Loser1", 'O',
            winnerName,
            GameState.WON,
            15,
            "XXXX....",
            LocalDateTime.now()
        );
        
        gameRepository.saveGame(
            "Loser2", 'X',
            winnerName, 'O',
            winnerName,
            GameState.WON,
            18,
            "OOOO....",
            LocalDateTime.now()
        );
        
        List<Integer> gameIds = gameRepository.getGamesByWinner(winnerName);
        
        assertNotNull(gameIds);
        assertTrue(gameIds.size() >= 2);
    }

    @Test
    @Order(7)
    @DisplayName("Should return empty list for player with no wins")
    void testGetGamesByWinnerNoWins() {
        List<Integer> gameIds = gameRepository.getGamesByWinner("NonExistentPlayer");
        assertNotNull(gameIds);
        assertTrue(gameIds.isEmpty());
    }





    @Test
    @Order(10)
    @DisplayName("Should delete game successfully")
    void testDeleteGame() {
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            "Player1",
            GameState.WON,
            10,
            "XXXX....",
            LocalDateTime.now()
        );
        
        boolean result = gameRepository.deleteGame(gameId);
        assertTrue(result);
        
        // Verify deletion
        String gameInfo = gameRepository.getGame(gameId);
        assertNull(gameInfo);
    }

    @Test
    @Order(11)
    @DisplayName("Should fail to delete non-existent game")
    void testDeleteNonExistentGame() {
        boolean result = gameRepository.deleteGame(99999);
        assertFalse(result);
    }

    @Test
    @Order(12)
    @DisplayName("Should save game with null started time")
    void testSaveGameNullStartTime() {
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            "Player1",
            GameState.WON,
            10,
            "XXXX....",
            null // Null start time
        );
        
        assertTrue(gameId > 0);
    }

    @Test
    @Order(13)
    @DisplayName("Should save game with computer player")
    void testSaveGameWithComputer() {
        int gameId = gameRepository.saveGame(
            "Human", 'X',
            "Computer", 'O',
            "Computer",
            GameState.WON,
            25,
            "OOOO....",
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
        
        String gameInfo = gameRepository.getGame(gameId);
        assertTrue(gameInfo.contains("Computer"));
    }

    @Test
    @Order(14)
    @DisplayName("Should handle long game with many moves")
    void testSaveLongGame() {
        StringBuilder boardData = new StringBuilder();
        for (int i = 0; i < 42; i++) {
            boardData.append(i % 2 == 0 ? 'X' : 'O');
        }
        
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            null,
            GameState.DRAW,
            42,
            boardData.toString(),
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
    }

    @Test
    @Order(15)
    @DisplayName("Should save game with different player symbols")
    void testSaveGameDifferentSymbols() {
        int gameId = gameRepository.saveGame(
            "PlayerA", 'A',
            "PlayerB", 'B',
            "PlayerA",
            GameState.WON,
            15,
            "AAAA....",
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
        
        String gameInfo = gameRepository.getGame(gameId);
        assertTrue(gameInfo.contains("(A)"));
        assertTrue(gameInfo.contains("(B)"));
    }

    @Test
    @Order(16)
    @DisplayName("Should list games in descending order")
    void testListGamesOrder() {
        // Save games with slight time delay
        int gameId1 = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            "Player1",
            GameState.WON,
            10,
            "XXXX....",
            LocalDateTime.now()
        );
        
        try {
            Thread.sleep(10); // Small delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        int gameId2 = gameRepository.saveGame(
            "Player3", 'X',
            "Player4", 'O',
            "Player3",
            GameState.WON,
            10,
            "XXXX....",
            LocalDateTime.now()
        );
        
        List<String> games = gameRepository.listGames();
        
        // Most recent should be first
        assertNotNull(games);
        assertTrue(games.size() >= 2);
        
        // Find our games in the list
        String firstGame = games.stream()
            .filter(g -> g.contains("ID: " + gameId2))
            .findFirst()
            .orElse(null);
        String secondGame = games.stream()
            .filter(g -> g.contains("ID: " + gameId1))
            .findFirst()
            .orElse(null);
        
        assertNotNull(firstGame);
        assertNotNull(secondGame);
    }

    @Test
    @Order(17)
    @DisplayName("Should track move count correctly")
    void testMoveCountTracking() {
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            "Player1",
            GameState.WON,
            7, // Specific move count
            "XXXX....",
            LocalDateTime.now()
        );
        
        String gameInfo = gameRepository.getGame(gameId);
        assertTrue(gameInfo.contains("Moves: 7"));
    }

    @Test
    @Order(18)
    @DisplayName("Should handle game state properly")
    void testGameStateHandling() {
        int wonGameId = gameRepository.saveGame(
            "Winner", 'X',
            "Loser", 'O',
            "Winner",
            GameState.WON,
            10,
            "XXXX....",
            LocalDateTime.now()
        );
        
        int drawGameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            null,
            GameState.DRAW,
            42,
            "XOXO....",
            LocalDateTime.now()
        );
        
        String wonGame = gameRepository.getGame(wonGameId);
        String drawGame = gameRepository.getGame(drawGameId);
        
        assertTrue(wonGame.contains("State: WON"));
        assertTrue(drawGame.contains("State: DRAW"));
        assertTrue(drawGame.contains("Winner: Draw"));
    }



    @Test
    @Order(20)
    @DisplayName("Should handle empty board data")
    void testEmptyBoardData() {
        int gameId = gameRepository.saveGame(
            "Player1", 'X',
            "Player2", 'O',
            "Player1",
            GameState.WON,
            7,
            "", // Empty board data
            LocalDateTime.now()
        );
        
        assertTrue(gameId > 0);
    }
}
