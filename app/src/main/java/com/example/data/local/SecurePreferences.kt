package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class SecurePreferences(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("lumen_secure_prefs", Context.MODE_PRIVATE)

    private val _apiKeyFlow = MutableStateFlow(getApiKey())
    val apiKeyFlow: StateFlow<String> = _apiKeyFlow.asStateFlow()

    private val _themePresetFlow = MutableStateFlow(getThemePreset())
    val themePresetFlow: StateFlow<String> = _themePresetFlow.asStateFlow()

    private val _themeModeFlow = MutableStateFlow(getThemeMode())
    val themeModeFlow: StateFlow<String> = _themeModeFlow.asStateFlow()

    private val _customBgUriFlow = MutableStateFlow(getCustomBackgroundUri())
    val customBgUriFlow: StateFlow<String?> = _customBgUriFlow.asStateFlow()

    private val _bgBlurFlow = MutableStateFlow(getBackgroundBlur())
    val bgBlurFlow: StateFlow<Float> = _bgBlurFlow.asStateFlow()

    private val _bgOverlayOpacityFlow = MutableStateFlow(getBackgroundOverlayOpacity())
    val bgOverlayOpacityFlow: StateFlow<Float> = _bgOverlayOpacityFlow.asStateFlow()

    private val _soundEffectsEnabledFlow = MutableStateFlow(isSoundEffectsEnabled())
    val soundEffectsEnabledFlow: StateFlow<Boolean> = _soundEffectsEnabledFlow.asStateFlow()

    private val _studyRemindersEnabledFlow = MutableStateFlow(isStudyRemindersEnabled())
    val studyRemindersEnabledFlow: StateFlow<Boolean> = _studyRemindersEnabledFlow.asStateFlow()

    private val _reminderIntervalHoursFlow = MutableStateFlow(getReminderIntervalHours())
    val reminderIntervalHoursFlow: StateFlow<Int> = _reminderIntervalHoursFlow.asStateFlow()

    // Key encryption helpers
    private fun getSecretKey(): SecretKey {
        var encodedKey = prefs.getString("enc_master_key", null)
        if (encodedKey == null) {
            val keyGen = KeyGenerator.getInstance("AES")
            keyGen.init(256)
            val secretKey = keyGen.generateKey()
            encodedKey = Base64.encodeToString(secretKey.encoded, Base64.NO_WRAP)
            prefs.edit().putString("enc_master_key", encodedKey).apply()
            return secretKey
        }
        val decoded = Base64.decode(encodedKey, Base64.NO_WRAP)
        return SecretKeySpec(decoded, "AES")
    }

    private fun encrypt(data: String): String {
        val key = getSecretKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key, spec)
        val encrypted = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encryptedData: String): String {
        return try {
            val combined = Base64.decode(encryptedData, Base64.NO_WRAP)
            if (combined.size < 12) return ""
            val iv = combined.sliceArray(0 until 12)
            val cipherText = combined.sliceArray(12 until combined.size)
            val key = getSecretKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)
            val decrypted = cipher.doFinal(cipherText)
            String(decrypted, Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }

    // API Key Management
    fun getApiKey(): String {
        val encrypted = prefs.getString("user_gemini_api_key", null) ?: return ""
        return decrypt(encrypted).trim()
    }

    fun setApiKey(key: String) {
        val trimmed = key.trim()
        if (trimmed.isEmpty()) {
            clearApiKey()
            return
        }
        val encrypted = encrypt(trimmed)
        prefs.edit().putString("user_gemini_api_key", encrypted).apply()
        _apiKeyFlow.value = trimmed
    }

    fun clearApiKey() {
        prefs.edit().remove("user_gemini_api_key").apply()
        _apiKeyFlow.value = ""
    }

    fun hasApiKey(): Boolean {
        return getApiKey().isNotEmpty()
    }

    fun getMaskedApiKey(): String {
        val key = getApiKey()
        if (key.length <= 8) return if (key.isNotEmpty()) "••••••••" else "Not Configured"
        val start = key.take(4)
        val end = key.takeLast(4)
        return "$start••••••••$end"
    }

    // Theme and Appearance
    fun getThemePreset(): String = prefs.getString("theme_preset", "Lumen Cyber Neon") ?: "Lumen Cyber Neon"
    fun setThemePreset(preset: String) {
        prefs.edit().putString("theme_preset", preset).apply()
        _themePresetFlow.value = preset
    }

    fun getThemeMode(): String = prefs.getString("theme_mode", "Dark") ?: "Dark" // Dark, Light, System
    fun setThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
        _themeModeFlow.value = mode
    }

    fun getCustomBackgroundUri(): String? = prefs.getString("custom_bg_uri", null)
    fun setCustomBackgroundUri(uri: String?) {
        if (uri == null) {
            prefs.edit().remove("custom_bg_uri").apply()
        } else {
            prefs.edit().putString("custom_bg_uri", uri).apply()
        }
        _customBgUriFlow.value = uri
    }

    fun getBackgroundBlur(): Float = prefs.getFloat("bg_blur", 0.4f)
    fun setBackgroundBlur(blur: Float) {
        prefs.edit().putFloat("bg_blur", blur).apply()
        _bgBlurFlow.value = blur
    }

    fun getBackgroundOverlayOpacity(): Float = prefs.getFloat("bg_overlay_opacity", 0.75f)
    fun setBackgroundOverlayOpacity(opacity: Float) {
        prefs.edit().putFloat("bg_overlay_opacity", opacity).apply()
        _bgOverlayOpacityFlow.value = opacity
    }

    fun resetAppearanceToDefault() {
        prefs.edit()
            .putString("theme_preset", "Lumen Cyber Neon")
            .putString("theme_mode", "Dark")
            .remove("custom_bg_uri")
            .putFloat("bg_blur", 0.4f)
            .putFloat("bg_overlay_opacity", 0.75f)
            .apply()
        _themePresetFlow.value = "Lumen Cyber Neon"
        _themeModeFlow.value = "Dark"
        _customBgUriFlow.value = null
        _bgBlurFlow.value = 0.4f
        _bgOverlayOpacityFlow.value = 0.75f
    }

    // Sounds
    fun isSoundEffectsEnabled(): Boolean = prefs.getBoolean("sound_effects_enabled", true)
    fun setSoundEffectsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_effects_enabled", enabled).apply()
        _soundEffectsEnabledFlow.value = enabled
    }

    // Study Reminders
    fun isStudyRemindersEnabled(): Boolean = prefs.getBoolean("study_reminders_enabled", true)
    fun setStudyRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("study_reminders_enabled", enabled).apply()
        _studyRemindersEnabledFlow.value = enabled
    }

    fun getReminderIntervalHours(): Int = prefs.getInt("reminder_interval_hours", 2)
    fun setReminderIntervalHours(hours: Int) {
        prefs.edit().putInt("reminder_interval_hours", hours).apply()
        _reminderIntervalHoursFlow.value = hours
    }

    // Study Mode Preferences
    fun getEducationLevel(): String = prefs.getString("edu_level", "Higher Secondary") ?: "Higher Secondary"
    fun getClassOrYear(): String = prefs.getString("edu_class", "Class 12") ?: "Class 12"
    fun getBoardOrUniversity(): String = prefs.getString("edu_board", "JKBOSE") ?: "JKBOSE"
    fun getSelectedSubject(): String = prefs.getString("edu_subject", "Physics") ?: "Physics"
    fun getSelectedChapter(): String = prefs.getString("edu_chapter", "Electrostatics & Current Electricity") ?: "Electrostatics & Current Electricity"

    fun saveStudyPreferences(
        level: String,
        className: String,
        board: String,
        subject: String,
        chapter: String
    ) {
        prefs.edit()
            .putString("edu_level", level)
            .putString("edu_class", className)
            .putString("edu_board", board)
            .putString("edu_subject", subject)
            .putString("edu_chapter", chapter)
            .apply()
    }

    // Revision Schedule Preferences
    fun getSchoolStartTime(): String = prefs.getString("rev_school_start", "08:30 AM") ?: "08:30 AM"
    fun getSchoolEndTime(): String = prefs.getString("rev_school_end", "03:30 PM") ?: "03:30 PM"
    fun getMorningRevisionWindow(): String = prefs.getString("rev_morning_window", "06:00 AM - 08:00 AM") ?: "06:00 AM - 08:00 AM"
    fun getEveningRevisionWindow(): String = prefs.getString("rev_evening_window", "05:00 PM - 08:30 PM") ?: "05:00 PM - 08:30 PM"
    fun getDailyStudyHours(): Float = prefs.getFloat("rev_daily_hours", 4.0f)

    fun saveRevisionSchedulePreferences(
        schoolStart: String,
        schoolEnd: String,
        morningWindow: String,
        eveningWindow: String,
        dailyHours: Float
    ) {
        prefs.edit()
            .putString("rev_school_start", schoolStart)
            .putString("rev_school_end", schoolEnd)
            .putString("rev_morning_window", morningWindow)
            .putString("rev_evening_window", eveningWindow)
            .putFloat("rev_daily_hours", dailyHours)
            .apply()
    }

    // Validation helper
    suspend fun testGeminiConnection(apiKey: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val testKey = apiKey.trim()
        if (testKey.isEmpty()) {
            return@withContext Result.failure(Exception("API key cannot be empty."))
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        val jsonBody = """{"contents":[{"parts":[{"text":"ping"}]}]}"""
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonBody.toRequestBody(mediaType)

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$testKey")
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val code = response.code
                if (code == 400 || code == 403) {
                    Result.failure(Exception("Invalid API key. Please verify your Gemini API key."))
                } else if (code == 429) {
                    Result.failure(Exception("Rate limit reached. Please wait a moment."))
                } else {
                    Result.failure(Exception("Connection failed (Code $code). Please try again."))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Network error. Please check your internet connection."))
        }
    }
}
