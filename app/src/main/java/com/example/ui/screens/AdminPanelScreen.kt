package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.AdminUserDto
import com.example.network.SupportTicketDto
import com.example.ui.components.XenoCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ConsoleWellBg
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.XenoUiState

private enum class AdminSubTab(val label: String) {
    USERS("Users"),
    KEYS("Gen Keys"),
    TICKETS("Tickets")
}

@Composable
fun AdminPanelScreen(
    state: XenoUiState,
    onBackClick: () -> Unit,
    onSearchUsers: (String) -> Unit,
    onUserAction: (userId: String, action: String, days: Int?) -> Unit,
    onGenerateKeys: (days: Int, count: Int) -> Unit,
    onReplySupportTicket: (ticketId: String, reply: String) -> Unit,
    onRefreshAll: () -> Unit,
    onCopiedToast: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(AdminSubTab.USERS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SilverText)
            }
            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = LavenderAccent)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "All-in-One Admin Control",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = SilverText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRefreshAll, modifier = Modifier.testTag("admin_refresh_button")) {
                if (state.isAdminLoading) {
                    CircularProgressIndicator(color = LavenderAccent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Admin Data", tint = LavenderAccent)
                }
            }
        }

        // Sub-Tab Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminSubTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { activeTab = tab }
                        .testTag("admin_tab_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) LavenderAccent else CardSurface,
                    border = BorderStroke(1.dp, if (selected) LavenderAccent else CardBorder)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (tab == AdminSubTab.TICKETS && state.adminSupportTickets.isNotEmpty()) {
                                "${tab.label} (${state.adminSupportTickets.size})"
                            } else {
                                tab.label
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) ObsidianBg else SlateSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when (activeTab) {
            AdminSubTab.USERS -> AdminUsersSection(
                state = state,
                onSearchUsers = onSearchUsers,
                onUserAction = onUserAction
            )
            AdminSubTab.KEYS -> AdminGenerateKeysSection(
                state = state,
                onGenerateKeys = onGenerateKeys,
                onCopiedToast = onCopiedToast
            )
            AdminSubTab.TICKETS -> AdminSupportTicketsSection(
                tickets = state.adminSupportTickets,
                onReplyTicket = onReplySupportTicket
            )
        }
    }
}

@Composable
private fun AdminUsersSection(
    state: XenoUiState,
    onSearchUsers: (String) -> Unit,
    onUserAction: (String, String, Int?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        XenoCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = SlateSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.adminUserQuery.isEmpty()) {
                        Text(
                            text = "Search Name, ID, or Key...",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                        )
                    }
                    BasicTextField(
                        value = state.adminUserQuery,
                        onValueChange = onSearchUsers,
                        singleLine = true,
                        cursorBrush = SolidColor(LavenderAccent),
                        textStyle = TextStyle(color = SilverText, fontSize = 13.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_user_search_input")
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (state.adminUsers.isEmpty() && !state.isAdminLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No customers matched your search.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = SlateSecondary)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(state.adminUsers, key = { it.userId }) { user ->
                    AdminUserCard(
                        user = user,
                        onAction = { action, days -> onUserAction(user.userId, action, days) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminUserCard(
    user: AdminUserDto,
    onAction: (action: String, days: Int?) -> Unit
) {
    val warningColor = when {
        user.tamperWarnings >= 3 -> CrimsonStop
        user.tamperWarnings > 0 -> AmberWarning
        else -> EmeraldOnline
    }
    val statusText = when {
        user.isBlocked -> "BLOCKED"
        user.isRevoked -> "REVOKED"
        else -> user.keyExpiry
    }
    val statusColor = if (user.isBlocked || user.isRevoked) CrimsonStop else EmeraldOnline

    XenoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = SilverText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "ID: ${user.userId}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = SlateSecondary
                        )
                    )
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text(
                text = "Key: ${user.keyCode}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = LavenderAccent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Device Lock: ${if (user.deviceLocked) "ON (${user.deviceId})" else "UNBOUND"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = SlateSecondary
                    )
                )
                Text(
                    text = "Warnings: ${user.tamperWarnings}/3",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = warningColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // 1-Tap Admin Actions (POST /api/admin/user/action)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (user.isBlocked) {
                    AdminActionChip("Unblock") { onAction("unblock", null) }
                } else {
                    AdminActionChip("Block", danger = true) { onAction("block", null) }
                }
                AdminActionChip("Reset Warnings") { onAction("reset_warnings", null) }
                AdminActionChip("Reset Device") { onAction("reset_device", null) }
                AdminActionChip("+7d") { onAction("extend_days", 7) }
                AdminActionChip("+30d") { onAction("extend_days", 30) }
                AdminActionChip("Reset 2h") { onAction("reset_2h", null) }
                AdminActionChip("Revoke", danger = true) { onAction("revoke", null) }
            }
        }
    }
}

@Composable
private fun AdminActionChip(
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (danger) CrimsonContainer else ConsoleWellBg,
        border = BorderStroke(1.dp, if (danger) CrimsonBorder else CardBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (danger) CrimsonStop else SilverText,
                fontSize = 10.5.sp
            ),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AdminGenerateKeysSection(
    state: XenoUiState,
    onGenerateKeys: (days: Int, count: Int) -> Unit,
    onCopiedToast: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedPreset by remember { mutableIntStateOf(7) }
    var customDays by remember { mutableStateOf("14") }
    var isCustom by remember { mutableStateOf(false) }
    var keyCount by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        XenoCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Key, contentDescription = null, tint = LavenderAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate License Keys", style = MaterialTheme.typography.titleSmall.copy(color = SilverText))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(1 to "1d", 7 to "7d", 30 to "30d").forEach { (days, label) ->
                        val active = !isCustom && selectedPreset == days
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    isCustom = false
                                    selectedPreset = days
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LavenderAccent else ConsoleWellBg,
                            border = BorderStroke(1.dp, if (active) LavenderAccent else CardBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (active) ObsidianBg else SilverText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { isCustom = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCustom) LavenderAccent else ConsoleWellBg,
                        border = BorderStroke(1.dp, if (isCustom) LavenderAccent else CardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(
                                "Custom",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isCustom) ObsidianBg else SilverText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                if (isCustom) {
                    OutlinedTextField(
                        value = customDays,
                        onValueChange = { customDays = it.filter { c -> c.isDigit() } },
                        label = { Text("Custom Days") },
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Quantity: $keyCount", style = MaterialTheme.typography.labelMedium.copy(color = SilverText))
                    Row {
                        IconButton(onClick = { keyCount = (keyCount - 1).coerceAtLeast(1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = SilverText)
                        }
                        IconButton(onClick = { keyCount = (keyCount + 1).coerceAtMost(25) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = SilverText)
                        }
                    }
                }

                Button(
                    onClick = {
                        val days = if (isCustom) customDays.toIntOrNull() ?: 1 else selectedPreset
                        onGenerateKeys(days, keyCount)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_generate_keys_button")
                ) {
                    Text("Generate Keys", fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.generatedKeys, key = { it.keyCode }) { keyItem ->
                XenoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                keyItem.keyCode,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = SilverText
                                )
                            )
                            Text(
                                "Duration: ${keyItem.durationLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(color = LavenderAccent)
                            )
                        }
                        IconButton(onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("XENO_KEY", keyItem.keyCode))
                            onCopiedToast("Copied ${keyItem.keyCode}")
                        }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Key", tint = SilverText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSupportTicketsSection(
    tickets: List<SupportTicketDto>,
    onReplyTicket: (ticketId: String, reply: String) -> Unit
) {
    if (tickets.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No support tickets submitted yet.",
                style = MaterialTheme.typography.bodyMedium.copy(color = SlateSecondary)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(tickets, key = { it.ticketId }) { ticket ->
                AdminTicketCard(
                    ticket = ticket,
                    onSendReply = { reply -> onReplyTicket(ticket.ticketId, reply) }
                )
            }
        }
    }
}

@Composable
private fun AdminTicketCard(
    ticket: SupportTicketDto,
    onSendReply: (String) -> Unit
) {
    var replyDraft by remember(ticket.ticketId) { mutableStateOf(ticket.adminReply.orEmpty()) }
    val decodedBitmap = remember(ticket.imageBase64) {
        ticket.imageBase64?.takeIf { it.isNotBlank() }?.let { b64 ->
            runCatching {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }

    XenoCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.ticketId,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = LavenderAccent,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = ticket.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp)
                )
            }

            Text(
                text = "User: ${ticket.userId}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = SlateSecondary
                )
            )

            Text(
                text = ticket.note,
                style = MaterialTheme.typography.bodySmall.copy(color = SilverText)
            )

            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = "User Support Screenshot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }

            if (!ticket.adminReply.isNullOrBlank()) {
                Text(
                    text = "Current Reply: ${ticket.adminReply}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldOnline,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    placeholder = { Text("Reply to user...", fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavenderAccent,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = SilverText,
                        unfocusedTextColor = SilverText,
                        focusedContainerColor = ConsoleWellBg,
                        unfocusedContainerColor = ConsoleWellBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_reply_input_${ticket.ticketId}")
                )
                Button(
                    onClick = { onSendReply(replyDraft) },
                    enabled = replyDraft.isNotBlank(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LavenderAccent,
                        contentColor = ObsidianBg
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_reply_send_${ticket.ticketId}")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send Reply", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
