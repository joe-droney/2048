package com.jdroney2.a2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jdroney2.a2048.model.Direction
import com.jdroney2.a2048.ui.theme.LocalAppColors
import com.jdroney2.a2048.viewmodel.GameViewModel
import kotlin.math.abs

@Composable
fun GameScreen(vm: GameViewModel = viewModel()) {
    val state by vm.gameState.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current

    // One swipe per finger-down/up. Once a direction fires, ignore rest of drag.
    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var swipeFiredThisDrag by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        dragStart = offset
                        swipeFiredThisDrag = false      // reset for new finger-down
                    },
                    onDragEnd = { swipeFiredThisDrag = false },
                    onDragCancel = { swipeFiredThisDrag = false },
                    onDrag = { change, _ ->
                        change.consume()
                        if (swipeFiredThisDrag) return@detectDragGestures  // already fired

                        val delta = change.position - dragStart
                        val threshold = 36f

                        if (abs(delta.x) > threshold || abs(delta.y) > threshold) {
                            val dir = if (abs(delta.x) > abs(delta.y)) {
                                if (delta.x > 0) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (delta.y > 0) Direction.DOWN else Direction.UP
                            }
                            vm.onSwipe(dir)
                            swipeFiredThisDrag = true   // lock until finger lifts
                        }
                    }
                )
            }
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            LandscapeLayout(vm, state.score, state.bestScore) { boardSize ->
                GameBoard(board = state.board, boardSize = boardSize)
            }
        } else {
            PortraitLayout(vm, state.score, state.bestScore) { boardSize ->
                GameBoard(board = state.board, boardSize = boardSize)
            }
        }
    }
}

// ── Portrait ───────────────────────────────────────────────────────────────────

@Composable
fun BoxWithConstraintsScope.PortraitLayout(
    vm: GameViewModel,
    score: Int,
    bestScore: Int,
    board: @Composable (Dp) -> Unit
) {
    val colors = LocalAppColors.current
    val boardSize = maxWidth - 48.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Title
        Text(
            text = "2048",
            fontSize = 72.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 52.dp)
        )

        // Score + Best
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ScorePill(label = "SCORE", value = score, modifier = Modifier.weight(1f))
            ScorePill(label = "BEST", value = bestScore, modifier = Modifier.weight(1f))
        }

        // Board
        board(boardSize)

        // Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton(text = "THE END", filled = false, onClick = { /* TODO */ })
            PillButton(text = "SETTINGS", filled = false, onClick = { /* TODO */ })
            PillButton(text = "NEW GAME", filled = true, onClick = { vm.onNewGame() })
        }
    }
}

// ── Landscape ──────────────────────────────────────────────────────────────────

@Composable
fun BoxWithConstraintsScope.LandscapeLayout(
    vm: GameViewModel,
    score: Int,
    bestScore: Int,
    board: @Composable (Dp) -> Unit
) {
    val colors = LocalAppColors.current
    val boardSize = (maxHeight - 32.dp).coerceAtMost(maxWidth * 0.5f)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        board(boardSize)

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "2048",
                fontSize = 46.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.title,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ScorePill(label = "SCORE", value = score, modifier = Modifier.weight(1f))
                ScorePill(label = "BEST", value = bestScore, modifier = Modifier.weight(1f))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                PillButton(text = "THE END", filled = false, onClick = { /* TODO */ })
                PillButton(text = "SETTINGS", filled = false, onClick = { /* TODO */ })
                PillButton(text = "NEW GAME", filled = true, onClick = { vm.onNewGame() })
            }
        }
    }
}

// ── Score pill ─────────────────────────────────────────────────────────────────

@Composable
fun ScorePill(label: String, value: Int, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .background(colors.scoreBox, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = colors.scoreLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
        Text(
            text = value.toString(),
            color = colors.scoreText,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// ── Pill button ────────────────────────────────────────────────────────────────

@Composable
fun PillButton(
    text: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(50)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(200.dp)
            .height(48.dp)
            .then(
                if (filled)
                    Modifier.background(colors.buttonFilled, shape)
                else
                    Modifier
                        .background(Color.Transparent, shape)
                        .border(1.5.dp, colors.buttonOutline, shape)
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            color = if (filled) colors.buttonFilledText else colors.scoreText
        )
    }
}