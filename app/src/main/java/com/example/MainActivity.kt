package com.example

import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.WinterWindAudioEngine
import com.example.model.GameCategory
import com.example.model.LobbyModal
import com.example.model.OlympusModalType
import com.example.model.ScreenMode
import com.example.ui.components.AuthLandscapeScreen
import com.example.ui.components.CloudGameScreen
import com.example.ui.components.GameDetailOverlay
import com.example.ui.components.LobbyBottomDock
import com.example.ui.components.LobbyCategoryBar
import com.example.ui.components.LobbyGameGrid
import com.example.ui.components.LobbyModalsHost
import com.example.ui.components.LobbyTopBar
import com.example.ui.components.SantaMascotPanel
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.WinterBackgroundLayer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.WinterArcadeTheme
import com.example.ui.theme.WinterPanelDark
import com.example.viewmodel.ArcadeUiState
import com.example.viewmodel.ArcadeViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.navigationBars())
        }
        setContent {
            WinterArcadeTheme {
                WinterArcadeApp()
            }
        }
    }
}

@Composable
fun WinterArcadeApp(
    viewModel: ArcadeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val windAudioEngine = remember { WinterWindAudioEngine() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isAppResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            windAudioEngine.stop()
        }
    }

    LaunchedEffect(uiState.screenMode, uiState.lobbyWindAudioEnabled, isAppResumed) {
        if (uiState.screenMode == ScreenMode.LOBBY && uiState.lobbyWindAudioEnabled && isAppResumed) {
            windAudioEngine.start()
        } else {
            windAudioEngine.stop()
        }
    }

    val view = LocalView.current
    LaunchedEffect(uiState.screenMode) {
        val activity = view.context as? Activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(activity.window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (uiState.screenMode == ScreenMode.CLOUD_GAME) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2500L)
            viewModel.clearToast()
        }
    }

    // Handle back navigation cleanly across overlays and screens
    val interceptBack = uiState.detailOverlayGame != null ||
        uiState.activeModal != LobbyModal.NONE ||
        uiState.olympusState.activeModal != OlympusModalType.NONE ||
        uiState.isGameSwitcherOpen ||
        uiState.screenMode == ScreenMode.CLOUD_GAME

    BackHandler(enabled = interceptBack) {
        when {
            uiState.detailOverlayGame != null -> viewModel.closeGameDetail()
            uiState.activeModal != LobbyModal.NONE -> viewModel.closeModal()
            uiState.olympusState.activeModal != OlympusModalType.NONE -> viewModel.closeOlympusModal()
            uiState.isGameSwitcherOpen -> viewModel.setGameSwitcherOpen(false)
            uiState.screenMode == ScreenMode.CLOUD_GAME -> viewModel.exitGameToLobby()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState.screenMode) {
            ScreenMode.LOBBY -> {
                WinterLobbyScreen(
                    uiState = uiState,
                    onSelectCategory = viewModel::selectCategory,
                    onGameCardClick = viewModel::openGameDetail,
                    onCloudPlayClick = { viewModel.launchCloudGame(uiState.selectedGame) },
                    onQuickAddBalance = viewModel::quickTopUp,
                    onClaimGift = viewModel::claimDailyGift,
                    onOpenModal = viewModel::openModal,
                    onLogoutClick = viewModel::goToAuthScreen
                )
            }

            ScreenMode.CLOUD_GAME -> {
                CloudGameScreen(
                    activeGame = uiState.activePlayingGame,
                    allGames = uiState.allGames,
                    favoriteIds = uiState.favoriteIds,
                    balance = uiState.balance,
                    pingMs = uiState.cloudPingMs,
                    isCloudBooting = uiState.isCloudBooting,
                    olympusState = uiState.olympusState,
                    isSwitcherOpen = uiState.isGameSwitcherOpen,
                    onToggleSwitcher = viewModel::setGameSwitcherOpen,
                    onSelectGame = viewModel::switchActiveGame,
                    onPrevGame = { viewModel.switchToAdjacentGame(-1) },
                    onNextGame = { viewModel.switchToAdjacentGame(1) },
                    onOpenCurrentGameDetail = { viewModel.openGameDetail(uiState.activePlayingGame) },
                    onStepBet = viewModel::stepOlympusBet,
                    onSpin = viewModel::spinOlympus,
                    onToggleAnte = viewModel::toggleOlympusAnte,
                    onToggleTurbo = viewModel::toggleOlympusTurbo,
                    onToggleSound = viewModel::toggleOlympusSound,
                    onToggleAutoPlay = viewModel::toggleOlympusAutoPlay,
                    onRequestBuyFeature = viewModel::requestBuyFreeSpin,
                    onConfirmBuyFeature = viewModel::confirmBuyFreeSpin,
                    onOpenPaytable = { viewModel.openOlympusModal(OlympusModalType.PAYTABLE_HISTORY) },
                    onDismissOlympusModal = viewModel::closeOlympusModal,
                    onContinueAfterOlympusModal = viewModel::dismissOlympusModalAndContinue,
                    onExitToLobby = viewModel::exitGameToLobby,
                    onExitToLogin = viewModel::goToAuthScreen
                )
            }

            ScreenMode.AUTH -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    AuthLandscapeScreen(
                        authErrorMessage = uiState.authErrorMessage,
                        isSecurityBusy = uiState.isSecurityBusy,
                        onClearError = viewModel::clearAuthError,
                        onLogin = viewModel::loginWithPassword,
                        onEnterAsGuest = viewModel::enterAsGuest
                    )
                }
            }
        }

        // Game Detail Overlay Sheet (Stats, User Reviews, 'Mainkan Sekarang' CTA)
        val detailGame = uiState.detailOverlayGame
        GameDetailOverlay(
            game = detailGame,
            allGames = uiState.allGames,
            reviews = if (detailGame != null) uiState.reviewsByGame[detailGame.id].orEmpty() else emptyList(),
            isFavorite = detailGame != null && uiState.favoriteIds.contains(detailGame.id),
            isGuestSession = uiState.isGuestSession,
            onClose = viewModel::closeGameDetail,
            onLaunchGame = viewModel::launchCloudGame,
            onSelectRelatedGame = { related ->
                if (uiState.screenMode == ScreenMode.CLOUD_GAME) {
                    viewModel.switchActiveGame(related)
                } else {
                    viewModel.openGameDetail(related)
                }
            },
            onToggleFavorite = viewModel::toggleFavorite,
            onSubmitReview = viewModel::submitReview
        )

        // Lobby Modals (Transfer, Transactions, Deposit, Withdraw, Inbox, Event, Promo, Live Chat, Profile)
        LobbyModalsHost(
            activeModal = uiState.activeModal,
            user = uiState.activeUser,
            isGuestSession = uiState.isGuestSession,
            registeredPlayers = uiState.registeredPlayers,
            balance = uiState.balance,
            favoriteCount = uiState.favoriteIds.size,
            transactions = uiState.transactions,
            inboxMessages = uiState.inboxMessages,
            chatMessages = uiState.chatMessages,
            lobbyWindAudioEnabled = uiState.lobbyWindAudioEnabled,
            profileBindError = uiState.profileBindError,
            modalSecurityError = uiState.modalSecurityError,
            isSecurityBusy = uiState.isSecurityBusy,
            onToggleWindAudio = viewModel::toggleLobbyWindAudio,
            onDismiss = viewModel::closeModal,
            onTransfer = viewModel::transferCoins,
            onDeposit = viewModel::performDeposit,
            onWithdraw = viewModel::performWithdraw,
            onBindAccount = viewModel::bindGuestAccountInProfile,
            onChangePin = viewModel::changeTransactionPin,
            onClaimInbox = viewModel::claimInboxItem,
            onClaimEvent = viewModel::claimEventBonus,
            onClaimPromo = viewModel::claimPromoBonus,
            onSendChat = viewModel::sendChatMessage,
            onGoToAuth = viewModel::goToAuthScreen
        )

        // Floating Toast Notification Pill
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 56.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(WinterPanelDark.copy(alpha = 0.96f))
                    .border(2.dp, GoldPrimary, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = uiState.toastMessage.orEmpty(),
                    color = GoldBright,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun WinterLobbyScreen(
    uiState: ArcadeUiState,
    onSelectCategory: (GameCategory) -> Unit,
    onGameCardClick: (com.example.model.GameItem) -> Unit,
    onCloudPlayClick: () -> Unit,
    onQuickAddBalance: () -> Unit,
    onClaimGift: () -> Unit,
    onOpenModal: (LobbyModal) -> Unit,
    onLogoutClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-bleed Winter Background
        WinterBackgroundLayer()

        // 2. Main Landscape Lobby Structure inside safe insets
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val compact = maxHeight < 450.dp
            val mascotWidth = (maxWidth * 0.23f).coerceIn(135.dp, 260.dp)

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header: Top Bar + Category Row
                Column {
                    LobbyTopBar(
                        user = uiState.activeUser,
                        balance = uiState.balance,
                        unreadInboxCount = uiState.unreadInboxCount,
                        hasUnreadEvent = uiState.hasUnreadEvent,
                        compact = compact,
                        onProfileClick = { onOpenModal(LobbyModal.PROFIL) },
                        onQuickAddBalance = onQuickAddBalance,
                        onTransferClick = { onOpenModal(LobbyModal.TRANSFER) },
                        onInboxClick = { onOpenModal(LobbyModal.INBOX) },
                        onEventClick = { onOpenModal(LobbyModal.EVENT) },
                        onGiftClick = onClaimGift,
                        onTransactionsClick = { onOpenModal(LobbyModal.TRANSACTIONS) },
                        onLogoutClick = onLogoutClick
                    )

                    LobbyCategoryBar(
                        activeCategory = uiState.activeCategory,
                        compact = compact,
                        onSelectCategory = onSelectCategory
                    )
                }

                // Main Stage: Left Santa Mascot + Right 5x2 Game Grid
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            start = if (compact) 6.dp else 12.dp,
                            end = if (compact) 10.dp else 18.dp,
                            top = 2.dp,
                            bottom = 2.dp
                        ),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp)
                ) {
                    SantaMascotPanel(
                        modifier = Modifier
                            .width(mascotWidth)
                            .fillMaxHeight()
                    )

                    LobbyGameGrid(
                        games = uiState.filteredGames,
                        selectedGameId = uiState.selectedGame.id,
                        compact = compact,
                        onGameClick = onGameCardClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                // Bottom Navigation Dock
                LobbyBottomDock(
                    activeCategory = uiState.activeCategory,
                    isGuestSession = uiState.isGuestSession,
                    compact = compact,
                    onLiveChatClick = { onOpenModal(LobbyModal.LIVE_CHAT) },
                    onPromoClick = { onOpenModal(LobbyModal.PROMO) },
                    onHomeClick = { onSelectCategory(GameCategory.POPULER) },
                    onDepositClick = { onOpenModal(LobbyModal.DEPOSIT) },
                    onWithdrawClick = { onOpenModal(LobbyModal.WITHDRAW) },
                    onProfilClick = { onOpenModal(LobbyModal.PROFIL) },
                    onCloudPlayClick = onCloudPlayClick
                )
            }
        }

        // 3. Light Foreground Falling Snowflakes & Ice Crystals Overlay (non-interactive)
        SnowfallOverlay(particleCount = 28)
    }
}
