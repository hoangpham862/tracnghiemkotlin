package com.codercobap.data.repository

import com.codercobap.core.data.local.PreferenceStorage
import com.codercobap.domain.repository.PreferenceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceRepositoryImpl @Inject constructor(
    private val preferenceStorage: PreferenceStorage
) : PreferenceRepository {

    override fun <T> save(key: String, value: T) {
        preferenceStorage.put(key, value)
    }

    override fun <T> get(key: String, defaultValue: T): T {
        return preferenceStorage.get(key, defaultValue)
    }

    override fun remove(key: String) {
        preferenceStorage.remove(key)
    }

    override fun clear() {
        preferenceStorage.clear()
    }
}
