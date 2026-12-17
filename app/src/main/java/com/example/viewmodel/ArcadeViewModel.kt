package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArcadeRepository
import com.example.data.local.AccountEntity
import com.example.data.local.ArcadeDatabase
import com.example.data.local.SecureAccountRepository
import com.example.model.ChatMessage
import com.example.model.GameCategory
import com.example.model.GameItem
import com.example.model.InboxItem
import com.example.model.LobbyModal
import com.example.model.OlympusCell
import com.example.model.OlympusComboResult
import com.example.model.OlympusGameState
import com.example.model.OlympusModalType
import com.example.model.OlympusSpinLog
import com.example.model.OlympusSymbolType
import com.example.model.ScreenMode
import com.example.model.TransactionDirection
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.UserAccount
import com.example.model.UserReview
import com.example.security.SecurityCryptoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong
import kotlin.random.Random

data class ArcadeUiState(
    val screenMode: ScreenMode = ScreenMode.AUTH,
    val activeUser: UserAccount = UserAccount.GUEST,
    val isGuestSession: Boolean = true,
    val registeredPlayers: List<UserAccount> = emptyList(),
    val balance: Long = 0L,
    val activeCategory: GameCategory = GameCategory.POPULER,
    val allGames: List<GameItem> = ArcadeRepository.gamesCatalog,
    val favoriteIds: Set<Int> = setOf(3, 202, 204),
    val selectedGame: GameItem = ArcadeRepository.gamesCatalog.first(),
    val detailOverlayGame: GameItem? = null,
    val activePlayingGame: GameItem = ArcadeRepository.gamesCatalog.first(),
    val reviewsByGame: Map<Int, List<UserReview>> = ArcadeRepository.initialReviewsByGame,
    val transactions: List<TransactionItem> = emptyList(),
    val inboxMessages: List<InboxItem> = ArcadeRepository.initialInbox,
    val hasUnreadEvent: Boolean = true,
    val activeModal: LobbyModal = LobbyModal.NONE,
    val isGameSwitcherOpen: Boolean = false,
    val isCloudBooting: Boolean = false,
    val isSpinning: Boolean = false,
    val currentReels: List<String> = listOf("🀄", "🐉", "🪙"),
    val currentBet: Long = 10_000L,
    val lastGameResultText: String = "Taruhan Spin: Rp 10.000",
    val lastGameWinAmount: Long = 0L,
    val cloudPingMs: Int = 12,
    val chatMessages: List<ChatMessage> = ArcadeRepository.initialChatMessages,
    val toastMessage: String? = null,
    val authErrorMessage: String? = null,
    val profileBindError: String? = null,
    val modalSecurityError: String? = null,
    val isSecurityBusy: Boolean = false,
    val lobbyWindAudioEnabled: Boolean = true,
    val olympusState: OlympusGameState = OlympusGameState()
) {
    val unreadInboxCount: Int
        get() = inboxMessages.count { !it.isClaimed }

    val filteredGames: List<GameItem>
        get() = when (activeCategory) {
            GameCategory.POPULER, GameCategory.GAME -> allGames
            GameCategory.NEW -> allGames.filter { it.categoryTag == "new" }
            GameCategory.FAVORITE -> allGames.filter { favoriteIds.contains(it.id) }
            GameCategory.BANDAR -> allGames.filter { it.isBandarGame }
        }
}

class ArcadeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("pg77_cloud_prefs", Context.MODE_PRIVATE)
    private val database = ArcadeDatabase.getInstance(application)
    private val secureRepo = SecureAccountRepository(database.accountDao(), database.transactionDao())
    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<ArcadeUiState> = _uiState.asStateFlow()
    private var spinJob: Job? = null
    private var cellSeq = 0L

    init {
        viewModelScope.launch {
            secureRepo.allAccounts.collect { entities ->
                val players = entities.map { entity ->
                    UserAccount(
                        username = entity.displayUsername,
                        userId = entity.userId,
                        paymentType = entity.paymentType,
                        paymentProvider = entity.paymentProvider,
                        accountNumber = entity.accountNumber,
                        accountHolder = entity.accountHolder,
                        isGuest = false,
                        isPaymentBound = entity.isPaymentBound
                    )
                }
                _uiState.update { state ->
                    state.copy(
                        registeredPlayers = players.filter {
                            !it.username.equals(state.activeUser.username, ignoreCase = true)
                        }
                    )
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(2800L)
                if (_uiState.value.screenMode == ScreenMode.CLOUD_GAME) {
                    _uiState.update { it.copy(cloudPingMs = Random.nextInt(10, 18)) }
                }
            }
        }
    }

    private fun loadInitialState(): ArcadeUiState {
        val savedFavs = prefs.getStringSet("favorite_ids", null)
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: setOf(3, 202, 204)
        val savedWind = prefs.getBoolean("lobby_wind_audio", true)

        return ArcadeUiState(
            screenMode = ScreenMode.AUTH,
            activeUser = UserAccount.GUEST,
            isGuestSession = true,
            balance = 0L,
            transactions = emptyList(),
            favoriteIds = savedFavs,
            lobbyWindAudioEnabled = savedWind,
            olympusState = OlympusGameState(board = createInitialBoard())
        )
    }

    private fun persistActiveAccountBalance(newBalance: Long) {
        val state = _uiState.value
        if (state.isGuestSession || state.activeUser.isGuest) return
        val key = state.activeUser.username.trim().lowercase()
        viewModelScope.launch(Dispatchers.IO) {
            secureRepo.updateBalance(key, newBalance)
        }
    }

    private fun persistActiveTransaction(tx: TransactionItem) {
        val state = _uiState.value
        if (state.isGuestSession || state.activeUser.isGuest) return
        val key = state.activeUser.username.trim().lowercase()
        viewModelScope.launch(Dispatchers.IO) {
            secureRepo.recordTransaction(key, tx)
        }
    }

    private fun requireBoundAccount(actionLabel: String): Boolean {
        if (!_uiState.value.isGuestSession && !_uiState.value.activeUser.isGuest) {
            return true
        }
        spinJob?.cancel()
        _uiState.update {
            it.copy(
                detailOverlayGame = null,
                isGameSwitcherOpen = false,
                activeModal = LobbyModal.PROFIL,
                profileBindError = null,
                toastMessage = "Akun Pengunjung terkunci. Ikat akun di Profil untuk $actionLabel."
            )
        }
        return false
    }

    fun selectCategory(category: GameCategory) {
        _uiState.update { it.copy(activeCategory = category) }
    }

    fun openGameDetail(game: GameItem) {
        _uiState.update {
            it.copy(
                selectedGame = game,
                detailOverlayGame = game
            )
        }
    }

    fun closeGameDetail() {
        _uiState.update { it.copy(detailOverlayGame = null) }
    }

    fun toggleFavorite(gameId: Int) {
        _uiState.update { state ->
            val updated = if (state.favoriteIds.contains(gameId)) {
                state.favoriteIds - gameId
            } else {
                state.favoriteIds + gameId
            }
            prefs.edit().putStringSet("favorite_ids", updated.map { it.toString() }.toSet()).apply()
            val msg = if (updated.contains(gameId)) "Ditambahkan ke Favorite" else "Dihapus dari Favorite"
            state.copy(favoriteIds = updated, toastMessage = msg)
        }
    }

    fun submitReview(gameId: Int, rating: Int, comment: String) {
        if (!requireBoundAccount("mengirim ulasan pemain")) return
        val trimmed = comment.trim()
        if (trimmed.isEmpty()) {
            showToast("Tulis komentar ulasan terlebih dahulu.")
            return
        }
        val author = _uiState.value.activeUser.username
        val newReview = UserReview(
            id = "rev-${System.currentTimeMillis()}",
            author = author,
            rating = rating.coerceIn(1, 5),
            comment = trimmed,
            timestampLabel = "Baru saja",
            helpfulCount = 1,
            badgeTag = "Pemain Terikat"
        )
        _uiState.update { state ->
            val existing = state.reviewsByGame[gameId].orEmpty()
            val updatedMap = state.reviewsByGame.toMutableMap()
            updatedMap[gameId] = listOf(newReview) + existing
            state.copy(
                reviewsByGame = updatedMap,
                toastMessage = "Ulasan Anda berhasil ditambahkan!"
            )
        }
    }

    fun launchCloudGame(game: GameItem) {
        if (!requireBoundAccount("memainkan game")) return
        spinJob?.cancel()
        val tx = TransactionItem(
            id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}",
            type = TransactionType.GAME,
            direction = TransactionDirection.NEUTRAL,
            title = "Cloud Play ${game.title} (${game.provider})",
            amount = _uiState.value.balance,
            statusNote = "Cloud Aktif",
            timestampMillis = System.currentTimeMillis()
        )
        persistActiveTransaction(tx)
        _uiState.update { state ->
            state.copy(
                selectedGame = game,
                activePlayingGame = game,
                detailOverlayGame = null,
                screenMode = ScreenMode.CLOUD_GAME,
                isGameSwitcherOpen = false,
                isCloudBooting = true,
                currentReels = game.reelSymbols.take(3),
                lastGameResultText = "Taruhan Spin: ${formatRupiah(state.currentBet)}",
                lastGameWinAmount = 0L,
                transactions = listOf(tx) + state.transactions,
                olympusState = state.olympusState.copy(
                    board = createInitialBoard(),
                    isSpinning = false,
                    autoPlayEnabled = false,
                    bigWinTierTitle = null,
                    activeModal = OlympusModalType.NONE,
                    statusMessage = "TAHAN SPASI UNTUK SPIN TURBO"
                )
            )
        }
        viewModelScope.launch {
            delay(460L)
            _uiState.update { it.copy(isCloudBooting = false) }
        }
    }

    fun switchActiveGame(game: GameItem) {
        if (!requireBoundAccount("berpindah game")) return
        if (game.id == _uiState.value.activePlayingGame.id) {
            _uiState.update { it.copy(isGameSwitcherOpen = false) }
            return
        }
        launchCloudGame(game)
        showToast("Berpindah mulus ke ${game.title}")
    }

    fun switchToAdjacentGame(step: Int) {
        if (!requireBoundAccount("berpindah game")) return
        val list = _uiState.value.allGames
        val currentIdx = list.indexOfFirst { it.id == _uiState.value.activePlayingGame.id }.coerceAtLeast(0)
        val nextIdx = (currentIdx + step + list.size) % list.size
        switchActiveGame(list[nextIdx])
    }

    fun setGameSwitcherOpen(open: Boolean) {
        _uiState.update { it.copy(isGameSwitcherOpen = open) }
    }

    fun exitGameToLobby() {
        spinJob?.cancel()
        _uiState.update {
            it.copy(
                screenMode = ScreenMode.LOBBY,
                isGameSwitcherOpen = false,
                detailOverlayGame = null,
                olympusState = it.olympusState.copy(
                    isSpinning = false,
                    autoPlayEnabled = false,
                    bigWinTierTitle = null,
                    activeModal = OlympusModalType.NONE
                ),
                toastMessage = "Kembali ke Lobby Utama"
            )
        }
    }

    fun openModal(modal: LobbyModal) {
        val requiresBound = modal == LobbyModal.DEPOSIT ||
            modal == LobbyModal.WITHDRAW ||
            modal == LobbyModal.TRANSFER
        if (requiresBound && _uiState.value.isGuestSession) {
            requireBoundAccount("mengakses transaksi")
            return
        }
        _uiState.update {
            it.copy(
                activeModal = modal,
                modalSecurityError = null,
                profileBindError = null
            )
        }
    }

    fun closeModal() {
        _uiState.update {
            it.copy(
                activeModal = LobbyModal.NONE,
                modalSecurityError = null,
                profileBindError = null
            )
        }
    }

    fun toggleLobbyWindAudio() {
        _uiState.update { state ->
            val next = !state.lobbyWindAudioEnabled
            prefs.edit().putBoolean("lobby_wind_audio", next).apply()
            state.copy(
                lobbyWindAudioEnabled = next,
                toastMessage = if (next) "Suara angin musim dingin diaktifkan" else "Suara angin musim dingin dibisukan"
            )
        }
    }

    // =========================================================================
    // GATES OF OLYMPUS 1000 6x5 CLOUD ENGINE
    // =========================================================================

    private fun createInitialBoard(): List<List<OlympusCell>> {
        return List(6) {
            List(5) {
                randomCell(fsActive = false, superMode = false, anteEnabled = false, fresh = false)
            }
        }
    }

    private fun nextCellId(): String = "cell-${++cellSeq}"

    private fun pickMultiplier(): Int {
        val weights = listOf(
            2 to 30.0,
            3 to 22.0,
            4 to 16.0,
            5 to 12.0,
            6 to 8.0,
            8 to 6.0,
            10 to 5.0,
            12 to 3.0,
            15 to 2.5,
            20 to 2.0,
            25 to 1.5,
            50 to 0.8,
            100 to 0.3,
            250 to 0.08,
            500 to 0.02
        )
        val total = weights.sumOf { it.second }
        var r = Random.nextDouble() * total
        for ((mult, w) in weights) {
            r -= w
            if (r <= 0.0) return mult
        }
        return 2
    }

    private fun randomCell(
        fsActive: Boolean,
        superMode: Boolean,
        anteEnabled: Boolean,
        fresh: Boolean
    ): OlympusCell {
        val scatterChance = if (fsActive) 0.018 else if (anteEnabled) 0.035 else 0.02
        val multChance = if (fsActive) (if (superMode) 0.05 else 0.03) else 0.012
        val roll = Random.nextDouble()
        if (roll < scatterChance) {
            return OlympusCell(id = nextCellId(), symbol = OlympusSymbolType.SCATTER, isFresh = fresh)
        }
        if (roll < scatterChance + multChance) {
            return OlympusCell(
                id = nextCellId(),
                symbol = OlympusSymbolType.MULTIPLIER,
                multiplierValue = pickMultiplier(),
                isFresh = fresh
            )
        }
        val regularSyms = OlympusSymbolType.entries.filter { it.isRegular }
        val totalWeight = regularSyms.sumOf { it.weight }
        var pick = Random.nextInt(totalWeight)
        for (sym in regularSyms) {
            pick -= sym.weight
            if (pick < 0) {
                return OlympusCell(id = nextCellId(), symbol = sym, isFresh = fresh)
            }
        }
        return OlympusCell(id = nextCellId(), symbol = regularSyms.last(), isFresh = fresh)
    }

    private fun detectWins(
        board: List<List<OlympusCell>>,
        baseBet: Long
    ): List<OlympusComboResult> {
        val counts = mutableMapOf<OlympusSymbolType, Int>()
        board.flatten().forEach { cell ->
            if (cell.symbol.isRegular) {
                counts[cell.symbol] = (counts[cell.symbol] ?: 0) + 1
            }
        }
        val combos = mutableListOf<OlympusComboResult>()
        counts.forEach { (sym, count) ->
            if (count >= 8) {
                val (tierLabel, mult) = when {
                    count >= 12 -> "12+" to sym.pay12Plus
                    count >= 10 -> "10-11" to sym.pay10to11
                    else -> "8-9" to sym.pay8to9
                }
                val pay = (mult * baseBet).roundToLong()
                combos.add(
                    OlympusComboResult(
                        symbol = sym,
                        count = count,
                        tierLabel = tierLabel,
                        payout = pay
                    )
                )
            }
        }
        return combos.sortedByDescending { it.payout }
    }

    private fun scatterMultiplier(scatterCount: Int): Double {
        return when {
            scatterCount >= 6 -> 100.0
            scatterCount == 5 -> 5.0
            scatterCount == 4 -> 3.0
            else -> 0.0
        }
    }

    private suspend fun olympusSleep(ms: Long) {
        val turbo = _uiState.value.olympusState.turboEnabled
        delay(if (turbo) (ms * 0.42f).roundToLong() else ms)
    }

    fun stepOlympusBet(delta: Int) {
        val st = _uiState.value.olympusState
        if (st.isSpinning || st.isFreeSpinActive) return
        val maxIdx = OlympusGameState.OLYMPUS_BETS.lastIndex
        val nextIdx = (st.betIndex + delta).coerceIn(0, maxIdx)
        if (nextIdx != st.betIndex) {
            _uiState.update {
                it.copy(
                    olympusState = it.olympusState.copy(betIndex = nextIdx)
                )
            }
        }
    }

    fun toggleOlympusAnte() {
        val st = _uiState.value.olympusState
        if (st.isSpinning || st.isFreeSpinActive) return
        _uiState.update {
            val next = !it.olympusState.anteEnabled
            it.copy(
                olympusState = it.olympusState.copy(
                    anteEnabled = next,
                    statusMessage = if (next) "TARUHAN SPESIAL AKTIF (+25%)" else "GOOD LUCK"
                )
            )
        }
    }

    fun toggleOlympusTurbo() {
        _uiState.update {
            val next = !it.olympusState.turboEnabled
            it.copy(
                olympusState = it.olympusState.copy(
                    turboEnabled = next,
                    statusMessage = if (next) "MODE TURBO AKTIF ⚡" else "MODE NORMAL"
                )
            )
        }
    }

    fun toggleOlympusSound() {
        _uiState.update {
            it.copy(olympusState = it.olympusState.copy(soundEnabled = !it.olympusState.soundEnabled))
        }
    }

    fun toggleOlympusAutoPlay() {
        val st = _uiState.value.olympusState
        val nextAuto = !st.autoPlayEnabled
        _uiState.update {
            it.copy(olympusState = it.olympusState.copy(autoPlayEnabled = nextAuto))
        }
        if (nextAuto && !st.isSpinning && !st.isFreeSpinActive) {
            spinOlympus()
        }
    }

    fun openOlympusModal(modal: OlympusModalType) {
        _uiState.update {
            it.copy(olympusState = it.olympusState.copy(activeModal = modal))
        }
    }

    fun closeOlympusModal() {
        _uiState.update {
            it.copy(olympusState = it.olympusState.copy(activeModal = OlympusModalType.NONE))
        }
    }

    fun requestBuyFreeSpin(superMode: Boolean) {
        val st = _uiState.value.olympusState
        if (st.isSpinning || st.isFreeSpinActive) return
        val cost = if (superMode) st.buySuperCost else st.buyFsCost
        if (_uiState.value.balance < cost) {
            _uiState.update {
                it.copy(
                    olympusState = it.olympusState.copy(statusMessage = "KOIN KURANG"),
                    toastMessage = "Saldo koin tidak mencukupi (butuh ${formatRupiah(cost)})."
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                olympusState = it.olympusState.copy(
                    activeModal = if (superMode) OlympusModalType.CONFIRM_BUY_SUPER else OlympusModalType.CONFIRM_BUY_FS
                )
            )
        }
    }

    fun confirmBuyFreeSpin(superMode: Boolean) {
        if (!requireBoundAccount("membeli fitur game")) return
        val st = _uiState.value.olympusState
        if (st.isSpinning || st.isFreeSpinActive) return
        val cost = if (superMode) st.buySuperCost else st.buyFsCost
        if (_uiState.value.balance < cost) {
            closeOlympusModal()
            showToast("Saldo tidak mencukupi!")
            return
        }
        val nextBal = _uiState.value.balance - cost
        persistActiveAccountBalance(nextBal)
        val tx = TransactionItem(
            id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}",
            type = TransactionType.GAME,
            direction = TransactionDirection.OUT,
            title = if (superMode) "Beli Fitur Super 500x (${_uiState.value.activePlayingGame.title})"
            else "Beli Spin Gratis 100x (${_uiState.value.activePlayingGame.title})",
            amount = cost,
            statusNote = "Fitur Aktif",
            timestampMillis = System.currentTimeMillis()
        )
        persistActiveTransaction(tx)
        _uiState.update { state ->
            state.copy(
                balance = nextBal,
                transactions = listOf(tx) + state.transactions,
                olympusState = state.olympusState.copy(
                    autoPlayEnabled = false,
                    isFreeSpinActive = true,
                    freeSpinsLeft = 15,
                    freeSpinsPlayed = 0,
                    freeSpinTotalMult = 0,
                    freeSpinTotalWin = 0L,
                    isSuperFreeSpin = superMode,
                    activeModal = OlympusModalType.FREE_SPIN_START,
                    statusMessage = "15 FREE SPIN SIAP!"
                )
            )
        }
    }

    fun dismissOlympusModalAndContinue() {
        val modal = _uiState.value.olympusState.activeModal
        closeOlympusModal()
        when (modal) {
            OlympusModalType.FREE_SPIN_START,
            OlympusModalType.FREE_SPIN_RETRIGGER -> {
                val st = _uiState.value.olympusState
                if (st.isFreeSpinActive && st.freeSpinsLeft > 0 && !st.isSpinning) {
                    spinOlympus()
                }
            }
            OlympusModalType.FREE_SPIN_END -> {
                val st = _uiState.value.olympusState
                _uiState.update {
                    it.copy(
                        olympusState = it.olympusState.copy(
                            isFreeSpinActive = false,
                            freeSpinsLeft = 0,
                            freeSpinsPlayed = 0,
                            freeSpinTotalMult = 0,
                            isSuperFreeSpin = false,
                            statusMessage = if (st.freeSpinTotalWin > 0) "MENANG ${formatRupiah(st.freeSpinTotalWin)}" else "GOOD LUCK"
                        )
                    )
                }
            }
            else -> Unit
        }
    }

    fun spinOlympus() {
        if (!requireBoundAccount("memainkan spin")) return
        val currentState = _uiState.value
        val oly = currentState.olympusState
        if (oly.isSpinning || currentState.isCloudBooting) return
        if (oly.activeModal != OlympusModalType.NONE) return

        val isFree = oly.isFreeSpinActive
        val cost = if (isFree) 0L else oly.totalBet
        if (!isFree && currentState.balance < cost) {
            _uiState.update {
                it.copy(
                    olympusState = it.olympusState.copy(
                        autoPlayEnabled = false,
                        statusMessage = "KOIN KURANG"
                    ),
                    toastMessage = "Koin tidak cukup! Ketuk '+' di lobi atau Deposit."
                )
            }
            return
        }

        spinJob = viewModelScope.launch {
            executeSingleOlympusRound()
        }
    }

    private suspend fun executeSingleOlympusRound() {
        while (true) {
            val state = _uiState.value
            val oly = state.olympusState
            val isFree = oly.isFreeSpinActive
            val cost = if (isFree) 0L else oly.totalBet

            if (!isFree && state.balance < cost) {
                _uiState.update {
                    it.copy(
                        olympusState = it.olympusState.copy(
                            isSpinning = false,
                            autoPlayEnabled = false,
                            statusMessage = "KOIN KURANG"
                        ),
                        toastMessage = "Koin tidak mencukupi untuk putaran berikutnya."
                    )
                }
                break
            }

            val nextBalAfterCost = state.balance - cost
            if (cost > 0L) persistActiveAccountBalance(nextBalAfterCost)

            val playedNow = if (isFree) oly.freeSpinsPlayed + 1 else oly.freeSpinsPlayed
            val leftNow = if (isFree) (oly.freeSpinsLeft - 1).coerceAtLeast(0) else oly.freeSpinsLeft

            var workingBoard = List(6) {
                List(5) {
                    randomCell(
                        fsActive = isFree,
                        superMode = oly.isSuperFreeSpin,
                        anteEnabled = oly.anteEnabled,
                        fresh = true
                    )
                }
            }

            _uiState.update { s ->
                s.copy(
                    balance = nextBalAfterCost,
                    olympusState = s.olympusState.copy(
                        isSpinning = true,
                        freeSpinsLeft = leftNow,
                        freeSpinsPlayed = playedNow,
                        board = workingBoard,
                        lastWinAmount = 0L,
                        lastRoundMult = 0,
                        lastCombos = emptyList(),
                        bigWinTierTitle = null,
                        roundSerial = s.olympusState.roundSerial + 1L,
                        statusMessage = if (isFree) "FREE SPIN $playedNow" else "GOOD LUCK"
                    )
                )
            }

            olympusSleep(580L)

            // Tumble / Cascade loop
            var cumulativeBaseWin = 0L
            val allCombos = mutableListOf<OlympusComboResult>()
            val baseBet = _uiState.value.olympusState.baseBet

            while (true) {
                val combos = detectWins(workingBoard, baseBet)
                if (combos.isEmpty()) break

                allCombos.addAll(combos)
                val stepWin = combos.sumOf { it.payout }
                cumulativeBaseWin += stepWin
                val winSyms = combos.map { it.symbol }.toSet()

                workingBoard = workingBoard.map { col ->
                    col.map { cell ->
                        if (winSyms.contains(cell.symbol)) cell.copy(isWinning = true, isFresh = false)
                        else cell.copy(isFresh = false)
                    }
                }
                _uiState.update { s ->
                    s.copy(
                        olympusState = s.olympusState.copy(
                            board = workingBoard,
                            statusMessage = "MENANG ${formatRupiah(cumulativeBaseWin)}"
                        )
                    )
                }
                olympusSleep(760L)

                workingBoard = workingBoard.map { col ->
                    col.map { cell ->
                        if (cell.isWinning) cell.copy(isWinning = false, isPopping = true)
                        else cell
                    }
                }
                _uiState.update { s ->
                    s.copy(olympusState = s.olympusState.copy(board = workingBoard))
                }
                olympusSleep(240L)

                val latestOly = _uiState.value.olympusState
                workingBoard = workingBoard.map { col ->
                    val kept = col.filter { !it.isPopping }.map { it.copy(isFresh = true) }
                    val addCount = 5 - kept.size
                    val added = List(addCount) {
                        randomCell(
                            fsActive = isFree,
                            superMode = latestOly.isSuperFreeSpin,
                            anteEnabled = latestOly.anteEnabled,
                            fresh = true
                        )
                    }
                    added + kept
                }
                _uiState.update { s ->
                    s.copy(olympusState = s.olympusState.copy(board = workingBoard))
                }
                olympusSleep(480L)
            }

            // Collect multiplier orbs if any base win occurred
            var spinMult = 0
            var nextFsMult = _uiState.value.olympusState.freeSpinTotalMult
            val orbs = workingBoard.flatten().filter { it.symbol == OlympusSymbolType.MULTIPLIER }
            if (cumulativeBaseWin > 0L && orbs.isNotEmpty()) {
                val orbSum = orbs.sumOf { it.multiplierValue }
                workingBoard = workingBoard.map { col ->
                    col.map { cell ->
                        if (cell.symbol == OlympusSymbolType.MULTIPLIER) cell.copy(isHighlighted = true, isFresh = false)
                        else cell.copy(isFresh = false)
                    }
                }
                if (isFree) {
                    nextFsMult += orbSum
                    spinMult = nextFsMult
                } else {
                    spinMult = orbSum
                }
                _uiState.update { s ->
                    s.copy(
                        olympusState = s.olympusState.copy(
                            board = workingBoard,
                            freeSpinTotalMult = nextFsMult,
                            statusMessage = "x$spinMult = ${formatRupiah(cumulativeBaseWin * spinMult)}"
                        )
                    )
                }
                olympusSleep(980L)
                workingBoard = workingBoard.map { col ->
                    col.map { it.copy(isHighlighted = false) }
                }
            }

            val scatterCount = workingBoard.flatten().count { it.symbol == OlympusSymbolType.SCATTER }
            val effectiveMult = if (cumulativeBaseWin > 0L && spinMult > 0) spinMult else 1
            val afterMultWin = cumulativeBaseWin * effectiveMult
            val scatterPay = (scatterMultiplier(scatterCount) * baseBet).roundToLong()
            val totalRoundWin = afterMultWin + scatterPay

            val currentBal = _uiState.value.balance
            val finalBal = currentBal + totalRoundWin
            if (totalRoundWin > 0L) persistActiveAccountBalance(finalBal)

            val logEntry = OlympusSpinLog(
                id = "SPN-${System.currentTimeMillis().toString().takeLast(6)}",
                timestampMillis = System.currentTimeMillis(),
                isFree = isFree,
                cost = cost,
                win = totalRoundWin,
                net = totalRoundWin - cost,
                balanceAfter = finalBal,
                totalMultiplier = if (spinMult > 0) spinMult else 1
            )

            val winTx = if (totalRoundWin > 0L) {
                TransactionItem(
                    id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}",
                    type = TransactionType.GAME,
                    direction = TransactionDirection.IN,
                    title = "Kemenangan ${_uiState.value.activePlayingGame.title}",
                    amount = totalRoundWin,
                    statusNote = if (spinMult > 1) "Menang x$spinMult" else "Menang",
                    timestampMillis = System.currentTimeMillis()
                ).also { persistActiveTransaction(it) }
            } else {
                null
            }

            _uiState.update { s ->
                val updatedTx = if (winTx != null) listOf(winTx) + s.transactions else s.transactions
                val newFsTotal = if (isFree) s.olympusState.freeSpinTotalWin + totalRoundWin else s.olympusState.freeSpinTotalWin
                s.copy(
                    balance = finalBal,
                    transactions = updatedTx,
                    lastGameWinAmount = totalRoundWin,
                    olympusState = s.olympusState.copy(
                        board = workingBoard,
                        lastWinAmount = totalRoundWin,
                        lastRoundMult = spinMult,
                        lastCombos = allCombos,
                        freeSpinTotalWin = newFsTotal,
                        spinLogs = (listOf(logEntry) + s.olympusState.spinLogs).take(30),
                        statusMessage = when {
                            totalRoundWin > 0L -> "MENANG ${formatRupiah(totalRoundWin)}"
                            isFree -> "FREE SPIN $playedNow"
                            else -> "GOOD LUCK"
                        }
                    )
                )
            }

            if (totalRoundWin >= baseBet * 20L) {
                val ratio = totalRoundWin.toDouble() / baseBet.toDouble()
                val tier = when {
                    ratio >= 100.0 -> "SENSATIONAL"
                    ratio >= 50.0 -> "MEGA WIN"
                    else -> "BIG WIN"
                }
                _uiState.update { s ->
                    s.copy(
                        olympusState = s.olympusState.copy(
                            bigWinTierTitle = tier,
                            bigWinAmount = totalRoundWin
                        )
                    )
                }
                olympusSleep(1850L)
                _uiState.update { s ->
                    s.copy(olympusState = s.olympusState.copy(bigWinTierTitle = null))
                }
            }

            // Trigger or retrigger Free Spins
            if (!isFree && scatterCount >= 4) {
                workingBoard = workingBoard.map { col ->
                    col.map { cell ->
                        if (cell.symbol == OlympusSymbolType.SCATTER) cell.copy(isHighlighted = true) else cell
                    }
                }
                _uiState.update { s ->
                    s.copy(
                        olympusState = s.olympusState.copy(
                            board = workingBoard,
                            isSpinning = false,
                            autoPlayEnabled = false,
                            isFreeSpinActive = true,
                            freeSpinsLeft = 15,
                            freeSpinsPlayed = 0,
                            freeSpinTotalMult = 0,
                            freeSpinTotalWin = 0L,
                            isSuperFreeSpin = false,
                            activeModal = OlympusModalType.FREE_SPIN_START,
                            statusMessage = "15 FREE SPIN!"
                        )
                    )
                }
                break
            } else if (isFree && scatterCount >= 3) {
                _uiState.update { s ->
                    s.copy(
                        olympusState = s.olympusState.copy(
                            isSpinning = false,
                            freeSpinsLeft = s.olympusState.freeSpinsLeft + 5,
                            activeModal = OlympusModalType.FREE_SPIN_RETRIGGER,
                            statusMessage = "+5 FREE SPIN!"
                        )
                    )
                }
                break
            }

            val afterRound = _uiState.value.olympusState
            if (afterRound.isFreeSpinActive) {
                if (afterRound.freeSpinsLeft > 0) {
                    _uiState.update { it.copy(olympusState = it.olympusState.copy(isSpinning = false)) }
                    olympusSleep(520L)
                    continue
                } else {
                    _uiState.update {
                        it.copy(
                            olympusState = it.olympusState.copy(
                                isSpinning = false,
                                activeModal = OlympusModalType.FREE_SPIN_END
                            )
                        )
                    }
                    break
                }
            }

            _uiState.update { it.copy(olympusState = it.olympusState.copy(isSpinning = false)) }

            if (afterRound.autoPlayEnabled) {
                delay(if (afterRound.turboEnabled) 220L else 420L)
                if (_uiState.value.olympusState.autoPlayEnabled && _uiState.value.screenMode == ScreenMode.CLOUD_GAME) {
                    continue
                }
            }
            break
        }
    }

    fun setBetAmount(bet: Long) {
        val idx = OlympusGameState.OLYMPUS_BETS.indexOfFirst { it >= bet }.takeIf { it >= 0 } ?: 5
        _uiState.update {
            it.copy(
                currentBet = bet,
                lastGameResultText = "Taruhan Spin: ${formatRupiah(bet)}",
                olympusState = it.olympusState.copy(betIndex = idx)
            )
        }
    }

    fun spinCurrentGame() {
        spinOlympus()
    }

    fun quickTopUp() {
        if (!requireBoundAccount("menambah koin cepat")) return
        val add = 250_000L
        addBalance(add, TransactionType.DEPOSIT, "Top Up Cepat Koin Virtual (+)", "Berhasil")
        showToast("+Rp 250.000 Koin Virtual ditambahkan!")
    }

    fun claimDailyGift() {
        if (!requireBoundAccount("mengklaim hadiah harian")) return
        val add = 100_000L
        addBalance(add, TransactionType.BONUS, "Klaim Hadiah Harian", "Diklaim")
        showToast("Hadiah Harian +Rp 100.000 berhasil diklaim!")
    }

    fun claimPromoBonus() {
        if (!requireBoundAccount("mengklaim bonus promosi")) return
        val add = 500_000L
        addBalance(add, TransactionType.BONUS, "Klaim Bonus Promosi Musim Dingin", "Diklaim")
        closeModal()
        showToast("Bonus Promosi +Rp 500.000 berhasil diklaim!")
    }

    fun claimEventBonus() {
        if (!requireBoundAccount("mengklaim bonus event")) return
        val add = 300_000L
        addBalance(add, TransactionType.BONUS, "Event Salju Akhir Tahun", "Diklaim")
        _uiState.update { it.copy(hasUnreadEvent = false, activeModal = LobbyModal.NONE) }
        showToast("Bonus Event +Rp 300.000 berhasil diklaim!")
    }

    fun claimInboxItem(itemId: String) {
        if (!requireBoundAccount("mengklaim hadiah inbox")) return
        val target = _uiState.value.inboxMessages.find { it.id == itemId } ?: return
        if (target.isClaimed || target.rewardAmount <= 0L) return
        addBalance(target.rewardAmount, TransactionType.BONUS, target.title, "Diklaim")
        _uiState.update { state ->
            state.copy(
                inboxMessages = state.inboxMessages.map {
                    if (it.id == itemId) it.copy(isClaimed = true) else it
                },
                toastMessage = "Hadiah Inbox +${formatRupiah(target.rewardAmount)} diklaim!"
            )
        }
    }

    fun performDeposit(amount: Long, method: String) {
        if (!requireBoundAccount("melakukan deposit")) return
        if (amount < 10_000L) {
            showToast("Minimal deposit Rp 10.000.")
            return
        }
        addBalance(amount, TransactionType.DEPOSIT, "Deposit Virtual ($method)", "Sukses")
        closeModal()
        showToast("Deposit +${formatRupiah(amount)} via $method berhasil!")
    }

    fun performWithdraw(amount: Long, destination: String, pin: String) {
        if (!requireBoundAccount("melakukan withdraw")) return
        if (amount < 10_000L) {
            _uiState.update { it.copy(modalSecurityError = "Minimal withdraw Rp 10.000.") }
            return
        }
        val pinErr = SecurityCryptoHelper.validatePin(pin)
        if (pinErr != null) {
            _uiState.update { it.copy(modalSecurityError = pinErr) }
            return
        }
        val current = _uiState.value.balance
        if (current < amount) {
            _uiState.update { it.copy(modalSecurityError = "Saldo tidak mencukupi untuk withdraw ${formatRupiah(amount)}.") }
            return
        }
        val activeUsername = _uiState.value.activeUser.username
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityBusy = true, modalSecurityError = null) }
            val result = withContext(Dispatchers.IO) {
                val account = secureRepo.getAccount(activeUsername)
                    ?: return@withContext Result.failure<Long>(IllegalStateException("Akun tidak ditemukan di penyimpanan aman."))
                val now = System.currentTimeMillis()
                if (account.lockoutUntilMillis > now) {
                    val waitSec = ((account.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
                    return@withContext Result.failure<Long>(IllegalStateException("Verifikasi PIN terkunci sementara ($waitSec dtk)."))
                }
                val valid = SecurityCryptoHelper.verifySecret(pin, account.pinHash, account.pinSalt)
                if (!valid) {
                    val nextAttempts = account.failedAttempts + 1
                    val lockUntil = if (nextAttempts >= 5) now + 30_000L else 0L
                    secureRepo.updateLockout(account.usernameKey, if (nextAttempts >= 5) 0 else nextAttempts, lockUntil)
                    val msg = if (nextAttempts >= 5) {
                        "PIN salah 5x. Transaksi dikunci 30 detik (Keamanan E88)."
                    } else {
                        "PIN transaksi salah ($nextAttempts/5 percobaan)."
                    }
                    return@withContext Result.failure<Long>(IllegalArgumentException(msg))
                }
                secureRepo.updateLockout(account.usernameKey, 0, 0L)
                val nextBal = (account.balance - amount).coerceAtLeast(0L)
                secureRepo.updateBalance(account.usernameKey, nextBal)
                val tx = TransactionItem(
                    id = "TRX-${now.toString().takeLast(6)}",
                    type = TransactionType.WITHDRAW,
                    direction = TransactionDirection.OUT,
                    title = "Withdraw ke $destination",
                    amount = amount,
                    statusNote = "Terverifikasi PIN",
                    timestampMillis = now
                )
                secureRepo.recordTransaction(account.usernameKey, tx)
                Result.success(nextBal to tx)
            }
            @Suppress("UNCHECKED_CAST")
            result.fold(
                onSuccess = { pair ->
                    val (nextBal, tx) = pair as Pair<Long, TransactionItem>
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            balance = nextBal,
                            transactions = listOf(tx) + it.transactions,
                            activeModal = LobbyModal.NONE,
                            modalSecurityError = null,
                            toastMessage = "Withdraw -${formatRupiah(amount)} terverifikasi PIN!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            modalSecurityError = err.message ?: "Verifikasi PIN gagal."
                        )
                    }
                }
            )
        }
    }

    fun transferCoins(targetUsername: String, amount: Long, note: String, pin: String) {
        if (!requireBoundAccount("mengirim koin")) return
        val cleanTarget = targetUsername.trim()
        if (cleanTarget.isEmpty()) {
            _uiState.update { it.copy(modalSecurityError = "Masukkan username penerima terlebih dahulu.") }
            return
        }
        if (cleanTarget.equals(_uiState.value.activeUser.username, ignoreCase = true)) {
            _uiState.update { it.copy(modalSecurityError = "Tidak dapat mengirim koin ke akun sendiri.") }
            return
        }
        if (amount < 1_000L) {
            _uiState.update { it.copy(modalSecurityError = "Minimal transfer Rp 1.000.") }
            return
        }
        val pinErr = SecurityCryptoHelper.validatePin(pin)
        if (pinErr != null) {
            _uiState.update { it.copy(modalSecurityError = pinErr) }
            return
        }
        val current = _uiState.value.balance
        if (current < amount) {
            _uiState.update { it.copy(modalSecurityError = "Saldo tidak mencukupi untuk pengiriman ini.") }
            return
        }
        val activeUsername = _uiState.value.activeUser.username
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityBusy = true, modalSecurityError = null) }
            val result = withContext(Dispatchers.IO) {
                val account = secureRepo.getAccount(activeUsername)
                    ?: return@withContext Result.failure<Pair<Long, TransactionItem>>(IllegalStateException("Akun pengirim tidak ditemukan."))
                val now = System.currentTimeMillis()
                if (account.lockoutUntilMillis > now) {
                    val waitSec = ((account.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
                    return@withContext Result.failure<Pair<Long, TransactionItem>>(IllegalStateException("Verifikasi PIN terkunci sementara ($waitSec dtk)."))
                }
                val valid = SecurityCryptoHelper.verifySecret(pin, account.pinHash, account.pinSalt)
                if (!valid) {
                    val nextAttempts = account.failedAttempts + 1
                    val lockUntil = if (nextAttempts >= 5) now + 30_000L else 0L
                    secureRepo.updateLockout(account.usernameKey, if (nextAttempts >= 5) 0 else nextAttempts, lockUntil)
                    val msg = if (nextAttempts >= 5) {
                        "PIN salah 5x. Transfer dikunci 30 detik (Keamanan E88)."
                    } else {
                        "PIN transaksi salah ($nextAttempts/5 percobaan)."
                    }
                    return@withContext Result.failure<Pair<Long, TransactionItem>>(IllegalArgumentException(msg))
                }
                secureRepo.updateLockout(account.usernameKey, 0, 0L)
                val nextBal = (account.balance - amount).coerceAtLeast(0L)
                secureRepo.updateBalance(account.usernameKey, nextBal)

                val noteSuffix = if (note.isBlank()) "" else " (${note.trim()})"
                val tx = TransactionItem(
                    id = "TRX-${now.toString().takeLast(6)}",
                    type = TransactionType.TRANSFER,
                    direction = TransactionDirection.OUT,
                    title = "Kirim Koin ke $cleanTarget$noteSuffix",
                    amount = amount,
                    statusNote = "Terverifikasi PIN",
                    timestampMillis = now
                )
                secureRepo.recordTransaction(account.usernameKey, tx)

                // If recipient exists locally in Room, credit their account in real-time too
                val recipient = secureRepo.getAccount(cleanTarget)
                if (recipient != null) {
                    secureRepo.updateBalance(recipient.usernameKey, recipient.balance + amount)
                    secureRepo.recordTransaction(
                        recipient.usernameKey,
                        TransactionItem(
                            id = "TRX-${(now + 1).toString().takeLast(6)}",
                            type = TransactionType.TRANSFER,
                            direction = TransactionDirection.IN,
                            title = "Terima Koin dari ${account.displayUsername}$noteSuffix",
                            amount = amount,
                            statusNote = "Diterima",
                            timestampMillis = now
                        )
                    )
                }

                Result.success(nextBal to tx)
            }
            result.fold(
                onSuccess = { (nextBal, tx) ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            balance = nextBal,
                            transactions = listOf(tx) + it.transactions,
                            activeModal = LobbyModal.NONE,
                            modalSecurityError = null,
                            toastMessage = "Berhasil mengirim ${formatRupiah(amount)} ke $cleanTarget!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            modalSecurityError = err.message ?: "Transfer gagal diverifikasi."
                        )
                    }
                }
            )
        }
    }

    fun sendChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val userMsg = ChatMessage(
            id = "u-${System.currentTimeMillis()}",
            sender = _uiState.value.activeUser.username,
            message = trimmed,
            isSupport = false,
            timeLabel = "Baru saja"
        )
        _uiState.update { it.copy(chatMessages = it.chatMessages + userMsg) }

        viewModelScope.launch {
            delay(500L)
            val replyText = when {
                trimmed.contains("daftar", ignoreCase = true) || trimmed.contains("ikat", ignoreCase = true) ->
                    "Untuk mengikat akun E88 baru, buka menu Profil di lobi lalu isi username, kata sandi, PIN 6 digit, dan data bank/e-wallet."
                trimmed.contains("deposit", ignoreCase = true) || trimmed.contains("saldo", ignoreCase = true) ->
                    "Setelah mengikat akun di Profil, Anda bisa tekan tombol '+' hijau di sebelah saldo atau buka menu Deposit di bawah."
                trimmed.contains("game", ignoreCase = true) || trimmed.contains("pindah", ignoreCase = true) ->
                    "Akun terikat bisa langsung menekan 'Mainkan Sekarang' untuk masuk ke layar permainan 60 FPS."
                else ->
                    "Terima kasih sudah menghubungi CS Winter Support! Tim kami siap 24 jam menjaga keamanan akun & sesi Cloud Gaming Anda."
            }
            val supportMsg = ChatMessage(
                id = "s-${System.currentTimeMillis()}",
                sender = "CS Winter Support",
                message = replyText,
                isSupport = true,
                timeLabel = "Baru saja"
            )
            _uiState.update { it.copy(chatMessages = it.chatMessages + supportMsg) }
        }
    }

    fun goToAuthScreen() {
        spinJob?.cancel()
        _uiState.update {
            it.copy(
                screenMode = ScreenMode.AUTH,
                activeUser = UserAccount.GUEST,
                isGuestSession = true,
                balance = 0L,
                transactions = emptyList(),
                activeModal = LobbyModal.NONE,
                detailOverlayGame = null,
                isGameSwitcherOpen = false,
                authErrorMessage = null,
                profileBindError = null,
                modalSecurityError = null
            )
        }
    }

    fun enterAsGuest() {
        spinJob?.cancel()
        _uiState.update {
            it.copy(
                screenMode = ScreenMode.LOBBY,
                activeUser = UserAccount.GUEST,
                isGuestSession = true,
                balance = 0L,
                transactions = emptyList(),
                activeModal = LobbyModal.NONE,
                detailOverlayGame = null,
                isGameSwitcherOpen = false,
                authErrorMessage = null,
                profileBindError = null,
                toastMessage = "Masuk sebagai Pengunjung • Saldo Rp 0 (Ikat akun di Profil untuk bermain)"
            )
        }
    }

    fun loginWithPassword(username: String, password: String) {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(authErrorMessage = "Masukkan username dan kata sandi akun Anda.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityBusy = true, authErrorMessage = null) }
            val result = withContext(Dispatchers.IO) {
                val account = secureRepo.getAccount(cleanUser)
                    ?: return@withContext Result.failure<Pair<AccountEntity, List<TransactionItem>>>(
                        IllegalArgumentException("Akun tidak ditemukan. Masuk sebagai Pengunjung lalu ikat akun di Profil.")
                    )
                val now = System.currentTimeMillis()
                if (account.lockoutUntilMillis > now) {
                    val waitSec = ((account.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
                    return@withContext Result.failure<Pair<AccountEntity, List<TransactionItem>>>(
                        IllegalStateException("Terlalu banyak percobaan salah. Coba lagi dalam $waitSec detik.")
                    )
                }
                val valid = SecurityCryptoHelper.verifySecret(password, account.passwordHash, account.passwordSalt)
                if (!valid) {
                    val nextAttempts = account.failedAttempts + 1
                    val lockUntil = if (nextAttempts >= 5) now + 30_000L else 0L
                    secureRepo.updateLockout(account.usernameKey, if (nextAttempts >= 5) 0 else nextAttempts, lockUntil)
                    val msg = if (nextAttempts >= 5) {
                        "Kata sandi salah 5x. Akun dikunci 30 detik demi keamanan E88."
                    } else {
                        "Kata sandi salah ($nextAttempts/5 percobaan)."
                    }
                    return@withContext Result.failure<Pair<AccountEntity, List<TransactionItem>>>(IllegalArgumentException(msg))
                }
                secureRepo.updateLockout(account.usernameKey, 0, 0L)
                val txs = secureRepo.getTransactions(account.usernameKey)
                Result.success(account to txs)
            }

            result.fold(
                onSuccess = { (account, txs) ->
                    val domainUser = UserAccount(
                        username = account.displayUsername,
                        userId = account.userId,
                        paymentType = account.paymentType,
                        paymentProvider = account.paymentProvider,
                        accountNumber = account.accountNumber,
                        accountHolder = account.accountHolder,
                        isGuest = false,
                        isPaymentBound = account.isPaymentBound
                    )
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            screenMode = ScreenMode.LOBBY,
                            activeUser = domainUser,
                            isGuestSession = false,
                            balance = account.balance,
                            transactions = txs,
                            activeModal = LobbyModal.NONE,
                            authErrorMessage = null,
                            toastMessage = "Login berhasil! Selamat datang, ${domainUser.username}."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            authErrorMessage = err.message ?: "Gagal masuk ke akun."
                        )
                    }
                }
            )
        }
    }

    fun bindGuestAccountInProfile(
        username: String,
        password: String,
        confirmPassword: String,
        pin: String,
        paymentType: String,
        provider: String,
        accountNumber: String,
        accountHolder: String
    ) {
        val cleanUser = username.trim()
        val cleanNumber = accountNumber.filter { it.isDigit() }
        val cleanHolder = accountHolder.trim()

        val err = SecurityCryptoHelper.validateUsername(cleanUser)
            ?: SecurityCryptoHelper.validatePassword(password)
            ?: (if (password != confirmPassword) "Konfirmasi kata sandi tidak cocok." else null)
            ?: SecurityCryptoHelper.validatePin(pin)
            ?: SecurityCryptoHelper.validatePaymentAccount(cleanNumber)
            ?: (if (cleanHolder.length < 3) "Nama pemilik rekening/e-wallet minimal 3 karakter." else null)

        if (err != null) {
            _uiState.update { it.copy(profileBindError = err) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityBusy = true, profileBindError = null) }
            val result = withContext(Dispatchers.IO) {
                if (secureRepo.getAccount(cleanUser) != null) {
                    return@withContext Result.failure<Pair<AccountEntity, TransactionItem>>(
                        IllegalArgumentException("Username '$cleanUser' sudah terpakai. Gunakan username lain.")
                    )
                }
                val pwdHash = SecurityCryptoHelper.hashSecret(password)
                val pinHash = SecurityCryptoHelper.hashSecret(pin)
                val newId = Random.nextInt(10000000, 99999999).toString()
                val now = System.currentTimeMillis()
                val entity = AccountEntity(
                    usernameKey = cleanUser.lowercase(),
                    displayUsername = cleanUser,
                    userId = newId,
                    passwordHash = pwdHash.hashBase64,
                    passwordSalt = pwdHash.saltBase64,
                    pinHash = pinHash.hashBase64,
                    pinSalt = pinHash.saltBase64,
                    paymentType = paymentType,
                    paymentProvider = provider,
                    accountNumber = cleanNumber,
                    accountHolder = cleanHolder.uppercase(),
                    isPaymentBound = true,
                    balance = 0L,
                    failedAttempts = 0,
                    lockoutUntilMillis = 0L,
                    createdAtMillis = now
                )
                secureRepo.createBoundAccount(entity)
                val bindTx = TransactionItem(
                    id = "TRX-${now.toString().takeLast(6)}",
                    type = TransactionType.BONUS,
                    direction = TransactionDirection.NEUTRAL,
                    title = "Pengikatan Akun E88 ($cleanUser • $provider)",
                    amount = 0L,
                    statusNote = "Terikat Aman",
                    timestampMillis = now
                )
                secureRepo.recordTransaction(entity.usernameKey, bindTx)
                Result.success(entity to bindTx)
            }

            result.fold(
                onSuccess = { (entity, bindTx) ->
                    val domainUser = UserAccount(
                        username = entity.displayUsername,
                        userId = entity.userId,
                        paymentType = entity.paymentType,
                        paymentProvider = entity.paymentProvider,
                        accountNumber = entity.accountNumber,
                        accountHolder = entity.accountHolder,
                        isGuest = false,
                        isPaymentBound = true
                    )
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            activeUser = domainUser,
                            isGuestSession = false,
                            balance = entity.balance,
                            transactions = listOf(bindTx),
                            activeModal = LobbyModal.NONE,
                            profileBindError = null,
                            toastMessage = "Akun $cleanUser berhasil diikat! Akses game & transaksi kini terbuka."
                        )
                    }
                },
                onFailure = { ex ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            profileBindError = ex.message ?: "Gagal mengikat akun."
                        )
                    }
                }
            )
        }
    }

    fun changeTransactionPin(currentPassword: String, newPin: String, confirmNewPin: String) {
        if (_uiState.value.isGuestSession) {
            requireBoundAccount("mengubah PIN")
            return
        }
        val pinErr = SecurityCryptoHelper.validatePin(newPin)
            ?: (if (newPin != confirmNewPin) "Konfirmasi PIN baru tidak cocok." else null)
        if (currentPassword.isEmpty()) {
            _uiState.update { it.copy(profileBindError = "Masukkan kata sandi akun saat ini untuk verifikasi.") }
            return
        }
        if (pinErr != null) {
            _uiState.update { it.copy(profileBindError = pinErr) }
            return
        }

        val activeUsername = _uiState.value.activeUser.username
        viewModelScope.launch {
            _uiState.update { it.copy(isSecurityBusy = true, profileBindError = null) }
            val result = withContext(Dispatchers.IO) {
                val account = secureRepo.getAccount(activeUsername)
                    ?: return@withContext Result.failure<Unit>(IllegalStateException("Akun tidak ditemukan."))
                val now = System.currentTimeMillis()
                if (account.lockoutUntilMillis > now) {
                    val waitSec = ((account.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L)
                    return@withContext Result.failure<Unit>(IllegalStateException("Verifikasi terkunci sementara ($waitSec dtk)."))
                }
                val valid = SecurityCryptoHelper.verifySecret(currentPassword, account.passwordHash, account.passwordSalt)
                if (!valid) {
                    val nextAttempts = account.failedAttempts + 1
                    val lockUntil = if (nextAttempts >= 5) now + 30_000L else 0L
                    secureRepo.updateLockout(account.usernameKey, if (nextAttempts >= 5) 0 else nextAttempts, lockUntil)
                    return@withContext Result.failure<Unit>(IllegalArgumentException("Kata sandi verifikasi salah ($nextAttempts/5)."))
                }
                secureRepo.updateLockout(account.usernameKey, 0, 0L)
                val hashedPin = SecurityCryptoHelper.hashSecret(newPin)
                secureRepo.updatePin(account.usernameKey, hashedPin.hashBase64, hashedPin.saltBase64)
                Result.success(Unit)
            }
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            profileBindError = null,
                            toastMessage = "PIN transaksi E88 berhasil diperbarui!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSecurityBusy = false,
                            profileBindError = err.message ?: "Gagal memperbarui PIN."
                        )
                    }
                }
            )
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authErrorMessage = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    private fun addBalance(amount: Long, type: TransactionType, title: String, note: String) {
        val state = _uiState.value
        if (state.isGuestSession) return
        val newBal = state.balance + amount
        persistActiveAccountBalance(newBal)
        val tx = TransactionItem(
            id = "TRX-${System.currentTimeMillis().toString().takeLast(6)}",
            type = type,
            direction = TransactionDirection.IN,
            title = title,
            amount = amount,
            statusNote = note,
            timestampMillis = System.currentTimeMillis()
        )
        persistActiveTransaction(tx)
        _uiState.update { s ->
            s.copy(
                balance = newBal,
                transactions = listOf(tx) + s.transactions
            )
        }
    }

    companion object {
        fun formatRupiah(amount: Long): String {
            val formatted = String.format("%,d", amount.coerceAtLeast(0L)).replace(',', '.')
            return "Rp $formatted"
        }
    }
}
