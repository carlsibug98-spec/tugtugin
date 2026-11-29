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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.edit_name
import com.metrolist.shared.generated.resources.listening_stats
import com.metrolist.shared.generated.resources.profile
import com.metrolist.shared.generated.resources.recents
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.generated.resources.settings_and_privacy
import com.metrolist.shared.generated.resources.your_name
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.TugtuginColors
import org.jetbrains.compose.resources.stringResource

private val AvatarBrush = Brush.linearGradient(listOf(Color(0xFFFFB36B), Color(0xFFD6553A)))

/** Circular profile badge shown in the Home header. */
@Composable
fun TugtuginAvatar(
    accountName: String,
    size: Dp,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val initial =
        accountName
            .trim()
            .firstOrNull()
            ?.uppercaseChar()
            ?.toString()
    Box(
        modifier = modifier.size(size).background(AvatarBrush, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            Text(
                text = initial,
                color = Color.Black,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
            )
        } else {
            Icon(
                imageVector = MetrolistIcons.Outlined.Person,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(size * 0.6f),
            )
        }
    }
}

/** Left drawer opened by the Home avatar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugtuginProfileDrawerHost(
    open: Boolean,
    onClose: () -> Unit,
    accountName: String,
    onOpenStatistics: () -> Unit,
    onOpenRecents: () -> Unit,
    onOpenSettings: () -> Unit,
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(accountName) }
    LaunchedEffect(open) {
        if (open) drawerState.open() else drawerState.close()
    }
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = TugtuginColors.Background,
                drawerContentColor = TugtuginColors.Text,
                modifier = Modifier.fillMaxWidth(0.88f),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(TugtuginColors.CardRaised)
                                .clickable {
                                    draftName = accountName
                                    showNameDialog = true
                                }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        TugtuginAvatar(
                            accountName = accountName,
                            size = 50.dp,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = accountName.ifBlank { stringResource(Res.string.profile) },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    DrawerItem(
                        icon = MetrolistIcons.Outlined.Edit,
                        label = stringResource(Res.string.edit_name),
                        onClick = {
                            draftName = accountName
                            showNameDialog = true
                        },
                    )
                    DrawerItem(
                        icon = MetrolistIcons.Outlined.SsidChart,
                        label = stringResource(Res.string.listening_stats),
                        onClick = {
                            onClose()
                            onOpenStatistics()
                        },
                    )
                    DrawerItem(
                        icon = MetrolistIcons.Outlined.History,
                        label = stringResource(Res.string.recents),
                        onClick = {
                            onClose()
                            onOpenRecents()
                        },
                    )
                    DrawerItem(
                        icon = MetrolistIcons.Outlined.Settings,
                        label = stringResource(Res.string.settings_and_privacy),
                        onClick = {
                            onClose()
                            onOpenSettings()
                        },
                    )
                }
            }
        },
        content = content,
    )
    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(stringResource(Res.string.edit_name)) },
            text = {
                TextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text(stringResource(Res.string.your_name)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        Settings.shared.localProfileName = draftName.trim()
                        showNameDialog = false
                    },
                ) {
                    Text(stringResource(Res.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TugtuginColors.Text,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TugtuginColors.Text,
        )
    }
}
