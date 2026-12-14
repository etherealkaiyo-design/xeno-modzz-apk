package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.XenoCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ConsoleWellBg
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.XenoUiState

@Composable
fun SupportSettingsScreen(
    state: XenoUiState,
    onBackClick: () -> Unit,
    onScreenshotSelected: (Uri?) -> Unit,
    onSupportNoteChanged: (String) -> Unit,
    onSendSupportClick: () -> Unit,
    onRefreshInbox: () -> Unit,
    onToggleInAppOverlay: () -> Unit,
    onLaunchSystemOverlay: () -> Unit,
    onLockSessionClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showProtectionDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> onScreenshotSelected(uri) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_anime_drawer),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(190.dp)
                .fillMaxHeight()
                .alpha(0.24f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg,
                            ObsidianBg.copy(alpha = 0.90f),
                            ObsidianBg.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("support_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = SilverText
                    )
                }
                Text(
                    text = "Support & Settings",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SilverText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            // Card 1: Key Info (Hardcoded BuildConfig BASE_URL + Certificate Pinning)
            XenoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Build,
                                contentDescription = null,
                                tint = LavenderAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Key Info",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = SilverText,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        TextButton(
                            onClick = onLockSessionClick,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Switch Key",
                                style = MaterialTheme.typography.labelSmall.copy(color = LavenderAccent)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    KeyInfoRow(label = "User ID", value = state.userId, mono = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyInfoRow(label = "Expiry Date", value = state.expiryDate, mono = false)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Single-Device Lock :",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary),
                            modifier = Modifier.width(136.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldOnline,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.deviceLockEnabled) "Enabled" else "Disabled",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = SilverText,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    HorizontalDivider(
                        color = CardBorderSubtle,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = EmeraldOnline,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Transport: Pinned HTTPS (Tamper-Locked)",
                            style = MaterialTheme.typography.labelSmall.copy(color = SlateSecondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 2: Send Screenshot / Issue to Owner
            XenoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.HeadsetMic,
                            contentDescription = null,
                            tint = LavenderAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send Screenshot / Issue to Owner",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = SilverText,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ConsoleWellBg)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("select_screenshot_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        XenoCard(
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = 12.dp,
                            backgroundColor = Color.Transparent,
                            borderColor = CardBorder
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.selectedScreenshotUri != null) {
                                    AsyncImage(
                                        model = state.selectedScreenshotUri,
                                        contentDescription = "Selected Screenshot",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(ObsidianBg.copy(alpha = 0.72f))
                                            .padding(vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Tap to Change Screenshot",
                                            style = MaterialTheme.typography.labelSmall.copy(color = SilverText)
                                        )
                                    }
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Outlined.Image,
                                            contentDescription = null,
                                            tint = LavenderAccent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Tap to Select Image\n(JPG / PNG)",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = SlateSecondary,
                                                lineHeight = 15.sp
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    XenoCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        cornerRadius = 12.dp,
                        backgroundColor = ConsoleWellBg,
                        borderColor = CardBorder
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            if (state.supportNote.isEmpty()) {
                                Text(
                                    text = "Describe your issue (optional)...",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateMuted)
                                )
                            }
                            BasicTextField(
                                value = state.supportNote,
                                onValueChange = onSupportNoteChanged,
                                cursorBrush = SolidColor(LavenderAccent),
                                textStyle = TextStyle(color = SilverText, fontSize = 13.sp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("support_note_input")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onSendSupportClick,
                        enabled = !state.isSendingSupport,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LavenderAccent,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_support_button")
                    ) {
                        if (state.isSendingSupport) {
                            CircularProgressIndicator(
                                color = ObsidianBg,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Send to Support",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 3: Owner Replies Inbox (GET /api/support/inbox)
            XenoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Forum, contentDescription = null, tint = LavenderAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Owner Replies Inbox",
                                style = MaterialTheme.typography.titleSmall.copy(color = SilverText)
                            )
                        }
                        TextButton(
                            onClick = onRefreshInbox,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("refresh_inbox_button")
                        ) {
                            if (state.isInboxLoading) {
                                CircularProgressIndicator(color = LavenderAccent, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                            } else {
                                Text("Refresh", style = MaterialTheme.typography.labelSmall.copy(color = LavenderAccent))
                            }
                        }
                    }

                    if (state.supportInbox.isEmpty()) {
                        Text(
                            text = "No tickets yet. Submitted screenshots and owner replies appear here.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.supportInbox.forEach { ticket ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ConsoleWellBg,
                                    border = BorderStroke(1.dp, CardBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                ticket.ticketId,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = LavenderAccent
                                                )
                                            )
                                            Text(
                                                ticket.timestamp,
                                                style = MaterialTheme.typography.labelSmall.copy(color = SlateMuted, fontSize = 10.sp)
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "You: ${ticket.note}",
                                            style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        val replyText = ticket.adminReply
                                        Text(
                                            text = if (replyText.isNullOrBlank()) "Status: Awaiting Owner reply..." else "Owner: $replyText",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (replyText.isNullOrBlank()) AmberWarning else EmeraldOnline,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 4: Mini Character Overlay Controls
            XenoCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Layers, contentDescription = null, tint = LavenderAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Mini Character Overlay", style = MaterialTheme.typography.titleSmall.copy(color = SilverText))
                                Text(
                                    "In-app pill or system floating window",
                                    style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary, fontSize = 11.sp)
                                )
                            }
                        }
                        Switch(
                            checked = state.showInAppMiniOverlay,
                            onCheckedChange = { onToggleInAppOverlay() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = LavenderAccent,
                                uncheckedThumbColor = SlateSecondary,
                                uncheckedTrackColor = ConsoleWellBg
                            ),
                            modifier = Modifier.testTag("mini_overlay_switch")
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onLaunchSystemOverlay,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ConsoleWellBg,
                            contentColor = SilverText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("launch_system_overlay_button")
                    ) {
                        Text(
                            text = if (state.isSystemOverlayActive) "Stop System Floating Overlay"
                            else "Pop Out System Overlay (SYSTEM_ALERT_WINDOW)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 4: App Protection & 3-Strike Anti-Tamper Status
            val sec = state.securityStatus
            val isSecure = sec?.isSecure ?: true
            XenoCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showProtectionDialog = true }
                    .testTag("app_protection_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = LavenderAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("App Protection", style = MaterialTheme.typography.titleSmall.copy(color = SilverText))
                            Text(
                                text = "Tamper Warnings: ${state.tamperWarnings}/3",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = if (state.tamperWarnings > 0) AmberWarning else SlateSecondary,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isSecure) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (isSecure) EmeraldOnline else CrimsonStop,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sec?.statusLabel ?: "All Systems Secure",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isSecure) EmeraldOnline else CrimsonStop,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.app_version),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = SlateSecondary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "THAT'S ENOUGH.\nEVEN IF THERE IS\n1% CHANCE,\nI CAN DO IT.",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = SlateMuted,
                    fontSize = 9.5.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 1.1.sp
                ),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showProtectionDialog) {
        val sec = state.securityStatus
        AlertDialog(
            onDismissRequest = { showProtectionDialog = false },
            containerColor = CardSurface,
            titleContentColor = SilverText,
            textContentColor = SlateSecondary,
            title = { Text("3-Strike Anti-Tamper Protection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Package & Label Match: ${if (sec?.isPackageValid == true && sec.isLabelValid) "VERIFIED" else "FAILED"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = EmeraldOnline)
                    )
                    Text(
                        text = "Signing SHA-256: ${sec?.certShortFingerprint ?: "N/A"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = SilverText)
                    )
                    Text(
                        text = "APK Zip CRC Digest: ${sec?.assetManifestDigest ?: "N/A"} (${sec?.checkedZipEntries ?: 0} entries)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = LavenderAccent)
                    )
                    Text(
                        text = "Tamper Warnings: ${state.tamperWarnings}/3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = if (state.tamperWarnings > 0) AmberWarning else EmeraldOnline
                        )
                    )
                    Text(
                        text = "Device ID: ${state.deviceId}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, color = SlateSecondary)
                    )
                    Text(
                        text = "R8 Obfuscation + Pinned HTTPS: Active",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showProtectionDialog = false }) {
                    Text("Close", color = LavenderAccent)
                }
            }
        )
    }
}

@Composable
private fun KeyInfoRow(
    label: String,
    value: String,
    mono: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label :",
            style = MaterialTheme.typography.bodySmall.copy(color = SlateSecondary),
            modifier = Modifier.width(105.dp)
        )
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = SilverText,
                    fontSize = 11.5.sp
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(
                    color = SilverText,
                    fontWeight = FontWeight.Medium
                )
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
