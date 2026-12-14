package com.example.ui.navigation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.overlay.FloatingOverlayService
import com.example.ui.components.MiniCharacterFloatingOverlayCard
import com.example.ui.components.XenoBrandTitle
import com.example.ui.components.XenoCard
import com.example.ui.components.XenoToastCard
import com.example.ui.screens.AccountsSquadsScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.KeyActivationScreen
import com.example.ui.screens.SupportSettingsScreen
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonStop
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateSecondary
import com.example.viewmodel.XenoViewModel
import kotlinx.coroutines.launch
import kotlin.system.exitProcess

object XenoRoutes {
    const val ROUTE_HOME = "home_dashboard"
    const val ROUTE_ACCOUNTS = "accounts_squads"
    const val ROUTE_SUPPORT = "support"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_ADMIN = "admin_panel"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun XenoAppShell(viewModel: XenoViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    var showPreAuthSupport by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val handleSystemOverlayToggle: () -> Unit = {
        if (state.isSystemOverlayActive) {
            context.stopService(Intent(context, FloatingOverlayService::class.java))
            viewModel.setSystemOverlayActive(false)
            viewModel.showToast("System Overlay Closed", "Floating widget stopped.")
        } else {
            if (Settings.canDrawOverlays(context)) {
                val intent = Intent(context, FloatingOverlayService::class.java).apply {
                    putExtra(FloatingOverlayService.EXTRA_ROUND, state.currentRound)
                    putExtra(FloatingOverlayService.EXTRA_TOTAL, state.totalRounds)
                    putExtra(FloatingOverlayService.EXTRA_TIME, state.formattedElapsedTime)
                }
                context.startService(intent)
                viewModel.setSystemOverlayActive(true)
                viewModel.showToast("System Overlay Active", "Draggable widget launched.")
            } else {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                runCatching { context.startActivity(permIntent) }
                viewModel.showToast(
                    title = "Overlay Permission Needed",
                    subtitle = "Enable 'Display over other apps' or use the in-app mini pill."
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        when {
            // 3rd Strike: Permanent Anti-Tamper Lock Screen
            state.isPermanentlyBlocked -> {
                PermanentAntiTamperLockScreen(
                    deviceId = state.deviceId,
                    onExitClick = {
                        activity?.finishAffinity()
                        exitProcess(0)
                    }
                )
            }

            // Key Activation Gate
            !state.isActivated -> {
                if (showPreAuthSupport) {
                    BackHandler { showPreAuthSupport = false }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        SupportSettingsScreen(
                            state = state,
                            onBackClick = { showPreAuthSupport = false },
                            onScreenshotSelected = viewModel::onScreenshotSelected,
                            onSupportNoteChanged = viewModel::onSupportNoteChanged,
                            onSendSupportClick = viewModel::sendSupportTicket,
                            onRefreshInbox = { viewModel.refreshSupportInbox(silent = false) },
                            onToggleInAppOverlay = viewModel::toggleInAppMiniOverlay,
                            onLaunchSystemOverlay = handleSystemOverlayToggle,
                            onLockSessionClick = { showPreAuthSupport = false }
                        )
                    }
                } else {
                    KeyActivationScreen(
                        state = state,
                        onLicenseKeyChanged = viewModel::onLicenseKeyChanged,
                        onActivateClick = { viewModel.activateKey() },
                        onGetFreeKeyClick = viewModel::activateTrialKey,
                        onSupportClick = { showPreAuthSupport = true }
                    )
                }
            }

            // Authenticated Main Shell
            else -> {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: XenoRoutes.ROUTE_HOME

                // Poll /api/status every 4s ONLY while Home or Overlay is active
                LaunchedEffect(currentRoute, state.showInAppMiniOverlay, state.isSystemOverlayActive) {
                    val active = currentRoute == XenoRoutes.ROUTE_HOME ||
                        state.showInAppMiniOverlay ||
                        state.isSystemOverlayActive
                    viewModel.setHomeOrOverlayActive(active)
                }

                val navigateTab: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                val bottomItems = remember(state.isAdmin) {
                    buildList {
                        add(
                            BottomNavItem(
                                route = XenoRoutes.ROUTE_HOME,
                                label = "Home",
                                selectedIcon = Icons.Filled.Home,
                                unselectedIcon = Icons.Outlined.Home,
                                testTag = "nav_home"
                            )
                        )
                        add(
                            BottomNavItem(
                                route = XenoRoutes.ROUTE_ACCOUNTS,
                                label = "Accounts",
                                selectedIcon = Icons.Filled.Groups,
                                unselectedIcon = Icons.Outlined.Groups,
                                testTag = "nav_accounts"
                            )
                        )
                        add(
                            BottomNavItem(
                                route = XenoRoutes.ROUTE_SUPPORT,
                                label = "Support",
                                selectedIcon = Icons.Filled.HeadsetMic,
                                unselectedIcon = Icons.Outlined.HeadsetMic,
                                testTag = "nav_support"
                            )
                        )
                        add(
                            BottomNavItem(
                                route = XenoRoutes.ROUTE_SETTINGS,
                                label = "Settings",
                                selectedIcon = Icons.Filled.Settings,
                                unselectedIcon = Icons.Outlined.Settings,
                                testTag = "nav_settings"
                            )
                        )
                        if (state.isAdmin) {
                            add(
                                BottomNavItem(
                                    route = XenoRoutes.ROUTE_ADMIN,
                                    label = "Admin",
                                    selectedIcon = Icons.Filled.AdminPanelSettings,
                                    unselectedIcon = Icons.Outlined.AdminPanelSettings,
                                    testTag = "nav_admin"
                                )
                            )
                        }
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        XenoSideDrawerSheet(
                            uid = state.accounts.firstOrNull()?.uid ?: "8492702874",
                            isAdmin = state.isAdmin,
                            currentRoute = currentRoute,
                            onSelectRoute = { route ->
                                scope.launch { drawerState.close() }
                                navigateTab(route)
                            },
                            onAboutClick = {
                                scope.launch { drawerState.close() }
                                showAboutDialog = true
                            }
                        )
                    }
                ) {
                    Scaffold(
                        containerColor = ObsidianBg,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0C0C14))
                                    .navigationBarsPadding()
                            ) {
                                HorizontalDivider(color = CardBorder, thickness = 1.dp)
                                NavigationBar(
                                    containerColor = Color(0xFF0C0C14),
                                    tonalElevation = 0.dp,
                                    modifier = Modifier.height(66.dp)
                                ) {
                                    bottomItems.forEach { item ->
                                        val selected = currentRoute == item.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTab(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                    ),
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = LavenderAccent,
                                                selectedTextColor = LavenderAccent,
                                                indicatorColor = LavenderContainer,
                                                unselectedIconColor = SlateSecondary,
                                                unselectedTextColor = SlateSecondary
                                            ),
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = XenoRoutes.ROUTE_HOME
                            ) {
                                composable(XenoRoutes.ROUTE_HOME) {
                                    HomeDashboardScreen(
                                        state = state,
                                        onOpenDrawer = { scope.launch { drawerState.open() } },
                                        onBellClick = { viewModel.toggleInAppMiniOverlay() },
                                        onLaunchBot = viewModel::launchBot,
                                        onStopBot = viewModel::stopBot
                                    )
                                }
                                composable(XenoRoutes.ROUTE_ACCOUNTS) {
                                    AccountsSquadsScreen(
                                        state = state,
                                        onBackClick = { navigateTab(XenoRoutes.ROUTE_HOME) },
                                        onSearchQueryChanged = viewModel::onSearchQueryChanged,
                                        onToggleSelectAll = viewModel::toggleSelectAll,
                                        onLoadAllNamesClick = { viewModel.loadAccounts(page = 1, silent = false) },
                                        onLoadNextPage = viewModel::loadNextAccountsPage,
                                        onToggleAccountSelection = viewModel::toggleAccountSelection,
                                        onDeleteAccount = viewModel::deleteAccount,
                                        onMakeAccounts = viewModel::makeAccounts,
                                        onJoinGuild = viewModel::joinGuild,
                                        onCheckGuildGlory = viewModel::checkGuildGlory,
                                        onImportAccounts = viewModel::importAccountsFromText,
                                        onExportToast = { msg -> viewModel.showToast("Exported", msg) },
                                        onDeleteSelected = viewModel::deleteSelectedAccounts,
                                        onDeleteAll = viewModel::deleteAllAccounts,
                                        exportFormatter = viewModel::formatAccountsExportText
                                    )
                                }
                                composable(XenoRoutes.ROUTE_SUPPORT) {
                                    SupportSettingsScreen(
                                        state = state,
                                        onBackClick = { navigateTab(XenoRoutes.ROUTE_HOME) },
                                        onScreenshotSelected = viewModel::onScreenshotSelected,
                                        onSupportNoteChanged = viewModel::onSupportNoteChanged,
                                        onSendSupportClick = viewModel::sendSupportTicket,
                                        onRefreshInbox = { viewModel.refreshSupportInbox(silent = false) },
                                        onToggleInAppOverlay = viewModel::toggleInAppMiniOverlay,
                                        onLaunchSystemOverlay = handleSystemOverlayToggle,
                                        onLockSessionClick = viewModel::logoutSession
                                    )
                                }
                                composable(XenoRoutes.ROUTE_SETTINGS) {
                                    SupportSettingsScreen(
                                        state = state,
                                        onBackClick = { navigateTab(XenoRoutes.ROUTE_HOME) },
                                        onScreenshotSelected = viewModel::onScreenshotSelected,
                                        onSupportNoteChanged = viewModel::onSupportNoteChanged,
                                        onSendSupportClick = viewModel::sendSupportTicket,
                                        onRefreshInbox = { viewModel.refreshSupportInbox(silent = false) },
                                        onToggleInAppOverlay = viewModel::toggleInAppMiniOverlay,
                                        onLaunchSystemOverlay = handleSystemOverlayToggle,
                                        onLockSessionClick = viewModel::logoutSession
                                    )
                                }
                                if (state.isAdmin) {
                                    composable(XenoRoutes.ROUTE_ADMIN) {
                                        AdminPanelScreen(
                                            state = state,
                                            onBackClick = { navigateTab(XenoRoutes.ROUTE_HOME) },
                                            onSearchUsers = viewModel::onAdminQueryChanged,
                                            onUserAction = viewModel::performAdminAction,
                                            onGenerateKeys = viewModel::generateAdminKeys,
                                            onReplySupportTicket = viewModel::replyAdminSupportTicket,
                                            onRefreshAll = {
                                                viewModel.loadAdminUsers()
                                                viewModel.loadAdminSupportTickets()
                                            },
                                            onCopiedToast = { msg -> viewModel.showToast("Copied", msg) }
                                        )
                                    }
                                }
                            }

                            // In-App Mini Character Floating Overlay Pill
                            AnimatedVisibility(
                                visible = state.showInAppMiniOverlay,
                                enter = slideInVertically { -it } + fadeIn(),
                                exit = slideOutVertically { -it } + fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                MiniCharacterFloatingOverlayCard(
                                    currentRound = state.currentRound,
                                    totalRounds = state.totalRounds,
                                    formattedTime = state.formattedElapsedTime,
                                    progress = state.progress,
                                    isRunning = state.isBotRunning,
                                    onClose = { viewModel.setInAppMiniOverlay(false) },
                                    onCardClick = { navigateTab(XenoRoutes.ROUTE_HOME) }
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.activeToast != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            state.activeToast?.let { toast ->
                XenoToastCard(
                    toast = toast,
                    onDismiss = viewModel::dismissToast
                )
            }
        }
    }

    // Strike 1/3 or 2/3 Warning Dialog -> Exits after acknowledgement
    val tamperPrompt = state.tamperWarningPrompt
    if (tamperPrompt != null && !state.isPermanentlyBlocked) {
        AlertDialog(
            onDismissRequest = { /* Non-dismissible security warning */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            containerColor = CardSurface,
            titleContentColor = AmberWarning,
            textContentColor = SilverText,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Security Warning",
                    tint = AmberWarning,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Security Warning ${tamperPrompt.warnings}/3",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tamperPrompt.message,
                        style = MaterialTheme.typography.bodyMedium.copy(color = SilverText)
                    )
                    Text(
                        text = "Reason: ${tamperPrompt.reason}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = SlateSecondary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        activity?.finishAffinity()
                        exitProcess(0)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonStop,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("tamper_warning_exit_button")
                ) {
                    Text("Exit App", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = CardSurface,
            titleContentColor = SilverText,
            textContentColor = SlateSecondary,
            title = { XenoBrandTitle(fontSize = 20.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "FF Glory & BR Rank Automation Companion",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SilverText)
                    )
                    Text(
                        text = "Version: v1.0.0",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = "Protection: ${state.securityStatus?.statusLabel ?: "All Systems Secure"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = "Warnings: ${state.tamperWarnings}/3",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = "Cert SHA-256: ${state.securityStatus?.certShortFingerprint ?: "N/A"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    Text(
                        text = "Zip CRC Digest: ${state.securityStatus?.assetManifestDigest ?: "N/A"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = LavenderAccent)
                }
            }
        )
    }
}

@Composable
private fun PermanentAntiTamperLockScreen(
    deviceId: String,
    onExitClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        XenoCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = CrimsonBorder,
            backgroundColor = CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(CrimsonContainer)
                        .border(1.5.dp, CrimsonBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = "Blocked",
                        tint = CrimsonStop,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "Access Revoked (3/3)",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CrimsonStop,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Permanently Blocked by Anti-Tamper. Contact Admin.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SilverText,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Device ID: $deviceId",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = SlateSecondary
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onExitClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonStop,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("permanent_block_exit_button")
                ) {
                    Text("Exit App", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun XenoSideDrawerSheet(
    uid: String,
    isAdmin: Boolean,
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    onAboutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = ObsidianBg,
        drawerContentColor = SilverText,
        modifier = Modifier.width(310.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.bg_anime_drawer),
                contentDescription = stringResource(R.string.cd_anime_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(175.dp)
                    .fillMaxHeight()
                    .alpha(0.60f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg,
                                ObsidianBg.copy(alpha = 0.88f),
                                ObsidianBg.copy(alpha = 0.28f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 24.dp, end = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                listOf("ま", "た", "、", "い", "つ", "か", "。").forEach { ch ->
                    Text(
                        text = ch,
                        color = SilverText.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                XenoCard(
                    modifier = Modifier.fillMaxWidth(0.84f),
                    cornerRadius = 14.dp,
                    backgroundColor = CardSurface.copy(alpha = 0.94f),
                    borderColor = CardBorder
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_avatar_main),
                            contentDescription = stringResource(R.string.cd_account_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, LavenderAccent, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            XenoBrandTitle(fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "UID: $uid",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = SlateSecondary,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                XenoCard(
                    modifier = Modifier.fillMaxWidth(0.72f),
                    cornerRadius = 14.dp,
                    backgroundColor = CardSurface.copy(alpha = 0.92f),
                    borderColor = CardBorder
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DrawerMenuRow(
                            icon = Icons.Outlined.GridView,
                            label = "Dashboard",
                            selected = currentRoute == XenoRoutes.ROUTE_HOME,
                            onClick = { onSelectRoute(XenoRoutes.ROUTE_HOME) }
                        )
                        DrawerMenuRow(
                            icon = Icons.Outlined.Groups,
                            label = "Accounts",
                            selected = currentRoute == XenoRoutes.ROUTE_ACCOUNTS,
                            onClick = { onSelectRoute(XenoRoutes.ROUTE_ACCOUNTS) }
                        )
                        DrawerMenuRow(
                            icon = Icons.Outlined.HeadsetMic,
                            label = "Support",
                            selected = currentRoute == XenoRoutes.ROUTE_SUPPORT,
                            onClick = { onSelectRoute(XenoRoutes.ROUTE_SUPPORT) }
                        )
                        DrawerMenuRow(
                            icon = Icons.Outlined.Settings,
                            label = "Settings",
                            selected = currentRoute == XenoRoutes.ROUTE_SETTINGS,
                            onClick = { onSelectRoute(XenoRoutes.ROUTE_SETTINGS) }
                        )
                        if (isAdmin) {
                            DrawerMenuRow(
                                icon = Icons.Outlined.AdminPanelSettings,
                                label = "Admin Panel",
                                selected = currentRoute == XenoRoutes.ROUTE_ADMIN,
                                onClick = { onSelectRoute(XenoRoutes.ROUTE_ADMIN) }
                            )
                        }
                        DrawerMenuRow(
                            icon = Icons.Outlined.Info,
                            label = "About",
                            selected = false,
                            onClick = onAboutClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LavenderContainer else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) LavenderBorder else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) LavenderAccent else SlateSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (selected) SilverText else SlateSecondary,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        )
    }
}
