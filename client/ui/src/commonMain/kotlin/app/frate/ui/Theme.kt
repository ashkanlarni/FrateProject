package app.frate.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FrateColors(
    val paper: Color,
    val paper2: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    val accent: Color,
)

val LightFrateColors = FrateColors(
    paper = Color(0xFFF4F1EC),
    paper2 = Color(0xFFE7E1D6),
    ink = Color(0xFF161513),
    mute = Color(0xFF6E685E),
    line = Color(0xFFD9D2C6),
    accent = Color(0xFFB8431F),
)

val DarkFrateColors = FrateColors(
    paper = Color(0xFF12110F),
    paper2 = Color(0xFF1E1C19),
    ink = Color(0xFFF4F1EC),
    mute = Color(0xFFA39E93),
    line = Color(0xFF34312C),
    accent = Color(0xFFE26A45),
)

val LocalFrateColors = staticCompositionLocalOf { LightFrateColors }

private val Sans = FontFamily.SansSerif

object FrateType {
    val name = TextStyle(fontFamily = Sans, fontSize = 22.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.4).sp, lineHeight = 26.sp)
    val title = TextStyle(fontFamily = Sans, fontSize = 32.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.8).sp, lineHeight = 36.sp)
    val body = TextStyle(fontFamily = Sans, fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp)
    val caption = TextStyle(fontFamily = Sans, fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp)
    val meta = TextStyle(fontFamily = Sans, fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
    val label = TextStyle(fontFamily = Sans, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.1.sp, lineHeight = 14.sp)
    val number = TextStyle(fontFamily = Sans, fontSize = 13.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
    val small = TextStyle(fontFamily = Sans, fontSize = 11.sp, fontWeight = FontWeight.Normal, lineHeight = 14.sp)
}

val ScreenInset = 24.dp
