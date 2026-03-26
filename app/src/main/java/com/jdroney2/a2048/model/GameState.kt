package com.jdroney2.a2048.model

data class Tile(
    val value: Int,
    val id: Int,           // unique identity for animation tracking
    val mergedThisTurn: Boolean = false
)

typealias Board = Array<Array<Tile?>>

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class GameState(
    val board: Board,
    val score: Int = 0,
    val bestScore: Int = 0,
    val isGameOver: Boolean = false,
    val hasWon: Boolean = false,
    val keepPlaying: Boolean = false  // true after user dismisses win dialog
)

fun Board.deepCopy(): Board =
    Array(size) { r -> Array(this[r].size) { c -> this[r][c] } }