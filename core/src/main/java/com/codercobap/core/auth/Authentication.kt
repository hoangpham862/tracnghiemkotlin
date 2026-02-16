package com.codercobap.core.auth

abstract class Authentication {
    abstract fun applyToParams(headerParams: MutableMap<String, String?>)
}