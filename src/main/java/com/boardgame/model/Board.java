package com.boardgame.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents the game board.
 * Implements a mutable board with proper encapsulation.
 */
public class Board {
    private final int rows;
    private final int columns;
    private final char[][] grid;

    /**
     * Creates a new board with specified dimensions.
     *
     * @param rows the number of rows
     * @param columns the number of columns
     * @throws IllegalArgumentException if rows or columns are less than 3
     */
    public Board(int rows, int columns) {
        if (rows < 3 || columns < 3) {
            throw new IllegalArgumentException("Board must be at least 3x3");
        }
        this.rows = rows;
        this.columns = columns;
        this.grid = new char[rows][columns];
        initializeBoard();
    }



    /**
     * Initializes all cells to empty.
     */
    private void initializeBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                grid[i][j] = Cell.EMPTY;
            }
        }
    }

    /**
     * Gets the number of rows on the board.
     *
     * @return the number of rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * Gets the number of columns on the board.
     *
     * @return the number of columns
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Gets the value at a specific position.
     *
     * @param row the row position
     * @param column the column position
     * @return the value at the specified position
     * @throws IllegalArgumentException if position is out of bounds
     */
    public char getCell(int row, int column) {
        validatePosition(row, column);
        return grid[row][column];
    }

    /**
     * Sets the value at a specific position.
     *
     * @param row the row position
     * @param column the column position
     * @param value the value to set
     * @throws IllegalArgumentException if position is out of bounds
     */
    public void setCell(int row, int column, char value) {
        validatePosition(row, column);
        grid[row][column] = value;
    }

    /**
     * Checks if a cell is empty at the specified position.
     *
     * @param row the row position
     * @param column the column position
     * @return true if the cell is empty, false otherwise
     */
    public boolean isEmpty(int row, int column) {
        validatePosition(row, column);
        return grid[row][column] == Cell.EMPTY;
    }

    /**
     * Checks if the entire board is full.
     *
     * @return true if the board is full, false otherwise
     */
    public boolean isFull() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (grid[i][j] == Cell.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Clears the entire board.
     */
    public void clear() {
        initializeBoard();
    }

    /**
     * Gets all available moves on the board.
     *
     * @return a list of available cell positions
     */
    public List<Cell> getAvailableMoves() {
        List<Cell> available = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (grid[i][j] == Cell.EMPTY) {
                    available.add(new Cell(i, j));
                }
            }
        }
        return available;
    }

    /**
     * Validates if a position is within board bounds.
     *
     * @param row the row position
     * @param column the column position
     * @throws IllegalArgumentException if position is out of bounds
     */
    private void validatePosition(int row, int column) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            throw new IllegalArgumentException(
                "Position (" + row + "," + column + ") is out of bounds"
            );
        }
    }

    /**
     * Creates a deep copy of this board.
     *
     * @return a new Board instance with the same state
     */
    public Board copy() {
        Board newBoard = new Board(rows, columns);
        for (int i = 0; i < rows; i++) {
            System.arraycopy(grid[i], 0, newBoard.grid[i], 0, columns);
        }
        return newBoard;
    }

    /**
     * Converts the board to a string representation suitable for database storage.
     *
     * @return a string representation of the board
     */
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                sb.append(grid[i][j]);
            }
        }
        return sb.toString();
    }

    /**
     * Loads a board from a serialized string.
     *
     * @param serialized the serialized board string
     * @throws IllegalArgumentException if the string is invalid
     */
    public void deserialize(String serialized) {
        if (serialized == null || serialized.length() != rows * columns) {
            throw new IllegalArgumentException("Invalid serialized board data");
        }
        int index = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                grid[i][j] = serialized.charAt(index++);
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        // Column numbers
        sb.append("  ");
        for (int j = 0; j < columns; j++) {
            sb.append(j).append(" ");
        }
        sb.append("\n");
        
        // Board rows
        for (int i = 0; i < rows; i++) {
            sb.append(i).append(" ");
            for (int j = 0; j < columns; j++) {
                sb.append(grid[i][j]).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Board board = (Board) o;
        return rows == board.rows &&
                columns == board.columns &&
                Arrays.deepEquals(grid, board.grid);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(new int[]{rows, columns});
        result = 31 * result + Arrays.deepHashCode(grid);
        return result;
    }
}
