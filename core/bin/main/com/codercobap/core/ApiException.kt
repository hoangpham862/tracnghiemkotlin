package com.codercobap.core

import java.io.IOException

class ApiException(
    val errorCode: String,
    val errorMessage: String,
    val data: Any? = null,
    val statusCode: Int = 0
) : IOException(errorMessage)
