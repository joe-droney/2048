package com.jdroney2.a2048.logic

import com.jdroney2.a2048.model.Board
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.model.GameState
import com.jdroney2.a2048.model.Tile
import com.jdroney2.a2048.model.deepCopy

object GameEngine {

    private const val SIZE = 4
    private var nextTileId = 0

    // ── Init ──────────────────────────────────────────────────────────────────

    fun newGame(bestScore: Int = 0): GameState {
        val board = emptyBoard()
        spawnTile(board)
        spawnTile(board)
        return GameState(board = board, bestScore = bestScore)
    }
    /**
     * DEV TOOL — "THE END" button.
     * Injects a board that is exactly one swipe away from producing a 2048 tile.
     * Two 1024 tiles sit at row 0, columns 2 and 3 (merge left or right to win).
     * Remaining cells are filled with non-mergeable values so the board isn't trivially
     * solved any other way. Score and bestScore are preserved.
     */
    fun injectPreWinState(current: GameState): GameState {
        // Layout (0 = empty, values are tile values):
        //  1024 | 1024 |  2  |  4
        //     8 |   16 |  32 |  64
        //     2 |    4 |   8 |  16
        //     4 |    2 |   4 |   2
        val layout = arrayOf(
            arrayOf(1024, 1024, 2, 4),
            arrayOf(8, 16, 32, 64),
            arrayOf(2, 4, 8, 16),
            arrayOf(4, 2, 4, 2)
        )
        val board: Board = Array(4) { r ->
            Array(4) { c ->
                Tile(value = layout[r][c], id = nextTileId++)
            }
        }
        return current.copy(
            board = board,
            isGameOver = false,
            hasWon = false,
            keepPlaying = false
        )
    }
    private fun emptyBoard(): Board =
        Array(SIZE) { Array<Tile?>(SIZE) { null } }

    // ── Move ──────────────────────────────────────────────────────────────────

    /**
     * Applies a swipe direction to the current state.
     * Returns a new GameState if the move was valid (board changed), or null if nothing moved.
     */
    fun applyMove(state: GameState, direction: Direction): GameState? {
        val board = state.board.deepCopy()

        // Clear mergedThisTurn flags
        for (r in 0 until SIZE) for (c in 0 until SIZE)
            board[r][c] = board[r][c]?.copy(mergedThisTurn = false)

        var scoreGained = 0
        var moved = false

        when (direction) {
            Direction.LEFT  -> for (r in 0 until SIZE) { val (m, s) = slideLeft(board[r]);  board[r] = m; scoreGained += s; if (m.contentEquals(state.board[r]).not()) moved = true }
            Direction.RIGHT -> for (r in 0 until SIZE) { val (m, s) = slideRight(board[r]); board[r] = m; scoreGained += s; if (m.contentEquals(state.board[r]).not()) moved = true }
            Direction.UP    -> for (c in 0 until SIZE) { val col = getCol(board, c); val (m, s) = slideLeft(col); setCol(board, c, m); scoreGained += s; if (m.contentEquals(col).not()) moved = true }
            Direction.DOWN  -> for (c in 0 until SIZE) { val col = getCol(board, c); val (m, s) = slideRight(col); setCol(board, c, m); scoreGained += s; if (m.contentEquals(col).not()) moved = true }
        }

        if (!moved) return null

        spawnTile(board)

        val newScore = state.score + scoreGained
        val newBest = maxOf(state.bestScore, newScore)
        val won = !state.hasWon && !state.keepPlaying && board.any { row -> row.any { it?.value == 2048 } }
        val gameOver = isGameOver(board)

        return state.copy(
            board = board,
            score = newScore,
            bestScore = newBest,
            hasWon = won,
            isGameOver = gameOver
        )
    }

    // ── Slide helpers ─────────────────────────────────────────────────────────

    /** Slides and merges a row to the left. Returns the new row and score gained. */
    private fun slideLeft(row: Array<Tile?>): Pair<Array<Tile?>, Int> {
        val tiles = row.filterNotNull().toMutableList()
        val result = arrayOfNulls<Tile?>(SIZE)
        var score = 0
        var i = 0; var pos = 0

        while (i < tiles.size) {
            if (i + 1 < tiles.size && tiles[i].value == tiles[i + 1].value && !tiles[i].mergedThisTurn && !tiles[i + 1].mergedThisTurn) {
                val merged = tiles[i].value * 2
                score += merged
                result[pos++] = Tile(merged, nextTileId++, mergedThisTurn = true)
                i += 2
            } else {
                result[pos++] = tiles[i]
                i++
            }
        }
        @Suppress("UNCHECKED_CAST")
        return Pair(result as Array<Tile?>, score)
    }

    private fun slideRight(row: Array<Tile?>): Pair<Array<Tile?>, Int> {
        val reversed = row.reversedArray()
        val (slid, score) = slideLeft(reversed)
        return Pair(slid.reversedArray(), score)
    }

    // ── Column helpers ────────────────────────────────────────────────────────

    private fun getCol(board: Board, c: Int): Array<Tile?> =
        Array(SIZE) { r -> board[r][c] }

    private fun setCol(board: Board, c: Int, col: Array<Tile?>) {
        for (r in 0 until SIZE) board[r][c] = col[r]
    }

    // ── Spawn ─────────────────────────────────────────────────────────────────

    private fun spawnTile(board: Board) {
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until SIZE) for (c in 0 until SIZE)
            if (board[r][c] == null) empty.add(r to c)
        if (empty.isEmpty()) return
        val (r, c) = empty.random()
        val value = if (Math.random() < 0.9) 2 else 4
        board[r][c] = Tile(value, nextTileId++)
    }

    // ── Game over ─────────────────────────────────────────────────────────────

    private fun isGameOver(board: Board): Boolean {
        // Any empty cell → not over
        for (r in 0 until SIZE) for (c in 0 until SIZE)
            if (board[r][c] == null) return false

        // Any adjacent merge possible → not over
        for (r in 0 until SIZE) for (c in 0 until SIZE) {
            val v = board[r][c]?.value ?: continue
            if (c + 1 < SIZE && board[r][c + 1]?.value == v) return false
            if (r + 1 < SIZE && board[r + 1][c]?.value == v) return false
        }
        return true
    }
}