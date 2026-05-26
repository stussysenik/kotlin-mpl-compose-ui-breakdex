package com.breakdex.service

import com.breakdex.domain.model.FontChoice
import com.breakdex.domain.model.ViewingMode
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsService(private val settings: Settings = Settings()) {

    private val _accentColor = MutableStateFlow(settings.getString(KEY_ACCENT_COLOR, "#1F5EFF"))
    val accentColor: StateFlow<String> = _accentColor

    private val _viewingMode = MutableStateFlow(ViewingMode.BLUE)
    val viewingMode: StateFlow<ViewingMode> = _viewingMode

    private val _fontChoice = MutableStateFlow(FontChoice.SYSTEM)
    val fontChoice: StateFlow<FontChoice> = _fontChoice

    private val _ratingAgainColor = MutableStateFlow(settings.getString(KEY_RATING_AGAIN, "#E53935"))
    val ratingAgainColor: StateFlow<String> = _ratingAgainColor

    private val _ratingHardColor = MutableStateFlow(settings.getString(KEY_RATING_HARD, "#FB8C00"))
    val ratingHardColor: StateFlow<String> = _ratingHardColor

    private val _ratingGoodColor = MutableStateFlow(settings.getString(KEY_RATING_GOOD, "#43A047"))
    val ratingGoodColor: StateFlow<String> = _ratingGoodColor

    private val _ratingEasyColor = MutableStateFlow(settings.getString(KEY_RATING_EASY, "#00897B"))
    val ratingEasyColor: StateFlow<String> = _ratingEasyColor

    private val _reviewSpeed = MutableStateFlow(settings.getFloat(KEY_REVIEW_SPEED, 1.0f))
    val reviewSpeed: StateFlow<Float> = _reviewSpeed

    private val _loopEnabled = MutableStateFlow(settings.getBoolean(KEY_LOOP_ENABLED, false))
    val loopEnabled: StateFlow<Boolean> = _loopEnabled

    private val _provenanceRetentionDays = MutableStateFlow(settings.getInt(KEY_PROVENANCE_RETENTION, 90))
    val provenanceRetentionDays: StateFlow<Int> = _provenanceRetentionDays

    private val _syncWifiOnly = MutableStateFlow(settings.getBoolean(KEY_SYNC_WIFI_ONLY, true))
    val syncWifiOnly: StateFlow<Boolean> = _syncWifiOnly

    private val _maxCacheSizeMB = MutableStateFlow(settings.getInt(KEY_MAX_CACHE_MB, 500))
    val maxCacheSizeMB: StateFlow<Int> = _maxCacheSizeMB

    init {
        _viewingMode.value = ViewingMode.BLUE
        _fontChoice.value = FontChoice.SYSTEM
    }

    fun setAccentColor(color: String) { _accentColor.value = color; settings.putString(KEY_ACCENT_COLOR, color) }
    fun setViewingMode(mode: ViewingMode) { _viewingMode.value = mode }
    fun setFontChoice(font: FontChoice) { _fontChoice.value = font }
    fun setRatingAgainColor(color: String) { _ratingAgainColor.value = color; settings.putString(KEY_RATING_AGAIN, color) }
    fun setRatingHardColor(color: String) { _ratingHardColor.value = color; settings.putString(KEY_RATING_HARD, color) }
    fun setRatingGoodColor(color: String) { _ratingGoodColor.value = color; settings.putString(KEY_RATING_GOOD, color) }
    fun setRatingEasyColor(color: String) { _ratingEasyColor.value = color; settings.putString(KEY_RATING_EASY, color) }
    fun setReviewSpeed(speed: Float) { _reviewSpeed.value = speed; settings.putFloat(KEY_REVIEW_SPEED, speed) }
    fun setLoopEnabled(enabled: Boolean) { _loopEnabled.value = enabled; settings.putBoolean(KEY_LOOP_ENABLED, enabled) }
    fun setProvenanceRetentionDays(days: Int) { _provenanceRetentionDays.value = days; settings.putInt(KEY_PROVENANCE_RETENTION, days) }
    fun setSyncWifiOnly(wifiOnly: Boolean) { _syncWifiOnly.value = wifiOnly; settings.putBoolean(KEY_SYNC_WIFI_ONLY, wifiOnly) }
    fun setMaxCacheSizeMB(mb: Int) { _maxCacheSizeMB.value = mb; settings.putInt(KEY_MAX_CACHE_MB, mb) }

    companion object {
        private const val KEY_ACCENT_COLOR = "pref_accent_color"
        private const val KEY_RATING_AGAIN = "pref_rating_again_color"
        private const val KEY_RATING_HARD = "pref_rating_hard_color"
        private const val KEY_RATING_GOOD = "pref_rating_good_color"
        private const val KEY_RATING_EASY = "pref_rating_easy_color"
        private const val KEY_REVIEW_SPEED = "pref_review_speed"
        private const val KEY_LOOP_ENABLED = "pref_loop_enabled"
        private const val KEY_PROVENANCE_RETENTION = "pref_provenance_retention"
        private const val KEY_SYNC_WIFI_ONLY = "pref_sync_wifi_only"
        private const val KEY_MAX_CACHE_MB = "pref_max_cache_mb"
    }
}
