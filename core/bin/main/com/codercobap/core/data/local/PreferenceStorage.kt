package com.codercobap.core.data.local

interface PreferenceStorage {
    fun <T> put(key: String, value: T)
    fun <T> get(key: String, defaultValue: T): T
    fun remove(key: String)
    fun clear()

    companion object {
        const val PREFS_NAME = "tracnghiem_prefs"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
