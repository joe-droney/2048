package com.jdroney2.a2048.viewmodel

import androidx.lifecycle.ViewModel
import com.jdroney2.a2048.logic.GameEngine
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.model.GameState
import com.jdroney2.a2048.model.deepCopy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {

    private val _gameState = MutableStateFlow(GameEngine.newGame())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // Undo stack — stores previous states (max 1 deep for now, easy to extend)
    private val undoStack = ArrayDeque<GameState>()
    private val MAX_UNDO = 1

    fun onSwipe(direction: Direction) {
        val current = _gameState.value
        if (current.isGameOver) return
        if (current.hasWon && !current.keepPlaying) return

        val newState = GameEngine.applyMove(current, direction) ?: return

        // Push current to undo stack before applying
        undoStack.addLast(current)
        if (undoStack.size > MAX_UNDO) undoStack.removeFirst()

        _gameState.value = newState
    }

    fun onUndo() {
        if (undoStack.isEmpty()) return
        _gameState.value = undoStack.removeLast()
    }

    fun onNewGame() {
        undoStack.clear()
        _gameState.value = GameEngine.newGame(bestScore = _gameState.value.bestScore)
    }

    fun onKeepPlaying() {
        _gameState.value = _gameState.value.copy(hasWon = false, keepPlaying = true)
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
}