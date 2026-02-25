package com.codercobap.core

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("s", alternate = ["statusCode"])
    val status: String?,
    @SerializedName("ec", alternate = ["errorCode"])
    val errorCode: String?,
    @SerializedName("em", alternate = ["message"])
    val message: String?,
    @SerializedName("d", alternate = ["data"])
    val data: T?,
    val requestId: String? = null
)
