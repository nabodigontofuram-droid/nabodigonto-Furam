package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.core.AppConfig
import com.example.core.BanglaUtils

/**
 * Persists the Google Apps Script Web App URL (pre-filled with the live AppConfig.WEB_APP_URL)
 * and ephemeral session metadata in private SharedPreferences.
 * Session token expires server-side after AppConfig.Auth.SESSION_HOURS (6 hours).
 */
class SessionPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("nabodigonto_prefs", Context.MODE_PRIVATE)

    init {
        // Pre-fill and persist the live WEB_APP_URL if unset or invalid
        val existing = prefs.getString(KEY_SCRIPT_URL, "").orEmpty().trim()
        if (!BanglaUtils.isSafeAppsScriptUrl(existing)) {
            prefs.edit().putString(KEY_SCRIPT_URL, AppConfig.WEB_APP_URL).apply()
        }
    }

    var scriptUrl: String
        get() {
            val saved = prefs.getString(KEY_SCRIPT_URL, "").orEmpty().trim()
            return if (BanglaUtils.isSafeAppsScriptUrl(saved)) saved else AppConfig.WEB_APP_URL
        }
        set(value) {
            val cleaned = value.trim()
            val target = if (BanglaUtils.isSafeAppsScriptUrl(cleaned)) cleaned else AppConfig.WEB_APP_URL
            prefs.edit().putString(KEY_SCRIPT_URL, target).apply()
        }

    fun resetScriptUrlToDefault(): String {
        prefs.edit().putString(KEY_SCRIPT_URL, AppConfig.WEB_APP_URL).apply()
        return AppConfig.WEB_APP_URL
    }

    var sessionToken: String
        get() = prefs.getString(KEY_SESSION_TOKEN, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_SESSION_TOKEN, value).apply()
        }

    var lastMemberId: String
        get() = prefs.getString(KEY_LAST_MEMBER_ID, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_LAST_MEMBER_ID, value.trim().uppercase()).apply()
        }

    var cachedUserName: String
        get() = prefs.getString(KEY_USER_NAME, "").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_USER_NAME, value).apply()
        }

    var cachedUserRole: String
        get() = prefs.getString(KEY_USER_ROLE, "MEMBER").orEmpty()
        set(value) {
            prefs.edit().putString(KEY_USER_ROLE, value).apply()
        }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_SESSION_TOKEN)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_ROLE)
            .apply()
    }

    companion object {
        private const val KEY_SCRIPT_URL = "script_url"
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_LAST_MEMBER_ID = "last_member_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_ROLE = "user_role"
    }
}
