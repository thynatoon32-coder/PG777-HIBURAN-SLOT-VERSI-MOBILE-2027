package com.example.data

import com.example.R
import com.example.model.BadgeType
import com.example.model.ChatMessage
import com.example.model.GameItem
import com.example.model.GameStats
import com.example.model.InboxItem
import com.example.model.TransactionDirection
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.UserAccount
import com.example.model.UserReview

object ArcadeRepository {

    const val LOBBY_BACKGROUND_URL = "https://ik.imagekit.io/lljy9te3w/download(1)_VBLBPHxzd.png"
    const val SANTA_GIRL_MASCOT_URL = "https://ik.imagekit.io/lljy9te3w/download_Q2zvu5gNT.png"
    const val LOGIN_BACKGROUND_URL = "https://ik.imagekit.io/lljy9te3w/download_zOdQUeQqa.png"

    val defaultUser = UserAccount(
        username = "User123",
        userId = "42761864",
        paymentType = "E-WALLET",
        paymentProvider = "DANA",
        accountNumber = "081234567890",
        accountHolder = "USER123"
    )

    val initialRegisteredPlayers = listOf(
        UserAccount("BudiSantoso", "88412031", "E-WALLET", "DANA", "081299887766", "BUDI SANTOSO"),
        UserAccount("SintaWinter", "55129044", "BANK", "BCA", "7781234560", "SINTA WIJAYA"),
        UserAccount("RakaGamer", "33901245", "E-WALLET", "OVO", "085711223344", "RAKA PRATAMA")
    )

    val gamesCatalog: List<GameItem> = listOf(
        GameItem(
            id = 3,
            title = "Mahjong Ways 2",
            cardTitle = "Mahjong Ways 2",
            provider = "PG SOFT",
            badge = BadgeType.HOT,
            activePlayers = 10000,
            categoryTag = "hot",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/Mahjong%20Ways%204_KmsXSVhwU.png?updatedAt=1795354509900",
            localDrawableRes = R.drawable.img_card_mahjong_ways_2,
            accentHex = 0xFF16A34A,
            description = "Petualangan ubin giok emas dengan pengganda progresif hingga 10x di mode putaran gratis dan gulungan cascading bertubi-tubi.",
            stats = GameStats(
                rtp = "96.95%",
                volatility = "Sedang-Tinggi",
                maxWin = "100.000x",
                avgSessionMinutes = 18,
                winStreakRate = "74%",
                serverNode = "SG-01 • 12ms",
                rating = 4.9f,
                reviewCount = 2480
            ),
            reelSymbols = listOf("🀄", "🀅", "🐉", "🪙", "✨", "🎍"),
            isBandarGame = true
        ),
        GameItem(
            id = 104,
            title = "Wild Bounty Showdown",
            cardTitle = "Wild Bounty Showdown",
            provider = "PG SOFT",
            badge = BadgeType.HOT,
            activePlayers = 6387,
            categoryTag = "hot",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/wild-bounty-showdown(1).webp?updatedAt=1794978067793",
            localDrawableRes = R.drawable.img_card_wild_bounty,
            accentHex = 0xFFD97706,
            description = "Duel koboi barat liar dengan 3.600 cara menang, simbol emas pembentuk Wild, dan pengganda berlipat ganda setiap kombo.",
            stats = GameStats(
                rtp = "96.75%",
                volatility = "Tinggi",
                maxWin = "5.000x",
                avgSessionMinutes = 15,
                winStreakRate = "69%",
                serverNode = "SG-02 • 14ms",
                rating = 4.8f,
                reviewCount = 1640
            ),
            reelSymbols = listOf("🤠", "🔫", "💰", "⭐", "🐎", "🥃"),
            isBandarGame = false
        ),
        GameItem(
            id = 105,
            title = "Lucky Neko",
            cardTitle = "Lucky Neko",
            provider = "PG SOFT",
            badge = BadgeType.HOT,
            activePlayers = 6580,
            categoryTag = "hot",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/lucky-neko(1).webp?updatedAt=1794978065491",
            localDrawableRes = R.drawable.img_card_lucky_neko,
            accentHex = 0xFFDB2777,
            description = "Kucing keberuntungan Jepang yang menghadirkan pengganda +2x di setiap simbol Neko raksasa dengan animasi cloud 60 FPS mulus.",
            stats = GameStats(
                rtp = "96.73%",
                volatility = "Sedang",
                maxWin = "20.000x",
                avgSessionMinutes = 21,
                winStreakRate = "72%",
                serverNode = "SG-01 • 11ms",
                rating = 4.9f,
                reviewCount = 1920
            ),
            reelSymbols = listOf("🐱", "🏮", "🍣", "🪙", "🎐", "🌸"),
            isBandarGame = false
        ),
        GameItem(
            id = 202,
            title = "Sweet Bonanza 1000",
            cardTitle = "Sweet Bonanza 1000",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.TOP,
            activePlayers = 1000,
            categoryTag = "top",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/sweet-bonanza-1000(1)_JMq56K99NQ.webp?updatedAt=1795414977064",
            localDrawableRes = R.drawable.img_card_sweet_bonanza,
            accentHex = 0xFFEC4899,
            description = "Dunia permen penuh bom pengganda hingga 1.000x dan fitur Tumble tanpa batas dalam aliran cloud gaming ultra-responsif.",
            stats = GameStats(
                rtp = "96.53%",
                volatility = "Tinggi",
                maxWin = "25.000x",
                avgSessionMinutes = 19,
                winStreakRate = "71%",
                serverNode = "SG-01 • 13ms",
                rating = 4.8f,
                reviewCount = 2110
            ),
            reelSymbols = listOf("🍭", "🍬", "🍇", "🍉", "💣", "🧁"),
            isBandarGame = false
        ),
        GameItem(
            id = 106,
            title = "Aztec Gems",
            cardTitle = "Aztec Gems",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.NEW,
            activePlayers = 10000,
            categoryTag = "new",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/Aztec-Gems(1)_euGeFHrMq.webp",
            localDrawableRes = R.drawable.img_card_aztec_gems,
            accentHex = 0xFF059669,
            description = "Harta karun kuil Aztec klasik 3x3 dengan roda pengganda ke-4 yang menggandakan setiap baris permata hingga 15x.",
            stats = GameStats(
                rtp = "96.52%",
                volatility = "Sedang",
                maxWin = "375x",
                avgSessionMinutes = 14,
                winStreakRate = "76%",
                serverNode = "SG-03 • 15ms",
                rating = 4.7f,
                reviewCount = 1350
            ),
            reelSymbols = listOf("🗿", "💎", "☀️", "🏆", "🟢", "🔴"),
            isBandarGame = false
        ),
        GameItem(
            id = 107,
            title = "Mahjong Wins 3 Black Scatter",
            cardTitle = "Mahjong Wins 3 Black Sca...",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.HOT,
            activePlayers = 7203,
            categoryTag = "hot",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/mahjong-wins-3_f8BouQj9PM.webp?updatedAt=1795414977665",
            localDrawableRes = R.drawable.img_card_mahjong_wins_3,
            accentHex = 0xFF15803D,
            description = "Edisi terbaru Mahjong dengan Black Scatter eksklusif yang memicu pengganda super dan ledakan simbol emas berturut-turut.",
            stats = GameStats(
                rtp = "96.80%",
                volatility = "Tinggi",
                maxWin = "100.000x",
                avgSessionMinutes = 22,
                winStreakRate = "75%",
                serverNode = "SG-01 • 12ms",
                rating = 4.9f,
                reviewCount = 1875
            ),
            reelSymbols = listOf("🀄", "🖤", "🐉", "🪙", "🎋", "🔥"),
            isBandarGame = true
        ),
        GameItem(
            id = 5,
            title = "Gates Of Gatotkaca 1000",
            cardTitle = "Gates Of Gatotkaca 1000",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.HOT,
            activePlayers = 5927,
            categoryTag = "hot",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/vs20gatotx.jpg_v=611241030?updatedAt=1796363249400",
            localDrawableRes = R.drawable.img_card_gatotkaca,
            accentHex = 0xFFF59E0B,
            description = "Ksatria legendaris Gatotkaca hadir dengan sambaran petir pengganda hingga 1.000x di setiap putaran di mana saja pada layar.",
            stats = GameStats(
                rtp = "96.50%",
                volatility = "Sangat Tinggi",
                maxWin = "15.000x",
                avgSessionMinutes = 20,
                winStreakRate = "70%",
                serverNode = "SG-02 • 13ms",
                rating = 4.9f,
                reviewCount = 2640
            ),
            reelSymbols = listOf("⚔️", "🛡️", "⚡", "👑", "💛", "🦁"),
            isBandarGame = false
        ),
        GameItem(
            id = 203,
            title = "Starlight Princess 1000",
            cardTitle = "Starlight Princess",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.NEW,
            activePlayers = 4011,
            categoryTag = "new",
            remoteImageUrl = "https://ik.imagekit.io/gjytmmsqq/starlight-princess-1000.webp",
            localDrawableRes = R.drawable.img_card_starlight_princess,
            accentHex = 0xFF38BDF8,
            description = "Putri langit berbintang yang menembakkan tongkat sihir dengan orb pengganda biru-emas hingga 1.000x dan efek visual anime.",
            stats = GameStats(
                rtp = "96.50%",
                volatility = "Tinggi",
                maxWin = "15.000x",
                avgSessionMinutes = 17,
                winStreakRate = "71%",
                serverNode = "SG-01 • 12ms",
                rating = 4.8f,
                reviewCount = 1580
            ),
            reelSymbols = listOf("👸", "⭐", "🌙", "💖", "🔮", "💎"),
            isBandarGame = false
        ),
        GameItem(
            id = 204,
            title = "Joker's Jewels",
            cardTitle = "Joker's Jewels",
            provider = "PRAGMATIC PLAY",
            badge = BadgeType.TOP,
            activePlayers = 6200,
            categoryTag = "top",
            remoteImageUrl = null,
            localDrawableRes = R.drawable.img_card_jokers_jewels,
            accentHex = 0xFF9333EA,
            description = "Arkade retro penuh permata kerajaan, mahkota emas, dan bonus Joker yang memberikan kemenangan instan tanpa aturan rumit.",
            stats = GameStats(
                rtp = "96.50%",
                volatility = "Sedang-Tinggi",
                maxWin = "1.040x",
                avgSessionMinutes = 13,
                winStreakRate = "73%",
                serverNode = "SG-02 • 14ms",
                rating = 4.7f,
                reviewCount = 1190
            ),
            reelSymbols = listOf("🃏", "💎", "👑", "🔔", "🎸", "🟣"),
            isBandarGame = true
        ),
        GameItem(
            id = 502,
            title = "Fortune Tiger",
            cardTitle = "Fortune Tiger",
            provider = "PG SOFT",
            badge = BadgeType.NEW,
            activePlayers = 8032,
            categoryTag = "new",
            remoteImageUrl = null,
            localDrawableRes = R.drawable.img_card_fortune_tiger,
            accentHex = 0xFFEF4444,
            description = "Harimau pembawa hoki Tahun Baru dengan fitur respin penuh layar dan bonus pengganda otomatis 10x untuk kombinasi seragam.",
            stats = GameStats(
                rtp = "96.81%",
                volatility = "Sedang",
                maxWin = "2.500x",
                avgSessionMinutes = 16,
                winStreakRate = "78%",
                serverNode = "SG-01 • 11ms",
                rating = 4.9f,
                reviewCount = 2910
            ),
            reelSymbols = listOf("🐯", "🧧", "🍊", "🪙", "🔔", "🎆"),
            isBandarGame = false
        )
    )

    val initialReviewsByGame: Map<Int, List<UserReview>> = mapOf(
        3 to listOf(
            UserReview("r1", "Dimas_K88", 5, "Grafik naga emasnya tajam banget di layar lanskap, perpindahan kombo sangat mulus 60 FPS!", "2 jam lalu", 48, "Top Player"),
            UserReview("r2", "NadiaSari", 5, "Seru buat dimainkan cepat saat santai, fitur ganti game langsung tanpa keluar lobi membantu sekali.", "Kemarin", 31),
            UserReview("r3", "ArifPratama", 4, "RTP stabil dan audio efek ubinnya terasa autentik.", "3 hari lalu", 19)
        ),
        104 to listOf(
            UserReview("r4", "RakaGamer", 5, "Tema koboi favorit! Transisi antar game dari menu atas cepat tanpa jeda.", "5 jam lalu", 27, "Top Player"),
            UserReview("r5", "Taufik_H", 4, "Visual Wild Bounty Showdown sangat cerah di mode lanskap.", "2 hari lalu", 14)
        ),
        105 to listOf(
            UserReview("r6", "SintaWinter", 5, "Lucky Neko bikin betah! Efek kucing emas dan penggandanya halus banget.", "1 jam lalu", 42, "VIP"),
            UserReview("r7", "Yogi_99", 5, "Langsung masuk cloud game dalam hitungan detik tanpa download tambahan.", "Kemarin", 22)
        ),
        202 to listOf(
            UserReview("r8", "BudiSantoso", 5, "Bom x1000 muncul di ronde bonus, warna permennya pop banget di layar penuh.", "3 jam lalu", 36),
            UserReview("r9", "ClaraM", 4, "Tumble-nya seru, kontrol taruhan gampang dijangkau jempol kanan.", "4 hari lalu", 15)
        ),
        106 to listOf(
            UserReview("r10", "Hendra_AZ", 5, "Ringan, cepat, cocok buat sesi singkat dengan roda multiplier di kanan.", "6 jam lalu", 29),
            UserReview("r11", "PutriAyu", 4, "Tampilan permata klasiknya tetap elegan dan jelas.", "3 hari lalu", 12)
        ),
        107 to listOf(
            UserReview("r12", "Fajar_Win", 5, "Black Scatter bikin tegang! Navigasi geser ke game lain juga super praktis.", "30 menit lalu", 54, "Top Player"),
            UserReview("r13", "kevin_id", 5, "Animasi gulungan lancar jaya di 60 FPS.", "Kemarin", 21)
        ),
        5 to listOf(
            UserReview("r14", "GatotFan", 5, "Sambaran petir Gatotkaca terasa epik! Wajib dicoba di mode lanskap penuh.", "4 jam lalu", 63, "VIP"),
            UserReview("r15", "Reza_K", 5, "Statistik RTP dan review sangat membantu sebelum mulai main.", "2 hari lalu", 33)
        ),
        203 to listOf(
            UserReview("r16", "AlyaStar", 5, "Desain anime Starlight Princess memanjakan mata, tidak ada lag sama sekali.", "2 jam lalu", 38),
            UserReview("r17", "BagusSetia", 4, "Warna biru-emasnya serasi dengan tema lobi musim dingin.", "5 hari lalu", 17)
        ),
        204 to listOf(
            UserReview("r18", "Joko_R", 5, "Simpel tapi bikin nagih, cocok banget buat pemula atau nostalgia arkade.", "1 hari lalu", 24),
            UserReview("r19", "LinaW", 4, "Bisa langsung lompat ke Fortune Tiger lewat bar game cepat.", "3 hari lalu", 11)
        ),
        502 to listOf(
            UserReview("r20", "TigerKing", 5, "Fortune Tiger sangat responsif, macannya lucu dan animasi respin-nya mantap!", "45 menit lalu", 51, "Top Player"),
            UserReview("r21", "Eko_P", 5, "Favorit nomor 1 di kategori New.", "Kemarin", 28)
        )
    )

    val initialTransactions = listOf(
        TransactionItem(
            id = "TRX-901244",
            type = TransactionType.DEPOSIT,
            direction = TransactionDirection.IN,
            title = "Saldo Awal Musim Dingin (DANA)",
            amount = 2_250_000L,
            statusNote = "Berhasil",
            timestampMillis = System.currentTimeMillis() - 3_600_000L
        ),
        TransactionItem(
            id = "TRX-901189",
            type = TransactionType.BONUS,
            direction = TransactionDirection.IN,
            title = "Bonus Sambutan Lobi Salju",
            amount = 250_000L,
            statusNote = "Diklaim",
            timestampMillis = System.currentTimeMillis() - 7_200_000L
        )
    )

    val initialInbox = listOf(
        InboxItem(
            id = "MSG-1",
            title = "Hadiah Musim Dingin Spesial!",
            body = "Selamat datang di PG77 Cloud! Klaim bonus koin virtual Rp 150.000 untuk mencoba semua game 60 FPS tanpa unduhan.",
            rewardAmount = 150_000L,
            isClaimed = false
        ),
        InboxItem(
            id = "MSG-2",
            title = "Pembaruan Navigasi Cloud Game",
            body = "Kini Anda dapat berpindah langsung ke 10 game populer melalui menu navigasi cepat di dalam layar permainan.",
            rewardAmount = 0L,
            isClaimed = true
        )
    )

    val initialChatMessages = listOf(
        ChatMessage(
            id = "c1",
            sender = "CS Winter Support",
            message = "Halo Pemain! Ada yang bisa kami bantu terkait Ikat Akun E88, Cloud Gaming, Deposit, atau Transfer Koin hari ini?",
            isSupport = true,
            timeLabel = "Baru saja"
        )
    )
}
