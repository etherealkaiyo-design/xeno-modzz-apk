package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.GuildGloryResponse
import com.example.ui.components.XenoCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ConsoleWellBg
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.AccountUiModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsGenerateDialog(
    initialServer: String,
    onDismiss: () -> Unit,
    onCreate: (server: String, count: Int, fastMode: Boolean) -> Unit
) {
    var server by remember { mutableStateOf(initialServer) }
    var count by remember { mutableIntStateOf(4) }
    var fastMode by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = SilverText,
        textContentColor = SlateSecondary,
        title = { Text("Generate Accounts", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Region Server", style = MaterialTheme.typography.labelMedium.copy(color = SilverText))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BOT_SERVERS.forEach { srv ->
                        val active = server == srv
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { server = srv },
                            shape = RoundedCornerShape(50),
                            color = if (active) LavenderAccent else ConsoleWellBg,
                            border = BorderStroke(1.dp, if (active) LavenderAccent else CardBorder)
                        ) {
                            Text(
                                text = srv,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) ObsidianBg else SlateSecondary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Account Count: $count", style = MaterialTheme.typography.labelMedium.copy(color = SilverText))
                    Row {
                        IconButton(onClick = { count = (count - 1).coerceAtLeast(1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = SilverText)
                        }
                        IconButton(onClick = { count = (count + 1).coerceAtMost(25) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = SilverText)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (fastMode) "Fast Mode (Turbo)" else "Normal Mode",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverText)
                    )
                    Switch(
                        checked = fastMode,
                        onCheckedChange = { fastMode = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = LavenderAccent)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(server, count, fastMode)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg)
            ) {
                Text("Generate", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateSecondary) }
        }
    )
}

@Composable
fun AccountsJoinGuildDialog(
    accounts: List<AccountUiModel>,
    onDismiss: () -> Unit,
    onJoin: (guildId: String, uids: List<String>) -> Unit
) {
    var guildId by remember { mutableStateOf("") }
    val selectedUids = remember {
        mutableStateListOf<String>().apply {
            addAll(accounts.filter { it.isSelected }.map { it.uid }.ifEmpty { accounts.take(4).map { it.uid } })
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = SilverText,
        textContentColor = SlateSecondary,
        title = { Text("Guild Join", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = guildId,
                    onValueChange = { guildId = it },
                    label = { Text("Guild ID") },
                    placeholder = { Text("3048291042") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = SilverText,
                        unfocusedTextColor = SilverText,
                        focusedContainerColor = ConsoleWellBg,
                        unfocusedContainerColor = ConsoleWellBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Accounts (${selectedUids.size} selected)",
                    style = MaterialTheme.typography.labelMedium.copy(color = SilverText)
                )
                LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                    items(accounts, key = { it.uid }) { acc ->
                        val checked = acc.uid in selectedUids
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedUids.remove(acc.uid) else selectedUids.add(acc.uid)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) selectedUids.remove(acc.uid) else selectedUids.add(acc.uid)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = LavenderAccent, checkmarkColor = ObsidianBg)
                            )
                            Column {
                                Text(acc.nickname, style = MaterialTheme.typography.bodySmall.copy(color = SilverText))
                                Text(
                                    "UID: ${acc.uid} • ${acc.server}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = SlateSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onJoin(guildId, selectedUids.toList())
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg)
            ) {
                Text("Join Guild", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateSecondary) }
        }
    )
}

@Composable
fun AccountsGuildGloryDialog(
    isLoading: Boolean,
    stats: GuildGloryResponse?,
    onCheckGlory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var guildId by remember { mutableStateOf(stats?.guildId ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = SilverText,
        textContentColor = SlateSecondary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = LavenderAccent)
                Spacer(Modifier.width(8.dp))
                Text("Guild Glory", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = guildId,
                    onValueChange = { guildId = it },
                    label = { Text("Enter Guild ID") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = SilverText,
                        unfocusedTextColor = SilverText,
                        focusedContainerColor = ConsoleWellBg,
                        unfocusedContainerColor = ConsoleWellBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LavenderAccent, modifier = Modifier.size(26.dp))
                    }
                } else if (stats != null) {
                    XenoCard(backgroundColor = ConsoleWellBg, cornerRadius = 12.dp) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(stats.guildName, style = MaterialTheme.typography.titleSmall.copy(color = SilverText))
                            Text(
                                "ID: ${stats.guildId} • Region: ${stats.region}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                            )
                            Text(
                                "Level ${stats.level} • Members ${stats.membersCount}/${stats.maxMembers}",
                                style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary)
                            )
                            Text(
                                "Total Glory: ${stats.gloryPoints}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = EmeraldOnline,
                                    fontFamily = JetBrainsMonoFontFamily
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCheckGlory(guildId) },
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg)
            ) {
                Text("Check Glory", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = SlateSecondary) }
        }
    )
}
