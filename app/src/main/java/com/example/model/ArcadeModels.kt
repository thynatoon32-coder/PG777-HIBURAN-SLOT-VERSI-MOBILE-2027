package com.example.model

import androidx.annotation.DrawableRes

enum class GameCategory(val label: String) {
    POPULER("Populer"),
    NEW("New"),
    FAVORITE("Favorite"),
    GAME("Game"),
    BANDAR("Bandar & Poker")
}

enum class BadgeType {
    HOT, TOP, NEW
}

enum class ScreenMode {
    LOBBY,
    CLOUD_GAME,
    AUTH
}

enum class LobbyModal {
    NONE,
    TRANSFER,
    TRANSACTIONS,
    DEPOSIT,
    WITHDRAW,
    INBOX,
    EVENT,
    PROMO,
    LIVE_CHAT,
    PROFIL
}

enum class TransactionType(val label: String) {
    DEPOSIT("Deposit"),
    TRANSFER("Transfer Koin"),
    WITHDRAW("Withdraw"),
    BONUS("Bonus & Hadiah"),
    GAME("Sesi Game")
}

enum class TransactionDirection {
    IN, OUT, NEUTRAL
}

data class GameStats(
    val rtp: String,
    val volatility: String,
    val maxWin: String,
    val avgSessionMinutes: Int,
    val winStreakRate: String,
    val serverNode: String,
    val rating: Float,
    val reviewCount: Int
)

data class UserReview(
    val id: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val timestampLabel: String,
    val helpfulCount: Int,
    val badgeTag: String = "Terverifikasi"
)

data class GameItem(
    val id: Int,
    val title: String,
    val cardTitle: String,
    val provider: String,
    val badge: BadgeType,
    val activePlayers: Int,
    val categoryTag: String,
    val remoteImageUrl: String?,
    @DrawableRes val localDrawableRes: Int,
    val accentHex: Long,
    val description: String,
    val stats: GameStats,
    val reelSymbols: List<String>,
    val isBandarGame: Boolean = false
)

data class TransactionItem(
    val id: String,
    val type: TransactionType,
    val direction: TransactionDirection,
    val title: String,
    val amount: Long,
    val statusNote: String,
    val timestampMillis: Long
)

data class UserAccount(
    val username: String,
    val userId: String,
    val paymentType: String,
    val paymentProvider: String,
    val accountNumber: String,
    val accountHolder: String,
    val isGuest: Boolean = false,
    val isPaymentBound: Boolean = false
) {
    companion object {
        val GUEST = UserAccount(
            username = "Pengunjung",
            userId = "Belum Terikat",
            paymentType = "BELUM TERIKAT",
            paymentProvider = "-",
            accountNumber = "-",
            accountHolder = "-",
            isGuest = true,
            isPaymentBound = false
        )
    }
}

data class ChatMessage(
    val id: String,
    val sender: String,
    val message: String,
    val isSupport: Boolean,
    val timeLabel: String
)

data class InboxItem(
    val id: String,
    val title: String,
    val body: String,
    val rewardAmount: Long,
    val isClaimed: Boolean
)

enum class OlympusSymbolType(
    val displayName: String,
    val weight: Int,
    val pay8to9: Double,
    val pay10to11: Double,
    val pay12Plus: Double,
    @DrawableRes val drawableRes: Int?
) {
    CROWN("Mahkota", 3, 10.0, 25.0, 50.0, com.example.R.drawable.olympus_sym_crown),
    HOURGLASS("Jam Pasir", 4, 2.5, 10.0, 25.0, com.example.R.drawable.olympus_sym_hour),
    RING("Cincin", 5, 2.0, 5.0, 15.0, com.example.R.drawable.olympus_sym_ring),
    CUP("Piala", 6, 1.5, 2.0, 12.0, com.example.R.drawable.olympus_sym_cup),
    RED_GEM("Permata Merah", 9, 1.0, 1.5, 10.0, com.example.R.drawable.olympus_sym_red),
    PURPLE_GEM("Permata Ungu", 11, 0.8, 1.2, 8.0, com.example.R.drawable.olympus_sym_purple),
    YELLOW_GEM("Permata Kuning", 12, 0.5, 1.0, 5.0, com.example.R.drawable.olympus_sym_yellow),
    GREEN_GEM("Permata Hijau", 13, 0.4, 0.9, 4.0, com.example.R.drawable.olympus_sym_green),
    BLUE_GEM("Permata Biru", 14, 0.25, 0.75, 2.0, com.example.R.drawable.olympus_sym_blue),
    SCATTER("Scatter Zeus", 0, 3.0, 5.0, 100.0, com.example.R.drawable.olympus_sym_scatter),
    MULTIPLIER("Orb Pengganda", 0, 0.0, 0.0, 0.0, null);

    val isRegular: Boolean
        get() = this != SCATTER && this != MULTIPLIER
}

data class OlympusCell(
    val id: String,
    val symbol: OlympusSymbolType,
    val multiplierValue: Int = 0,
    val isWinning: Boolean = false,
    val isPopping: Boolean = false,
    val isHighlighted: Boolean = false,
    val isFresh: Boolean = false
)

data class OlympusComboResult(
    val symbol: OlympusSymbolType,
    val count: Int,
    val tierLabel: String,
    val payout: Long
)

data class OlympusSpinLog(
    val id: String,
    val timestampMillis: Long,
    val isFree: Boolean,
    val cost: Long,
    val win: Long,
    val net: Long,
    val balanceAfter: Long,
    val totalMultiplier: Int
)

enum class OlympusModalType {
    NONE,
    PAYTABLE_HISTORY,
    CONFIRM_BUY_FS,
    CONFIRM_BUY_SUPER,
    FREE_SPIN_START,
    FREE_SPIN_RETRIGGER,
    FREE_SPIN_END
}

data class OlympusGameState(
    val board: List<List<OlympusCell>> = emptyList(),
    val betIndex: Int = 5,
    val anteEnabled: Boolean = false,
    val turboEnabled: Boolean = false,
    val autoPlayEnabled: Boolean = false,
    val soundEnabled: Boolean = true,
    val isSpinning: Boolean = false,
    val isFreeSpinActive: Boolean = false,
    val freeSpinsLeft: Int = 0,
    val freeSpinsPlayed: Int = 0,
    val freeSpinTotalMult: Int = 0,
    val freeSpinTotalWin: Long = 0L,
    val isSuperFreeSpin: Boolean = false,
    val statusMessage: String = "TAHAN SPASI UNTUK SPIN TURBO",
    val lastWinAmount: Long = 0L,
    val lastRoundMult: Int = 0,
    val lastCombos: List<OlympusComboResult> = emptyList(),
    val bigWinTierTitle: String? = null,
    val bigWinAmount: Long = 0L,
    val activeModal: OlympusModalType = OlympusModalType.NONE,
    val spinLogs: List<OlympusSpinLog> = emptyList(),
    val roundSerial: Long = 0L
) {
    val baseBet: Long
        get() = OLYMPUS_BETS.getOrElse(betIndex) { 10_000L }

    val totalBet: Long
        get() = if (anteEnabled) kotlin.math.round(baseBet * 1.25).toLong() else baseBet

    val buyFsCost: Long
        get() = baseBet * 100L

    val buySuperCost: Long
        get() = baseBet * 500L

    companion object {
        val OLYMPUS_BETS: List<Long> = listOf(
            200L, 500L, 1_000L, 2_000L, 5_000L, 10_000L, 20_000L, 50_000L, 100_000L
        )
    }
}

