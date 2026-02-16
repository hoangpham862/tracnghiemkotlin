package com.codercobap.core.auth

import java.util.Base64

class HttpBasicAuth: Authentication() {
    var username: String? = null
    var password: String? = null

    override fun applyToParams(headerParams: MutableMap<String, String?>) {
        val str = "${this.username?:""}:${this.password?:""}"
        headerParams["Authorization"] = "Basic ${Base64.getEncoder().encodeToString(str.toByteArray(Charsets.UTF_8))}"
    }

    fun setUserNameAndPassword(username: String, password: String) {
        this.username = username
        this.password = password
    }

}