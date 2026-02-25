package com.codercobap.data.datasource.local.localstorage

import android.content.Context
import com.codercobap.core.data.local.PreferenceHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalStorageManager @Inject constructor(
    @ApplicationContext context: Context
) : PreferenceHelper(context, PREFS_NAME) {

    companion object {
        private const val PREFS_NAME = "tracnghiem_prefs"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
