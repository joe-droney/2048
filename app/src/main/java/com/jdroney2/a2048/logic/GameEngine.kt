package com.jdroney2.a2048.logic

import android.util.Log
import com.jdroney2.a2048.model.Board
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.model.GameState
import com.jdroney2.a2048.model.Tile
import com.jdroney2.a2048.model.deepCopy

object GameEngine {

    private const val SIZE = 4
    private const val TAG = "GameEngine"
    var nextTileId = 0

    // ── New game ──────────────────────────────────────────────────────────────

    fun newGame(bestScore: Int = 0): GameState {
        val board = emptyBoard()
        spawnTile(board)
        spawnTile(board)
        return GameState(board = board, bestScore = bestScore)
    }

    // ── Dev tool: inject pre-win board ────────────────────────────────────────

    fun injectPreWinState(current: GameState): GameState {
        val layout = arrayOf(
            arrayOf(1024, 1024, 2,  4),
            arrayOf(8,   16,   32, 64),
            arrayOf(2,   4,    8,  16),
            arrayOf(4,   2,    4,  2)
        )
        val board: Board = Array(4) { r ->
            Array(4) { c -> Tile(value = layout[r][c], id = nextTileId++) }
        }
        return current.copy(
            board = board,
            isGameOver = false,
            hasWon = false,
            keepPlaying = false
        )
    }

    // ── Apply move ────────────────────────────────────────────────────────────

    fun applyMove(state: GameState, direction: Direction): GameState? {
        val board = state.board.deepCopy()

        // Clear merge flags
        for (r in 0 until SIZE) for (c in 0 until SIZE)
            board[r][c] = board[r][c]?.copy(mergedThisTurn = false)

        var scoreGained = 0
        var moved = false

        when (direction) {
            Direction.LEFT  -> for (r in 0 until SIZE) {
                val (m, s) = slideLeft(board[r])
                if (!rowEquals(m, board[r])) moved = true
                board[r] = m; scoreGained += s
            }
            Direction.RIGHT -> for (r in 0 until SIZE) {
                val (m, s) = slideRight(board[r])
                if (!rowEquals(m, board[r])) moved = true
                board[r] = m; scoreGained += s
            }
            Direction.UP    -> for (c in 0 until SIZE) {
                val col = getCol(board, c)
                val (m, s) = slideLeft(col)
                if (!rowEquals(m, col)) moved = true
                setCol(board, c, m); scoreGained += s
            }
            Direction.DOWN  -> for (c in 0 until SIZE) {
                val col = getCol(board, c)
                val (m, s) = slideRight(col)
                if (!rowEquals(m, col)) moved = true
                setCol(board, c, m); scoreGained += s
            }
        }

        if (!moved) return null

        // Spawn BEFORE win check so the merged tile is fully in the board
        spawnTile(board)

        val newScore = state.score + scoreGained
        val newBest  = maxOf(state.bestScore, newScore)

        // Win: any tile on the board == 2048, and player hasn't chosen to keep playing
        val hitWin = board.any { row -> row.any { it?.value == 2048 } }
        val hasWon = hitWin && !state.keepPlaying

        val gameOver = !hasWon && isGameOver(board)

        Log.d(TAG, "move=$direction moved=$moved scoreGained=$scoreGained hitWin=$hitWin hasWon=$hasWon gameOver=$gameOver")

        return state.copy(
            board    = board,
            score    = newScore,
            bestScore = newBest,
            hasWon   = hasWon,
            isGameOver = gameOver,
            keepPlaying = state.keepPlaying
        )
    }

    // ── Slide helpers ─────────────────────────────────────────────────────────

    private fun slideLeft(row: Array<Tile?>): Pair<Array<Tile?>, Int> {
        val tiles = row.filterNotNull().toMutableList()
        val result = arrayOfNulls<Tile?>(SIZE)
        var score = 0
        var i = 0; var pos = 0

        while (i < tiles.size) {
            if (i + 1 < tiles.size
                && tiles[i].value == tiles[i + 1].value
                && !tiles[i].mergedThisTurn
                && !tiles[i + 1].mergedThisTurn
            ) {
                val merged = tiles[i].value * 2
                score += merged
                result[pos++] = Tile(merged, nextTileId++, mergedThisTurn = true)
                i += 2
            } else {
                result[pos++] = tiles[i++]
            }
        }
        @Suppress("UNCHECKED_CAST")
        return Pair(result as Array<Tile?>, score)
    }

    private fun slideRight(row: Array<Tile?>): Pair<Array<Tile?>, Int> {
        val (slid, score) = slideLeft(row.reversedArray())
        return Pair(slid.reversedArray(), score)
    }

    // ── Column helpers ────────────────────────────────────────────────────────

    private fun getCol(board: Board, c: Int): Array<Tile?> =
        Array(SIZE) { r -> board[r][c] }

    private fun setCol(board: Board, c: Int, col: Array<Tile?>) {
        for (r in 0 until SIZE) board[r][c] = col[r]
    }

    // ── Row equality (detect no-op moves) ─────────────────────────────────────

    private fun rowEquals(a: Array<Tile?>, b: Array<Tile?>): Boolean {
        if (a.size != b.size) return false
        return a.indices.all { a[it]?.value == b[it]?.value }
    }

    // ── Spawn ─────────────────────────────────────────────────────────────────

    private fun spawnTile(board: Board) {
        val empty = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until SIZE) for (c in 0 until SIZE)
            if (board[r][c] == null) empty.add(r to c)
        if (empty.isEmpty()) return
        val (r, c) = empty.random()
        board[r][c] = Tile(if (Math.random() < 0.9) 2 else 4, nextTileId++)
    }

    // ── Game over check ───────────────────────────────────────────────────────

    private fun isGameOver(board: Board): Boolean {
        for (r in 0 until SIZE) for (c in 0 until SIZE) {
            if (board[r][c] == null) return false
            val v = board[r][c]!!.value
            if (c + 1 < SIZE && board[r][c + 1]?.value == v) return false
            if (r + 1 < SIZE && board[r + 1][c]?.value == v) return false
        }
        return true
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun emptyBoard(): Board = Array(SIZE) { Array<Tile?>(SIZE) { null } }
}