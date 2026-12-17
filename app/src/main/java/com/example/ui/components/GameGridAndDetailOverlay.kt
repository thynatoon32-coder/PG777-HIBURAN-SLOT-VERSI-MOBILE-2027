package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.BadgeType
import com.example.model.GameItem
import com.example.model.UserReview
import com.example.ui.theme.BadgeRedBottom
import com.example.ui.theme.BadgeRedTop
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanLight
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IceBlueBorder
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.SantaRed
import com.example.ui.theme.TextDarkIndigo
import com.example.ui.theme.TextMutedIce
import com.example.ui.theme.WinterPanelDark
import com.example.ui.theme.WinterPanelNavy

@Composable
fun LobbyGameGrid(
    games: List<GameItem>,
    selectedGameId: Int,
    compact: Boolean,
    onGameClick: (GameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (games.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(WinterPanelDark.copy(alpha = 0.85f))
                    .border(1.5.dp, IceBlueBorder, RoundedCornerShape(18.dp))
                    .padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "Belum ada game di kategori ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = "Ketuk ikon hati di detail game untuk menambahkannya ke Favorite.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedIce,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val spacing = if (compact) 6.dp else 10.dp
        val cardHeight = ((maxHeight - spacing) / 2f).coerceAtLeast(92.dp)

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalArrangement = Arrangement.spacedBy(spacing),
            contentPadding = PaddingValues(vertical = 2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(games, key = { it.id }) { game ->
                LobbyGameCard(
                    game = game,
                    isSelected = game.id == selectedGameId,
                    compact = compact,
                    onClick = { onGameClick(game) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cardHeight)
                )
            }
        }
    }
}

@Composable
fun LobbyGameCard(
    game: GameItem,
    isSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = if (isSelected) {
        Brush.linearGradient(listOf(CyanLight, GoldBright, CyanGlow))
    } else {
        Brush.linearGradient(listOf(GoldBright, Color(0xFF93C5FD), GoldPrimary))
    }

    Box(
        modifier = modifier
            .shadow(if (isSelected) 10.dp else 6.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0B162C))
            .border(if (isSelected) 2.5.dp else 2.dp, borderBrush, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}")
    ) {
        GameArtworkImage(
            game = game,
            modifier = Modifier.fillMaxSize()
        )

        // Top-Left Ribbon (HOT / TOP / NEW)
        val badgeBrush = when (game.badge) {
            BadgeType.NEW -> Brush.linearGradient(listOf(GoldHighlight, GoldAmber))
            BadgeType.HOT, BadgeType.TOP -> Brush.linearGradient(listOf(BadgeRedTop, BadgeRedBottom))
        }
        val badgeTextColor = if (game.badge == BadgeType.NEW) TextDarkIndigo else Color.White

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(bottomEnd = 10.dp))
                .background(badgeBrush)
                .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = 2.dp)
        ) {
            Text(
                text = game.badge.name,
                color = badgeTextColor,
                fontSize = if (compact) 8.5.sp else 10.sp,
                fontWeight = FontWeight.Black
            )
        }

        // Top-Right Blue Player Count Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RoyalBlueTop.copy(alpha = 0.92f))
                .border(1.dp, Color(0xFFBAE6FD), RoundedCornerShape(50))
                .padding(horizontal = 6.dp, vertical = 1.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (compact) 9.dp else 10.dp)
            )
            Text(
                text = game.activePlayers.toString(),
                color = Color.White,
                fontSize = if (compact) 8.sp else 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Bottom Gradient Title & Provider Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xCC040914),
                            Color(0xF2030712)
                        )
                    )
                )
                .padding(horizontal = 5.dp, vertical = if (compact) 4.dp else 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = game.cardTitle,
                color = Color.White,
                fontSize = if (compact) 9.5.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = Shadow(Color.Black, androidx.compose.ui.geometry.Offset(0f, 1f), 3f)
                )
            )
            Text(
                text = game.provider,
                color = Color(0xFFE2E8F0),
                fontSize = if (compact) 7.5.sp else 8.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun GameArtworkImage(
    game: GameItem,
    modifier: Modifier = Modifier
) {
    val fallbackPainter = painterResource(id = game.localDrawableRes)
    if (game.remoteImageUrl != null) {
        AsyncImage(
            model = game.remoteImageUrl,
            contentDescription = game.title,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = fallbackPainter,
            contentDescription = game.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun GameDetailOverlay(
    game: GameItem?,
    allGames: List<GameItem>,
    reviews: List<UserReview>,
    isFavorite: Boolean,
    isGuestSession: Boolean = false,
    onClose: () -> Unit,
    onLaunchGame: (GameItem) -> Unit,
    onSelectRelatedGame: (GameItem) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onSubmitReview: (Int, Int, String) -> Unit
) {
    AnimatedVisibility(
        visible = game != null,
        enter = fadeIn() + scaleIn(initialScale = 0.94f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f)
    ) {
        if (game == null) return@AnimatedVisibility

        var draftRating by remember(game.id) { mutableIntStateOf(5) }
        var draftComment by remember(game.id) { mutableStateOf("") }
        var showReviewComposer by remember(game.id) { mutableStateOf(false) }

        val relatedGames = remember(game.id, allGames) {
            allGames.filter { it.id != game.id }.take(5)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC2040D1E))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .fillMaxHeight(0.90f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .border(2.5.dp, GoldPrimary, RoundedCornerShape(22.dp))
                    .testTag("game_detail_overlay"),
                shape = RoundedCornerShape(22.dp),
                color = WinterPanelDark
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(WinterPanelNavy, WinterPanelDark)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val isCompactHeight = maxHeight < 370.dp
                    val showSideBySideStatsAndReviews = maxWidth >= 680.dp

                    Column(modifier = Modifier.fillMaxSize()) {
                        // TOP BAR: Game Title Badge + Cloud Status + Close Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (game.badge == BadgeType.NEW) GoldPrimary else BadgeRedTop
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = game.badge.name,
                                        color = if (game.badge == BadgeType.NEW) TextDarkIndigo else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Text(
                                    text = game.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = GoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFF0C2447))
                                        .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(50))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${game.provider} • ${game.stats.serverNode}",
                                        color = CyanLight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_detail_overlay_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x33FFFFFF))
                                        .border(1.dp, Color(0x55FFFFFF), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Tutup Detail Game",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // MAIN LANDSCAPE BODY: Left Launch Card + Right Stats & Reviews
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // LEFT COLUMN: Game Preview, Description, 'Mainkan Sekarang' Button, Related Games
                            Column(
                                modifier = Modifier
                                    .weight(0.32f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(if (isCompactHeight) 96.dp else 132.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .border(2.dp, GoldBright, RoundedCornerShape(16.dp))
                                    ) {
                                        GameArtworkImage(
                                            game = game,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color(0xCC061024))
                                                    )
                                                )
                                        )
                                        IconButton(
                                            onClick = { onToggleFavorite(game.id) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .testTag("detail_favorite_button")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(WinterPanelDark.copy(alpha = 0.85f))
                                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = "Favoritkan Game",
                                                    tint = if (isFavorite) SantaRed else Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = GoldBright,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${game.stats.rating}/5.0",
                                                    color = Color.White,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                            Text(
                                                text = "${game.activePlayers} Online",
                                                color = CyanLight,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Text(
                                        text = game.description,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = Color(0xFFCBD5E1),
                                        maxLines = if (isCompactHeight) 2 else 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Primary Launch CTA: 'Mainkan Sekarang'
                                    Button(
                                        onClick = { onLaunchGame(game) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = TextDarkIndigo
                                        ),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .shadow(8.dp, RoundedCornerShape(50))
                                            .clip(RoundedCornerShape(50))
                                            .background(Brush.verticalGradient(listOf(GoldHighlight, GoldAmber)))
                                            .border(2.dp, GoldBorder, RoundedCornerShape(50))
                                            .testTag("launch_game_now_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isGuestSession) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = TextDarkIndigo,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (isGuestSession) "Ikat Akun untuk Main" else "Mainkan Sekarang",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.Black
                                                ),
                                                color = TextDarkIndigo
                                            )
                                        }
                                    }

                                    // Seamless Related Games Strip
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Pindah Cepat ke Game Lain:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanLight
                                        )
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(relatedGames, key = { it.id }) { sibling ->
                                                Row(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color(0xFF102A4C))
                                                        .border(1.dp, IceBlueBorder.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                                        .clickable { onSelectRelatedGame(sibling) }
                                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    GameArtworkImage(
                                                        game = sibling,
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clip(RoundedCornerShape(5.dp))
                                                    )
                                                    Text(
                                                        text = sibling.cardTitle,
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // RIGHT AREA: Both STATISTIK and ULASAN PENGGUNA cleanly visible & structured
                            if (showSideBySideStatsAndReviews) {
                                Row(
                                    modifier = Modifier
                                        .weight(0.68f)
                                        .fillMaxHeight(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // CENTER-RIGHT PANEL: BAGIAN STATISTIK
                                    GameStatisticsSection(
                                        game = game,
                                        modifier = Modifier
                                            .weight(0.48f)
                                            .fillMaxHeight()
                                    )

                                    // FAR-RIGHT PANEL: BAGIAN ULASAN PENGGUNA
                                    GameReviewsSection(
                                        game = game,
                                        reviews = reviews,
                                        showReviewComposer = showReviewComposer,
                                        draftRating = draftRating,
                                        draftComment = draftComment,
                                        onToggleComposer = { showReviewComposer = !showReviewComposer },
                                        onChangeRating = { draftRating = it },
                                        onChangeComment = { draftComment = it },
                                        onSubmit = {
                                            onSubmitReview(game.id, draftRating, draftComment)
                                            if (draftComment.isNotBlank()) {
                                                draftComment = ""
                                                showReviewComposer = false
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(0.52f)
                                            .fillMaxHeight()
                                    )
                                }
                            } else {
                                // Compact Landscape: Stacked scrollable Statistics + User Reviews
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(0.68f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    item {
                                        GameStatisticsSection(
                                            game = game,
                                            scrollable = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    item {
                                        GameReviewsSection(
                                            game = game,
                                            reviews = reviews,
                                            showReviewComposer = showReviewComposer,
                                            draftRating = draftRating,
                                            draftComment = draftComment,
                                            onToggleComposer = { showReviewComposer = !showReviewComposer },
                                            onChangeRating = { draftRating = it },
                                            onChangeComment = { draftComment = it },
                                            onSubmit = {
                                                onSubmitReview(game.id, draftRating, draftComment)
                                                if (draftComment.isNotBlank()) {
                                                    draftComment = ""
                                                    showReviewComposer = false
                                                }
                                            },
                                            scrollable = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameStatisticsSection(
    game: GameItem,
    scrollable: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF091B36))
            .border(1.5.dp, IceBlueBorder.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(12.dp)
            .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STATISTIK PERMAINAN",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    letterSpacing = 0.5.sp
                ),
                color = GoldBright
            )
            Text(
                text = "Live 60 FPS",
                color = EmeraldTop,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = "RTP Langsung",
                value = game.stats.rtp,
                icon = Icons.Rounded.TrendingUp,
                accent = EmeraldTop,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = "Max Win",
                value = game.stats.maxWin,
                icon = Icons.Rounded.EmojiEvents,
                accent = GoldBright,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = "Volatilitas",
                value = game.stats.volatility,
                icon = Icons.Rounded.Bolt,
                accent = CyanLight,
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = "Pemain Aktif",
                value = "${game.activePlayers} Online",
                icon = Icons.Rounded.Person,
                accent = CyanGlow,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMetricTile(
                label = "Rata-rata Sesi",
                value = "${game.stats.avgSessionMinutes} Menit",
                icon = Icons.Rounded.Schedule,
                accent = Color(0xFFF472B6),
                modifier = Modifier.weight(1f)
            )
            StatMetricTile(
                label = "Win Streak",
                value = game.stats.winStreakRate,
                icon = Icons.Rounded.Cloud,
                accent = EmeraldTop,
                modifier = Modifier.weight(1f)
            )
        }

        // Community Win Streak & Satisfaction Meter
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0C203D))
                .border(1.dp, IceBlueBorder.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Skor Kepuasan Pemain",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedIce
                )
                Text(
                    text = "${game.stats.rating}/5.0 ★ (${game.stats.winStreakRate} Positif)",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright
                )
            }
            LinearProgressIndicator(
                progress = { game.stats.rating / 5f },
                color = GoldPrimary,
                trackColor = Color(0xFF1E3A5F),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun GameReviewsSection(
    game: GameItem,
    reviews: List<UserReview>,
    showReviewComposer: Boolean,
    draftRating: Int,
    draftComment: String,
    onToggleComposer: () -> Unit,
    onChangeRating: (Int) -> Unit,
    onChangeComment: (String) -> Unit,
    onSubmit: () -> Unit,
    scrollable: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF091B36))
            .border(1.5.dp, IceBlueBorder.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header + Summary + Write Review Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ULASAN PENGGUNA",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = GoldBright
                )
                Text(
                    text = "${game.stats.rating} ★ • ${game.stats.reviewCount + reviews.size} ulasan",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMutedIce
                )
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(RoyalBlueTop)
                    .border(1.dp, IceBlueBorder, RoundedCornerShape(50))
                    .clickable(onClick = onToggleComposer)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("toggle_review_composer"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showReviewComposer) "Batal" else "+ Tulis Ulasan",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (showReviewComposer) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0C203D))
                    .border(1.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Rating:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMutedIce
                    )
                    (1..5).forEach { star ->
                        IconButton(onClick = { onChangeRating(star) }) {
                            Icon(
                                imageVector = if (star <= draftRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star Bintang",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draftComment,
                        onValueChange = onChangeComment,
                        placeholder = { Text("Tulis ulasan Anda...", fontSize = 11.5.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("review_comment_input")
                    )
                    Button(
                        onClick = onSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = TextDarkIndigo
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("submit_review_button")
                    ) {
                        Text("Kirim", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }

        if (scrollable) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(reviews, key = { it.id }) { review ->
                    UserReviewCard(review = review)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                reviews.forEach { review ->
                    UserReviewCard(review = review)
                }
            }
        }
    }
}

@Composable
private fun StatMetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C203D))
            .border(1.dp, IceBlueBorder.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedIce,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UserReviewCard(review: UserReview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0C203D))
            .border(1.dp, Color(0x3394A3B8), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GoldBright, GoldAmber))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = review.author.take(1).uppercase(),
                        color = TextDarkIndigo,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = review.author,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x284ADE80))
                        .border(1.dp, Color(0x554ADE80), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = review.badgeTag,
                        color = EmeraldTop,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { idx ->
                    Icon(
                        imageVector = if (idx < review.rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = review.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Text(
            text = review.comment,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = Color(0xFFE2E8F0)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ThumbUp,
                contentDescription = null,
                tint = CyanLight,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = "${review.helpfulCount} pemain terbantu",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8)
            )
        }
    }
}
