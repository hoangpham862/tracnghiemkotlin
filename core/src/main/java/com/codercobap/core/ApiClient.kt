package com.codercobap.core

import com.codercobap.core.auth.AuthNameConst
import com.codercobap.core.auth.Authentication
import com.codercobap.core.auth.HttpBasicAuth
import com.codercobap.core.auth.OAuth
import com.google.gson.Gson
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.Headers
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.Objects
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException

//
sealed class ApiResult<out T> {
    data class APISuccess<out T>(val data: T) : ApiResult<T>()
    data class APIError(val code: Int, val message: String, val errorBody: String? = null) :
        ApiResult<Nothing>()

    data class APIException(val throwable: Throwable) : ApiResult<Nothing>()
}

abstract class ApiClient(
    baseUrl: String, fingerprints: List<String>,
    useKeepAlive: Boolean = true,
    useDeviceInfoDefault: Boolean = true,
) : ApiClientCore() {
    init {
        this.baseUrl = baseUrl
        this.useKeepAlive = useKeepAlive
        this.authentication[AuthNameConst.OAUTH] = OAuth()
        this.authentication[AuthNameConst.basic] = HttpBasicAuth()

    }
}

abstract class ApiClientCore {

    private val defaultTimeout = 100000L;

    private val clientCache = mutableMapOf<String, OkHttpClient>()
    var useKeepAlive: Boolean = true

    internal var authentication = mutableMapOf<String, Authentication>()

    @PublishedApi
    internal var baseUrl: String = ""
    var allowedSHAFingerprints = mutableListOf<String>()
    abstract fun <T> validate(
        responseBody: String,
        statusCode: Int,
        type: java.lang.reflect.Type
    ): T?

    private val defaultHeaderMap = mutableMapOf<String, String>()
    private val defaultInterceptor = mutableListOf<Interceptor>()
    private val serviceApiMap = mapOf<String, String>(
        "trade" to "TE", "accounts" to "AC", "ekyc" to "EK", "sso" to "SO",
        "inquiry" to "IQ", "inq" to "IQ", "datafeed" to "DF", "newsmarket" to "NM",
        "notify" to "NT", "report" to "RP", "tran" to "TN", "chart" to "CT",
        "userdata" to "UD", "cos" to "CS"
    )

    suspend inline fun <reified T : Any> invokeAPI(
        path: String, method: String,
        queryParams: Iterable<QueryParam>,
        body: Objects,
        headerParams: MutableMap<String, String?>,
        formParams: Map<String, String?>,
        contentType: String,
        authName: List<String>,
        cancelRequestId: String?, baseUrlPath: String?, timeout: Long? = null
    ): ApiResult<T> {
        return try {
            updateParamsForAuth(authName, headerParams)
            // join path api
            val finalBaseUrl = baseUrlPath ?: baseUrl
            val fullPathUrl = joinUrlPath(listOf("", path))
            val urlBuilder = (finalBaseUrl + fullPathUrl).toHttpUrlOrNull()?.newBuilder()
                ?: throw IllegalArgumentException("Invalid URL: $finalBaseUrl$fullPathUrl")
            // add query param
            queryParams.forEach { param -> urlBuilder.addQueryParameter(param.name, param.value) }
            //
            val url = urlBuilder.build()
            // header param
            val headersBuilder = Headers.Builder()

            headerParams.forEach { (key, value) ->
                if (value != null) headersBuilder.add(
                    key,
                    value
                )
            }

            headersBuilder["Content-Type"] = contentType
            headersBuilder["Track-log-id"] = UUID.randomUUID().toString()
            headersBuilder["api_id"] = generateApiId(path)
            if (useKeepAlive) {
                headersBuilder["Connection"] = "Keep-Alive"
                headersBuilder["Keep-Alive"] = "timeout=5, max=1000"
            }
            //
            val mediaType = contentType.toMediaType()
            val requestBody = when (contentType) {
                "application/x-www-form-urlencoded" -> {
                    FormBody.Builder().apply {
                        formParams.forEach { (key, value) -> add(key, value ?: "") }
                    }.build()
                }

                "multipart/form-data" -> {
                    body as? RequestBody ?: "".toRequestBody(mediaType)
                }

                else -> {
                    serialize(body).toRequestBody(mediaType)
                }
            }
            val request = Request.Builder()
                .url(url)
                .headers(headersBuilder.build())
                .method(
                    method,
                    if (method == "GET" || method == "HEAD" || method == "DELETE") null else requestBody
                )
                .tag(cancelRequestId)
                .build()

            // 6. Get/Configure OkHttpClient
            val client = getOkHttpClient(finalBaseUrl, true, timeout)
            val response = client.newCall(request).executeAsync()

            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: ""
                try {
                    val type = object : com.google.gson.reflect.TypeToken<T>() {}.type
                    val data: T? = validate<T>(responseBody, response.code, type)
                    if (data != null) {
                        ApiResult.APISuccess<T>(data)
                    } else {
                        ApiResult.APIError(response.code, "Empty Data", responseBody)
                    }
                } catch (e: ApiException) {
                    ApiResult.APIException(
                        e
                    )

                }
            } else {
                val errorBody = response.body?.string()
                ApiResult.APIError(
                    code = response.code,
                    message = "HTTP Error: ${response.code}",
                    errorBody = errorBody
                )
            }
        } catch (e: IOException) {
            ApiResult.APIException(e)
        } catch (e: Exception) {
            ApiResult.APIException(e)
        } catch (e: Throwable) {
            ApiResult.APIException(e)
        }

    }

    fun serialize(obj: Any?): String {
        return if (obj == null) ""
        else Gson().toJson(obj)

    }

    @PublishedApi
    internal fun updateParamsForAuth(
        authNames: List<String>,
        headerParams: MutableMap<String, String?>
    ) {
        for (authName in authNames) {
            val auth: Authentication? = authentication[authName]
            auth?.applyToParams(headerParams)
        }
    }

    @PublishedApi
    internal fun getOkHttpClient(
        baseUrl: String,
        isSSLPinningEnabled: Boolean,
        timeout: Long?
    ): OkHttpClient {
        val finalTimeout: Long = timeout ?: defaultTimeout
        val key = "$baseUrl|$isSSLPinningEnabled|$finalTimeout"
        return clientCache.getOrPut(key) {
            OkHttpClient.Builder()
                .connectTimeout(finalTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(finalTimeout, TimeUnit.MILLISECONDS)
                .writeTimeout(finalTimeout, TimeUnit.MILLISECONDS)
                .apply {
                    if (isSSLPinningEnabled) {
                        // Add CertificatePinner if fingerprints are available
                    }
                }
                .build()
        }
    }

    @JvmName("updateBaseUrl")
    fun setBaseUrl(baseUrl: String) {
        this.baseUrl = baseUrl
    }
    //

    fun setAccessToken(accessToken: String) {
        authentication.forEach { (key, auth) ->
            if (auth is OAuth) {
                auth.accessToken = accessToken
            }
        }
    }

    //
    fun setBasicAuth(username: String, password: String) {
        authentication.forEach { (key, auth) ->
            if (auth is HttpBasicAuth) {
                auth.setUserNameAndPassword(username, password)
            }
        }
    }

    //


//     update param
//    private fun updateParamsForAuth(
//        authNames: List<String>,
//        headerParams: MutableMap<String, String?>
//    ) {
//        for (authName in authNames) {
//            val auth: Authentication? = authenTication[authName]
//            auth?.applyToParams(headerParams)
//        }
//    }

    //
    @PublishedApi
    internal
    fun joinUrlPath(parts: List<String?>): String {
        val path = parts.filter { !it.isNullOrBlank() }.joinToString("/") {
            it!!.trim('/').replace(
                Regex("^/+|/+$"), ""
            )
        }
        return path.takeIf { it.isNotEmpty() }?.let { "/$it" } ?: ""

    }

    //
    fun generateApiId(path: String): String {
        if (path.isEmpty()) return "UNKNOWN"

        val segments = path.split("?").first().split("/").filter { it.isNotEmpty() }
        if (segments.isEmpty()) return "ROOT"
        val service = segments.first().lowercase();
        val prefix = serviceApiMap[service] ?: service.take(2).uppercase()
        val validSegment =
            segments.filter { s -> !s.any { it.isDigit() } && !s.startsWith("{") }.toMutableList()
        if (validSegment.isNotEmpty() && validSegment.first()
                .lowercase() == service
        ) validSegment.removeAt(0)

        val action = if (validSegment.size >= 2) {
            validSegment[validSegment.size - 2] + validSegment.last()
                .replaceFirstChar { it.uppercase() }
        } else if (validSegment.isNotEmpty()) {
            validSegment.last()
        } else "ACTION"
        var actionCode = action.take(2)
        var foundUpperCase = false

        var i = 2
        while (i < action.length) {
            if (action[i].isUpperCase()) {
                foundUpperCase = true
                actionCode += action[i]
                if (i + 1 < action.length) {
                    actionCode += action[i + 1]
                    i++
                }
            }
            i++
        }
        if (!foundUpperCase && action.length > 2) actionCode += action.last()
        return "${prefix}_$actionCode"

    }
}

suspend fun Call.executeAsync(): Response = suspendCancellableCoroutine { continuation ->
    // cancel request khi mà đóng job hoặc thoát màn hình
    continuation.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            continuation.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            continuation.resume(response) { cause, _, _ ->
                response.close()
            }
        }
    })
}

data class QueryParam(val name: String, val value: String)