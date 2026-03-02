package com.codercobap.tracnghiem.ui.theme

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.codercobap.domain.repository.PreferenceRepository

enum class AppThemeMode {
    LIGHT, DARK, SYSTEM
}

object ThemeManager {

//    @EntryPoint
//    @InstallIn(SingletonComponent::class)
//    interface ThemeManagerEntryPoint {
//        fun preferenceRepository(): PreferenceRepository
//    }

    private var repository: PreferenceRepository? = null
    private val _themeMode = mutableStateOf(AppThemeMode.SYSTEM)
    val themeMode: State<AppThemeMode> = _themeMode

    fun initialize(context: Context) {
        if (repository == null) {
//            val entryPoint = EntryPointAccessors.fromApplication(
//                context.applicationContext,
//                ThemeManagerEntryPoint::class.java
//            )
//            repository = entryPoint.preferenceRepository()

            val savedMode = null;

            _themeMode.value = try {
                AppThemeMode.valueOf(savedMode ?: AppThemeMode.SYSTEM.name)
            } catch (e: Exception) {
                AppThemeMode.SYSTEM
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }

    // Tiện ích để kiểm tra xem có nên dùng Dark Mode không
    fun shouldSafeUsingDarkMode(systemInDark: Boolean): Boolean {
        return when (_themeMode.value) {
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
            AppThemeMode.SYSTEM -> systemInDark
        }
    }
}
