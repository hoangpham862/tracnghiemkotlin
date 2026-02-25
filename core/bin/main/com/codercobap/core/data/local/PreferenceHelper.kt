package com.codercobap.core.data.local

import android.content.Context
import android.content.SharedPreferences

import com.google.gson.Gson

open class PreferenceHelper(context: Context, prefName: String) {
    protected val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
    protected val gson = Gson()

    inline fun <reified T> put(key: String, value: T) {
        val editor = sharedPreferences.edit()
        when (value) {
            is String -> editor.putString(key, value)
            is Int -> editor.putInt(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Float -> editor.putFloat(key, value)
            is Long -> editor.putLong(key, value)
            is Set<*> -> {
                if (value.all { it is String }) {
                    @Suppress("UNCHECKED_CAST")
                    editor.putStringSet(key, value as Set<String>)
                } else {
                    editor.putString(key, gson.toJson(value))
                }
            }
            null -> editor.remove(key)
            else -> {
                // Đối với các kiểu dữ liệu phức tạp khác, serialize sang JSON
                editor.putString(key, gson.toJson(value))
            }
        }
        editor.apply()
    }

    @Suppress("UNCHECKED_CAST")
    inline fun <reified T> get(key: String, defaultValue: T): T {
        if (!sharedPreferences.contains(key)) return defaultValue

        return when (defaultValue) {
            is String -> sharedPreferences.getString(key, defaultValue as String) as T
            is Int -> sharedPreferences.getInt(key, defaultValue as Int) as T
            is Boolean -> sharedPreferences.getBoolean(key, defaultValue as Boolean) as T
            is Float -> sharedPreferences.getFloat(key, defaultValue as Float) as T
            is Long -> sharedPreferences.getLong(key, defaultValue as Long) as T
            is Set<*> -> sharedPreferences.getStringSet(key, defaultValue as? Set<String>) as T
            else -> {
                // Nếu là kiểu phức tạp, tìm String và deserialize từ JSON
                val json = sharedPreferences.getString(key, null)
                if (json != null) {
                    try {
                        gson.fromJson(json, T::class.java) ?: defaultValue
                    } catch (e: Exception) {
                        defaultValue
                    }
                } else {
                    defaultValue
                }
            }
        }
    }

    fun remove(key: String) {
        sharedPreferences.edit().remove(key).apply()
    }

    fun clear() {
        sharedPreferences.edit().clear().apply()
    }
}
