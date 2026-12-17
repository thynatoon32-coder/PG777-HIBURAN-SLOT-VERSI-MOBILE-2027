package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OlympusGameState
import com.example.model.OlympusModalType
import com.example.model.OlympusSymbolType
import com.example.ui.theme.BadgeRedBottom
import com.example.ui.theme.BadgeRedTop
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextDarkIndigo
import com.example.ui.theme.TextMutedIce
import com.example.viewmodel.ArcadeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun OlympusBigWinOverlay(
    tierTitle: String?,
    winAmount: Long,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (tierTitle != null) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "big_win_scale"
    )

    AnimatedVisibility(
        visible = tierTitle != null,
        enter = fadeIn() + scaleIn(initialScale = 0.45f),
        exit = fadeOut() + scaleOut(targetScale = 0.85f),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB31A0028)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF6B108E), Color(0xFF280340))
                        )
                    )
                    .border(3.dp, GoldBright, RoundedCornerShape(28.dp))
                    .padding(horizontal = 42.dp, vertical = 24.dp)
            ) {
                Text(
                    text = tierTitle.orEmpty(),
                    color = GoldBright,
                    fontSize = (36f * scale).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = ArcadeViewModel.formatRupiah(winAmount),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun OlympusModalsHost(
    olympusState: OlympusGameState,
    balance: Long,
    onDismiss: () -> Unit,
    onConfirmBuy: (superMode: Boolean) -> Unit,
    onContinueAfterModal: () -> Unit
) {
    val modal = olympusState.activeModal
    if (modal == OlympusModalType.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8060918))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (modal == OlympusModalType.PAYTABLE_HISTORY ||
                        modal == OlympusModalType.CONFIRM_BUY_FS ||
                        modal == OlympusModalType.CONFIRM_BUY_SUPER
                    ) {
                        onDismiss()
                    }
                }
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .heightIn(max = 350.dp)
                .shadow(20.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF420B6E), Color(0xFF19032E))))
                .border(3.dp, GoldBright, RoundedCornerShape(20.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(16.dp)
        ) {
            when (modal) {
                OlympusModalType.CONFIRM_BUY_FS,
                OlympusModalType.CONFIRM_BUY_SUPER -> {
                    val isSuperDefault = modal == OlympusModalType.CONFIRM_BUY_SUPER
                    BuyFeatureChoiceDialog(
                        olympusState = olympusState,
                        balance = balance,
                        highlightSuper = isSuperDefault,
                        onDismiss = onDismiss,
                        onBuyStandard = { onConfirmBuy(false) },
                        onBuySuper = { onConfirmBuy(true) }
                    )
                }

                OlympusModalType.FREE_SPIN_START -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "SELAMAT!",
                            color = GoldBright,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Anda memenangkan ${olympusState.freeSpinsLeft} FREE SPIN" +
                                if (olympusState.isSuperFreeSpin) " (FITUR SUPER: Orb Pengganda Lebih Sering)" else "!",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Setiap Orb Pengganda (x2–x500) yang muncul saat menang akan dijumlahkan sepanjang ronde Free Spin.",
                            color = TextMutedIce,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        OlympusGoldButton(
                            label = "MULAI FREE SPIN",
                            onClick = onContinueAfterModal,
                            modifier = Modifier.testTag("olympus_start_fs_button")
                        )
                    }
                }

                OlympusModalType.FREE_SPIN_RETRIGGER -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "+5 FREE SPIN!",
                            color = GoldBright,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Anda mendapatkan 3 Scatter atau lebih! Sisa putaran sekarang ${olympusState.freeSpinsLeft}.",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        OlympusGoldButton(
                            label = "LANJUTKAN",
                            onClick = onContinueAfterModal,
                            modifier = Modifier.testTag("olympus_retrigger_continue_button")
                        )
                    }
                }

                OlympusModalType.FREE_SPIN_END -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "FREE SPIN SELESAI",
                            color = GoldBright,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Total Kemenangan Ronde Bonus",
                            color = TextMutedIce,
                            fontSize = 13.sp
                        )
                        Text(
                            text = ArcadeViewModel.formatRupiah(olympusState.freeSpinTotalWin),
                            color = EmeraldTop,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                        OlympusGoldButton(
                            label = "KUMPULKAN",
                            onClick = onContinueAfterModal,
                            modifier = Modifier.testTag("olympus_collect_fs_button")
                        )
                    }
                }

                OlympusModalType.PAYTABLE_HISTORY -> {
                    PaytableAndHistoryDialog(
                        olympusState = olympusState,
                        onDismiss = onDismiss
                    )
                }

                OlympusModalType.NONE -> Unit
            }
        }
    }
}

@Composable
private fun BuyFeatureChoiceDialog(
    olympusState: OlympusGameState,
    balance: Long,
    highlightSuper: Boolean,
    onDismiss: () -> Unit,
    onBuyStandard: () -> Unit,
    onBuySuper: () -> Unit
) {
    val canBuyStd = balance >= olympusState.buyFsCost
    val canBuySuper = balance >= olympusState.buySuperCost

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BELI FITUR FREE SPIN",
                color = GoldBright,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Standard 100x
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF2855C8), Color(0xFF0A1F66))))
                    .border(2.dp, if (!highlightSuper) GoldBright else Color(0xFF60A5FA), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("SPIN GRATIS (100x)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Text("15 Free Spin Reguler", color = TextMutedIce, fontSize = 11.sp)
                Text(
                    text = ArcadeViewModel.formatRupiah(olympusState.buyFsCost),
                    color = GoldBright,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
                OlympusGoldButton(
                    label = if (canBuyStd) "BELI 100x" else "SALDO KURANG",
                    enabled = canBuyStd,
                    onClick = onBuyStandard,
                    modifier = Modifier.testTag("confirm_buy_fs_button")
                )
            }

            // Super 500x
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF9E1F4E), Color(0xFF470825))))
                    .border(2.dp, if (highlightSuper) GoldBright else Color(0xFFF472B6), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                    Text("FITUR SUPER (500x)", color = GoldBright, fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
                Text("15 Free Spin • Orb Pengganda Tinggi", color = Color(0xFFFDE68A), fontSize = 11.sp)
                Text(
                    text = ArcadeViewModel.formatRupiah(olympusState.buySuperCost),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
                OlympusGoldButton(
                    label = if (canBuySuper) "BELI 500x" else "SALDO KURANG",
                    enabled = canBuySuper,
                    onClick = onBuySuper,
                    modifier = Modifier.testTag("confirm_buy_super_button")
                )
            }
        }
    }
}

@Composable
private fun PaytableAndHistoryDialog(
    olympusState: OlympusGameState,
    onDismiss: () -> Unit
) {
    val base = olympusState.baseBet
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale("id", "ID")) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TABEL PEMBAYARAN & RIWAYAT SPIN",
                    color = GoldBright,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Simbol dibayar di mana saja di layar (8+ simbol identik) & fitur Tumble.",
                    color = TextMutedIce,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_paytable_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup Tabel Pembayaran", tint = Color.White)
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Paytable
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x55000000))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(OlympusSymbolType.entries.filter { it.isRegular }) { sym ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sym.drawableRes?.let { res ->
                            Image(
                                painter = painterResource(res),
                                contentDescription = sym.displayName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sym.displayName, color = GoldBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "8-9: ${ArcadeViewModel.formatRupiah((sym.pay8to9 * base).roundToLong())}  •  " +
                                    "10-11: ${ArcadeViewModel.formatRupiah((sym.pay10to11 * base).roundToLong())}  •  " +
                                    "12+: ${ArcadeViewModel.formatRupiah((sym.pay12Plus * base).roundToLong())}",
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(com.example.R.drawable.olympus_sym_scatter),
                            contentDescription = "Scatter",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text("Scatter Zeus (4+ = 15 Free Spin)", color = GoldBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "4: ${ArcadeViewModel.formatRupiah(3 * base)} • 5: ${ArcadeViewModel.formatRupiah(5 * base)} • 6: ${ArcadeViewModel.formatRupiah(100 * base)}",
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Right: Spin Logs
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x55000000))
                    .padding(8.dp)
            ) {
                Text("RIWAYAT PUTARAN (${olympusState.spinLogs.size})", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(4.dp))
                if (olympusState.spinLogs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada putaran.", color = TextMutedIce, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(olympusState.spinLogs, key = { it.id }) { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x44FFFFFF))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${formatter.format(Date(log.timestampMillis))} • ${if (log.isFree) "FREE" else ArcadeViewModel.formatRupiah(log.cost)}",
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (log.totalMultiplier > 1) {
                                        Text("Pengganda x${log.totalMultiplier}", color = GoldBright, fontSize = 9.5.sp)
                                    }
                                }
                                Text(
                                    text = if (log.win > 0) "+${ArcadeViewModel.formatRupiah(log.win)}" else "0",
                                    color = if (log.win > 0) EmeraldTop else Color(0xFFFCA5A5),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OlympusGoldButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextDarkIndigo,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (enabled) Brush.verticalGradient(listOf(GoldHighlight, GoldAmber))
                else Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF334155)))
            )
            .border(1.5.dp, if (enabled) Color.White else Color.Gray, RoundedCornerShape(12.dp))
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
    }
}
