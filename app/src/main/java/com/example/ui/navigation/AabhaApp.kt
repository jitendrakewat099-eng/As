package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.local.PromptMode
import com.example.ui.components.AabhaAtmosphereBackground
import com.example.ui.components.DeviceActionConfirmationDialog
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeviceControlScreen
import com.example.ui.screens.MemoryHistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VoiceAssistantScreen
import com.example.ui.theme.AabhaTheme
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.AabhaViewModel

object AabhaRoutes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val VOICE = "voice"
    const val MEMORY = "memory"
    const val SETTINGS = "settings"
    const val DEVICE_CONTROL = "device_control"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PrimaryTabs = listOf(
    NavTab(AabhaRoutes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(AabhaRoutes.CHAT, R.string.nav_chat, Icons.AutoMirrored.Rounded.Chat, Icons.AutoMirrored.Outlined.Chat),
    NavTab(AabhaRoutes.VOICE, R.string.nav_voice, Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    NavTab(AabhaRoutes.MEMORY, R.string.nav_memory, Icons.Rounded.Memory, Icons.Outlined.Memory),
    NavTab(AabhaRoutes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun AabhaApp(viewModel: AabhaViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val streamingText by viewModel.streamingText.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val lastVoiceReply by viewModel.lastVoiceReply.collectAsStateWithLifecycle()
    val lastDeviceFeedback by viewModel.lastDeviceFeedback.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val isTorchOn by viewModel.isTorchOn.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(lastDeviceFeedback) {
        val msg = lastDeviceFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearDeviceFeedback()
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    AabhaTheme(glowIntensity = settings.glowIntensity) {
        AabhaAtmosphereBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavRail && currentDestination?.route != AabhaRoutes.DEVICE_CONTROL) {
                            NavigationBar(
                                containerColor = MidnightSurface.copy(alpha = 0.94f),
                                tonalElevation = 6.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                PrimaryTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    val label = stringResource(id = tab.labelRes)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TextPrimary,
                                            selectedTextColor = SoftLilac,
                                            indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && currentDestination?.route != AabhaRoutes.DEVICE_CONTROL) {
                            NavigationRail(
                                containerColor = MidnightSurface.copy(alpha = 0.92f),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                PrimaryTabs.forEach { tab ->
                                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                    val label = stringResource(id = tab.labelRes)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label, maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = TextPrimary,
                                            selectedTextColor = SoftLilac,
                                            indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag("rail_${tab.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = AabhaRoutes.HOME
                            ) {
                                composable(AabhaRoutes.HOME) {
                                    DashboardScreen(
                                        settings = settings,
                                        recentSessions = sessions,
                                        memoryCount = memories.size,
                                        orbState = voiceState.orbState,
                                        onOpenChat = { mode ->
                                            viewModel.selectMode(mode)
                                            navigateTab(AabhaRoutes.CHAT)
                                        },
                                        onOpenVoice = { navigateTab(AabhaRoutes.VOICE) },
                                        onOpenPhoneControl = {
                                            viewModel.refreshInstalledApps()
                                            navController.navigate(AabhaRoutes.DEVICE_CONTROL)
                                        },
                                        onOpenMemory = { navigateTab(AabhaRoutes.MEMORY) },
                                        onOpenSettings = { navigateTab(AabhaRoutes.SETTINGS) },
                                        onResumeSession = { session ->
                                            viewModel.openSession(session)
                                            navigateTab(AabhaRoutes.CHAT)
                                        },
                                        onExecuteQuickCommand = { command ->
                                            viewModel.selectMode(PromptMode.SMART_CHAT)
                                            viewModel.sendChatPrompt(command)
                                            navigateTab(AabhaRoutes.CHAT)
                                        }
                                    )
                                }

                                composable(AabhaRoutes.CHAT) {
                                    ChatScreen(
                                        messages = activeMessages,
                                        streamingText = streamingText,
                                        isGenerating = isGenerating,
                                        selectedMode = selectedMode,
                                        isSampleAiMode = viewModel.isSampleAiMode,
                                        onSelectMode = viewModel::selectMode,
                                        onNewChat = { viewModel.startNewChat(selectedMode) },
                                        onSendPrompt = { viewModel.sendChatPrompt(it) },
                                        onOpenVoice = { navigateTab(AabhaRoutes.VOICE) }
                                    )
                                }

                                composable(AabhaRoutes.VOICE) {
                                    VoiceAssistantScreen(
                                        voiceState = voiceState,
                                        lastReply = lastVoiceReply,
                                        isSampleAiMode = viewModel.isSampleAiMode,
                                        onOrbClick = viewModel::onVoiceOrbTapped,
                                        onToggleMute = { viewModel.voiceController.toggleMute() },
                                        onSubmitTypedHindiPrompt = { viewModel.handleVoicePrompt(it) },
                                        onBackToChat = { navigateTab(AabhaRoutes.CHAT) }
                                    )
                                }

                                composable(AabhaRoutes.MEMORY) {
                                    MemoryHistoryScreen(
                                        memories = memories,
                                        sessions = sessions,
                                        memoryEnabled = settings.memoryEnabled,
                                        onAddMemory = viewModel::addMemory,
                                        onUpdateMemory = viewModel::updateMemory,
                                        onDeleteMemory = viewModel::deleteMemory,
                                        onOpenSession = { session ->
                                            viewModel.openSession(session)
                                            navigateTab(AabhaRoutes.CHAT)
                                        },
                                        onDeleteSession = viewModel::deleteSession
                                    )
                                }

                                composable(AabhaRoutes.SETTINGS) {
                                    SettingsScreen(
                                        settings = settings,
                                        isSampleAiMode = viewModel.isSampleAiMode,
                                        onUpdateUserName = viewModel::updateUserName,
                                        onUpdateGlowIntensity = viewModel::updateGlowIntensity,
                                        onUpdateAutoSpeak = viewModel::updateAutoSpeak,
                                        onUpdateTtsPitch = viewModel::updateTtsPitch,
                                        onUpdateTtsSpeed = viewModel::updateTtsSpeed,
                                        onUpdateContinuousVoice = viewModel::updateContinuousVoice,
                                        onUpdateMemoryEnabled = viewModel::updateMemoryEnabled,
                                        onUpdateQuickCommands = viewModel::updateQuickCommands,
                                        onTestHindiVoice = {
                                            viewModel.voiceController.speak("नमस्ते ${settings.userName}! मैं आभा AI हूँ, आपकी मदद के लिए तैयार हूँ।")
                                        },
                                        onClearChatHistory = viewModel::clearAllChatHistory
                                    )
                                }

                                composable(AabhaRoutes.DEVICE_CONTROL) {
                                    DeviceControlScreen(
                                        isTorchOn = isTorchOn,
                                        hasFlashHardware = viewModel.hasFlashHardware,
                                        lastFeedback = lastDeviceFeedback,
                                        settingTargets = viewModel.systemSettingTargets,
                                        installedApps = installedApps,
                                        registeredHandlers = viewModel.registeredActionHandlers,
                                        onToggleTorch = viewModel::toggleTorchDirect,
                                        onOpenSetting = viewModel::openSystemSettingDirect,
                                        onLaunchApp = viewModel::launchInstalledAppDirect,
                                        onRunTextCommand = { cmd -> viewModel.sendChatPrompt(cmd) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            pendingConfirmation?.let { confirmation ->
                DeviceActionConfirmationDialog(
                    pending = confirmation,
                    onConfirm = viewModel::confirmPendingDeviceAction,
                    onDismiss = viewModel::dismissPendingConfirmation
                )
            }
        }
    }
}
