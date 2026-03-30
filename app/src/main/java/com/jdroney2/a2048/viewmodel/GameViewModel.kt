package com.jdroney2.a2048.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jdroney2.a2048.logic.GameEngine
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.model.GameState
import com.jdroney2.a2048.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "GameViewModel"
    private val repository = GameRepository(application)

    private val _gameState = MutableStateFlow(
        repository.loadGameState() ?: GameEngine.newGame(repository.loadBestScore())
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val undoStack = ArrayDeque<GameState>()
    private val MAX_UNDO = 1

    // ── Swipe ─────────────────────────────────────────────────────────────────

    fun onSwipe(direction: Direction) {
        val current = _gameState.value
        // Only hard-block on gameOver — win overlay handles its own input blocking
        if (current.isGameOver) return

        val newState = GameEngine.applyMove(current, direction) ?: return

        undoStack.addLast(current)
        if (undoStack.size > MAX_UNDO) undoStack.removeFirst()

        Log.d(TAG, "onSwipe hasWon=${newState.hasWon} isGameOver=${newState.isGameOver}")
        updateState(newState)
    }

    // ── Undo ──────────────────────────────────────────────────────────────────

    fun onUndo() {
        if (undoStack.isEmpty()) return
        updateState(undoStack.removeLast())
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    // ── New Game ──────────────────────────────────────────────────────────────

    fun onNewGame() {
        undoStack.clear()
        val best = _gameState.value.bestScore
        _gameState.value = GameEngine.newGame(bestScore = best)
        viewModelScope.launch(Dispatchers.IO) { repository.clearGameState() }
    }

    // ── Keep playing after win ────────────────────────────────────────────────

    fun onKeepPlaying() {
        updateState(_gameState.value.copy(hasWon = false, keepPlaying = true))
    }

    // ── Dev: inject pre-win board ─────────────────────────────────────────────

    fun onTheEnd() {
        undoStack.clear()
        val injected = GameEngine.injectPreWinState(_gameState.value)
        Log.d(TAG, "onTheEnd injected board, hasWon=${injected.hasWon}")
        updateState(injected)
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun updateState(state: GameState) {
        _gameState.value = state
        viewModelScope.launch(Dispatchers.IO) { repository.saveGameState(state) }
    }
}