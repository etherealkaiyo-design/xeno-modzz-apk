package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.ChibiSpeechBubble
import com.example.ui.components.XenoCard
import com.example.ui.components.avatarDrawableForIndex
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ConsoleWellBg
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.CyanBadge
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlateSecondary
import com.example.ui.theme.SurfaceElevated
import com.example.viewmodel.AccountUiModel
import com.example.viewmodel.XenoUiState

private enum class DeleteConfirmMode { NONE, SELECTED, ALL }

@Composable
fun AccountsSquadsScreen(
    state: XenoUiState,
    onBackClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onToggleSelectAll: () -> Unit,
    onLoadAllNamesClick: () -> Unit,
    onLoadNextPage: () -> Unit,
    onToggleAccountSelection: (String) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onMakeAccounts: (server: String, count: Int, fastMode: Boolean) -> Unit,
    onJoinGuild: (guildId: String, uids: List<String>) -> Unit,
    onCheckGuildGlory: (guildId: String) -> Unit,
    onImportAccounts: (String) -> Unit,
    onExportToast: (String) -> Unit,
    onDeleteSelected: () -> Unit,
    onDeleteAll: () -> Unit,
    exportFormatter: () -> String
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showGenerateDialog by remember { mutableStateOf(false) }
    var showJoinGuildDialog by remember { mutableStateOf(false) }
    var showGuildGloryDialog by remember { mutableStateOf(false) }
    var deleteConfirmMode by remember { mutableStateOf(DeleteConfirmMode.NONE) }
    var importInput by remember { mutableStateOf("") }

    val filtered = remember(state.accounts, state.searchQuery) { state.filteredAccounts }
    val showLoadMoreFooter by remember(state.hasMoreAccounts, state.searchQuery) {
        derivedStateOf { state.hasMoreAccounts && state.searchQuery.isBlank() }
    }

    val txtPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull().orEmpty()
                if (text.isNotBlank()) {
                    onImportAccounts(text)
                    showImportDialog = false
                }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("accounts_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = SilverText
                )
            }
            Text(
                text = "Accounts & Guilds (${state.accounts.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = SilverText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { deleteConfirmMode = DeleteConfirmMode.ALL },
                modifier = Modifier.testTag("delete_all_accounts_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = "Delete All Accounts",
                    tint = CrimsonStop
                )
            }
        }

        // Generate / Guild Join / Guild Glory Tool Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showGenerateDialog = true },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, LavenderBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = LavenderAccent),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("accounts_generate_button")
            ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Generate", style = MaterialTheme.typography.labelSmall.copy(color = SilverText), maxLines = 1)
            }

            OutlinedButton(
                onClick = { showJoinGuildDialog = true },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = SilverText),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("accounts_guild_join_button")
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Guild Join", style = MaterialTheme.typography.labelSmall.copy(color = SilverText), maxLines = 1)
            }

            OutlinedButton(
                onClick = { showGuildGloryDialog = true },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = SilverText),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .testTag("accounts_guild_glory_button")
            ) {
                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Guild Glory", style = MaterialTheme.typography.labelSmall.copy(color = SilverText), maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Search Bar
        XenoCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 12.dp,
            backgroundColor = CardSurface,
            borderColor = CardBorder
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = SlateSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.searchQuery.isEmpty()) {
                        Text(
                            text = "Search by Nickname / UID...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = SlateMuted)
                        )
                    }
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChanged,
                        singleLine = true,
                        cursorBrush = SolidColor(LavenderAccent),
                        textStyle = TextStyle(color = SilverText, fontSize = 13.5.sp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("accounts_search_input")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Select All & Load Names Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleSelectAll)
                    .testTag("select_all_chip"),
                shape = RoundedCornerShape(10.dp),
                color = if (state.allAccountsSelected) LavenderBorder.copy(alpha = 0.45f) else CardSurface,
                border = BorderStroke(1.dp, if (state.allAccountsSelected) LavenderAccent else CardBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = if (state.allAccountsSelected) LavenderAccent else SlateSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.allAccountsSelected) "Deselect All" else "Select All",
                        style = MaterialTheme.typography.labelMedium.copy(color = SilverText)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLoadAllNamesClick)
                    .testTag("load_names_chip"),
                shape = RoundedCornerShape(10.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.FileUpload, contentDescription = null, tint = SlateSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Load Names", style = MaterialTheme.typography.labelMedium.copy(color = SilverText))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Paginated Accounts LazyColumn
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            if (filtered.isEmpty()) {
                item(key = "empty_accounts") {
                    XenoCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No matching accounts", style = MaterialTheme.typography.titleSmall.copy(color = SilverText))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap Generate, Import, or Load Names to populate your squad list.",
                                style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filtered,
                    key = { it.uid },
                    contentType = { "account_row" }
                ) { account ->
                    AccountRowCard(
                        account = account,
                        onToggleSelect = { onToggleAccountSelection(account.uid) },
                        onDelete = { onDeleteAccount(account.uid) }
                    )
                }
                if (showLoadMoreFooter) {
                    item(key = "pagination_footer") {
                        OutlinedButton(
                            onClick = onLoadNextPage,
                            enabled = !state.isAccountsLoading,
                            border = BorderStroke(1.dp, CardBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("load_more_accounts_button")
                        ) {
                            if (state.isAccountsLoading) {
                                CircularProgressIndicator(color = LavenderAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            } else {
                                Text(
                                    text = "Load More (Page ${state.accountsPage + 1})",
                                    style = MaterialTheme.typography.labelMedium.copy(color = LavenderAccent)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar: Import / Export / Delete Selected
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showImportDialog = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = SilverText),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("import_accounts_button")
            ) {
                Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Import", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

            OutlinedButton(
                onClick = { showExportDialog = true },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface, contentColor = SilverText),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_accounts_button")
            ) {
                Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Export", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    if (state.selectedAccountCount > 0) deleteConfirmMode = DeleteConfirmMode.SELECTED
                    else onDeleteSelected()
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CrimsonContainer,
                    contentColor = Color(0xFFFCA5A5)
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1.25f)
                    .height(48.dp)
                    .testTag("delete_selected_button")
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = CrimsonStop, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Delete\nSelected",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFFFCA5A5),
                        fontSize = 11.sp,
                        lineHeight = 12.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_chibi_grind),
                contentDescription = stringResource(R.string.cd_chibi_companion),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 62.dp, height = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            ChibiSpeechBubble(
                text = if (state.accounts.isEmpty()) "Add Squads!" else "All Accounts\nLoaded !"
            )
        }
    }

    if (showGenerateDialog) {
        AccountsGenerateDialog(
            initialServer = state.selectedServer,
            onDismiss = { showGenerateDialog = false },
            onCreate = onMakeAccounts
        )
    }
    if (showJoinGuildDialog) {
        AccountsJoinGuildDialog(
            accounts = state.accounts,
            onDismiss = { showJoinGuildDialog = false },
            onJoin = onJoinGuild
        )
    }
    if (showGuildGloryDialog) {
        AccountsGuildGloryDialog(
            isLoading = state.isCheckingGlory,
            stats = state.guildGloryStats,
            onCheckGlory = onCheckGuildGlory,
            onDismiss = { showGuildGloryDialog = false }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = CardSurface,
            titleContentColor = SilverText,
            textContentColor = SlateSecondary,
            title = { Text("Import Accounts", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Paste UID:PASS or Nickname,UID,Server lines, or load a .txt file:", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = { txtPickerLauncher.launch(arrayOf("text/plain")) },
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Description, contentDescription = null, tint = LavenderAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Pick .txt File", color = LavenderAccent)
                    }
                    OutlinedTextField(
                        value = importInput,
                        onValueChange = { importInput = it },
                        placeholder = {
                            Text(
                                text = "8849201123:Pass#123\nKAIYO_ALT,8849201124,IND",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp
                            )
                        },
                        minLines = 3,
                        maxLines = 6,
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportAccounts(importInput)
                        importInput = ""
                        showImportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg)
                ) {
                    Text("Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel", color = SlateSecondary) }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = CardSurface,
            titleContentColor = SilverText,
            textContentColor = SlateSecondary,
            title = { Text("Export Accounts (.txt)", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose how to export ${state.accounts.size} account(s):", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("XENO_ACCOUNTS", exportFormatter()))
                            onExportToast("Copied ${state.accounts.size} account(s) to clipboard.")
                            showExportDialog = false
                        },
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = SilverText)
                        Spacer(Modifier.width(8.dp))
                        Text("Copy to Clipboard", color = SilverText)
                    }
                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "XENO_MODZZ_Accounts.txt")
                                putExtra(Intent.EXTRA_TEXT, exportFormatter())
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Accounts"))
                            showExportDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = ObsidianBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Share .txt", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Close", color = SlateSecondary) }
            }
        )
    }

    if (deleteConfirmMode != DeleteConfirmMode.NONE) {
        val isAll = deleteConfirmMode == DeleteConfirmMode.ALL
        AlertDialog(
            onDismissRequest = { deleteConfirmMode = DeleteConfirmMode.NONE },
            containerColor = CardSurface,
            titleContentColor = SilverText,
            textContentColor = SlateSecondary,
            title = { Text(if (isAll) "Delete All Accounts?" else "Delete Selected Accounts?") },
            text = {
                Text(
                    if (isAll) "This will remove all ${state.accounts.size} accounts from your squad list."
                    else "Remove ${state.selectedAccountCount} selected account(s)?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isAll) onDeleteAll() else onDeleteSelected()
                        deleteConfirmMode = DeleteConfirmMode.NONE
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonStop, contentColor = Color.White)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmMode = DeleteConfirmMode.NONE }) {
                    Text("Cancel", color = SlateSecondary)
                }
            }
        )
    }
}

@Composable
private fun AccountRowCard(
    account: AccountUiModel,
    onToggleSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (account.server.uppercase()) {
        "IND" -> CyanBadge
        "BR" -> EmeraldOnline
        else -> LavenderAccent
    }

    XenoCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelect)
            .testTag("account_row_${account.uid}"),
        cornerRadius = 14.dp,
        backgroundColor = CardSurface,
        borderColor = if (account.isSelected) LavenderBorder else CardBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(avatarDrawableForIndex(account.avatarIndex)),
                contentDescription = stringResource(R.string.cd_account_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.dp, CardBorder, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.nickname,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = SilverText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "UID: ${account.uid}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = SlateSecondary,
                        fontSize = 11.sp
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = account.server,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SilverText,
                        fontSize = 10.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Checkbox(
                checked = account.isSelected,
                onCheckedChange = { onToggleSelect() },
                colors = CheckboxDefaults.colors(
                    checkedColor = LavenderAccent,
                    uncheckedColor = CardBorder,
                    checkmarkColor = ObsidianBg
                ),
                modifier = Modifier.testTag("account_checkbox_${account.uid}")
            )

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_account_${account.uid}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.cd_delete_account),
                    tint = CrimsonStop,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
