package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppCurrency
import com.example.localization.AppLanguage
import com.example.localization.AppThemeMode
import com.example.localization.MeasurementUnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sakhtYarDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sakhtyar_preferences"
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.PERSIAN,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val unitSystem: MeasurementUnitSystem = MeasurementUnitSystem.METRIC,
    val currency: AppCurrency = AppCurrency.IRT
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UNIT_SYSTEM = stringPreferencesKey("measurement_unit_system")
        val CURRENCY = stringPreferencesKey("default_currency")
    }

    val preferencesFlow: Flow<UserPreferences> = context.sakhtYarDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            unitSystem = MeasurementUnitSystem.fromId(prefs[Keys.UNIT_SYSTEM]),
            currency = AppCurrency.fromCode(prefs[Keys.CURRENCY])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.sakhtYarDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.sakhtYarDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun setUnitSystem(unitSystem: MeasurementUnitSystem) {
        context.sakhtYarDataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem.id }
    }

    suspend fun setCurrency(currency: AppCurrency) {
        context.sakhtYarDataStore.edit { it[Keys.CURRENCY] = currency.code }
    }
}
