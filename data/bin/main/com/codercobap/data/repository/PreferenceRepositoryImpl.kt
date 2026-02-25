package com.codercobap.data.repository

import com.codercobap.data.datasource.local.localstorage.LocalStorageManager
import com.codercobap.domain.repository.PreferenceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceRepositoryImpl @Inject constructor(
    private val localStorageManager: LocalStorageManager
) : PreferenceRepository {

    override fun <T> save(key: String, value: T) {
        localStorageManager.put(key, value)
    }

    override fun <T> get(key: String, defaultValue: T): T {
        return localStorageManager.get(key, defaultValue)
    }

    override fun remove(key: String) {
        localStorageManager.remove(key)
    }

    override fun clear() {
        localStorageManager.clear()
    }
}
