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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ConsoleWellBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.AccountUiModel

val BOT_MODES = listOf(
    "BR" to "BR Ranked (BR)",
    "CS" to "Clash Squad (CS)"
)
val BOT_SERVERS = listOf(
    "IND", "ID", "TH", "ME", "EUROPE",
    "VN", "BD", "PK", "TW", "RU",
    "NA", "SAC", "BR", "SG", "US"
)
val BOT_ROUNDS = listOf("1", "5", "10", "25", "Unlimited")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StartBotBottomSheet(
    initialMode: String,
    initialServer: String,
    initialRounds: String,
    initialSquadUids: List<String>,
    accounts: List<AccountUiModel>,
    onDismiss: () -> Unit,
    onLaunch: (mode: String, server: String, squadUids: List<String>, rounds: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMode by remember {
        mutableStateOf(
            if (initialMode.equals("CS", ignoreCase = true) || initialMode.contains("Clash", ignoreCase = true)) "CS"
            else "BR"
        )
    }
    var selectedServer by remember { mutableStateOf(initialServer.ifBlank { "IND" }) }
    var selectedRounds by remember { mutableStateOf(initialRounds.ifBlank { "Unlimited" }) }
    var pickSpecificSquads by remember { mutableStateOf(initialSquadUids.isNotEmpty()) }
    val chosenUids = remember {
        mutableStateListOf<String>().apply { addAll(initialSquadUids) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface,
        contentColor = SilverText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Configure Bot Session",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = SilverText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            // Mode: BR Ranked (BR) or Clash Squad (CS)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mode", style = MaterialTheme.typography.labelMedium.copy(color = SlateSecondary))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BOT_MODES.forEach { (code, label) ->
                        val active = selectedMode == code
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMode = code }
                                .testTag("mode_chip_$code"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) LavenderAccent else ConsoleWellBg,
                            border = BorderStroke(1.dp, if (active) LavenderAccent else CardBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (active) ObsidianBg else SilverText,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Server selector (15 regions)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Server", style = MaterialTheme.typography.labelMedium.copy(color = SlateSecondary))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BOT_SERVERS.forEach { server ->
                        val active = selectedServer == server
                        SheetPillChip(
                            label = server,
                            selected = active,
                            onClick = { selectedServer = server },
                            modifier = Modifier.testTag("sheet_server_$server")
                        )
                    }
                }
            }

            // Squads: All or Pick
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Squads", style = MaterialTheme.typography.labelMedium.copy(color = SlateSecondary))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                pickSpecificSquads = false
                                chosenUids.clear()
                            }
                            .testTag("squads_all_chip"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (!pickSpecificSquads) LavenderContainer else ConsoleWellBg,
                        border = BorderStroke(1.dp, if (!pickSpecificSquads) LavenderAccent else CardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "All (${accounts.size})",
                                style = MaterialTheme.typography.labelMedium.copy(color = SilverText)
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { pickSpecificSquads = true }
                            .testTag("squads_pick_chip"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (pickSpecificSquads) LavenderContainer else ConsoleWellBg,
                        border = BorderStroke(1.dp, if (pickSpecificSquads) LavenderAccent else CardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Pick (${chosenUids.size})",
                                style = MaterialTheme.typography.labelMedium.copy(color = SilverText)
                            )
                        }
                    }
                }

                if (pickSpecificSquads) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(accounts, key = { it.uid }) { acc ->
                            val checked = acc.uid in chosenUids
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (checked) chosenUids.remove(acc.uid) else chosenUids.add(acc.uid)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = {
                                        if (checked) chosenUids.remove(acc.uid) else chosenUids.add(acc.uid)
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
            }

            // Rounds (1, 5, 10, 25, Unlimited)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Rounds", style = MaterialTheme.typography.labelMedium.copy(color = SlateSecondary))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BOT_ROUNDS.forEach { roundOpt ->
                        SheetPillChip(
                            label = roundOpt,
                            selected = selectedRounds == roundOpt,
                            onClick = { selectedRounds = roundOpt },
                            modifier = Modifier.testTag("sheet_round_$roundOpt")
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val squadList = if (pickSpecificSquads) chosenUids.toList() else emptyList()
                    onLaunch(selectedMode, selectedServer, squadList, selectedRounds)
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_start_bot_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "LAUNCH $selectedMode",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SheetPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) LavenderAccent else ConsoleWellBg,
        border = BorderStroke(1.dp, if (selected) LavenderAccent else CardBorder)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) ObsidianBg else SlateSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
