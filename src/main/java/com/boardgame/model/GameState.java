package com.boardgame.model;

/**
 * Represents the current state of the game.
 * Uses State pattern to represent different game states.
 */
public enum GameState {
    /** Game is in progress */
    IN_PROGRESS,
    /** Game ended in a win */
    WON,
    /** Game ended in a draw */
    DRAW,
    /** Game has not started yet */
    NOT_STARTED
}
