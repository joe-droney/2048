package com.jdroney2.a2048.viewmodel

import android.app.Application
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
        if (current.isGameOver) return
        if (current.hasWon && !current.keepPlaying) return

        val newState = GameEngine.applyMove(current, direction) ?: return  // no-op move

        undoStack.addLast(current)
        if (undoStack.size > MAX_UNDO) undoStack.removeFirst()

        updateState(newState)
    }

    // ── Undo ──────────────────────────────────────────────────────────────────

    fun onUndo() {
        if (undoStack.isEmpty()) return
        updateState(undoStack.removeLast())
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    // ── New Game — resets board + score immediately, keeps best score ──────────

    fun onNewGame() {
        undoStack.clear()
        val bestScore = _gameState.value.bestScore
        // Update StateFlow synchronously on main thread → UI redraws this frame
        _gameState.value = GameEngine.newGame(bestScore = bestScore)
        // Persist off main thread
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearGameState()
        }
    }

    // ── Keep playing after win ────────────────────────────────────────────────

    fun onKeepPlaying() {
        updateState(_gameState.value.copy(hasWon = false, keepPlaying = true))
    }
    /** DEV: inject a board one move away from winning. */
    fun onTheEnd() {
        val injected = GameEngine.injectPreWinState(_gameState.value)
        updateState(injected)
    }
    // ── Internal ──────────────────────────────────────────────────────────────

    private fun updateState(state: GameState) {
        _gameState.value = state          // synchronous — UI updates this frame
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveGameState(state)
        }
    }
}