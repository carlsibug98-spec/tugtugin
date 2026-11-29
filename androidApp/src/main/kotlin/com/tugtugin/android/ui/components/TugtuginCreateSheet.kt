/**
 * Tugtugin Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.tugtugin.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.tugtugin.android.ui.screens.PlaylistNameDialog
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.create
import com.metrolist.shared.generated.resources.create_playlist
import com.metrolist.shared.generated.resources.create_playlist_subtitle
import com.metrolist.shared.generated.resources.import_playlist
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import org.jetbrains.compose.resources.stringResource

/** Bottom sheet opened from the Create tab, followed by the playlist name dialog. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugtuginCreateSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onImportPlaylist: (() -> Unit)? = null,
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState()

    if (visible && !showNameDialog) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            containerColor = TugtuginColors.CardRaised,
            contentColor = TugtuginColors.Text,
            dragHandle = { BottomSheetDefaults.DragHandle(color = TugtuginColors.Dim) },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.create),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { showNameDialog = true }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(TugtuginColors.Chip),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                            contentDescription = null,
                            tint = TugtuginColors.Text,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(Res.string.playlist),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(Res.string.create_playlist_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TugtuginColors.Sub,
                        )
                    }
                }
                if (onImportPlaylist != null) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onImportPlaylist()
                                }.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TugtuginColors.Chip),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Outlined.LibraryAdd,
                                contentDescription = null,
                                tint = TugtuginColors.Text,
                            )
                        }
                        Text(
                            text = stringResource(Res.string.import_playlist),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        PlaylistNameDialog(
            title = stringResource(Res.string.create_playlist),
            confirmLabel = stringResource(Res.string.create_playlist),
            value = playlistName,
            onValueChange = { playlistName = it },
            onDismiss = {
                showNameDialog = false
                playlistName = ""
                onDismiss()
            },
        ) {
            val name = playlistName
            showNameDialog = false
            playlistName = ""
            onCreatePlaylist(name)
            onDismiss()
        }
    }
}
