package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.GameCategory
import com.example.model.GameItem
import com.example.model.OlympusCell
import com.example.model.OlympusGameState
import com.example.model.OlympusModalType
import com.example.model.OlympusSymbolType
import com.example.ui.theme.BadgeRedBottom
import com.example.ui.theme.BadgeRedTop
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanLight
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IceBlueBorder
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.TextMutedIce
import com.example.ui.theme.WinterPanelDark
import com.example.ui.theme.WinterPanelNavy
import com.example.viewmodel.ArcadeViewModel

private val RibbonClipShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val notch = w * 0.06f
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w - notch, h * 0.5f)
    lineTo(w, h)
    lineTo(0f, h)
    lineTo(notch, h * 0.5f)
    close()
}

@Composable
fun CloudGameScreen(
    activeGame: GameItem,
    allGames: List<GameItem>,
    favoriteIds: Set<Int>,
    balance: Long,
    pingMs: Int,
    isCloudBooting: Boolean,
    olympusState: OlympusGameState,
    isSwitcherOpen: Boolean,
    onToggleSwitcher: (Boolean) -> Unit,
    onSelectGame: (GameItem) -> Unit,
    onPrevGame: () -> Unit,
    onNextGame: () -> Unit,
    onOpenCurrentGameDetail: () -> Unit,
    onStepBet: (Int) -> Unit,
    onSpin: () -> Unit,
    onToggleAnte: () -> Unit,
    onToggleTurbo: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onRequestBuyFeature: (superMode: Boolean) -> Unit,
    onConfirmBuyFeature: (superMode: Boolean) -> Unit,
    onOpenPaytable: () -> Unit,
    onDismissOlympusModal: () -> Unit,
    onContinueAfterOlympusModal: () -> Unit,
    onExitToLobby: () -> Unit,
    onExitToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var switcherFilter by remember { mutableStateOf(GameCategory.POPULER) }

    val switcherGames = remember(switcherFilter, allGames, favoriteIds) {
        when (switcherFilter) {
            GameCategory.POPULER, GameCategory.GAME -> allGames
            GameCategory.NEW -> allGames.filter { it.categoryTag == "new" }
            GameCategory.FAVORITE -> allGames.filter { favoriteIds.contains(it.id) }
            GameCategory.BANDAR -> allGames.filter { it.isBandarGame }
        }
    }

    // FULL-SCREEN GATES OF OLYMPUS 1000 ARENA (No top bar box)
    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed Mount Olympus Background across the entire screen
        Image(
            painter = painterResource(R.drawable.olympus_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
        ) {
            val compact = maxHeight < 420.dp
            val barHeight = if (compact) 54.dp else 64.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 3-COLUMN ARENA STAGE (Left Panels | Center 6x5 Grid | Right Emblem + Zeus)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(
                            start = if (compact) 12.dp else 20.dp,
                            end = if (compact) 12.dp else 20.dp,
                            top = if (compact) 6.dp else 10.dp,
                            bottom = if (compact) 2.dp else 4.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT COLUMN: BELI FITUR, TARUHAN SPESIAL, & LIGHTNING BOX
                    OlympusLeftColumn(
                        olympusState = olympusState,
                        compact = compact,
                        onBuyFeatureClick = { onRequestBuyFeature(false) },
                        onToggleAnteClick = onToggleAnte,
                        modifier = Modifier
                            .weight(0.19f)
                            .fillMaxHeight()
                    )

                    // CENTER COLUMN: BANNER + 6x5 GRID + BOTTOM WINGS
                    OlympusCenterBoard(
                        board = olympusState.board,
                        roundSerial = olympusState.roundSerial,
                        compact = compact,
                        modifier = Modifier
                            .weight(0.61f)
                            .fillMaxHeight()
                    )

                    // RIGHT COLUMN: GATES OF OLYMPUS LOGO + SUPER SCATTER RIBBON + FLOATING ZEUS
                    OlympusRightColumn(
                        activeGame = activeGame,
                        olympusState = olympusState,
                        compact = compact,
                        modifier = Modifier
                            .weight(0.20f)
                            .fillMaxHeight()
                    )
                }

                // BOTTOM OLYMPUS CONTROL BAR
                OlympusBottomControlBar(
                    balance = balance,
                    olympusState = olympusState,
                    compact = compact,
                    barHeight = barHeight,
                    onOpenPaytable = onOpenPaytable,
                    onOpenSwitcher = { onToggleSwitcher(!isSwitcherOpen) },
                    onToggleSound = onToggleSound,
                    onStepBet = onStepBet,
                    onSpin = onSpin,
                    onToggleAutoPlay = onToggleAutoPlay,
                    onToggleTurbo = onToggleTurbo
                )
            }
        }

        // Expandable Full Game Switcher & Navigation Drawer (Opened via Gear '⚙' button)
        androidx.compose.animation.AnimatedVisibility(
            visible = isSwitcherOpen,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .zIndex(10f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WinterPanelDark.copy(alpha = 0.96f))
                    .border(1.5.dp, CyanGlow)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activeGame.title} • ${pingMs}ms",
                            color = GoldBright,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        listOf(
                            GameCategory.POPULER,
                            GameCategory.NEW,
                            GameCategory.FAVORITE,
                            GameCategory.BANDAR
                        ).forEach { cat ->
                            val selected = switcherFilter == cat
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) GoldPrimary else Color(0xFF1E3A8A))
                                    .border(1.dp, if (selected) Color.White else IceBlueBorder, RoundedCornerShape(50))
                                    .clickable { switcherFilter = cat }
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.label,
                                    color = if (selected) Color(0xFF1E1B4B) else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPrevGame, modifier = Modifier.testTag("prev_game_button")) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Game Sebelumnya", tint = Color.White)
                        }
                        IconButton(onClick = onNextGame, modifier = Modifier.testTag("next_game_button")) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Game Berikutnya", tint = Color.White)
                        }
                        IconButton(onClick = onOpenCurrentGameDetail, modifier = Modifier.testTag("ingame_detail_button")) {
                            Icon(Icons.Rounded.Info, contentDescription = "Info & Ulasan Game", tint = GoldBright)
                        }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(Brush.verticalGradient(listOf(RoyalBlueTop, RoyalBlueBottom)))
                                .border(1.dp, CyanLight, RoundedCornerShape(50))
                                .clickable {
                                    onToggleSwitcher(false)
                                    onExitToLobby()
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("exit_to_lobby_option"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.DoorFront, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(14.dp))
                            Text("Lobby", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(Brush.verticalGradient(listOf(BadgeRedTop, BadgeRedBottom)))
                                .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(50))
                                .clickable {
                                    onToggleSwitcher(false)
                                    onExitToLogin()
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("exit_to_login_option"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text("Exit", color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { onToggleSwitcher(false) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup Menu Game", tint = Color.White)
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(switcherGames, key = { it.id }) { game ->
                            val isCurrent = game.id == activeGame.id
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .width(172.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) Color(0xFF1D4ED8) else Color(0xFF0F2342))
                                    .border(
                                        if (isCurrent) 2.dp else 1.dp,
                                        if (isCurrent) GoldBright else IceBlueBorder.copy(alpha = 0.4f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectGame(game) }
                                    .padding(6.dp)
                                    .testTag("switcher_drawer_game_${game.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GameArtworkImage(
                                    game = game,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = game.title,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isCurrent) "SEDANG DIMAINKAN" else game.provider,
                                        color = if (isCurrent) GoldBright else TextMutedIce,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Big / Mega / Sensational Win Celebration Overlay
            OlympusBigWinOverlay(
                tierTitle = olympusState.bigWinTierTitle,
                winAmount = olympusState.bigWinAmount,
                modifier = Modifier.zIndex(15f)
            )

            // In-Game Modals (Buy Feature 100x/500x, Free Spin Start/Retrigger/End, Paytable & History)
            OlympusModalsHost(
                olympusState = olympusState,
                balance = balance,
                onDismiss = onDismissOlympusModal,
                onConfirmBuy = onConfirmBuyFeature,
                onContinueAfterModal = onContinueAfterOlympusModal
            )

            // Cloud Booting Overlay
            if (isCloudBooting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xEB050B16))
                        .zIndex(25f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = CyanGlow)
                        Text(
                            text = "Memuat Cloud Stream: ${activeGame.title}...",
                            color = GoldBright,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Gates of Olympus 1000 Engine • 60 FPS • Sinkronisasi saldo aktif",
                            color = TextMutedIce,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
            }
        }
    }
}

@Composable
private fun OlympusLeftColumn(
    olympusState: OlympusGameState,
    compact: Boolean,
    onBuyFeatureClick: () -> Unit,
    onToggleAnteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldFrameBrush = Brush.verticalGradient(
        listOf(Color(0xFFFFFBE0), Color(0xFFFFDC60), Color(0xFFB36300), Color(0xFFFFD75A))
    )
    val controlsDisabled = olympusState.isSpinning || olympusState.isFreeSpinActive

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. BELI FITUR Card (Royal Blue inside Gold Frame)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .shadow(6.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(goldFrameBrush)
                .clickable(enabled = !controlsDisabled, onClick = onBuyFeatureClick)
                .padding(3.dp)
                .alpha(if (controlsDisabled) 0.6f else 1f)
                .testTag("olympus_buy_feature_button")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF3B6FE0), Color(0xFF10287A), Color(0xFF071345))
                        )
                    )
                    .border(1.dp, Color(0xFF7A3E00), RoundedCornerShape(9.dp))
                    .padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BELI\nFITUR",
                    color = Color(0xFFE4F4FF),
                    fontSize = if (compact) 11.sp else 13.5.sp,
                    lineHeight = if (compact) 12.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatCompactRupiah(olympusState.buyFsCost),
                    color = GoldBright,
                    fontSize = if (compact) 10.5.sp else 13.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }

        // 2. TARUHAN SPESIAL Card (Gold-Amber with AKTIF/MATI Toggle)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .shadow(6.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(goldFrameBrush)
                .clickable(enabled = !controlsDisabled, onClick = onToggleAnteClick)
                .padding(3.dp)
                .alpha(if (controlsDisabled) 0.6f else 1f)
                .testTag("olympus_ante_toggle")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFF6C45A), Color(0xFFC47915), Color(0xFF7A3C05))
                        )
                    )
                    .border(1.dp, Color(0xFF7A3E00), RoundedCornerShape(9.dp))
                    .padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TARUHAN\nSPESIAL",
                    color = Color.White,
                    fontSize = if (compact) 10.sp else 12.sp,
                    lineHeight = if (compact) 11.sp else 13.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = formatCompactRupiah(olympusState.totalBet),
                    color = Color(0xFFFFF8DC),
                    fontSize = if (compact) 10.5.sp else 12.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF14110C))
                        .border(1.dp, Color(0xFFD69A28), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (olympusState.anteEnabled) "AKTIF" else "MATI",
                        color = Color.White,
                        fontSize = if (compact) 8.5.sp else 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 13.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (olympusState.anteEnabled) Color(0xFF22C55E) else Color(0xFF64748B))
                            .padding(2.dp),
                        contentAlignment = if (olympusState.anteEnabled) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }
        }

        // 3. DARK MULTIPLIER / LIGHTNING BOX (Matches reference bottom-left box)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(12.dp))
                .background(goldFrameBrush)
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (compact) 62.dp else 86.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF531325), Color(0xFF2B0711))
                        )
                    )
                    .border(1.dp, Color(0xFF7A3E00), RoundedCornerShape(9.dp))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = GoldPrimary.copy(alpha = if (olympusState.freeSpinTotalMult > 0 || olympusState.lastRoundMult > 0) 0.16f else 0.12f),
                    modifier = Modifier.size(if (compact) 46.dp else 64.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val activeMult = if (olympusState.isFreeSpinActive) olympusState.freeSpinTotalMult else olympusState.lastRoundMult
                    if (olympusState.isFreeSpinActive) {
                        Text(
                            text = "TOTAL PENGALI",
                            color = Color(0xFFFDE68A),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "x${activeMult.coerceAtLeast(1)}",
                            color = GoldBright,
                            fontSize = if (compact) 18.sp else 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else if (activeMult > 1) {
                        Text("PENGALI TERAKHIR", color = TextMutedIce, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text("x$activeMult", color = GoldBright, fontSize = if (compact) 18.sp else 22.sp, fontWeight = FontWeight.Black)
                    } else {
                        Text(
                            text = "ORB s/d",
                            color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "x500",
                            color = GoldBright.copy(alpha = 0.9f),
                            fontSize = if (compact) 16.sp else 20.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OlympusCenterBoard(
    board: List<List<OlympusCell>>,
    roundSerial: Long,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val goldFrameBrush = Brush.verticalGradient(
        listOf(Color(0xFFFFFBE0), Color(0xFFFFDC60), Color(0xFFE09400), Color(0xFFB36300), Color(0xFFFFD75A))
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val bannerHeight = if (compact) 20.dp else 26.dp
        val availH = (maxHeight - bannerHeight * 0.55f).coerceAtLeast(140.dp)
        val idealW = availH * (6f / 5f)
        val boardW = minOf(maxWidth, idealW)
        val boardH = boardW * (5f / 6f)

        Box(
            modifier = Modifier
                .width(boardW)
                .height(boardH + bannerHeight * 0.55f),
            contentAlignment = Alignment.TopCenter
        ) {
            // Burgundy-Gold 6x5 Board Frame
            Box(
                modifier = Modifier
                    .padding(top = bannerHeight * 0.45f)
                    .width(boardW)
                    .height(boardH)
                    .shadow(14.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(goldFrameBrush)
                    .padding(if (compact) 4.dp else 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF8A3A00), Color(0xFF3A1000))))
                        .padding(2.dp)
                ) {
                    // 6 Columns x 5 Rows
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        for (colIdx in 0 until 6) {
                            val colBg = if (colIdx % 2 == 0) Color(0xFF8E0F18) else Color(0xFFA8161F)
                            val colCells = board.getOrNull(colIdx).orEmpty()

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(colBg)
                                    .then(
                                        if (colIdx < 5) Modifier.border(
                                            width = 0.75.dp,
                                            color = Color(0x44FFD269)
                                        ) else Modifier
                                    )
                            ) {
                                for (rowIdx in 0 until 5) {
                                    val cell = colCells.getOrNull(rowIdx)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (cell != null) {
                                            OlympusSymbolCell(
                                                cell = cell,
                                                colIdx = colIdx,
                                                rowIdx = rowIdx,
                                                roundSerial = roundSerial
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Top Arched Purple/Gold Banner: "SIMBOL DIBAYAR DI MANA SAJA DI LAYAR"
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(3f)
                    .shadow(8.dp, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFA51C6A), Color(0xFF5B0A3C))))
                    .border(
                        width = 2.dp,
                        color = Color(0xFFFFD54A),
                        shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
                    .padding(horizontal = if (compact) 14.dp else 22.dp, vertical = if (compact) 2.dp else 4.dp)
            ) {
                Text(
                    text = "SIMBOL DIBAYAR DI MANA SAJA DI LAYAR",
                    color = Color(0xFFFFE46B),
                    fontSize = if (compact) 9.sp else 11.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }

            // Decorative Golden Wings centered at bottom edge of board
            Image(
                painter = painterResource(R.drawable.olympus_wings),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = if (compact) 7.dp else 10.dp)
                    .width(boardW * 0.34f)
                    .height(if (compact) 18.dp else 24.dp)
                    .zIndex(2f)
            )
        }
    }
}

@Composable
private fun OlympusSymbolCell(
    cell: OlympusCell,
    colIdx: Int,
    rowIdx: Int,
    roundSerial: Long
) {
    val dropOffset = remember(cell.id, roundSerial) { Animatable(if (cell.isFresh) -120f else 0f) }

    LaunchedEffect(cell.id, cell.isFresh, roundSerial) {
        if (cell.isFresh) {
            kotlinx.coroutines.delay((colIdx * 28L) + (rowIdx * 12L))
            dropOffset.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        } else {
            dropOffset.snapTo(0f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "win_pulse")
    val winPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "win_pulse_val"
    )

    val popScale by animateFloatAsState(
        targetValue = if (cell.isPopping) 0f else 1f,
        animationSpec = tween(220),
        label = "pop_scale"
    )

    val scale = when {
        cell.isPopping -> popScale
        cell.isWinning || cell.isHighlighted -> winPulse
        else -> 1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .then(
                if (cell.isWinning || cell.isHighlighted) {
                    Modifier.background(
                        Brush.radialGradient(listOf(Color(0x88FFE678), Color.Transparent)),
                        CircleShape
                    )
                } else Modifier
            )
            .graphicsLayer {
                translationY = dropOffset.value
                scaleX = scale
                scaleY = scale
                rotationZ = if (cell.isPopping) 75f else 0f
                alpha = if (cell.isPopping) popScale else 1f
            },
        contentAlignment = Alignment.Center
    ) {
        if (cell.symbol == OlympusSymbolType.MULTIPLIER) {
            // Glowing Purple-Gold Multiplier Orb
            Box(
                modifier = Modifier
                    .fillMaxSize(0.86f)
                    .aspectRatio(1f)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White,
                                Color(0xFFFFB3FF),
                                Color(0xFFC03EE0),
                                Color(0xFF5A0D8C),
                                Color(0xFF2A0450)
                            )
                        )
                    )
                    .border(2.5.dp, Color(0xFFFFD54A), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "x${cell.multiplierValue}",
                    color = Color(0xFFFFE066),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
        } else {
            cell.symbol.drawableRes?.let { res ->
                Image(
                    painter = painterResource(res),
                    contentDescription = cell.symbol.displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.88f)
                )
            }
        }
    }
}

@Composable
private fun OlympusRightColumn(
    activeGame: GameItem,
    olympusState: OlympusGameState,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val floatTransition = rememberInfiniteTransition(label = "zeus_float")
    val floatOffset by floatTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "zeus_y"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Gates of OLYMPUS 1000 Emblem + SUPER SCATTER Ribbon
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF7B2FC4), Color(0xFF3D0A7A))))
                    .border(
                        2.5.dp,
                        Color(0xFFFFD54A),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Gates of",
                    color = Color(0xFFFFE9A0),
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "OLYMPUS",
                    color = GoldBright,
                    fontSize = if (compact) 14.sp else 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "1000",
                    color = Color(0xFFFFE46B),
                    fontSize = if (compact) 15.sp else 20.sp,
                    lineHeight = if (compact) 15.sp else 20.sp,
                    fontWeight = FontWeight.Black
                )
                if (!activeGame.title.contains("Olympus", ignoreCase = true)) {
                    Text(
                        text = activeGame.cardTitle,
                        color = CyanLight,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Red SUPER SCATTER Ribbon overlapping bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = if (compact) 8.dp else 10.dp)
                    .fillMaxWidth(0.96f)
                    .clip(RibbonClipShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFF3B3B), Color(0xFFB50D16), Color(0xFF7A0309))))
                    .border(1.5.dp, Color(0xFFFFD54A), RibbonClipShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SUPER SCATTER",
                    color = Color(0xFFFFE066),
                    fontSize = if (compact) 8.5.sp else 10.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))

        // Floating Zeus Character + Active Free Spin Badge
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.olympus_zeus),
                contentDescription = "Zeus Gates of Olympus",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationY = floatOffset }
            )

            if (olympusState.isFreeSpinActive) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xE6280046))
                        .border(2.dp, GoldBright, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FREE SPIN: ${olympusState.freeSpinsLeft}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "PENGALI x${olympusState.freeSpinTotalMult.coerceAtLeast(1)}",
                        color = GoldBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun OlympusBottomControlBar(
    balance: Long,
    olympusState: OlympusGameState,
    compact: Boolean,
    barHeight: Dp,
    onOpenPaytable: () -> Unit,
    onOpenSwitcher: () -> Unit,
    onToggleSound: () -> Unit,
    onStepBet: (Int) -> Unit,
    onSpin: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onToggleTurbo: () -> Unit
) {
    val spinTransition = rememberInfiniteTransition(label = "spin_rot")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(600, easing = LinearEasing)),
        label = "spin_angle"
    )
    val betChangeDisabled = olympusState.isSpinning || olympusState.isFreeSpinActive

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 8.dp else 14.dp, vertical = if (compact) 4.dp else 7.dp),
        contentAlignment = Alignment.Center
    ) {
        // Burgundy & Gold Bar Background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .shadow(10.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF7A1A0A), Color(0xFF3A0703))))
                .border(2.5.dp, Color(0xFFFFC93A), RoundedCornerShape(16.dp))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
        ) {
            // 3 Circular Utility Icons: i, Settings, Volume
            OlympusCircleIconButton(
                onClick = onOpenPaytable,
                contentDescription = "Tabel Pembayaran & Riwayat Spin",
                compact = compact,
                modifier = Modifier.testTag("olympus_info_button")
            ) {
                Text("i", color = Color.White, fontSize = if (compact) 14.sp else 17.sp, fontWeight = FontWeight.Black)
            }
            OlympusCircleIconButton(
                onClick = onOpenSwitcher,
                contentDescription = "Pengaturan & Pilih Game Lain",
                compact = compact,
                modifier = Modifier.testTag("olympus_settings_button")
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (compact) 16.dp else 19.dp))
            }
            OlympusCircleIconButton(
                onClick = onToggleSound,
                contentDescription = if (olympusState.soundEnabled) "Bisukan Suara" else "Aktifkan Suara",
                compact = compact,
                modifier = Modifier.testTag("olympus_sound_button")
            ) {
                Icon(
                    imageVector = if (olympusState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                )
            }

            // KREDIT Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF4A0E0A), Color(0xFF1E0302))))
                    .border(1.5.dp, Color(0xFFFFC93A), RoundedCornerShape(12.dp))
                    .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 3.dp else 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Column {
                    Text("KREDIT", color = Color(0xFFFFCC33), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = ArcadeViewModel.formatRupiah(balance),
                        color = Color.White,
                        fontSize = if (compact) 10.sp else 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        modifier = Modifier.testTag("game_hud_balance")
                    )
                }
            }

            // TARUHAN Capsule with up/down steppers
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF4A0E0A), Color(0xFF1E0302))))
                    .border(1.5.dp, Color(0xFFFFC93A), RoundedCornerShape(12.dp))
                    .padding(start = if (compact) 8.dp else 11.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column {
                    Text("TARUHAN", color = Color(0xFFFFCC33), fontSize = if (compact) 8.sp else 9.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = ArcadeViewModel.formatRupiah(olympusState.totalBet),
                        color = Color.White,
                        fontSize = if (compact) 10.sp else 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
                Column {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !betChangeDisabled) { onStepBet(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Naikkan Taruhan", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(18.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !betChangeDisabled) { onStepBet(-1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Turunkan Taruhan", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // CENTRAL WINGED STATUS MESSAGE PILL
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(R.drawable.olympus_msg_wings_l),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(if (compact) 28.dp else 36.dp)
                            .offset(x = 8.dp)
                            .zIndex(0f)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .widthIn(min = 120.dp)
                            .zIndex(1f)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.verticalGradient(listOf(Color(0xFF4F0E33), Color(0xFF28051A))))
                            .border(1.5.dp, Color(0xFFFFC93A), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = olympusState.statusMessage,
                            color = if (olympusState.statusMessage.contains("MENANG") || olympusState.statusMessage.startsWith("x")) GoldBright else Color.White,
                            fontSize = if (compact) 9.5.sp else 11.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("game_result_text")
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.olympus_msg_wings_l),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(if (compact) 28.dp else 36.dp)
                            .offset(x = (-8).dp)
                            .graphicsLayer { scaleX = -1f }
                            .zIndex(0f)
                    )
                }
            }

            // RIGHT CLUSTER: (-), GIANT GOLD SPIN + MAIN OTOMATIS, (+), TURBO
            OlympusCircleIconButton(
                onClick = { onStepBet(-1) },
                enabled = !betChangeDisabled,
                contentDescription = "Kurangi Taruhan",
                compact = compact,
                modifier = Modifier.testTag("olympus_bet_minus_button")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (compact) 18.dp else 22.dp))
            }

            // Giant Spin + MAIN OTOMATIS pill (unclipped above/below bar)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(barHeight)
                    .padding(horizontal = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = if (compact) (-8).dp else (-10).dp)
                        .size(if (compact) 48.dp else 56.dp)
                        .shadow(10.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF3A3A3A), Color(0xFF000000))
                            )
                        )
                        .border(3.dp, Color(0xFFFFC93A), CircleShape)
                        .clickable(enabled = !olympusState.isSpinning, onClick = onSpin)
                        .testTag("spin_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Autorenew,
                        contentDescription = "Putar Spin",
                        tint = Color.White,
                        modifier = Modifier
                            .size(if (compact) 30.dp else 36.dp)
                            .graphicsLayer {
                                rotationZ = if (olympusState.isSpinning) spinAngle else 0f
                            }
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 2.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (olympusState.autoPlayEnabled)
                                Brush.verticalGradient(listOf(Color(0xFFFF6A5A), Color(0xFFC0121C)))
                            else
                                Brush.verticalGradient(listOf(Color(0xFF27272A), Color(0xFF09090B)))
                        )
                        .border(
                            1.dp,
                            if (olympusState.autoPlayEnabled) Color(0xFFFFD54A) else Color(0xFFE9E9E9),
                            RoundedCornerShape(7.dp)
                        )
                        .clickable(onClick = onToggleAutoPlay)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                        .testTag("olympus_autoplay_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (olympusState.autoPlayEnabled) "STOP AUTO" else "MAIN OTOMATIS",
                        color = Color.White,
                        fontSize = if (compact) 7.5.sp else 8.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }

            OlympusCircleIconButton(
                onClick = { onStepBet(1) },
                enabled = !betChangeDisabled,
                contentDescription = "Tambah Taruhan",
                compact = compact,
                modifier = Modifier.testTag("olympus_bet_plus_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (compact) 18.dp else 22.dp))
            }

            // TURBO Toggle
            OlympusCircleIconButton(
                onClick = onToggleTurbo,
                active = olympusState.turboEnabled,
                contentDescription = "Mode Spin Turbo",
                compact = compact,
                modifier = Modifier.testTag("olympus_turbo_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = if (olympusState.turboEnabled) Color(0xFFFFE46B) else GoldBright,
                    modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                )
            }
        }
    }
}

@Composable
private fun OlympusCircleIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    compact: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 32.dp else 38.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.verticalGradient(listOf(Color(0xFFD06A00), Color(0xFF7A2A00)))
                    else Brush.radialGradient(listOf(Color(0xFF555555), Color(0xFF111111)))
                )
                .border(
                    width = 2.dp,
                    color = if (active) GoldBright else Color(0xFFE9E9E9),
                    shape = CircleShape
                )
                .alpha(if (enabled) 1f else 0.45f),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

private fun formatCompactRupiah(amount: Long): String {
    return String.format("%,d", amount.coerceAtLeast(0L)).replace(',', '.')
}
