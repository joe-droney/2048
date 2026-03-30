package com.jdroney2.a2048



import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jdroney2.a2048.model.GameState
import com.jdroney2.a2048.model.Tile

private const val PREFS_NAME = "a2048_prefs"
private const val KEY_GAME_STATE = "game_state"
private const val KEY_BEST_SCORE = "best_score"

class GameRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson: Gson = GsonBuilder().create()

    // ── Save ──────────────────────────────────────────────────────────────────

    fun saveGameState(state: GameState) {
        // Convert Board (Array<Array<Tile?>>) → List<List<TileDto?>> for clean JSON
        val dto = GameStateDto.fromGameState(state)
        val json = gson.toJson(dto)
        prefs.edit()
            .putString(KEY_GAME_STATE, json)
            .putInt(KEY_BEST_SCORE, state.bestScore)
            .apply()
    }

    // ── Load ──────────────────────────────────────────────────────────────────

    fun loadGameState(): GameState? {
        val json = prefs.getString(KEY_GAME_STATE, null) ?: return null
        return try {
            val dto = gson.fromJson(json, GameStateDto::class.java)
            dto.toGameState()
        } catch (e: Exception) {
            null // corrupt save → fall back to new game
        }
    }

    fun loadBestScore(): Int = prefs.getInt(KEY_BEST_SCORE, 0)

    // ── Clear ─────────────────────────────────────────────────────────────────

    fun clearGameState() {
        prefs.edit().remove(KEY_GAME_STATE).apply()
    }
}

// ── DTOs (Gson-friendly flat structures) ──────────────────────────────────────

data class TileDto(val value: Int, val id: Int, val mergedThisTurn: Boolean)

data class GameStateDto(
    val board: List<List<TileDto?>>,
    val score: Int,
    val bestScore: Int,
    val isGameOver: Boolean,
    val hasWon: Boolean,
    val keepPlaying: Boolean
) {
    companion object {
        fun fromGameState(state: GameState): GameStateDto {
            val boardDto = state.board.map { row ->
                row.map { tile ->
                    tile?.let { TileDto(it.value, it.id, it.mergedThisTurn) }
                }
            }
            return GameStateDto(
                board = boardDto,
                score = state.score,
                bestScore = state.bestScore,
                isGameOver = state.isGameOver,
                hasWon = state.hasWon,
                keepPlaying = state.keepPlaying
            )
        }
    }

    fun toGameState(): GameState {
        val gameBoard = Array(board.size) { r ->
            Array(board[r].size) { c ->
                board[r][c]?.let { Tile(it.value, it.id, it.mergedThisTurn) }
            }
        }
        return GameState(
            board = gameBoard,
            score = score,
            bestScore = bestScore,
            isGameOver = isGameOver,
            hasWon = hasWon,
            keepPlaying = keepPlaying
        )
    }
}