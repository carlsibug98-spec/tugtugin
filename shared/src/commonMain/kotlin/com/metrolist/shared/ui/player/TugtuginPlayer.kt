/**
 * Tugtugin Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.device_connect_picker_title
import com.metrolist.shared.generated.resources.lyrics_preview
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.playing_from
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.queue
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.show_lyrics
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.song_downloaded
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TugtuginPlayerHeader(
    playingFrom: String?,
    onClose: () -> Unit,
    onShowMenu: () -> Unit,
    modifier: Modifier = Modifier,
    useBackIcon: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector =
                    if (useBackIcon) {
                        MetrolistIcons.AutoMirrored.Filled.ArrowBack
                    } else {
                        MetrolistIcons.Outlined.KeyboardArrowDown
                    },
                contentDescription = stringResource(if (useBackIcon) Res.string.back else Res.string.collapse),
                tint = TugtuginColors.Text,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.playing_from),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = TugtuginColors.Sub,
                maxLines = 1,
            )
            if (!playingFrom.isNullOrBlank()) {
                Text(
                    text = playingFrom,
                    style =
                        MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    color = TugtuginColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onShowMenu, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = MetrolistIcons.Filled.MoreHoriz,
                contentDescription = stringResource(Res.string.more_options),
                tint = TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
internal fun TugtuginPlayerActions(
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onAddToPlaylist: () -> Unit,
    modifier: Modifier = Modifier,
    downloadProgress: Float? = null,
    isDownloaded: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconButton(onClick = onDownloadClick, modifier = Modifier.size(40.dp)) {
            when {
                downloadProgress != null -> {
                    CircularProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        color = TugtuginColors.Green,
                        trackColor = TugtuginColors.Dim.copy(alpha = 0.4f),
                        modifier = Modifier.size(26.dp),
                    )
                }

                isDownloaded -> {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Download,
                        contentDescription = stringResource(Res.string.song_downloaded),
                        tint = TugtuginColors.Green,
                        modifier = Modifier.size(22.dp),
                    )
                }

                else -> {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Download,
                        contentDescription = stringResource(Res.string.action_download),
                        tint = TugtuginColors.Text,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        IconButton(onClick = onAddToPlaylist, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = MetrolistIcons.Filled.AddCircle,
                contentDescription = stringResource(Res.string.add_to_playlist),
                tint = TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
        IconButton(onClick = onLikeClick, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                contentDescription =
                    stringResource(if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                tint = if (isLiked) TugtuginColors.Green else TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
internal fun TugtuginPlayerControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    isShuffleOn: Boolean,
    isSleepTimerActive: Boolean,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onSleepTimer: () -> Unit,
    modifier: Modifier = Modifier,
    minimalLyricsMode: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (minimalLyricsMode) Arrangement.Center else Arrangement.SpaceBetween,
    ) {
        if (!minimalLyricsMode) {
            TugtuginPlayerSideButton(
                icon = MetrolistIcons.Outlined.Shuffle,
                contentDescription = stringResource(Res.string.shuffle),
                active = isShuffleOn,
                mutedWhenInactive = true,
                onClick = onToggleShuffle,
            )
            TugtuginPlayerSideButton(
                icon = MetrolistIcons.Rounded.SkipPrevious,
                contentDescription = stringResource(Res.string.previous),
                onClick = onPrevious,
            )
        }
        Box(
            modifier =
                Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onTogglePlay),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                LoadingIndicator(modifier = Modifier.size(26.dp), color = Color.Black)
            } else {
                Icon(
                    imageVector = if (isPlaying) MetrolistIcons.Filled.Pause else MetrolistIcons.Filled.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        if (!minimalLyricsMode) {
            TugtuginPlayerSideButton(
                icon = MetrolistIcons.Rounded.SkipNext,
                contentDescription = stringResource(Res.string.next),
                onClick = onNext,
            )
            TugtuginPlayerSideButton(
                icon = MetrolistIcons.Outlined.Timer,
                contentDescription = stringResource(Res.string.sleep_timer),
                active = isSleepTimerActive,
                onClick = onSleepTimer,
            )
        }
    }
}

@Composable
private fun TugtuginPlayerSideButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    mutedWhenInactive: Boolean = false,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint =
                when {
                    active -> TugtuginColors.Green
                    mutedWhenInactive -> TugtuginColors.Sub
                    else -> TugtuginColors.Text
                },
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
internal fun TugtuginPlayerBottomRow(
    onDeviceClick: () -> Unit,
    onShareClick: () -> Unit,
    onQueueClick: () -> Unit,
    navigationBarBottomPadding: Dp,
    modifier: Modifier = Modifier,
    isDeviceConnected: Boolean = false,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(bottom = navigationBarBottomPadding)
                .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDeviceClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = MetrolistIcons.Outlined.Devices,
                contentDescription = stringResource(Res.string.device_connect_picker_title),
                tint = if (isDeviceConnected) TugtuginColors.Green else TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
        Box(Modifier.weight(1f))
        IconButton(onClick = onShareClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = MetrolistIcons.Outlined.Share,
                contentDescription = stringResource(Res.string.share),
                tint = TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
        IconButton(onClick = onQueueClick, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                contentDescription = stringResource(Res.string.queue),
                tint = TugtuginColors.Text,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
internal fun TugtuginLyricsPreview(
    lyrics: List<LyricsEntry>,
    currentPosition: StateFlow<Long>,
    onShowLyrics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val position by currentPosition.collectAsState()
    val activeIndex = lyrics.indexOfLast { it.time <= position }.coerceAtLeast(0)
    val lines =
        listOfNotNull(lyrics.getOrNull(activeIndex), lyrics.getOrNull(activeIndex + 1))
            .map { it.text }
            .filter { it.isNotBlank() }
    if (lines.isEmpty()) return

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .clickable(onClick = onShowLyrics)
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(Res.string.lyrics_preview),
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
            color = TugtuginColors.Text,
        )
        lines.forEachIndexed { index, line ->
            Text(
                text = line,
                style =
                    MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                color = TugtuginColors.Text.copy(alpha = if (index == 0) 0.92f else 0.6f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = stringResource(Res.string.show_lyrics),
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            color = TugtuginColors.Black,
            modifier =
                Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable(onClick = onShowLyrics)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
