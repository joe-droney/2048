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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jdroney2.a2048.R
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
    var showSettings by remember { mutableStateOf(false) }

    // Outer Box: game UI + win overlay as siblings
    Box(modifier = Modifier.fillMaxSize()) {

        // ── Game UI layer ─────────────────────────────────────────────────────
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .pointerInput(state.isGameOver, state.hasWon) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragStart = offset
                            swipeFiredThisDrag = false
                        },
                        onDragEnd   = { swipeFiredThisDrag = false },
                        onDragCancel = { swipeFiredThisDrag = false },
                        onDrag = { change, _ ->
                            change.consume()
                            if (state.isGameOver) return@detectDragGestures
                            if (state.hasWon)     return@detectDragGestures
                            if (swipeFiredThisDrag) return@detectDragGestures

                            val delta = change.position - dragStart
                            if (abs(delta.x) > 36f || abs(delta.y) > 36f) {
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
            if (maxWidth > maxHeight) {
                LandscapeLayout(vm, state.score, state.bestScore, state.isGameOver, { showSettings = true }) { size ->
                    GameBoardWithOverlay(state.board, size, state.isGameOver)
                }
            } else {
                PortraitLayout(vm, state.score, state.bestScore, state.isGameOver, { showSettings = true }) { size ->
                    GameBoardWithOverlay(state.board, size, state.isGameOver)
                }
            }
        }

        // ── Win overlay layer — renders on top when hasWon ────────────────────
        if (state.hasWon) {
            WinOverlay(
                score        = state.score,
                onKeepPlaying = { vm.onKeepPlaying() },
                onNewGame    = { vm.onNewGame() }
            )
        }

        // ── Settings overlay layer ────────────────────────────────────────────
        if (showSettings) {
            SettingsOverlay(onDismiss = { showSettings = false })
        }
    }
}

// ── Board + game-over dim ─────────────────────────────────────────────────────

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
            modifier = if (isGameOver) Modifier.alpha(0.45f) else Modifier
        )
        if (isGameOver) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    stringResource(R.string.game_over_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF776E65)
                )
                Text(
                    stringResource(R.string.game_over_subtitle),
                    fontSize = 13.sp,
                    color = Color(0xFF776E65)
                )
            }
        }
    }
}

// ── Portrait ──────────────────────────────────────────────────────────────────

@Composable
fun BoxWithConstraintsScope.PortraitLayout(
    vm: GameViewModel,
    score: Int,
    bestScore: Int,
    isGameOver: Boolean,
    onSettingsClick: () -> Unit,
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
            text = formatNumber(2048),
            fontSize = 72.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 52.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ScorePill(stringResource(R.string.score_label), score, Modifier.weight(1f))
            ScorePill(stringResource(R.string.best_score_label),  bestScore, Modifier.weight(1f))
        }

        board(boardSize)

        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton(stringResource(R.string.the_end_button),  filled = false, enabled = !isGameOver) { vm.onTheEnd() }
            PillButton(stringResource(R.string.settings_button), filled = false, onClick = onSettingsClick)
            PillButton(stringResource(R.string.new_game_button), filled = true)  { vm.onNewGame() }
        }
    }
}

// ── Landscape ─────────────────────────────────────────────────────────────────

@Composable
fun BoxWithConstraintsScope.LandscapeLayout(
    vm: GameViewModel,
    score: Int,
    bestScore: Int,
    isGameOver: Boolean,
    onSettingsClick: () -> Unit,
    board: @Composable (Dp) -> Unit
) {
    val colors = LocalAppColors.current
    val boardSize = (maxHeight - 32.dp).coerceAtMost(maxWidth * 0.5f)

    Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        board(boardSize)

        Column(
            modifier = Modifier.fillMaxHeight().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                formatNumber(2048), fontSize = 46.sp, fontWeight = FontWeight.ExtraBold,
                color = colors.title, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ScorePill(stringResource(R.string.score_label), score, Modifier.weight(1f))
                ScorePill(stringResource(R.string.best_score_label),  bestScore, Modifier.weight(1f))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                PillButton(stringResource(R.string.the_end_button),  filled = false, enabled = !isGameOver) { vm.onTheEnd() }
                PillButton(stringResource(R.string.settings_button), filled = false, onClick = onSettingsClick)
                PillButton(stringResource(R.string.new_game_button), filled = true)  { vm.onNewGame() }
            }
        }
    }
}

// ── Score pill ────────────────────────────────────────────────────────────────

@Composable
fun ScorePill(label: String, value: Int, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .background(colors.scoreBox, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = colors.scoreLabel, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        Text(
            text = formatNumber(value),
            color = colors.scoreText, fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// ── Pill button ───────────────────────────────────────────────────────────────

@Composable
fun PillButton(
    text: String,
    filled: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val shape  = RoundedCornerShape(50)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(200.dp)
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .then(
                if (filled) Modifier.background(colors.buttonFilled, shape)
                else Modifier.background(Color.Transparent, shape)
                    .border(1.5.dp, colors.buttonOutline, shape)
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Text(
            text = text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            color = if (filled) colors.buttonFilledText else colors.scoreText
        )
    }
}
