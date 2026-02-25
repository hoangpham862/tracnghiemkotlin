package com.codercobap.data.base

import com.codercobap.core.ApiClient
import com.codercobap.core.ApiException
import com.codercobap.core.ApiResponse
import org.jetbrains.kotlin.com.google.gson.Gson
import org.jetbrains.kotlin.com.google.gson.reflect.TypeToken

class DefaultApiClient(
    baseUrl: String,
    fingerprints: List<String>,
    useKeepAlive: Boolean = true,
    useDeviceInfoDefault: Boolean = true
) : ApiClient(baseUrl, fingerprints, useKeepAlive, useDeviceInfoDefault) {
    override fun <T> validate(
        responseBody: String,
        statusCode: Int,
        type: java.lang.reflect.Type
    ): T? {
        val gson = Gson()
        // Sử dụng type được truyền từ invokeAPI (đã bao gồm đầy đủ generic info)
        val apiResponse = gson.fromJson<ApiResponse<T>>(
            responseBody,
            TypeToken.getParameterized(ApiResponse::class.java, type).type
        ) ?: return null

        val s = apiResponse.status?.uppercase()
        val ec = apiResponse.errorCode
        var em = apiResponse.message
        val data = apiResponse.data

        if (s != null && s.isNotEmpty()) {
            if (s == "OK" || s == "SUCCESS" || s == "1" || s == "0") {
                return data
            } else {
                if (em.isNullOrEmpty()) em = ec ?: "Unknown Error"
                throw ApiException(
                    errorCode = ec ?: "?",
                    errorMessage = em,
                    data = data,
                    statusCode = statusCode
                )
            }
        }
        return data
    }


}