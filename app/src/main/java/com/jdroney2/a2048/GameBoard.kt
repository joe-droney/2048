package com.jdroney2.a2048.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdroney2.a2048.model.Board
import com.jdroney2.a2048.ui.theme.*
import java.util.Locale

@Composable
fun GameBoard(board: Board, boardSize: Dp, modifier: Modifier = Modifier) {
    val gap = 8.dp
    val cellSize = (boardSize - gap * 5) / 4

    Box(
        modifier = modifier
            .size(boardSize)
            .clip(RoundedCornerShape(6.dp))
            .background(BoardBackground)
            .padding(gap)
    ) {
        // Empty cell grid
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            repeat(4) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmptyCell)
                        )
                    }
                }
            }
        }

        // Tile layer
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            board.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { tile ->
                        if (tile == null) {
                            Spacer(modifier = Modifier.size(cellSize))
                        } else {
                            TileCell(value = tile.value, size = cellSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TileCell(value: Int, size: Dp) {
    val layoutDirection = LocalLayoutDirection.current
    val locale = if (layoutDirection == LayoutDirection.Rtl) Locale("ar") else Locale.getDefault()
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(4.dp))
            .background(tileBackground(value))
    ) {
        val fontSize = when {
            value < 100   -> 28.sp
            value < 1000  -> 22.sp
            value < 10000 -> 18.sp
            else          -> 14.sp
        }
        Text(
            text = String.format(locale, "%d", value),
            color = tileTextColor(value),
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
