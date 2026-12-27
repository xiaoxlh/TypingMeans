package com.xiaoxlh.typingmeans.core

import android.content.Context
import com.xiaoxlh.typingmeans.ui.i18n.AppLanguage

object AppPreferences {
    private const val PREFS_NAME = "typingmeans_prefs"
    private const val KEY_LANGUAGE = "language"

    fun loadLanguage(context: Context): AppLanguage {
        val raw = try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, AppLanguage.SYSTEM.name)
        } catch (_: Exception) {
            AppLanguage.SYSTEM.name
        }
        return AppLanguage.entries.firstOrNull { it.name == raw } ?: AppLanguage.SYSTEM
    }

    fun saveLanguage(context: Context, language: AppLanguage) {
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANGUAGE, language.name)
                .apply()
        } catch (_: Exception) {
        }
    }
}
