package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomNavTab
import com.example.data.UserProfile
import com.example.ui.ActiveScreen
import com.example.ui.CrownChessUiState
import com.example.ui.CrownChessViewModel
import com.example.ui.components.AdminAnnouncementBanner
import com.example.ui.components.AdminEffectsOverlay
import com.example.ui.components.CrownBottomNavBar
import com.example.ui.components.MovableOwnerButton
import com.example.ui.components.OwnerAdminPanelSheet
import com.example.ui.components.TopAccountHeader
import com.example.ui.screens.ChessMatchScreen
import com.example.ui.screens.DiamondArenaBackground
import com.example.ui.screens.ItemInventoryScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.MatchmakingScreen
import com.example.ui.screens.PlayLobbyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CrownChessTheme
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.LocalCrownPalette

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CrownChessViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            CrownChessTheme(themeMode = state.themeMode) {
                CrownChessRoot(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun CrownChessRoot(
    state: CrownChessUiState,
    viewModel: CrownChessViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Handle system Back cleanly when in Matchmaking, Match, or non-Play tabs
    BackHandler(enabled = state.activeScreen != ActiveScreen.Loading && state.activeScreen != ActiveScreen.Lobby) {
        when (state.activeScreen) {
            ActiveScreen.Matchmaking -> viewModel.cancelMatchmaking()
            ActiveScreen.Match -> viewModel.returnToLobbyFromMatch()
            else -> Unit
        }
    }

    BackHandler(enabled = state.activeScreen == ActiveScreen.Lobby && state.selectedTab != BottomNavTab.PLAY) {
        viewModel.selectTab(BottomNavTab.PLAY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = Color.Transparent
        ) { _ ->
            AnimatedContent(
                targetState = state.activeScreen,
                transitionSpec = {
                    fadeIn(tween(320)) togetherWith fadeOut(tween(240))
                },
                label = "root_screen_transition"
            ) { screen ->
                when (screen) {
                    ActiveScreen.Loading -> {
                        LoadingScreen(progress = state.loadingProgress)
                    }

                    ActiveScreen.Lobby -> {
                        CrownLobbyScaffold(
                            state = state,
                            viewModel = viewModel
                        )
                    }

                    ActiveScreen.Matchmaking -> {
                        MatchmakingScreen(
                            profile = state.profile,
                            matchmaking = state.matchmaking,
                            onCancel = viewModel::cancelMatchmaking,
                            onEnterNow = viewModel::enterMatchedGameImmediately
                        )
                    }

                    ActiveScreen.Match -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            AdminAnnouncementBanner(
                                text = state.adminState.announcementText,
                                visible = state.adminState.isAnnouncementVisible,
                                onDismiss = viewModel::dismissAdminAnnouncement,
                                modifier = Modifier.statusBarsPadding()
                            )
                            ChessMatchScreen(
                                profile = state.profile,
                                match = state.match,
                                showCoordinates = state.showCoordinates,
                                showLegalMoveDots = state.showLegalMoveDots,
                                onSquareTapped = viewModel::onSquareTapped,
                                onChoosePromotion = viewModel::choosePromotionMove,
                                onDismissPromotion = viewModel::dismissPromotionDialog,
                                onHintClick = viewModel::useHint,
                                onUndoClick = viewModel::undoLastTurn,
                                onResignClick = viewModel::resignMatch,
                                onRematchClick = viewModel::rematch,
                                onBackToLobby = viewModel::returnToLobbyFromMatch,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Live Owner Admin Event Weather / Particle Effects Overlay (Meteor, Blizzard, etc.)
        if (state.activeScreen != ActiveScreen.Loading) {
            AdminEffectsOverlay(
                activeEffects = state.adminState.activeEffects,
                intensity = state.adminState.eventIntensity
            )

            // Movable / Draggable Owner Floating Button
            MovableOwnerButton(
                adminState = state.adminState,
                onPositionChanged = viewModel::updateOwnerButtonPosition,
                onOpenPanel = { viewModel.setAdminPanelOpen(true) }
            )
        }

        // Profile Summary Dialog (Free Account — directs name change to Settings)
        if (state.showProfileDialog) {
            AccountProfileDialog(
                profile = state.profile,
                onDismiss = { viewModel.setShowProfileDialog(false) },
                onGoToSettings = {
                    viewModel.setShowProfileDialog(false)
                    viewModel.selectTab(BottomNavTab.SETTINGS)
                }
            )
        }

        // Owner-Only Admin Panel Sheet
        if (state.adminState.isAdminPanelOpen) {
            OwnerAdminPanelSheet(
                adminState = state.adminState,
                isInMatch = state.activeScreen == ActiveScreen.Match,
                onDismiss = { viewModel.setAdminPanelOpen(false) },
                onToggleEffect = viewModel::toggleAdminEffect,
                onStopAllEffects = viewModel::stopAllAdminEffects,
                onIntensityChange = viewModel::setEventIntensity,
                onPublishAnnouncement = viewModel::publishAdminAnnouncement,
                onDismissAnnouncement = viewModel::dismissAdminAnnouncement,
                onGrantGems = viewModel::adminGrantGems,
                onGrantElo = viewModel::adminGrantElo,
                onGrantHints = viewModel::adminGrantHints,
                onUnlockAllSkins = viewModel::adminUnlockAllSkins,
                onForceBotMistake = viewModel::adminForceBotMistake,
                onResetButtonPosition = { viewModel.updateOwnerButtonPosition(0.82f, 0.24f) }
            )
        }
    }
}

@Composable
private fun CrownLobbyScaffold(
    state: CrownChessUiState,
    viewModel: CrownChessViewModel
) {
    val palette = LocalCrownPalette.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))
            )
    ) {
        DiamondArenaBackground(diamondColor = palette.diamondTint)

        Column(modifier = Modifier.fillMaxSize()) {
            TopAccountHeader(
                profile = state.profile,
                onAccountClick = { viewModel.setShowProfileDialog(true) },
                onGemsClick = { viewModel.selectTab(BottomNavTab.SHOP) },
                onClaimDailyGems = viewModel::claimFreeDailyGems,
                modifier = Modifier.statusBarsPadding()
            )

            AdminAnnouncementBanner(
                text = state.adminState.announcementText,
                visible = state.adminState.isAnnouncementVisible,
                onDismiss = viewModel::dismissAdminAnnouncement
            )

            // Smooth animated switching across the 5 bottom tabs
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    (slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(240)))
                        .togetherWith(
                            slideOutHorizontally(tween(220)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(180))
                        )
                },
                label = "lobby_tab_transition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { tab ->
                when (tab) {
                    BottomNavTab.SHOP -> ShopScreen(
                        profile = state.profile,
                        onClaimDailyGems = viewModel::claimFreeDailyGems,
                        onBuyHintPack = viewModel::buyHintPack,
                        onBoardAction = viewModel::buyOrEquipBoard,
                        onPieceAction = viewModel::buyOrEquipPiece,
                        onAvatarAction = viewModel::buyOrEquipAvatar
                    )

                    BottomNavTab.ITEM -> ItemInventoryScreen(
                        profile = state.profile,
                        onEquipBoard = viewModel::buyOrEquipBoard,
                        onEquipPiece = viewModel::buyOrEquipPiece,
                        onEquipAvatar = viewModel::buyOrEquipAvatar,
                        onGoToShop = { viewModel.selectTab(BottomNavTab.SHOP) }
                    )

                    BottomNavTab.PLAY -> PlayLobbyScreen(
                        profile = state.profile,
                        selectedMode = state.selectedMode,
                        selectedDifficulty = state.selectedDifficulty,
                        onSelectMode = viewModel::selectMode,
                        onSelectDifficulty = viewModel::selectDifficulty,
                        onPlayClick = viewModel::startPlayMatchmaking
                    )

                    BottomNavTab.LEADERBOARD -> LeaderboardScreen(
                        entries = state.leaderboard
                    )

                    BottomNavTab.SETTINGS -> SettingsScreen(
                        profile = state.profile,
                        themeMode = state.themeMode,
                        soundEnabled = state.soundEnabled,
                        showCoordinates = state.showCoordinates,
                        showLegalMoveDots = state.showLegalMoveDots,
                        adminState = state.adminState,
                        onSavePlayerName = viewModel::updatePlayerNameFromSettings,
                        onSelectThemeMode = viewModel::setThemeMode,
                        onUpdateGameplayToggles = viewModel::updateGameplayToggles,
                        onToggleOwnerButtonVisible = viewModel::setOwnerButtonVisible,
                        onOpenAdminPanel = { viewModel.setAdminPanelOpen(true) }
                    )
                }
            }

            CrownBottomNavBar(
                selectedTab = state.selectedTab,
                onSelectTab = viewModel::selectTab
            )
        }
    }
}

@Composable
private fun AccountProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onGoToSettings: () -> Unit
) {
    val palette = LocalCrownPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(profile.equippedAvatar.bgColor)
                        .border(2.dp, CrownGold, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = profile.equippedAvatar.emoji, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = profile.playerName, color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Free Instant Account",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrownGoldBright
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMiniPill("ELO", "${profile.elo}")
                    StatMiniPill("WINS", "${profile.wins}")
                    StatMiniPill("STREAK", "${profile.winStreak}")
                    StatMiniPill("GEMS", "${profile.gems}")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You can change your player name anytime inside Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onGoToSettings,
                colors = ButtonDefaults.buttonColors(containerColor = CrownGold)
            ) {
                Text("Go to Settings", color = Color(0xFF1F1500), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        }
    )
}

@Composable
private fun StatMiniPill(label: String, value: String) {
    val palette = LocalCrownPalette.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = palette.textSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = CrownGoldBright)
    }
}
