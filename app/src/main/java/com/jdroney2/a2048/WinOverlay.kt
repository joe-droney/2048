package com.jdroney2.a2048.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdroney2.a2048.R
import kotlinx.coroutines.launch

@Composable
fun WinOverlay(
    score: Int,
    onKeepPlaying: () -> Unit,
    onNewGame: () -> Unit
) {
    val overlayAlpha   = remember { Animatable(0f) }
    val trophyScale    = remember { Animatable(0.3f) }
    val trophyOffsetY  = remember { Animatable(200f) }
    val trophyRotation = remember { Animatable(-15f) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val textScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.07f,
        animationSpec = infiniteRepeatable(
            animation  = tween(700, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "textPulse"
    )

    LaunchedEffect(Unit) {
        launch {
            overlayAlpha.animateTo(1f, tween(350, easing = LinearEasing))
        }
        launch {
            trophyScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
        }
        launch {
            trophyOffsetY.animateTo(0f, tween(550, easing = EaseOutQuart))
        }
        launch {
            trophyRotation.animateTo(0f, tween(600, easing = EaseOutBack))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF5EDC22E), Color(0xF5C8960A))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            Row(
                modifier = Modifier.padding(32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Trophy — Left side in landscape
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(trophyScale.value)
                        .offset(y = trophyOffsetY.value.dp)
                        .rotate(trophyRotation.value)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.goldtrophy),
                        contentDescription = "Trophy",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.you_win_title),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.scale(textScale)
                    )

                    Text(
                        text = stringResource(R.string.score_display, score),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.88f)
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WinButton(stringResource(R.string.keep_playing_button), filled = false, width = 180, onClick = onKeepPlaying)
                        WinButton(stringResource(R.string.new_game_button),     filled = true,  width = 180, onClick = onNewGame)
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .scale(trophyScale.value)
                        .offset(y = trophyOffsetY.value.dp)
                        .rotate(trophyRotation.value)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.goldtrophy),
                        contentDescription = "Trophy",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.you_win_title),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.scale(textScale)
                )

                Text(
                    text = stringResource(R.string.score_display, score),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                WinButton(stringResource(R.string.keep_playing_button), filled = false, onClick = onKeepPlaying)
                WinButton(stringResource(R.string.new_game_button),     filled = true,  onClick = onNewGame)
            }
        }
    }
}

@Composable
fun WinButton(text: String, filled: Boolean, width: Int = 220, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(width.dp)
            .height(50.dp)
            .background(
                if (filled) Color.White else Color.White.copy(alpha = 0.22f),
                shape
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.5.sp,
            color = if (filled) Color(0xFFB8860B) else Color.White
        )
    }
}
