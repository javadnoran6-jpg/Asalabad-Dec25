package com.example.data

/**
 * Local anti-tamper & purchase validation layer.
 * Ensures rewards obey strict per-game caps across all 15 arcade games,
 * prevents rapid reward spamming, and validates every purchase against catalog pricing.
 * (Cloud Firebase server-side validation activates once Firebase setup is enabled.)
 */
object EconomyGuard {
    private val lastRewardTimeByGame = mutableMapOf<String, Long>()

    data class GameCap(val maxCoins: Int, val maxDiamonds: Int, val maxXp: Int, val minCooldownMs: Long)

    private val gameCaps = mapOf(
        // Original 7 games
        "snakes" to GameCap(220, 8, 140, 2_500L),
        "tictactoe" to GameCap(140, 5, 95, 2_000L),
        "word_guess" to GameCap(180, 6, 110, 2_000L),
        "dots" to GameCap(200, 6, 120, 2_000L),
        "number_guess" to GameCap(140, 5, 90, 2_000L),
        "puzzle" to GameCap(190, 7, 125, 2_000L),
        "lucky_wheel" to GameCap(300, 20, 180, 3_500L),
        // 8 new arcade games
        "candy_match" to GameCap(210, 7, 130, 2_000L),
        "color_balls" to GameCap(190, 6, 120, 2_000L),
        "castle_escape" to GameCap(220, 8, 145, 2_000L),
        "fruit_catcher" to GameCap(200, 6, 125, 2_000L),
        "golden_memory" to GameCap(210, 7, 135, 2_000L),
        "brick_breaker" to GameCap(230, 8, 150, 2_000L),
        "block_drop" to GameCap(220, 7, 140, 2_000L),
        "fishing" to GameCap(210, 7, 135, 2_000L)
    )

    fun validateGameReward(
        gameKey: String,
        requestedCoins: Int,
        requestedDiamonds: Int,
        requestedXp: Int
    ): Triple<Int, Int, Int>? {
        val cap = gameCaps[gameKey] ?: return null
        val now = System.currentTimeMillis()
        val last = lastRewardTimeByGame[gameKey] ?: 0L
        if (now - last < cap.minCooldownMs) return null
        lastRewardTimeByGame[gameKey] = now
        return Triple(
            requestedCoins.coerceIn(0, cap.maxCoins),
            requestedDiamonds.coerceIn(0, cap.maxDiamonds),
            requestedXp.coerceIn(0, cap.maxXp)
        )
    }

    fun validatePurchase(profile: UserProfileEntity, item: ShopItemEntity): String? {
        if (item.priceCoins < 0 || item.priceDiamonds < 0) return "قیمت آیتم نامعتبر است"
        if (profile.coins < item.priceCoins) return "سکه کافی نداری! در بازی‌ها شرکت کن"
        if (profile.diamonds < item.priceDiamonds) return "الماس کافی نداری! از فروشگاه الماس بگیر"
        return null
    }
}
