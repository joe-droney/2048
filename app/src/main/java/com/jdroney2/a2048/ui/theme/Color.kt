package com.jdroney2.a2048.ui.theme

import androidx.compose.ui.graphics.Color

// ── Tile colors (same in light + dark) ───────────────────────────────────────
val BoardBackground = Color(0xFFBBADA0)
val EmptyCell       = Color(0xFFCDC1B4)
val Tile2    = Color(0xFFEEE4DA); val Tile4    = Color(0xFFEDE0C8)
val Tile8    = Color(0xFFF2B179); val Tile16   = Color(0xFFF59563)
val Tile32   = Color(0xFFF67C5F); val Tile64   = Color(0xFFF65E3B)
val Tile128  = Color(0xFFEDCF72); val Tile256  = Color(0xFFEDCC61)
val Tile512  = Color(0xFFEDC850); val Tile1024 = Color(0xFFEDC53F)
val Tile2048 = Color(0xFFEDC22E); val TileSuper = Color(0xFF3C3A32)
val TileDarkText  = Color(0xFF776E65)
val TileLightText = Color(0xFFF9F6F2)

// ── Light theme ───────────────────────────────────────────────────────────────
val LightBackground  = Color(0xFFFAF8EF)
val LightSurface     = Color(0xFFFFFFFF)
val LightTitle       = Color(0xFF2D3561)   // deep navy — matches mockup
val LightScoreBox    = Color(0xFFE8E8F0)   // soft blue-grey pill
val LightScoreText   = Color(0xFF2D3561)
val LightScoreLabel  = Color(0xFF8888AA)
val LightButtonOutline = Color(0xFFCCCCDD)
val LightButtonFilled  = Color(0xFF2D3561)

// ── Dark theme ────────────────────────────────────────────────────────────────
val DarkBackground   = Color(0xFF1A1A2E)
val DarkSurface      = Color(0xFF16213E)
val DarkTitle        = Color(0xFFF0F0FF)
val DarkScoreBox     = Color(0xFF0F3460)
val DarkScoreText    = Color(0xFFF0F0FF)
val DarkScoreLabel   = Color(0xFF8888BB)
val DarkButtonOutline  = Color(0xFF334466)
val DarkButtonFilled   = Color(0xFF0F3460)

fun tileBackground(value: Int): Color = when (value) {
    2 -> Tile2; 4 -> Tile4; 8 -> Tile8; 16 -> Tile16
    32 -> Tile32; 64 -> Tile64; 128 -> Tile128; 256 -> Tile256
    512 -> Tile512; 1024 -> Tile1024; 2048 -> Tile2048
    else -> TileSuper
}

fun tileTextColor(value: Int): Color =
    if (value <= 4) TileDarkText else TileLightText