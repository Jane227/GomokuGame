package com.boardgame.model;

import java.util.Objects;

/**
 * Represents a player in the board game.
 * Immutable class following Value Object pattern.
 */
public class Player {
    private final String name;
    private final char symbol;
    private final PlayerType type;

    /**
     * Creates a new player with specified attributes.
     *
     * @param name the player's name
     * @param symbol the symbol representing this player on the board (e.g., 'X' or 'O')
     * @param type the type of player (HUMAN or COMPUTER)
     * @throws IllegalArgumentException if name is null or empty
     */
    public Player(String name, char symbol, PlayerType type) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be null or empty");
        }
        this.name = name;
        this.symbol = symbol;
        this.type = type;
    }

    /**
     * Gets the player's name.
     *
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's symbol.
     *
     * @return the player symbol
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Gets the player's type.
     *
     * @return the player type
     */
    public PlayerType getType() {
        return type;
    }

    /**
     * Checks if this is a computer player.
     *
     * @return true if this is a computer player, false otherwise
     */
    public boolean isComputer() {
        return type == PlayerType.COMPUTER;
    }

    /**
     * Checks if this is a human player.
     *
     * @return true if this is a human player, false otherwise
     */
    public boolean isHuman() {
        return type == PlayerType.HUMAN;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return symbol == player.symbol &&
                Objects.equals(name, player.name) &&
                type == player.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, symbol, type);
    }

    @Override
    public String toString() {
        return name + " (" + symbol + ")";
    }
}
