package net.trivialapps.reallycost.core.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.trivialapps.reallycost.core.locale.AppLanguage
import net.trivialapps.reallycost.core.locale.AppLocaleManager

enum class ThemeOverride {
    LIGHT,
    DARK;

    companion object {
        fun fromStorage(value: String?): ThemeOverride? {
            return values().firstOrNull { it.name == value }
        }
    }
}

data class AppPrefs(
    val isPremium: Boolean = false,
    val calcCount: Int = 0,
    val lastInterstitialAtMs: Long = 0L,
    val themeOverride: ThemeOverride? = null,
    val policyAccepted: Boolean = false,
    val language: AppLanguage = AppLanguage.SYSTEM
)

class AppPrefsRepository(private val context: Context) {

    val prefsFlow: Flow<AppPrefs> =
        context.dataStore.data.map { p ->
            AppPrefs(
                isPremium = p[PrefKeys.IS_PREMIUM] ?: false,
                calcCount = p[PrefKeys.CALC_COUNT] ?: 0,
                lastInterstitialAtMs = p[PrefKeys.LAST_INTERSTITIAL_AT_MS] ?: 0L,
                themeOverride = ThemeOverride.fromStorage(p[PrefKeys.THEME_OVERRIDE]),
                policyAccepted = p[PrefKeys.POLICY_ACCEPTED] ?: false,
                language = AppLanguage.fromStorage(p[PrefKeys.APP_LANGUAGE])
            )
        }

    suspend fun setPremium(value: Boolean) {
        context.dataStore.edit { it[PrefKeys.IS_PREMIUM] = value }
    }

    suspend fun setThemeOverride(mode: ThemeOverride) {
        context.dataStore.edit { it[PrefKeys.THEME_OVERRIDE] = mode.name }
    }

    suspend fun clearThemeOverride() {
        context.dataStore.edit { it.remove(PrefKeys.THEME_OVERRIDE) }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        AppLocaleManager.persistBootLanguage(context, language)
        context.dataStore.edit { it[PrefKeys.APP_LANGUAGE] = language.storageValue }
    }

    suspend fun acceptPrivacyPolicy() {
        context.dataStore.edit { it[PrefKeys.POLICY_ACCEPTED] = true }
    }

    suspend fun incrementCalcCount(): Int {
        var newValue = 0
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.CALC_COUNT] ?: 0
            newValue = current + 1
            prefs[PrefKeys.CALC_COUNT] = newValue
        }
        return newValue
    }

    suspend fun markInterstitialShown(nowMs: Long) {
        context.dataStore.edit { it[PrefKeys.LAST_INTERSTITIAL_AT_MS] = nowMs }
    }
}
