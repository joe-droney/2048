package com.jdroney2.a2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.ui.theme.*
import com.jdroney2.a2048.viewmodel.GameViewModel
import kotlin.math.abs

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val state by vm.gameState.collectAsStateWithLifecycle()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val boardSize = screenWidth - 32.dp

    // Swipe detection
    var dragStart by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 16.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { dragStart = it },
                    onDragEnd = {},
                    onDragCancel = {},
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val total = change.position - dragStart
                        if (abs(total.x) > 40 || abs(total.y) > 40) {
                            val dir = if (abs(total.x) > abs(total.y)) {
                                if (total.x > 0) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (total.y > 0) Direction.DOWN else Direction.UP
                            }
                            vm.onSwipe(dir)
                            dragStart = change.position
                        }
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))

        // ── Header ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2048",
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TitleColor
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ScoreBox(label = "SCORE", value = state.score)
                ScoreBox(label = "BEST", value = state.bestScore)
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Action buttons ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            GameButton(
                text = "Undo",
                enabled = vm.canUndo(),
                onClick = { vm.onUndo() }
            )
            GameButton(
                text = "New Game",
                onClick = { vm.onNewGame() }
            )
        }

        Spacer(Modifier.height(16.dp))

        // ── Board ──
        GameBoard(board = state.board, boardSize = boardSize)

        // ── Overlays ──
        if (state.isGameOver) {
            Spacer(Modifier.height(32.dp))
            OverlayMessage(
                title = "Game Over!",
                subtitle = "Final score: ${state.score}",
                buttonText = "Try Again",
                onClick = { vm.onNewGame() }
            )
        }

        if (state.hasWon) {
            Spacer(Modifier.height(32.dp))
            OverlayMessage(
                title = "You Win! 🎉",
                subtitle = "Score: ${state.score}",
                buttonText = "Keep Playing",
                secondaryButtonText = "New Game",
                onClick = { vm.onKeepPlaying() },
                onSecondaryClick = { vm.onNewGame() }
            )
        }
    }
}

@Composable
fun ScoreBox(label: String, value: Int) {
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 70.dp)
            .background(ScoreBox, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = Color(0xFFEEE4DA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(value.toString(), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun GameButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ScoreBox),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun OverlayMessage(
    title: String,
    subtitle: String,
    buttonText: String,
    secondaryButtonText: String? = null,
    onClick: () -> Unit,
    onSecondaryClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground.copy(alpha = 0.95f), RoundedCornerShape(8.dp))
            .padding(24.dp)
    ) {
        Text(title, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = TitleColor)
        Text(subtitle, fontSize = 18.sp, color = TitleColor)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameButton(text = buttonText, onClick = onClick)
            if (secondaryButtonText != null && onSecondaryClick != null) {
                GameButton(text = secondaryButtonText, onClick = onSecondaryClick)
            }
        }
    }
}