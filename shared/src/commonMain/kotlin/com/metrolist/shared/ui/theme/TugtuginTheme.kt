/**
 * Tugtugin design tokens.
 *
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.figtree_bold
import com.metrolist.shared.generated.resources.figtree_extrabold
import com.metrolist.shared.generated.resources.figtree_medium
import com.metrolist.shared.generated.resources.figtree_regular
import com.metrolist.shared.generated.resources.figtree_semibold
import org.jetbrains.compose.resources.Font

/** Fixed dark palette used by every Tugtugin surface. */
object TugtuginColors {
    val Background = Color(0xFF121212)
    val Black = Color(0xFF000000)
    val Card = Color(0xFF1F1F1F)
    val CardRaised = Color(0xFF282828)
    val Chip = Color(0xFF2A2A2A)
    val Field = Color(0xFF242424)
    val Line = Color(0xFF2F2F2F)
    val Text = Color(0xFFFFFFFF)
    val Sub = Color(0xFFB3B3B3)
    val Dim = Color(0xFF7F7F7F)
    val Green = Color(0xFF1ED760)
    val Red = Color(0xFFF15E6C)
    val MiniPlayer = Color(0xFF4A1F16)
    val NavScrim = Color(0xB8000000)
    val NavBar = Color(0x33000000)
}

val TugtuginColorScheme =
    darkColorScheme(
        primary = TugtuginColors.Green,
        onPrimary = TugtuginColors.Black,
        primaryContainer = TugtuginColors.Green,
        onPrimaryContainer = TugtuginColors.Black,
        secondary = TugtuginColors.Sub,
        onSecondary = TugtuginColors.Black,
        secondaryContainer = TugtuginColors.CardRaised,
        onSecondaryContainer = TugtuginColors.Text,
        tertiary = TugtuginColors.Green,
        onTertiary = TugtuginColors.Black,
        background = TugtuginColors.Background,
        onBackground = TugtuginColors.Text,
        surface = TugtuginColors.Background,
        onSurface = TugtuginColors.Text,
        surfaceVariant = TugtuginColors.Chip,
        onSurfaceVariant = TugtuginColors.Sub,
        surfaceTint = TugtuginColors.Green,
        surfaceDim = TugtuginColors.Background,
        surfaceBright = TugtuginColors.CardRaised,
        surfaceContainerLowest = TugtuginColors.Black,
        surfaceContainerLow = TugtuginColors.Background,
        surfaceContainer = TugtuginColors.Card,
        surfaceContainerHigh = TugtuginColors.Card,
        surfaceContainerHighest = TugtuginColors.CardRaised,
        inverseSurface = TugtuginColors.Text,
        inverseOnSurface = TugtuginColors.Black,
        outline = Color(0xFF6A6A6A),
        outlineVariant = TugtuginColors.Line,
        scrim = TugtuginColors.Black,
        error = TugtuginColors.Red,
        onError = TugtuginColors.Black,
    )

val TugtuginShapes =
    Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(6.dp),
        medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp),
        extraLarge = RoundedCornerShape(16.dp),
    )

@Composable
fun TugtuginTypography(): Typography {
    val family =
        FontFamily(
            Font(Res.font.figtree_regular, FontWeight.Normal),
            Font(Res.font.figtree_medium, FontWeight.Medium),
            Font(Res.font.figtree_semibold, FontWeight.SemiBold),
            Font(Res.font.figtree_bold, FontWeight.Bold),
            Font(Res.font.figtree_extrabold, FontWeight.ExtraBold),
        )

    fun style(
        size: Int,
        weight: FontWeight,
        line: Int = (size * 1.32f).toInt(),
        letter: Float = 0f,
    ) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = letter.sp,
    )
    return remember(family) {
        Typography(
            displayLarge = style(57, FontWeight.ExtraBold, 64, -0.5f),
            displayMedium = style(45, FontWeight.ExtraBold, 52, -0.4f),
            displaySmall = style(36, FontWeight.ExtraBold, 44, -0.3f),
            headlineLarge = style(32, FontWeight.Bold, 40, -0.3f),
            headlineMedium = style(28, FontWeight.Bold, 36, -0.2f),
            headlineSmall = style(26, FontWeight.ExtraBold, 32, -0.4f),
            titleLarge = style(22, FontWeight.Bold, 28, -0.2f),
            titleMedium = style(16, FontWeight.SemiBold, 24),
            titleSmall = style(14, FontWeight.SemiBold, 20),
            bodyLarge = style(16, FontWeight.Normal, 24),
            bodyMedium = style(14, FontWeight.Normal, 20),
            bodySmall = style(12, FontWeight.Normal, 16),
            labelLarge = style(14, FontWeight.SemiBold, 20),
            labelMedium = style(12, FontWeight.Medium, 16),
            labelSmall = style(11, FontWeight.SemiBold, 16),
        )
    }
}
