package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.BanglaUtils
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.FundScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.MyDepositsScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.ServerSettingsDialog
import com.example.ui.theme.AlertRed
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight
import com.example.ui.theme.Paper

@Composable
fun NabodigontoApp(viewModel: NabodigontoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        uiState.isRestoringSession -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkDeep),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Dawn, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "নবদিগন্ত ফোরাম",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Text(
                        text = "তথ্য লোড হচ্ছে...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }
        }

        !uiState.isLoggedIn || uiState.data == null -> {
            LoginScreen(
                uiState = uiState,
                onLogin = viewModel::login,
                onSaveServerUrl = viewModel::saveScriptUrl,
                onTestServer = viewModel::testServerConnection,
                onClearError = viewModel::clearLoginError,
                onClearPing = viewModel::clearPingStatus,
            )
        }

        else -> {
            AuthenticatedShell(
                uiState = uiState,
                onSelectTab = viewModel::selectTab,
                onRefresh = viewModel::refreshAll,
                onLogout = viewModel::logout,
                onSaveServerUrl = viewModel::saveScriptUrl,
                onTestServer = viewModel::testServerConnection,
                onClearPing = viewModel::clearPingStatus,
                onClearSnack = viewModel::clearSnackMessage,
                onRecordDeposit = viewModel::recordDeposit,
                onAddExpense = viewModel::addExpense,
                onReviewExpense = viewModel::reviewExpense,
                onPublishNotice = viewModel::publishNotice,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedShell(
    uiState: MainUiState,
    onSelectTab: (AppTab) -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onSaveServerUrl: (String) -> Unit,
    onTestServer: (String) -> Unit,
    onClearPing: () -> Unit,
    onClearSnack: () -> Unit,
    onRecordDeposit: (memberId: String, month: Int, amount: Double?, date: String, ref: String, onSuccess: () -> Unit) -> Unit,
    onAddExpense: (date: String, desc: String, type: String, amount: Double, onSuccess: () -> Unit) -> Unit,
    onReviewExpense: (expenseId: String, decision: String, note: String) -> Unit,
    onPublishNotice: (title: String, body: String, onSuccess: () -> Unit) -> Unit,
) {
    val data = uiState.data ?: return
    val isAdmin = data.user.isAdmin
    val tabs = remember(isAdmin) {
        if (isAdmin) AppTab.entries
        else AppTab.entries.filter { it != AppTab.ADMIN }
    }

    // Back navigation returns to home tab before exiting app
    BackHandler(enabled = uiState.activeTab != AppTab.MY_DEPOSITS) {
        onSelectTab(AppTab.MY_DEPOSITS)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.snackMessage) {
        val msg = uiState.snackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearSnack()
        }
    }

    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var showServerDialog by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Paper,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { snack ->
                    Snackbar(
                        snackbarData = snack,
                        containerColor = if (uiState.snackIsError) AlertRed else Ink,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CardSurface,
                        titleContentColor = Ink,
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Ink),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Dawn)
                                )
                            }
                            Column {
                                Text(
                                    text = data.settings.orgName.ifBlank { "নবদিগন্ত ফোরাম" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Ink,
                                )
                                Text(
                                    text = "${uiState.activeTab.labelBn} · বছর ${BanglaUtils.toBanglaNumber(data.settings.year)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !uiState.isRefreshing,
                            modifier = Modifier.testTag("refresh_button"),
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    color = Paddy,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "তথ্য রিফ্রেশ করুন",
                                    tint = Paddy,
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                onClearPing()
                                showServerDialog = true
                            },
                            modifier = Modifier.testTag("top_server_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "সার্ভার সেটিংস",
                                tint = InkMuted,
                            )
                        }
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.testTag("logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "লগ আউট",
                                tint = InkMuted,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CardSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        tabs.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelBn,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelBn,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PaddyDark,
                                    selectedTextColor = PaddyDark,
                                    indicatorColor = PaddyLight,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CardSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.labelBn,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PaddyDark,
                                    selectedTextColor = PaddyDark,
                                    indicatorColor = PaddyLight,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = uiState.activeTab,
                    label = "tab_crossfade",
                    modifier = Modifier.weight(1f),
                ) { currentTab ->
                    when (currentTab) {
                        AppTab.MY_DEPOSITS -> MyDepositsScreen(
                            deposits = data.myDeposits,
                            isAdmin = isAdmin,
                        )
                        AppTab.FUND -> FundScreen(fund = data.fund)
                        AppTab.MEMBERS -> MembersScreen(
                            members = data.members,
                            isAdmin = isAdmin,
                            year = data.settings.year,
                        )
                        AppTab.NOTICES -> NoticesScreen(notices = data.notices)
                        AppTab.ADMIN -> {
                            if (isAdmin) {
                                AdminScreen(
                                    data = data,
                                    isBusy = uiState.isBusy,
                                    onRecordDeposit = onRecordDeposit,
                                    onAddExpense = onAddExpense,
                                    onReviewExpense = onReviewExpense,
                                    onPublishNotice = onPublishNotice,
                                )
                            } else {
                                MyDepositsScreen(deposits = data.myDeposits, isAdmin = false)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CardSurface,
            title = { Text("লগ আউট করবেন?") },
            text = { Text("আপনার বর্তমান সেশন বন্ধ হবে এবং পুনরায় প্রবেশ করতে পিন লাগবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                    modifier = Modifier.testTag("confirm_logout_button"),
                ) {
                    Text("লগ আউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("থাকুন", color = InkMuted)
                }
            },
        )
    }

    if (showServerDialog) {
        ServerSettingsDialog(
            currentUrl = uiState.scriptUrl,
            isPinging = uiState.isPinging,
            pingStatus = uiState.pingStatus,
            pingSuccess = uiState.pingSuccess,
            onDismiss = { showServerDialog = false },
            onTest = onTestServer,
            onSave = {
                onSaveServerUrl(it)
                showServerDialog = false
            },
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.MY_DEPOSITS -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.FUND -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    AppTab.MEMBERS -> if (selected) Icons.Rounded.Group else Icons.Outlined.Group
    AppTab.NOTICES -> if (selected) Icons.Rounded.Campaign else Icons.Outlined.Campaign
    AppTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}
