package com.codercobap.data.datasource.local.cache


class CacheDatasource {
    private val cache = mutableMapOf<String, Any>()

    @Suppress("UNCHECKED_CAST")
    fun <T> getData(key: String): T? {
        return cache[key] as? T
    }

    fun saveData(key: String, value: Any) {
        cache[key] = value
    }

    fun removeData(key: String) {
        cache.remove(key)
    }

    fun clearCache(ignoreKey: List<String>?) {
        if (!ignoreKey.isNullOrEmpty()) {
            cache.keys.forEach { key ->
                if (ignoreKey.contains(key)) return@forEach
                cache.remove(key)

            }
        }

    }

    fun clearCacheWithKeys(keys: List<String>) {
        keys.forEach { key ->
            cache.remove(key)
        }
    }


    fun clear() {
        cache.clear()
    }
}