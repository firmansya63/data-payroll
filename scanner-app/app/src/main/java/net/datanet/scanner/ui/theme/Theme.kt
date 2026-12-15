package net.datanet.scanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Brand = Color(0xFF2563EB)
private val Bg = Color(0xFFEFF6FF)
private val Emerald = Color(0xFF059669)
private val Amber = Color(0xFFD97706)
private val Rose = Color(0xFFE11D48)

val SuccessGreen = Emerald
val WarningAmber = Amber
val ErrorRed = Rose
val BrandBlue = Brand
val SurfaceWhite = Color(0xFFFFFFFF)
val MutedText = Color(0xFF64748B)
val BodyText = Color(0xFF0F172A)

private val Colors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    secondary = Emerald,
    background = Bg,
    surface = SurfaceWhite,
    onSurface = BodyText,
    error = Rose,
)

@Composable
fun DatanetScannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        content = content
    )
}
