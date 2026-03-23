package net.trivialapps.reallycost.core.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

internal val Context.dataStore by preferencesDataStore(name = "really_cost_prefs")

internal object PrefKeys {
    val IS_PREMIUM = booleanPreferencesKey("is_premium")
    val CALC_COUNT = intPreferencesKey("calc_count")
    val LAST_INTERSTITIAL_AT_MS = longPreferencesKey("last_interstitial_at_ms")
    val THEME_OVERRIDE = stringPreferencesKey("theme_override")
    val POLICY_ACCEPTED = booleanPreferencesKey("policy_accepted")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
}