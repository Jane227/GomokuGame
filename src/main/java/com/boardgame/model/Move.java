package com.boardgame.model;

import java.util.Objects;

/**
 * Represents a move in the game.
 * Immutable class following Value Object pattern.
 */
public class Move {
    private final int row;
    private final int column;
    private final Player player;

    /**
     * Creates a new move with specified position and player.
     *
     * @param row the row position for the move
     * @param column the column position for the move
     * @param player the player making the move
     * @throws IllegalArgumentException if row or column is negative or player is null
     */
    public Move(int row, int column, Player player) {
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Row and column must be non-negative");
        }
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        this.row = row;
        this.column = column;
        this.player = player;
    }

    /**
     * Gets the row position of this move.
     *
     * @return the row position
     */
    public int getRow() {
        return row;
    }

    /**
     * Gets the column position of this move.
     *
     * @return the column position
     */
    public int getColumn() {
        return column;
    }

    /**
     * Gets the player making this move.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return row == move.row &&
                column == move.column &&
                Objects.equals(player, move.player);
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column, player);
    }

    @Override
    public String toString() {
        return player.getName() + " -> (" + row + "," + column + ")";
    }
}
