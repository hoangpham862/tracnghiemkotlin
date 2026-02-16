package com.codercobap.core

import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Retrofit
import java.io.File
import javax.inject.Inject
import com.codercobap.core.auth.Authentication
import java.util.Objects

//
sealed class ApiResult<out T>{
    data class Success<out T>(val data: T): ApiResult<T>()
    data class Error(val exception: Exception): ApiResult<Nothing>()
    data class Exception(val throwable: Throwable): ApiResult<Nothing>()
}

abstract class ApiClient {
}

private abstract class ApiClientCore @Inject constructor(
    private val cacheDir: File
){
    time = 10;
     val  _timeout = 100000;
     var retrofitClients = mutableMapOf<String, Retrofit>()
     private var _networkCache: Cache? = null
      val networkCache: Cache?
         get() {
             return this._networkCache ?: Cache(File(cacheDir, "http_cache"), 10*1024*1024).also {
                 this._networkCache = it
             }
         }

     private var authenTication = mutableMapOf<String, Authentication>()
     private var baseUrl: String = ""
         get() {return this.baseUrl}
    var allowedSHAFingerprints = mutableListOf<String>()
    abstract fun <T> validate(response: Response): T?
    private val defaultHeaderMap = mutableMapOf<String, String>()
    private val defaultIntercaptor = mutableListOf<Interceptor>()
    suspend fun invokeAAPI (
        path: String, method: String,
        queryParams: Iterable<QueryParam>
        body: Objects
    ): Response {
        TODO("Not yet implemented")
    }









}
data class QueryParam(val name:String, val value: String)