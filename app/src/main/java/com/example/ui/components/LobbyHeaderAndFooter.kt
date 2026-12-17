package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCategory
import com.example.model.UserAccount
import com.example.ui.theme.BadgeRedTop
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanLight
import com.example.ui.theme.DockBlueBottom
import com.example.ui.theme.DockBlueTop
import com.example.ui.theme.EmeraldBottom
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HollyGreen
import com.example.ui.theme.IceBlueBorder
import com.example.ui.theme.IconAmberBottom
import com.example.ui.theme.IconAmberTop
import com.example.ui.theme.IconGoldBottom
import com.example.ui.theme.IconGoldTop
import com.example.ui.theme.IconGreenBottom
import com.example.ui.theme.IconGreenTop
import com.example.ui.theme.IconPinkBottom
import com.example.ui.theme.IconPinkTop
import com.example.ui.theme.IconPurpleBottom
import com.example.ui.theme.IconPurpleTop
import com.example.ui.theme.IconRedBottom
import com.example.ui.theme.IconRedTop
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.SantaRed
import com.example.ui.theme.SantaRedDark
import com.example.ui.theme.TextDarkIndigo
import com.example.ui.theme.WinterPanelDark
import com.example.ui.theme.WinterPanelNavy
import com.example.viewmodel.ArcadeViewModel

@Composable
fun LobbyTopBar(
    user: UserAccount,
    balance: Long,
    unreadInboxCount: Int,
    hasUnreadEvent: Boolean,
    compact: Boolean,
    onProfileClick: () -> Unit,
    onQuickAddBalance: () -> Unit,
    onTransferClick: () -> Unit,
    onInboxClick: () -> Unit,
    onEventClick: () -> Unit,
    onGiftClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 4.dp else 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Profile Capsule + Balance Capsule
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Capsule
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(listOf(WinterPanelNavy.copy(alpha = 0.92f), WinterPanelDark.copy(alpha = 0.95f)))
                    )
                    .border(2.dp, GoldPrimary, RoundedCornerShape(50))
                    .clickable(onClick = onProfileClick)
                    .padding(start = 4.dp, end = if (compact) 12.dp else 16.dp, top = 3.dp, bottom = 3.dp)
                    .testTag("profile_capsule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 30.dp else 36.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GoldBright, GoldAmber)))
                        .border(1.5.dp, Color(0xFFFFFBEB), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Avatar Profil",
                        tint = Color(0xFF451A03),
                        modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = if (user.isGuest) "Pengunjung" else user.username,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = if (compact) 12.sp else 13.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (user.isGuest) GoldBright else Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = if (user.isGuest) "Belum Terikat" else "ID: ${user.userId}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compact) 9.5.sp else 10.5.sp,
                            fontWeight = if (user.isGuest) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (user.isGuest) CyanLight else Color(0xFFE2E8F0),
                        maxLines = 1
                    )
                }
            }

            // Balance Capsule
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(listOf(WinterPanelNavy.copy(alpha = 0.92f), WinterPanelDark.copy(alpha = 0.95f)))
                    )
                    .border(2.dp, GoldPrimary, RoundedCornerShape(50))
                    .padding(start = 6.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 24.dp else 28.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GoldHighlight, GoldDeep)))
                        .border(1.5.dp, Color(0xFF92400E), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        color = Color(0xFF78350F),
                        fontWeight = FontWeight.Black,
                        fontSize = if (compact) 12.sp else 14.sp
                    )
                }

                Text(
                    text = ArcadeViewModel.formatRupiah(balance),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = if (compact) 13.sp else 15.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = Color.White,
                    modifier = Modifier.testTag("balance_text")
                )

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (compact) 24.dp else 28.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(EmeraldTop, EmeraldBottom)))
                        .border(1.5.dp, EmeraldLight, CircleShape)
                        .clickable(onClick = onQuickAddBalance)
                        .testTag("quick_add_balance_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Koin Cepat",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Right: 6 Square Action Buttons (Kirim, Inbox, Event, Hadiah, Transaksi, Keluar)
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopSquareActionButton(
                label = "Kirim",
                icon = Icons.AutoMirrored.Rounded.Send,
                topColor = IconGreenTop,
                bottomColor = IconGreenBottom,
                compact = compact,
                testTag = "top_transfer_button",
                onClick = onTransferClick
            )
            TopSquareActionButton(
                label = "Inbox",
                icon = Icons.Rounded.CardGiftcard,
                topColor = IconPinkTop,
                bottomColor = IconPinkBottom,
                badgeCount = unreadInboxCount,
                compact = compact,
                testTag = "top_inbox_button",
                onClick = onInboxClick
            )
            TopSquareActionButton(
                label = "Event",
                icon = Icons.Rounded.EventAvailable,
                topColor = IconAmberTop,
                bottomColor = IconAmberBottom,
                badgeCount = if (hasUnreadEvent) 1 else 0,
                compact = compact,
                testTag = "top_event_button",
                onClick = onEventClick
            )
            TopSquareActionButton(
                label = "Hadiah",
                icon = Icons.Rounded.Notifications,
                topColor = IconPurpleTop,
                bottomColor = IconPurpleBottom,
                compact = compact,
                testTag = "top_gift_button",
                onClick = onGiftClick
            )
            TopSquareActionButton(
                label = "Transaksi",
                icon = Icons.Rounded.ReceiptLong,
                topColor = IconGoldTop,
                bottomColor = IconGoldBottom,
                iconTint = Color(0xFF451A03),
                compact = compact,
                testTag = "top_transactions_button",
                onClick = onTransactionsClick
            )
            TopSquareActionButton(
                label = "Keluar",
                icon = Icons.AutoMirrored.Rounded.Logout,
                topColor = IconRedTop,
                bottomColor = IconRedBottom,
                compact = compact,
                testTag = "top_logout_button",
                onClick = onLogoutClick
            )
        }
    }
}

@Composable
private fun TopSquareActionButton(
    label: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    iconTint: Color = Color.White,
    badgeCount: Int = 0,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(if (compact) 28.dp else 33.dp)
                    .shadow(4.dp, RoundedCornerShape(9.dp))
                    .clip(RoundedCornerShape(9.dp))
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = (-3).dp)
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(BadgeRedTop)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 9.sp else 10.sp,
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 1.5f), 3f)
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun LobbyCategoryBar(
    activeCategory: GameCategory,
    compact: Boolean,
    onSelectCategory: (GameCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryPill(
                label = GameCategory.POPULER.label,
                icon = Icons.Rounded.EmojiEvents,
                iconTint = if (activeCategory == GameCategory.POPULER) TextDarkIndigo else GoldBright,
                selected = activeCategory == GameCategory.POPULER,
                compact = compact,
                testTag = "cat_populer",
                onClick = { onSelectCategory(GameCategory.POPULER) }
            )
            CategoryPill(
                label = GameCategory.NEW.label,
                icon = Icons.Rounded.Star,
                iconTint = if (activeCategory == GameCategory.NEW) TextDarkIndigo else GoldBright,
                selected = activeCategory == GameCategory.NEW,
                compact = compact,
                testTag = "cat_new",
                onClick = { onSelectCategory(GameCategory.NEW) }
            )
            CategoryPill(
                label = GameCategory.FAVORITE.label,
                icon = Icons.Rounded.Favorite,
                iconTint = if (activeCategory == GameCategory.FAVORITE) SantaRed else Color(0xFFF472B6),
                selected = activeCategory == GameCategory.FAVORITE,
                compact = compact,
                testTag = "cat_favorite",
                onClick = { onSelectCategory(GameCategory.FAVORITE) }
            )
            CategoryPill(
                label = GameCategory.GAME.label,
                icon = Icons.Rounded.SportsEsports,
                iconTint = if (activeCategory == GameCategory.GAME) TextDarkIndigo else Color(0xFFBAE6FD),
                selected = activeCategory == GameCategory.GAME,
                compact = compact,
                testTag = "cat_game",
                onClick = { onSelectCategory(GameCategory.GAME) }
            )
            CategoryPill(
                label = GameCategory.BANDAR.label,
                icon = Icons.Rounded.Groups,
                iconTint = if (activeCategory == GameCategory.BANDAR) TextDarkIndigo else Color.White,
                selected = activeCategory == GameCategory.BANDAR,
                compact = compact,
                testTag = "cat_bandar",
                onClick = { onSelectCategory(GameCategory.BANDAR) }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Cloud Gaming Status Pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(WinterPanelDark.copy(alpha = 0.88f))
                .border(1.5.dp, CyanGlow, RoundedCornerShape(50))
                .padding(horizontal = if (compact) 9.dp else 12.dp, vertical = if (compact) 4.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Cloud,
                contentDescription = null,
                tint = CyanGlow,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp)
            )
            Text(
                text = "CLOUD GAMING LANGSUNG • 60 FPS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = CyanLight,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(EmeraldTop)
            )
        }
    }
}

@Composable
private fun CategoryPill(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bgBrush = if (selected) {
        Brush.verticalGradient(listOf(GoldHighlight, GoldDeep))
    } else {
        Brush.verticalGradient(listOf(RoyalBlueTop, RoyalBlueBottom))
    }
    val borderColor = if (selected) Color.White else IceBlueBorder
    val textColor = if (selected) TextDarkIndigo else Color.White

    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .shadow(if (selected) 6.dp else 3.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(bgBrush)
            .border(1.5.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 11.dp else 14.dp,
                vertical = if (compact) 5.dp else 7.dp
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(if (compact) 14.dp else 16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = if (compact) 11.sp else 12.5.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun LobbyBottomDock(
    activeCategory: GameCategory,
    isGuestSession: Boolean = false,
    compact: Boolean,
    onLiveChatClick: () -> Unit,
    onPromoClick: () -> Unit,
    onHomeClick: () -> Unit,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onProfilClick: () -> Unit,
    onCloudPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 4.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left pills: Live Chat + Promosi
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(GoldBright, GoldDeep)))
                    .border(2.dp, GoldBorder, RoundedCornerShape(50))
                    .clickable(onClick = onLiveChatClick)
                    .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 7.dp else 10.dp)
                    .testTag("dock_live_chat_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.HeadsetMic,
                    contentDescription = "Live Chat",
                    tint = TextDarkIndigo,
                    modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                )
                Text(
                    text = "Live Chat",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 11.5.sp else 13.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = TextDarkIndigo,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(RoyalBlueTop, RoyalBlueBottom)))
                    .border(2.dp, IceBlueBorder, RoundedCornerShape(50))
                    .clickable(onClick = onPromoClick)
                    .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 7.dp else 10.dp)
                    .testTag("dock_promo_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = "Promosi",
                    tint = Color.White,
                    modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                )
                Text(
                    text = "Promosi",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = if (compact) 11.5.sp else 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        // Center Royal Blue Navigation Pill (Beranda, Deposit, Withdraw, Profil)
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(8.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(Brush.verticalGradient(listOf(DockBlueTop, DockBlueBottom)))
                .border(2.dp, Color(0xFF60A5FA), RoundedCornerShape(50))
                .padding(horizontal = if (compact) 12.dp else 24.dp, vertical = if (compact) 3.dp else 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockNavItem(
                    label = "Beranda",
                    icon = Icons.Rounded.Home,
                    selected = activeCategory == GameCategory.POPULER,
                    compact = compact,
                    testTag = "dock_home_button",
                    onClick = onHomeClick
                )
                DockNavItem(
                    label = "Deposit",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    selected = false,
                    compact = compact,
                    testTag = "dock_deposit_button",
                    onClick = onDepositClick
                )
                DockNavItem(
                    label = "Withdraw",
                    icon = Icons.Rounded.Autorenew,
                    selected = false,
                    compact = compact,
                    testTag = "dock_withdraw_button",
                    onClick = onWithdrawClick
                )
                DockNavItem(
                    label = "Profil",
                    icon = Icons.Rounded.Person,
                    selected = false,
                    compact = compact,
                    testTag = "dock_profil_button",
                    onClick = onProfilClick
                )
            }
        }

        // Right Primary CTA: CLOUD PLAY with festive Santa Hat perched on top-right
        Box(contentAlignment = Alignment.TopEnd) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(10.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(GoldHighlight, GoldAmber)))
                    .border(2.5.dp, GoldBorder, RoundedCornerShape(50))
                    .clickable(onClick = onCloudPlayClick)
                    .padding(
                        horizontal = if (compact) 14.dp else 22.dp,
                        vertical = if (compact) 6.dp else 9.dp
                    )
                    .testTag("cloud_play_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 26.dp else 30.dp)
                        .clip(CircleShape)
                        .background(if (isGuestSession) Color(0xFF451A03) else Color(0xFF0C4A6E))
                        .border(1.5.dp, if (isGuestSession) GoldBright else CyanLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGuestSession) Icons.Rounded.Lock else Icons.Rounded.Cloud,
                        contentDescription = if (isGuestSession) "Game Terkunci untuk Pengunjung" else null,
                        tint = if (isGuestSession) GoldBright else CyanLight,
                        modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = if (isGuestSession) "TERKUNCI" else "CLOUD",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = if (compact) 11.sp else 13.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = if (compact) 12.sp else 14.sp
                        ),
                        color = TextDarkIndigo
                    )
                    Text(
                        text = if (isGuestSession) "IKAT AKUN" else "PLAY",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = if (compact) 11.sp else 13.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = if (compact) 12.sp else 14.sp
                        ),
                        color = TextDarkIndigo
                    )
                }
            }

            // Festive Santa Hat on top-right of CLOUD PLAY matching reference screenshot
            SantaHatBadge(
                modifier = Modifier
                    .offset(x = 6.dp, y = (-12).dp)
                    .size(if (compact) 26.dp else 32.dp)
            )
        }
    }
}

@Composable
private fun DockNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) CyanLight else Color.White,
            modifier = Modifier.size(if (compact) 17.dp else 20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 9.5.sp else 11.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = if (selected) GoldBright else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SantaHatBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Red hat body
        val hatPath = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            quadraticTo(w * 0.42f, h * 0.12f, w * 0.88f, h * 0.42f)
            quadraticTo(w * 0.74f, h * 0.62f, w * 0.78f, h * 0.76f)
            close()
        }
        drawPath(
            path = hatPath,
            brush = Brush.linearGradient(listOf(SantaRed, SantaRedDark))
        )

        // Fluffy white brim
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.08f, h * 0.66f),
            size = androidx.compose.ui.geometry.Size(w * 0.74f, h * 0.22f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
        )

        // Pom-pom ball
        drawCircle(
            color = Color.White,
            radius = w * 0.14f,
            center = Offset(w * 0.88f, h * 0.46f)
        )

        // Tiny holly leaf accent
        drawCircle(
            color = HollyGreen,
            radius = w * 0.07f,
            center = Offset(w * 0.22f, h * 0.82f)
        )
    }
}
