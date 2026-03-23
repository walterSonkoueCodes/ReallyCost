package net.trivialapps.reallycost.core.locale

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object AppLocaleManager {
    private const val BOOT_PREFS_NAME = "really_cost_boot_prefs"
    private const val KEY_APP_LANGUAGE = "app_language"

    fun readStoredLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(BOOT_PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromStorage(prefs.getString(KEY_APP_LANGUAGE, null))
    }

    fun persistBootLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(BOOT_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APP_LANGUAGE, language.storageValue)
            .apply()
    }

    fun wrapContext(base: Context, language: AppLanguage): Context {
        val configuration = Configuration(base.resources.configuration)
        val locale = language.localeTag
            ?.let(Locale::forLanguageTag)
            ?: configuration.locales.get(0)
            ?: Locale.getDefault()

        Locale.setDefault(locale)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }
}

enum class AppLanguage(
    val storageValue: String,
    val localeTag: String?
) {
    SYSTEM("system", null),
    ENGLISH("en", "en"),
    FRENCH("fr", "fr"),
    GERMAN("de", "de");

    companion object {
        fun fromStorage(value: String?): AppLanguage {
            return entries.firstOrNull { it.storageValue == value } ?: SYSTEM
        }
    }
}
