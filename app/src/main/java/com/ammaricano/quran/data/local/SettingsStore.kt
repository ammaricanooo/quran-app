package com.ammaricano.quran.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val arabFontSizeLevel: Int = 3,        // 1..5
    val translationFontSizeLevel: Int = 3, // 1..5
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val showTajweed: Boolean = false,
    val singleCardMode: Boolean = false,   // Mode Mushaf
    val selectedQariId: String = "05"      // Default: Misyari Rasyid
) {
    val arabFontSizeSp: Int
        get() = when (arabFontSizeLevel) {
            1 -> 20
            2 -> 24
            3 -> 28
            4 -> 32
            5 -> 36
            else -> 28
        }

    val translationFontSizeSp: Int
        get() = when (translationFontSizeLevel) {
            1 -> 11
            2 -> 12
            3 -> 13
            4 -> 15
            5 -> 17
            else -> 13
        }
}

object SettingsStore {
    private var prefs: SharedPreferences? = null
    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences("quran_prefs", Context.MODE_PRIVATE)
        prefs = sp
        _settings.value = UserSettings(
            arabFontSizeLevel = sp.getInt("setting_arab_size_level", 3),
            translationFontSizeLevel = sp.getInt("setting_trans_size_level", 3),
            showLatin = sp.getBoolean("setting_show_latin", true),
            showTranslation = sp.getBoolean("setting_show_translation", true),
            showTajweed = sp.getBoolean("setting_show_tajweed", false),
            singleCardMode = sp.getBoolean("setting_single_card_mode", false),
            selectedQariId = sp.getString("setting_qari_id", "05") ?: "05"
        )
    }

    fun update(transform: (UserSettings) -> UserSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs?.edit()?.apply {
            putInt("setting_arab_size_level", next.arabFontSizeLevel)
            putInt("setting_trans_size_level", next.translationFontSizeLevel)
            putBoolean("setting_show_latin", next.showLatin)
            putBoolean("setting_show_translation", next.showTranslation)
            putBoolean("setting_show_tajweed", next.showTajweed)
            putBoolean("setting_single_card_mode", next.singleCardMode)
            putString("setting_qari_id", next.selectedQariId)
            apply()
        }
    }

    fun reset() {
        update { UserSettings() }
    }
}
