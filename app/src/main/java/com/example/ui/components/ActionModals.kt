package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ArcadeRepository
import com.example.model.ChatMessage
import com.example.model.InboxItem
import com.example.model.LobbyModal
import com.example.model.TransactionDirection
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.UserAccount
import com.example.ui.theme.BadgeRedTop
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanLight
import com.example.ui.theme.EmeraldBottom
import com.example.ui.theme.EmeraldTop
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IceBlueBorder
import com.example.ui.theme.RoyalBlueBottom
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.TextDarkIndigo
import com.example.ui.theme.TextMutedIce
import com.example.ui.theme.WinterPanelDark
import com.example.ui.theme.WinterPanelNavy
import com.example.viewmodel.ArcadeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LobbyModalsHost(
    activeModal: LobbyModal,
    user: UserAccount,
    isGuestSession: Boolean,
    registeredPlayers: List<UserAccount>,
    balance: Long,
    favoriteCount: Int,
    transactions: List<TransactionItem>,
    inboxMessages: List<InboxItem>,
    chatMessages: List<ChatMessage>,
    lobbyWindAudioEnabled: Boolean,
    profileBindError: String?,
    modalSecurityError: String?,
    isSecurityBusy: Boolean,
    onToggleWindAudio: () -> Unit,
    onDismiss: () -> Unit,
    onTransfer: (String, Long, String, String) -> Unit,
    onDeposit: (Long, String) -> Unit,
    onWithdraw: (Long, String, String) -> Unit,
    onBindAccount: (String, String, String, String, String, String, String, String) -> Unit,
    onChangePin: (String, String, String) -> Unit,
    onClaimInbox: (String) -> Unit,
    onClaimEvent: () -> Unit,
    onClaimPromo: () -> Unit,
    onSendChat: (String) -> Unit,
    onGoToAuth: () -> Unit
) {
    if (activeModal == LobbyModal.NONE) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8040D1E))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.74f)
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .border(2.5.dp, GoldPrimary, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = WinterPanelDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(WinterPanelNavy, WinterPanelDark)))
                    .padding(16.dp)
            ) {
                when (activeModal) {
                    LobbyModal.TRANSFER -> TransferModalContent(
                        balance = balance,
                        players = registeredPlayers,
                        errorMessage = modalSecurityError,
                        isBusy = isSecurityBusy,
                        onDismiss = onDismiss,
                        onSubmit = onTransfer
                    )
                    LobbyModal.TRANSACTIONS -> TransactionsModalContent(
                        balance = balance,
                        isGuestSession = isGuestSession,
                        transactions = transactions,
                        onDismiss = onDismiss
                    )
                    LobbyModal.DEPOSIT -> DepositModalContent(
                        balance = balance,
                        onDismiss = onDismiss,
                        onDeposit = onDeposit
                    )
                    LobbyModal.WITHDRAW -> WithdrawModalContent(
                        balance = balance,
                        user = user,
                        errorMessage = modalSecurityError,
                        isBusy = isSecurityBusy,
                        onDismiss = onDismiss,
                        onWithdraw = onWithdraw
                    )
                    LobbyModal.INBOX -> InboxModalContent(
                        isGuestSession = isGuestSession,
                        items = inboxMessages,
                        onClaim = onClaimInbox,
                        onDismiss = onDismiss
                    )
                    LobbyModal.EVENT -> EventModalContent(
                        isGuestSession = isGuestSession,
                        onClaim = onClaimEvent,
                        onDismiss = onDismiss
                    )
                    LobbyModal.PROMO -> PromoModalContent(
                        isGuestSession = isGuestSession,
                        onClaim = onClaimPromo,
                        onDismiss = onDismiss
                    )
                    LobbyModal.LIVE_CHAT -> LiveChatModalContent(
                        messages = chatMessages,
                        onSend = onSendChat,
                        onDismiss = onDismiss
                    )
                    LobbyModal.PROFIL -> ProfileModalContent(
                        user = user,
                        isGuestSession = isGuestSession,
                        balance = balance,
                        favoriteCount = favoriteCount,
                        windAudioEnabled = lobbyWindAudioEnabled,
                        bindErrorMessage = profileBindError,
                        isBusy = isSecurityBusy,
                        onToggleWindAudio = onToggleWindAudio,
                        onBindAccount = onBindAccount,
                        onChangePin = onChangePin,
                        onSwitchAccount = onGoToAuth,
                        onDismiss = onDismiss
                    )
                    LobbyModal.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun ModalHeader(
    title: String,
    icon: ImageVector,
    iconTint: Color = GoldBright,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = GoldBright
            )
        }
        IconButton(onClick = onDismiss) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0x28FFFFFF))
                    .border(1.dp, Color(0x44FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun TransferModalContent(
    balance: Long,
    players: List<UserAccount>,
    errorMessage: String?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, Long, String, String) -> Unit
) {
    var targetUser by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("50000") }
    var noteText by remember { mutableStateOf("") }
    var pinText by remember { mutableStateOf("") }

    ModalHeader("KIRIM KOIN KE PLAYER", Icons.AutoMirrored.Rounded.Send, EmeraldTop, onDismiss)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A1B33))
                .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Saldo Anda Saat Ini:", color = TextMutedIce, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(ArcadeViewModel.formatRupiah(balance), color = GoldBright, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }

        if (players.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(players, key = { it.userId }) { p ->
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF133463))
                            .border(1.dp, CyanGlow, RoundedCornerShape(50))
                            .clickable { targetUser = p.username }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanLight, modifier = Modifier.size(14.dp))
                        Text("${p.username} (${p.userId})", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = targetUser,
                onValueChange = { targetUser = it },
                label = { Text("Username Tujuan") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                label = { Text("Nominal (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(50_000L, 100_000L, 250_000L, 500_000L).forEach { chip ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E3A8A))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable { amountText = chip.toString() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+${chip / 1000}K", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Catatan (Opsional)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = pinText,
                onValueChange = { raw -> pinText = raw.filter { it.isDigit() }.take(6) },
                label = { Text("PIN Transaksi (6 Digit)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("transfer_pin_input")
            )
        }

        if (errorMessage != null) {
            SecurityErrorBanner(message = errorMessage)
        }

        Button(
            onClick = { onSubmit(targetUser, amountText.toLongOrNull() ?: 0L, noteText, pinText) },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBottom, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("KIRIM KOIN (VERIFIKASI PIN E88)", fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun TransactionsModalContent(
    balance: Long,
    isGuestSession: Boolean,
    transactions: List<TransactionItem>,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf<TransactionType?>(null) }

    val totalIn = remember(transactions) {
        transactions.filter { it.direction == TransactionDirection.IN }.sumOf { it.amount }
    }
    val totalOut = remember(transactions) {
        transactions.filter { it.direction == TransactionDirection.OUT }.sumOf { it.amount }
    }
    val filtered = remember(transactions, filter) {
        if (filter == null) transactions else transactions.filter { it.type == filter }
    }
    val formatter = remember { SimpleDateFormat("dd MMM • HH:mm", Locale("id", "ID")) }

    ModalHeader("RIWAYAT TRANSAKSI (ALL)", Icons.Rounded.ReceiptLong, GoldBright, onDismiss)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TxSummaryBox("Saldo Aktif", ArcadeViewModel.formatRupiah(balance), GoldBright, Modifier.weight(1f))
        TxSummaryBox("Total Masuk", "+${ArcadeViewModel.formatRupiah(totalIn)}", EmeraldTop, Modifier.weight(1f))
        TxSummaryBox("Total Keluar", "-${ArcadeViewModel.formatRupiah(totalOut)}", BadgeRedTop, Modifier.weight(1f))
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            TxFilterPill("Semua (ALL)", filter == null) { filter = null }
        }
        items(TransactionType.entries) { t ->
            TxFilterPill(t.label, filter == t) { filter = t }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (filtered.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = TextMutedIce, modifier = Modifier.size(32.dp))
                Text(
                    text = if (isGuestSession) "Riwayat kosong — Akun Pengunjung belum terikat" else "Belum ada riwayat transaksi",
                    color = TextMutedIce,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { tx ->
                val icon = when (tx.direction) {
                    TransactionDirection.IN -> Icons.Rounded.ArrowDownward
                    TransactionDirection.OUT -> Icons.Rounded.ArrowUpward
                    TransactionDirection.NEUTRAL -> Icons.Rounded.Cloud
                }
                val color = when (tx.direction) {
                    TransactionDirection.IN -> EmeraldTop
                    TransactionDirection.OUT -> BadgeRedTop
                    TransactionDirection.NEUTRAL -> GoldBright
                }
                val prefix = when (tx.direction) {
                    TransactionDirection.IN -> "+"
                    TransactionDirection.OUT -> "-"
                    TransactionDirection.NEUTRAL -> ""
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A1B33))
                        .border(1.dp, Color(0x3394A3B8), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                        }
                        Column {
                            Text(tx.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${tx.id} • ${formatter.format(Date(tx.timestampMillis))}", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (tx.direction == TransactionDirection.NEUTRAL) {
                                if (tx.amount == 0L) "Terikat E88" else "Cloud Play"
                            } else "$prefix${ArcadeViewModel.formatRupiah(tx.amount)}",
                            color = color,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(tx.statusNote, color = EmeraldTop, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TxSummaryBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1B33))
            .border(1.dp, IceBlueBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Text(label, color = TextMutedIce, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

@Composable
private fun TxFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(if (selected) GoldPrimary else Color(0xFF1E3A8A))
            .border(1.dp, if (selected) Color.White else IceBlueBorder.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) TextDarkIndigo else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DepositModalContent(
    balance: Long,
    onDismiss: () -> Unit,
    onDeposit: (Long, String) -> Unit
) {
    var selectedAmount by remember { mutableStateOf(250_000L) }
    var selectedMethod by remember { mutableStateOf("DANA") }

    ModalHeader("DEPOSIT KOIN VIRTUAL", Icons.Rounded.AccountBalanceWallet, EmeraldTop, onDismiss)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Saldo saat ini: ${ArcadeViewModel.formatRupiah(balance)}", color = TextMutedIce, fontSize = 12.5.sp)

        Text("Pilih Nominal:", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(100_000L, 250_000L, 500_000L, 1_000_000L).forEach { amt ->
                val selected = selectedAmount == amt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) GoldPrimary else Color(0xFF0A1B33))
                        .border(1.5.dp, if (selected) Color.White else IceBlueBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { selectedAmount = amt }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ArcadeViewModel.formatRupiah(amt), color = if (selected) TextDarkIndigo else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Text("Pilih Metode:", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("DANA", "OVO", "GoPay", "BCA", "QRIS").forEach { method ->
                val selected = selectedMethod == method
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) RoyalBlueTop else Color(0xFF0A1B33))
                        .border(1.5.dp, if (selected) CyanLight else IceBlueBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { selectedMethod = method }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(method, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onDeposit(selectedAmount, selectedMethod) },
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBottom, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("PROSES DEPOSIT +${ArcadeViewModel.formatRupiah(selectedAmount)}", fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun WithdrawModalContent(
    balance: Long,
    user: UserAccount,
    errorMessage: String?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onWithdraw: (Long, String, String) -> Unit
) {
    var selectedAmount by remember { mutableStateOf(250_000L) }
    var pinText by remember { mutableStateOf("") }
    val destination = "${user.paymentProvider} - ${user.accountNumber}"

    ModalHeader("WITHDRAW KOIN VIRTUAL", Icons.Rounded.AccountBalanceWallet, GoldBright, onDismiss)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Saldo Tersedia: ${ArcadeViewModel.formatRupiah(balance)}", color = EmeraldTop, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Rekening / E-Wallet Terikat: $destination (${user.accountHolder})", color = TextMutedIce, fontSize = 12.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(100_000L, 250_000L, 500_000L, 1_000_000L).forEach { amt ->
                val selected = selectedAmount == amt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) GoldPrimary else Color(0xFF0A1B33))
                        .border(1.5.dp, if (selected) Color.White else IceBlueBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { selectedAmount = amt }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(ArcadeViewModel.formatRupiah(amt), color = if (selected) TextDarkIndigo else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        OutlinedTextField(
            value = pinText,
            onValueChange = { raw -> pinText = raw.filter { it.isDigit() }.take(6) },
            label = { Text("Masukkan PIN Transaksi 6 Digit") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("withdraw_pin_input")
        )

        if (errorMessage != null) {
            SecurityErrorBanner(message = errorMessage)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onWithdraw(selectedAmount, destination, pinText) },
            enabled = !isBusy,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("TARIK DANA ${ArcadeViewModel.formatRupiah(selectedAmount)} (PIN E88)", fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun InboxModalContent(
    isGuestSession: Boolean,
    items: List<InboxItem>,
    onClaim: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalHeader("INBOX PESAN & BONUS", Icons.Rounded.CardGiftcard, Color(0xFFF472B6), onDismiss)

    if (isGuestSession) {
        GuestLockNoticeBanner("Mode Pengunjung: Ikat akun di Profil untuk mengklaim hadiah inbox.")
        Spacer(modifier = Modifier.height(8.dp))
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items, key = { it.id }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A1B33))
                    .border(1.dp, IceBlueBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.title, color = GoldBright, fontSize = 13.5.sp, fontWeight = FontWeight.Black)
                    Text(item.body, color = Color(0xFFE2E8F0), fontSize = 12.sp)
                }
                if (item.rewardAmount > 0L) {
                    Button(
                        onClick = { onClaim(item.id) },
                        enabled = !item.isClaimed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (item.isClaimed) Color.Gray else EmeraldBottom,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.padding(start = 10.dp)
                    ) {
                        Text(
                            text = if (item.isClaimed) "Diklaim" else if (isGuestSession) "Ikat Akun" else "Klaim +${item.rewardAmount / 1000}K",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventModalContent(
    isGuestSession: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalHeader("EVENT MUSIM DINGIN SPESIAL", Icons.Rounded.EventAvailable, GoldAmber, onDismiss)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isGuestSession) {
            GuestLockNoticeBanner("Mode Pengunjung: Ikat akun di Profil untuk mengklaim bonus event.")
        }
        Text(
            text = "Pesta Salju 60 FPS Berhadiah Koin Virtual!",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Nikmati seluruh 10 game populer dengan performa cloud gaming mulus. Klaim bonus harian event sebesar Rp 300.000 sekarang juga!",
            color = TextMutedIce,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onClaim,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = if (isGuestSession) "IKAT AKUN DI PROFIL UNTUK KLAIM" else "KLAIM BONUS EVENT +Rp 300.000",
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun PromoModalContent(
    isGuestSession: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalHeader("PROMOSI HARIAN MUSIM DINGIN", Icons.Rounded.Campaign, CyanLight, onDismiss)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isGuestSession) {
            GuestLockNoticeBanner("Mode Pengunjung: Ikat akun di Profil untuk mengklaim promo.")
        }
        Text(
            text = "Bonus Cashback & Koin Spesial Akhir Tahun",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Dapatkan suntikan koin virtual +Rp 500.000 untuk mencoba seluruh game PG Soft dan Pragmatic Play secara gratis di mode cloud!",
            color = TextMutedIce,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onClaim,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = if (isGuestSession) "IKAT AKUN DI PROFIL UNTUK KLAIM" else "KLAIM PROMOSI +Rp 500.000",
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun LiveChatModalContent(
    messages: List<ChatMessage>,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    ModalHeader("LIVE CHAT CUSTOMER SERVICE 24 JAM", Icons.Rounded.HeadsetMic, GoldBright, onDismiss)

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isSupport) Alignment.Start else Alignment.End
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 380.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (msg.isSupport) Color(0xFF133463) else Color(0xFF059669))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(msg.sender, color = GoldBright, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(msg.message, color = Color.White, fontSize = 12.5.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Tulis pesan ke CS...", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSend(draft)
                        draft = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Kirim", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun ProfileModalContent(
    user: UserAccount,
    isGuestSession: Boolean,
    balance: Long,
    favoriteCount: Int,
    windAudioEnabled: Boolean,
    bindErrorMessage: String?,
    isBusy: Boolean,
    onToggleWindAudio: () -> Unit,
    onBindAccount: (String, String, String, String, String, String, String, String) -> Unit,
    onChangePin: (String, String, String) -> Unit,
    onSwitchAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalHeader(
        title = if (isGuestSession) "PROFIL & IKAT AKUN E88" else "PROFIL PEMAIN TERVERIFIKASI",
        icon = if (isGuestSession) Icons.Rounded.PersonAdd else Icons.Rounded.VerifiedUser,
        iconTint = if (isGuestSession) GoldBright else EmeraldTop,
        onDismiss = onDismiss
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isGuestSession) {
            // Guest Banner: Empty Rp 0 + Account Binding Registration inside Profil
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF172554))
                    .border(1.5.dp, GoldPrimary, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                        Text("Status: Pengunjung (Belum Terikat)", color = GoldBright, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    }
                    Text("Saldo: ${ArcadeViewModel.formatRupiah(balance)}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Ikat / tautkan akun di bawah sebagai pendaftaran resmi E88 untuk membuka akses semua game, deposit, transfer, & penarikan.",
                    color = TextMutedIce,
                    fontSize = 11.sp
                )
            }

            var username by remember { mutableStateOf("") }
            var pin by remember { mutableStateOf("") }
            var password by remember { mutableStateOf("") }
            var confirmPassword by remember { mutableStateOf("") }
            var paymentType by remember { mutableStateOf("E-WALLET") }
            var provider by remember { mutableStateOf("DANA") }
            var accountNumber by remember { mutableStateOf("") }
            var accountHolder by remember { mutableStateOf("") }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username Baru (Min 4)") },
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_username_input")
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { raw -> pin = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("PIN Transaksi (6 Digit)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_pin_input")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi (Min 6)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Konfirmasi Kata Sandi") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_confirm_password_input")
                )
            }

            // Payment Type & Provider Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TxFilterPill("E-Wallet", paymentType == "E-WALLET") {
                    paymentType = "E-WALLET"
                    provider = "DANA"
                }
                TxFilterPill("Bank", paymentType == "BANK") {
                    paymentType = "BANK"
                    provider = "BCA"
                }
                val providers = if (paymentType == "E-WALLET") {
                    listOf("DANA", "OVO", "GoPay", "ShopeePay")
                } else {
                    listOf("BCA", "BRI", "BNI", "Mandiri")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(providers) { item ->
                        TxFilterPill(item, provider == item) { provider = item }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = accountNumber,
                    onValueChange = { raw -> accountNumber = raw.filter { it.isDigit() }.take(18) },
                    label = { Text("Nomor ${if (paymentType == "BANK") "Rekening" else "E-Wallet"} ($provider)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_account_number_input")
                )
                OutlinedTextField(
                    value = accountHolder,
                    onValueChange = { accountHolder = it },
                    label = { Text("Nama Pemilik Rekening") },
                    singleLine = true,
                    colors = arcadeFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bind_account_holder_input")
                )
            }

            if (bindErrorMessage != null) {
                SecurityErrorBanner(message = bindErrorMessage)
            }

            WindAudioToggleRow(
                windAudioEnabled = windAudioEnabled,
                onToggleWindAudio = onToggleWindAudio
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSwitchAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBottom, contentColor = Color.White),
                    modifier = Modifier
                        .weight(0.38f)
                        .height(48.dp)
                ) {
                    Text("Halaman Masuk", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        onBindAccount(
                            username,
                            password,
                            confirmPassword,
                            pin,
                            paymentType,
                            provider,
                            accountNumber,
                            accountHolder
                        )
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
                    modifier = Modifier
                        .weight(0.62f)
                        .height(48.dp)
                        .testTag("bind_account_submit_button")
                ) {
                    Text("IKAT AKUN & AKTIFKAN E88", fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                }
            }
        } else {
            // Verified Bound Account View
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF064E3B).copy(alpha = 0.65f))
                    .border(1.dp, EmeraldTop, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldTop, modifier = Modifier.size(18.dp))
                Text(
                    text = "Keamanan E88 Aktif • Akun & Pembayaran Terikat Terkunci",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            ProfileInfoRow("Nama Pengguna", user.username)
            ProfileInfoRow("ID Pemain", user.userId)
            ProfileInfoRow("Saldo Real-Time", ArcadeViewModel.formatRupiah(balance))
            ProfileInfoRow(
                label = "${user.paymentType} Terikat",
                value = "${user.paymentProvider} • ${user.accountNumber} (${user.accountHolder}) • Terkunci"
            )
            ProfileInfoRow("Game Favorit", "$favoriteCount Game")

            WindAudioToggleRow(
                windAudioEnabled = windAudioEnabled,
                onToggleWindAudio = onToggleWindAudio
            )

            // Expandable PIN Change Section
            var showPinChange by remember { mutableStateOf(false) }
            var currentPassword by remember { mutableStateOf("") }
            var newPin by remember { mutableStateOf("") }
            var confirmNewPin by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A1B33))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { showPinChange = !showPinChange },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Key, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text("Ubah PIN Transaksi (6 Digit)", color = GoldBright, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    }
                    Text(if (showPinChange) "Tutup" else "Kelola", color = CyanLight, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                if (showPinChange) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            label = { Text("Kata Sandi Akun") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            colors = arcadeFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = { raw -> newPin = raw.filter { it.isDigit() }.take(6) },
                            label = { Text("PIN Baru (6 Digit)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            colors = arcadeFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = confirmNewPin,
                            onValueChange = { raw -> confirmNewPin = raw.filter { it.isDigit() }.take(6) },
                            label = { Text("Ulangi PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            colors = arcadeFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (bindErrorMessage != null) {
                        SecurityErrorBanner(message = bindErrorMessage)
                    }
                    Button(
                        onClick = {
                            onChangePin(currentPassword, newPin, confirmNewPin)
                            currentPassword = ""
                            newPin = ""
                            confirmNewPin = ""
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("SIMPAN PIN TRANSAKSI BARU", fontWeight = FontWeight.Black)
                    }
                }
            }

            Button(
                onClick = onSwitchAccount,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueTop, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("KELUAR / GANTI AKUN", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun WindAudioToggleRow(
    windAudioEnabled: Boolean,
    onToggleWindAudio: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1B33))
            .border(1.dp, IceBlueBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Air, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(18.dp))
            Text("Suara Angin Lobi Musim Dingin", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        }
        Switch(
            checked = windAudioEnabled,
            onCheckedChange = { onToggleWindAudio() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldBottom
            ),
            modifier = Modifier.testTag("lobby_wind_audio_switch")
        )
    }
}

@Composable
private fun SecurityErrorBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF7F1D1D).copy(alpha = 0.85f))
            .border(1.dp, BadgeRedTop, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.Warning, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
        Text(text = message, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GuestLockNoticeBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF451A03).copy(alpha = 0.85f))
            .border(1.dp, GoldPrimary, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
        Text(text = message, color = GoldBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun arcadeFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = IceBlueBorder.copy(alpha = 0.4f),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = TextMutedIce
)

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1B33))
            .border(1.dp, IceBlueBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMutedIce, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun AuthLandscapeScreen(
    authErrorMessage: String?,
    isSecurityBusy: Boolean,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit,
    onEnterAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF061B47), Color(0xFF0A2D6E))))
    ) {
        AsyncImage(
            model = ArcadeRepository.LOGIN_BACKGROUND_URL,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x7D071426))
        )

        SnowfallOverlay(particleCount = 48)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Brand Hero + Pengunjung Entry
            Column(
                modifier = Modifier.weight(0.46f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B))))
                        .border(4.dp, GoldPrimary, RoundedCornerShape(20.dp))
                        .padding(horizontal = 28.dp, vertical = 14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PG777",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = GoldBright
                        )
                        Text(
                            text = "CLOUD SLOT",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC0A1B33))
                        .border(1.dp, EmeraldTop, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldTop, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Keamanan E88 • Hash PBKDF2 & PIN 6 Digit",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Masuk sebagai Pengunjung untuk melihat lobi (Saldo Rp 0), lalu ikat akun Anda di menu Profil untuk bermain.",
                    color = TextMutedIce,
                    fontSize = 12.sp
                )

                Button(
                    onClick = onEnterAsGuest,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueTop, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.5.dp, CyanGlow, RoundedCornerShape(50))
                        .testTag("enter_guest_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = CyanLight, modifier = Modifier.size(18.dp))
                        Text("MASUK SEBAGAI PENGUNJUNG", fontWeight = FontWeight.Black)
                    }
                }
            }

            // Right Login Card (Masuk Akun Terdaftar ONLY - Registration lives inside Lobby Profil)
            Surface(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight()
                    .border(2.5.dp, GoldPrimary, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = WinterPanelDark.copy(alpha = 0.95f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                        Text(
                            text = "MASUK AKUN TERDAFTAR",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = GoldBright
                        )
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            onClearError()
                        },
                        label = { Text("Nama Pengguna Terikat") },
                        singleLine = true,
                        colors = arcadeFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Kata Sandi") },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPassword) "Sembunyikan sandi" else "Tampilkan sandi",
                                    tint = CyanLight
                                )
                            }
                        },
                        singleLine = true,
                        colors = arcadeFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (authErrorMessage != null) {
                        SecurityErrorBanner(message = authErrorMessage)
                    }

                    Button(
                        onClick = { onLogin(username, password) },
                        enabled = !isSecurityBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = TextDarkIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_login_button")
                    ) {
                        Text(
                            text = if (isSecurityBusy) "MEMVERIFIKASI E88..." else "MASUK KE LOBBY (AKSES PENUH)",
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A1B33))
                            .border(1.dp, IceBlueBorder.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onEnterAsGuest)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CyanLight, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Pemain baru? Masuk sebagai Pengunjung lalu buka menu Profil di lobi untuk mengikat akun.",
                            color = TextMutedIce,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
