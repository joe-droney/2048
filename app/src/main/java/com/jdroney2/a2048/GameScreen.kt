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
import androidx.compose.ui.draw.alpha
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

    var dragStart by remember { mutableStateOf(Offset.Zero) }
    var swipeFiredThisDrag by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(state.isGameOver) {          // re-register when gameOver changes
                detectDragGestures(
                    onDragStart = { offset ->
                        dragStart = offset
                        swipeFiredThisDrag = false
                    },
                    onDragEnd = { swipeFiredThisDrag = false },
                    onDragCancel = { swipeFiredThisDrag = false },
                    onDrag = { change, _ ->
                        change.consume()
                        // Hard block — no gestures accepted after game over
                        if (state.isGameOver) return@detectDragGestures
                        if (swipeFiredThisDrag) return@detectDragGestures

                        val delta = change.position - dragStart
                        val threshold = 36f

                        if (abs(delta.x) > threshold || abs(delta.y) > threshold) {
                            val dir = if (abs(delta.x) > abs(delta.y)) {
                                if (delta.x > 0) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (delta.y > 0) Direction.DOWN else Direction.UP
                            }
                            vm.onSwipe(dir)
                            swipeFiredThisDrag = true
                        }
                    }
                )
            }
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            LandscapeLayout(vm, state.score, state.bestScore, state.isGameOver) { boardSize ->
                GameBoardWithOverlay(
                    board = state.board,
                    boardSize = boardSize,
                    isGameOver = state.isGameOver
                )
            }
        } else {
            PortraitLayout(vm, state.score, state.bestScore, state.isGameOver) { boardSize ->
                GameBoardWithOverlay(
                    board = state.board,
                    boardSize = boardSize,
                    isGameOver = state.isGameOver
                )
            }
        }
    }
}

// ── Board with game-over dim overlay ──────────────────────────────────────────

@Composable
fun GameBoardWithOverlay(
    board: com.jdroney2.a2048.model.Board,
    boardSize: Dp,
    isGameOver: Boolean
) {
    Box(contentAlignment = Alignment.Center) {
        GameBoard(
            board = board,
            boardSize = boardSize,
            modifier = if (isGameOver) Modifier.alpha(0.4f) else Modifier
        )
        if (isGameOver) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Game Over",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF776E65)
                )
                Text(
                    text = "Tap NEW GAME to play again",
                    fontSize = 13.sp,
                    color = Color(0xFF776E65)
                )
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
    isGameOver: Boolean,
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

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ScorePill(label = "SCORE", value = score, modifier = Modifier.weight(1f))
            ScorePill(label = "BEST", value = bestScore, modifier = Modifier.weight(1f))
        }

        board(boardSize)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton(
                text = "THE END",
                filled = false,
                enabled = !isGameOver,
                onClick = { vm.onTheEnd() }
            )
            PillButton(
                text = "SETTINGS",
                filled = false,
                onClick = { /* TODO */ }
            )
            PillButton(
                text = "NEW GAME",
                filled = true,
                onClick = { vm.onNewGame() }
            )
        }
    }
}

// ── Landscape ──────────────────────────────────────────────────────────────────

@Composable
fun BoxWithConstraintsScope.LandscapeLayout(
    vm: GameViewModel,
    score: Int,
    bestScore: Int,
    isGameOver: Boolean,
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
                PillButton(
                    text = "THE END",
                    filled = false,
                    enabled = !isGameOver,
                    onClick = { vm.onTheEnd() }
                )
                PillButton(
                    text = "SETTINGS",
                    filled = false,
                    onClick = { /* TODO */ }
                )
                PillButton(
                    text = "NEW GAME",
                    filled = true,
                    onClick = { vm.onNewGame() }
                )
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
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(50)
    val alpha = if (enabled) 1f else 0.38f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(200.dp)
            .height(48.dp)
            .alpha(alpha)
            .then(
                if (filled)
                    Modifier.background(colors.buttonFilled, shape)
                else
                    Modifier
                        .background(Color.Transparent, shape)
                        .border(1.5.dp, colors.buttonOutline, shape)
            )
            .clickable(enabled = enabled, onClick = onClick)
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