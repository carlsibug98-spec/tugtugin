/**
 * Tugtugin Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/** Cover-derived wash used at the top of release and playlist pages. */
@Composable
fun rememberTugtuginReleaseBrush(artworkUrl: String?): Brush {
    val seed = rememberArtworkSeedColor(artworkUrl)
    return remember(seed) {
        val tint = seed ?: TugtuginColors.CardRaised
        Brush.verticalGradient(
            0f to tint,
            0.24f to lerp(tint, TugtuginColors.Background, 0.48f),
            0.46f to lerp(tint, TugtuginColors.Background, 0.78f),
            0.62f to lerp(tint, TugtuginColors.Background, 0.94f),
            0.72f to TugtuginColors.Background,
            1f to TugtuginColors.Background,
        )
    }
}

@Composable
fun TugtuginReleaseBackground(
    artworkUrl: String?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(660.dp)
            .background(rememberTugtuginReleaseBrush(artworkUrl)),
    )
}
