package com.codercobap.core.auth

class OAuth : Authentication() {
    var accessToken: String? = null

    override fun applyToParams(headerParams: MutableMap<String, String?>) {
        if (accessToken != null) {
            headerParams["Authorization"] = "Bearer $accessToken"
        }

    }
}