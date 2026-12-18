package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.i18n.LocalStrings
import com.example.model.ContentType
import com.example.model.ThemeMode
import com.example.ui.components.AppTopBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiToolScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.StudioScreen
import com.example.viewmodel.MainViewModel

enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DASHBOARD("dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    STUDIO("studio", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    CALENDAR("calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    LIBRARY("library", Icons.Rounded.LibraryBooks, Icons.Outlined.LibraryBooks),
    ACCOUNT("account", Icons.Rounded.Person, Icons.Outlined.Person),
}

@Composable
fun ContentAiAppShell(viewModel: MainViewModel) {
    val s = LocalStrings.current
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val contentItems by viewModel.contentItems.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val creditHistory by viewModel.creditHistory.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val systemLogs by viewModel.systemLogs.collectAsStateWithLifecycle()
    val planConfigs by viewModel.planConfigs.collectAsStateWithLifecycle()
    val managedUsers by viewModel.managedUsers.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val totalTokens by viewModel.totalTokens.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var activeTool by remember { mutableStateOf<ContentType?>(null) }
    var showAdmin by remember { mutableStateOf(false) }

    val darkTheme = themeMode == ThemeMode.DARK
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toast) {
        val current = toast ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(current.text)
        viewModel.clearToast()
    }

    val tabLabel: (MainTab) -> String = { tab ->
        when (tab) {
            MainTab.DASHBOARD -> s.navDashboard
            MainTab.STUDIO -> s.navStudio
            MainTab.CALENDAR -> s.navCalendar
            MainTab.LIBRARY -> s.navLibrary
            MainTab.ACCOUNT -> s.navAccount
        }
    }

    val topBarTitle = when {
        showAdmin -> s.adminTitle
        activeTool != null -> when (activeTool) {
            ContentType.IDEAS -> s.toolIdeasTitle
            ContentType.SCRIPT -> s.toolScriptTitle
            ContentType.CAPTION -> s.toolCaptionTitle
            ContentType.HASHTAGS -> s.toolHashtagTitle
            ContentType.IMAGE_ANALYSIS -> s.toolImageTitle
            ContentType.REWRITER -> s.toolRewriterTitle
            ContentType.MARKETING -> s.toolMarketingTitle
            null -> s.appName
        }
        else -> s.appName
    }

    val onTopBarBack: (() -> Unit)? = when {
        showAdmin -> { { showAdmin = false } }
        activeTool != null -> {
            {
                activeTool = null
                viewModel.resetGenerationState()
            }
        }
        else -> null
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                    AppTopBar(
                        title = topBarTitle,
                        language = language,
                        themeMode = themeMode,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onToggleTheme = viewModel::toggleTheme,
                        onBack = onTopBarBack,
                    )
                }
            },
            bottomBar = {
                if (!useRail && activeTool == null && !showAdmin) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    activeTool = null
                                    showAdmin = false
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab),
                                    )
                                },
                                label = { Text(tabLabel(tab), maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(
                        if (activeTool != null || showAdmin || useRail) {
                            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        } else Modifier
                    ),
            ) {
                if (useRail && activeTool == null && !showAdmin) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    activeTool = null
                                    showAdmin = false
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab),
                                    )
                                },
                                label = { Text(tabLabel(tab)) },
                                modifier = Modifier.testTag("rail_${tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier.widthIn(max = 960.dp)
                    when {
                        showAdmin -> AdminScreen(
                            language = language,
                            darkTheme = darkTheme,
                            users = managedUsers,
                            plans = planConfigs,
                            announcements = announcements,
                            logs = systemLogs,
                            totalContentCount = contentItems.size,
                            totalTokens = totalTokens,
                            onAdjustCredits = viewModel::adminAdjustCredits,
                            onToggleSuspend = viewModel::adminToggleSuspend,
                            onChangeTier = viewModel::adminChangeTier,
                            onUpdatePlan = viewModel::adminUpdatePlan,
                            onAddAnnouncement = viewModel::adminAddAnnouncement,
                            onDeleteAnnouncement = viewModel::adminDeleteAnnouncement,
                            onClearLogs = viewModel::adminClearLogs,
                            onBack = { showAdmin = false },
                            modifier = contentModifier,
                        )

                        activeTool != null -> AiToolScreen(
                            type = activeTool!!,
                            darkTheme = darkTheme,
                            creditBalance = currentUser?.creditBalance ?: 0,
                            generationState = generationState,
                            onGenerate = { topic, platform, mode, duration, tone, imageUri ->
                                viewModel.generateContent(
                                    type = activeTool!!,
                                    topic = topic,
                                    platform = platform,
                                    subOption = mode,
                                    durationSeconds = duration,
                                    tone = tone,
                                    imageUri = imageUri,
                                )
                            },
                            onSaveToLibrary = { platform, res ->
                                viewModel.saveGeneratedToLibrary(activeTool!!, platform, res)
                            },
                            onScheduleToCalendar = { platform, res, date ->
                                viewModel.scheduleGeneratedToCalendar(platform, res, date)
                            },
                            onCopiedToast = { msg -> viewModel.showToast(msg) },
                            onBack = {
                                activeTool = null
                                viewModel.resetGenerationState()
                            },
                            modifier = contentModifier,
                        )

                        currentTab == MainTab.DASHBOARD -> DashboardScreen(
                            language = language,
                            darkTheme = darkTheme,
                            user = currentUser,
                            contentItems = contentItems,
                            calendarEvents = calendarEvents,
                            announcements = announcements,
                            onOpenStudio = { currentTab = MainTab.STUDIO },
                            onSelectTool = {
                                viewModel.resetGenerationState()
                                activeTool = it
                            },
                            onOpenLibrary = { currentTab = MainTab.LIBRARY },
                            onOpenAccount = { currentTab = MainTab.ACCOUNT },
                            modifier = contentModifier,
                        )

                        currentTab == MainTab.STUDIO -> StudioScreen(
                            darkTheme = darkTheme,
                            creditBalance = currentUser?.creditBalance ?: 0,
                            onSelectTool = {
                                viewModel.resetGenerationState()
                                activeTool = it
                            },
                            modifier = contentModifier,
                        )

                        currentTab == MainTab.CALENDAR -> CalendarScreen(
                            language = language,
                            events = calendarEvents,
                            onAddEvent = viewModel::addCalendarEvent,
                            onUpdateEvent = viewModel::updateCalendarEvent,
                            onDeleteEvent = viewModel::deleteCalendarEvent,
                            modifier = contentModifier,
                        )

                        currentTab == MainTab.LIBRARY -> LibraryScreen(
                            language = language,
                            items = contentItems,
                            onUpdateItem = viewModel::updateLibraryItem,
                            onDeleteItem = viewModel::deleteLibraryItem,
                            onCopiedToast = { msg -> viewModel.showToast(msg) },
                            modifier = contentModifier,
                        )

                        currentTab == MainTab.ACCOUNT -> AccountScreen(
                            language = language,
                            themeMode = themeMode,
                            user = currentUser,
                            plans = planConfigs,
                            creditHistory = creditHistory,
                            onSetLanguage = viewModel::setLanguage,
                            onSetTheme = viewModel::setTheme,
                            onSaveProfile = viewModel::saveProfile,
                            onOpenAdmin = { showAdmin = true },
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}
