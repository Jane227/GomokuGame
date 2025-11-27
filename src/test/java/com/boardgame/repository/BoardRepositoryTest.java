package com.boardgame.repository;

import com.boardgame.model.Board;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for BoardRepository.
 * Tests database operations for board persistence.
 */
@DisplayName("BoardRepository Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BoardRepositoryTest {
    
    private static DatabaseManager databaseManager;
    private BoardRepository boardRepository;

    @BeforeAll
    static void setUpDatabase() {
        databaseManager = DatabaseManager.getInstance();
    }

    @BeforeEach
    void setUp() {
        boardRepository = new BoardRepository(databaseManager);
    }

    @AfterAll
    static void tearDownDatabase() {
        DatabaseManager.resetInstance();
    }

    @Test
    @Order(1)
    @DisplayName("Should save board successfully")
    void testSaveBoard() {
        Board board = new Board(6, 7);
        board.setCell(0, 0, 'X');
        board.setCell(1, 1, 'O');
        
        int boardId = boardRepository.saveBoard("TestBoard", board);
        
        assertTrue(boardId > 0);
    }

    @Test
    @Order(2)
    @DisplayName("Should load board by ID")
    void testLoadBoard() {
        // Save a board first
        Board originalBoard = new Board(6, 7);
        originalBoard.setCell(0, 0, 'X');
        originalBoard.setCell(1, 1, 'O');
        originalBoard.setCell(2, 2, 'X');
        
        int boardId = boardRepository.saveBoard("LoadTestBoard", originalBoard);
        
        // Load it back
        Board loadedBoard = boardRepository.loadBoard(boardId);
        
        assertNotNull(loadedBoard);
        assertEquals('X', loadedBoard.getCell(0, 0));
        assertEquals('O', loadedBoard.getCell(1, 1));
        assertEquals('X', loadedBoard.getCell(2, 2));
    }

    @Test
    @Order(3)
    @DisplayName("Should load board by name")
    void testLoadBoardByName() {
        // Save a board
        Board originalBoard = new Board(5, 5);
        originalBoard.setCell(0, 0, 'A');
        originalBoard.setCell(1, 1, 'B');
        
        boardRepository.saveBoard("NamedBoard", originalBoard);
        
        // Load by name
        Board loadedBoard = boardRepository.loadBoardByName("NamedBoard");
        
        assertNotNull(loadedBoard);
        assertEquals(5, loadedBoard.getRows());
        assertEquals(5, loadedBoard.getColumns());
        assertEquals('A', loadedBoard.getCell(0, 0));
        assertEquals('B', loadedBoard.getCell(1, 1));
    }

    @Test
    @Order(4)
    @DisplayName("Should return null for non-existent board ID")
    void testLoadNonExistentBoard() {
        Board board = boardRepository.loadBoard(99999);
        assertNull(board);
    }

    @Test
    @Order(5)
    @DisplayName("Should return null for non-existent board name")
    void testLoadNonExistentBoardByName() {
        Board board = boardRepository.loadBoardByName("NonExistentBoard");
        assertNull(board);
    }

    @Test
    @Order(6)
    @DisplayName("Should update board successfully")
    void testUpdateBoard() {
        // Save initial board
        Board originalBoard = new Board(6, 7);
        originalBoard.setCell(0, 0, 'X');
        
        int boardId = boardRepository.saveBoard("UpdateTestBoard", originalBoard);
        
        // Modify and update
        Board updatedBoard = new Board(6, 7);
        updatedBoard.setCell(0, 0, 'X');
        updatedBoard.setCell(1, 1, 'O');
        updatedBoard.setCell(2, 2, 'X');
        
        boolean result = boardRepository.updateBoard(boardId, updatedBoard);
        assertTrue(result);
        
        // Verify update
        Board loadedBoard = boardRepository.loadBoard(boardId);
        assertEquals('O', loadedBoard.getCell(1, 1));
        assertEquals('X', loadedBoard.getCell(2, 2));
    }

    @Test
    @Order(7)
    @DisplayName("Should fail to update non-existent board")
    void testUpdateNonExistentBoard() {
        Board board = new Board(6, 7);
        boolean result = boardRepository.updateBoard(99999, board);
        assertFalse(result);
    }

    @Test
    @Order(8)
    @DisplayName("Should delete board successfully")
    void testDeleteBoard() {
        // Save a board
        Board board = new Board(6, 7);
        int boardId = boardRepository.saveBoard("DeleteTestBoard", board);
        
        // Delete it
        boolean result = boardRepository.deleteBoard(boardId);
        assertTrue(result);
        
        // Verify deletion
        Board loadedBoard = boardRepository.loadBoard(boardId);
        assertNull(loadedBoard);
    }

    @Test
    @Order(9)
    @DisplayName("Should fail to delete non-existent board")
    void testDeleteNonExistentBoard() {
        boolean result = boardRepository.deleteBoard(99999);
        assertFalse(result);
    }

    @Test
    @Order(10)
    @DisplayName("Should list all boards")
    void testListBoards() {
        // Save multiple boards
        Board board1 = new Board(6, 7);
        Board board2 = new Board(6, 7);
        
        boardRepository.saveBoard("ListTestBoard1", board1);
        boardRepository.saveBoard("ListTestBoard2", board2);
        
        List<String> boards = boardRepository.listBoards();
        
        assertNotNull(boards);
        assertTrue(boards.size() >= 2);
    }

    @Test
    @Order(11)
    @DisplayName("Should reject null board name")
    void testSaveBoardNullName() {
        Board board = new Board(6, 7);
        int result = boardRepository.saveBoard(null, board);
        assertEquals(-1, result);
    }

    @Test
    @Order(12)
    @DisplayName("Should reject empty board name")
    void testSaveBoardEmptyName() {
        Board board = new Board(6, 7);
        int result = boardRepository.saveBoard("", board);
        assertEquals(-1, result);
    }

    @Test
    @Order(13)
    @DisplayName("Should reject null board object")
    void testSaveBoardNullObject() {
        int result = boardRepository.saveBoard("TestBoard", null);
        assertEquals(-1, result);
    }

    @Test
    @Order(14)
    @DisplayName("Should handle custom board dimensions")
    void testSaveLoadCustomDimensions() {
        Board customBoard = new Board(10, 12);
        customBoard.setCell(5, 6, 'X');
        customBoard.setCell(9, 11, 'O');
        
        int boardId = boardRepository.saveBoard("CustomDimensionsBoard", customBoard);
        Board loadedBoard = boardRepository.loadBoard(boardId);
        
        assertNotNull(loadedBoard);
        assertEquals(10, loadedBoard.getRows());
        assertEquals(12, loadedBoard.getColumns());
        assertEquals('X', loadedBoard.getCell(5, 6));
        assertEquals('O', loadedBoard.getCell(9, 11));
    }

    @Test
    @Order(15)
    @DisplayName("Should preserve empty cells in serialization")
    void testEmptyCellsSerialization() {
        Board board = new Board(3, 3);
        board.setCell(0, 0, 'X');
        board.setCell(2, 2, 'O');
        // Cell (1,1) remains empty
        
        int boardId = boardRepository.saveBoard("EmptyCellsBoard", board);
        Board loadedBoard = boardRepository.loadBoard(boardId);
        
        assertNotNull(loadedBoard);
        assertEquals('X', loadedBoard.getCell(0, 0));
        assertEquals('O', loadedBoard.getCell(2, 2));
        assertTrue(loadedBoard.isEmpty(1, 1));
    }

    @Test
    @Order(16)
    @DisplayName("Should handle multiple saves with same name")
    void testMultipleSavesSameName() {
        Board board1 = new Board(6, 7);
        board1.setCell(0, 0, 'X');
        
        Board board2 = new Board(6, 7);
        board2.setCell(0, 0, 'O');
        
        int id1 = boardRepository.saveBoard("DuplicateName", board1);
        int id2 = boardRepository.saveBoard("DuplicateName", board2);
        
        assertTrue(id1 > 0);
        assertTrue(id2 > 0);
        assertNotEquals(id1, id2);
        
        // Load by name should return the most recent
        Board loaded = boardRepository.loadBoardByName("DuplicateName");
        assertNotNull(loaded);
        assertEquals('O', loaded.getCell(0, 0));
    }

    @Test
    @Order(17)
    @DisplayName("Should handle full board save and load")
    void testFullBoardSaveLoad() {
        Board fullBoard = new Board(3, 3);
        
        // Fill entire board
        fullBoard.setCell(0, 0, 'X');
        fullBoard.setCell(0, 1, 'O');
        fullBoard.setCell(0, 2, 'X');
        fullBoard.setCell(1, 0, 'O');
        fullBoard.setCell(1, 1, 'X');
        fullBoard.setCell(1, 2, 'O');
        fullBoard.setCell(2, 0, 'X');
        fullBoard.setCell(2, 1, 'O');
        fullBoard.setCell(2, 2, 'X');
        
        int boardId = boardRepository.saveBoard("FullBoard", fullBoard);
        Board loadedBoard = boardRepository.loadBoard(boardId);
        
        assertNotNull(loadedBoard);
        assertTrue(loadedBoard.isFull());
        assertEquals(fullBoard, loadedBoard);
    }

    @Test
    @Order(18)
    @DisplayName("Should return false when updating null board")
    void testUpdateNullBoard() {
        boolean result = boardRepository.updateBoard(1, null);
        assertFalse(result);
    }
}
