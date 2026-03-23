package net.trivialapps.reallycost.core.ads

class AdsPolicy {
    companion object {
        const val INTERSTITIAL_EVERY = 6
        const val COOLDOWN_MS: Long = 2 * 60 * 1000L
    }

    fun shouldShowInterstitial(
        isPremium: Boolean,
        calcCount: Int,
        lastInterstitialAtMs: Long,
        nowMs: Long
    ): Boolean {
        if (isPremium) return false
        if (calcCount <= 0) return false
        if (calcCount % INTERSTITIAL_EVERY != 0) return false
        return (nowMs - lastInterstitialAtMs) >= COOLDOWN_MS
    }
}