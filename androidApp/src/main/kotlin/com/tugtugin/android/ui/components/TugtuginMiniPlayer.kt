/**
 * Tugtugin Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.tugtugin.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import coil3.imageLoader
import com.tugtugin.android.ui.theme.PlayerColorExtractor
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.device_connect_picker_title
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.CrossfadeArtwork
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import org.jetbrains.compose.resources.stringResource

/** Collapsed player used by every Tugtugin screen. */
@UnstableApi
@Composable
internal fun TugtuginMiniPlayerCard(
    song: SongItem,
    isPlaying: Boolean,
    isLoading: Boolean,
    progress: () -> Float,
    nextArtworkUrl: String?,
    artworkCrossfadeProgress: () -> Float,
    active: Boolean,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onDeviceClick: () -> Unit,
    onLike: () -> Unit,
    dragOffset: State<androidx.compose.ui.geometry.Offset>,
    modifier: Modifier = Modifier,
) {
    val artworkUrl = song.previewThumbnailUrl
    val context = LocalContext.current
    var tint by remember(artworkUrl) { mutableStateOf(TugtuginColors.MiniPlayer) }
    LaunchedEffect(artworkUrl, active) {
        if (artworkUrl == null) {
            tint = TugtuginColors.MiniPlayer
        } else if (active) {
            val colors =
                runCatching {
                    PlayerColorExtractor.extractColors(context, context.imageLoader, artworkUrl, Color.Black)
                }.getOrNull()
            val base = colors?.dominant ?: colors?.gradient?.firstOrNull()
            tint = base?.let { lerp(it, Color.Black, 0.62f) } ?: TugtuginColors.MiniPlayer
        }
    }

    val isLiked = SongLikeState.isLiked(song.id)
    val playbackLabel =
        stringResource(
            when {
                isPlaying -> Res.string.pause
                else -> Res.string.play
            },
        )
    val likeLabel = stringResource(if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites)

    Box(
        modifier =
            modifier
                .height(56.dp)
                .graphicsLayer { translationX = dragOffset.value.x }
                .clip(RoundedCornerShape(8.dp))
                .background(tint)
                .testTag("mini_player_card")
                .clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 6.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CrossfadeArtwork(
                currentUrl = artworkUrl,
                nextUrl = nextArtworkUrl,
                progress = artworkCrossfadeProgress,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
                animate = active,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artists.joinToString { it.name }.ifBlank { stringResource(Res.string.unknown) },
                    color = TugtuginColors.Sub,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDeviceClick, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Devices,
                    contentDescription = stringResource(Res.string.device_connect_picker_title),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onLike, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (isLiked) MetrolistIcons.Filled.Check else MetrolistIcons.Outlined.LibraryAdd,
                    contentDescription = likeLabel,
                    tint = if (isLiked) TugtuginColors.Green else Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.size(40.dp).testTag("mini_player_play"),
            ) {
                if (isLoading) {
                    val loadingText = stringResource(Res.string.loading)
                    LoadingIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = playbackLabel,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        val fraction = progress().coerceIn(0f, 1f)
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.2f)),
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(fraction)
                    .height(2.dp)
                    .background(Color.White),
        )
    }
}
