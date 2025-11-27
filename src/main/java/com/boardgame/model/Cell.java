package com.boardgame.model;

/**
 * Represents a single cell on the game board.
 * Immutable class following Value Object pattern.
 */
public class Cell {
    private final int row;
    private final int column;
    private final char value;

    /** Empty cell marker */
    public static final char EMPTY = '.';

    /**
     * Creates a new cell at the specified position with a value.
     *
     * @param row the row position (0-based)
     * @param column the column position (0-based)
     * @param value the value in this cell
     * @throws IllegalArgumentException if row or column is negative
     */
    public Cell(int row, int column, char value) {
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Row and column must be non-negative");
        }
        this.row = row;
        this.column = column;
        this.value = value;
    }

    /**
     * Creates an empty cell at the specified position.
     *
     * @param row the row position (0-based)
     * @param column the column position (0-based)
     */
    public Cell(int row, int column) {
        this(row, column, EMPTY);
    }

    /**
     * Gets the row position of this cell.
     *
     * @return the row position
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the column position of this cell.
     *
     * @return the column position
     */
    public int getColumn() {
        return column;
    }

    /**
     * Gets the value in this cell.
     *
     * @return the cell value
     */
    public char getValue() {
        return value;
    }

    /**
     * Checks if this cell is empty.
     *
     * @return true if the cell is empty, false otherwise
     */
    public boolean isEmpty() {
        return value == EMPTY;
    }

    /**
     * Creates a new cell with the same position but different value.
     *
     * @param newValue the new value for the cell
     * @return a new Cell instance with the updated value
     */
    public Cell withValue(char newValue) {
        return new Cell(row, column, newValue);
    }

    @Override
    public String toString() {
        return "Cell(" + row + "," + column + ")=" + value;
    }
}
