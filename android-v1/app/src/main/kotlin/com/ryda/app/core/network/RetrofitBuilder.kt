package com.ryda.app.core.network

import com.ryda.app.BuildConfig
import com.ryda.app.core.auth.TokenDataStore
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitBuilder {

    private const val BASE_URL_EMULATOR = "http://10.0.2.2:8000/api/v1/"
    private const val BASE_URL_DEVICE   = "http://127.0.0.1:8000/api/v1/"

    fun validateProductionUrl(urlStr: String): String {
        val trimmed = urlStr.trim()
        if (trimmed.isBlank()) {
            throw IllegalStateException("Production API base URL is blank.")
        }
        val uri = try {
            java.net.URI(trimmed)
        } catch (e: Exception) {
            throw IllegalStateException("Malformed Production URL '$trimmed': ${e.message}", e)
        }

        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        val port = uri.port
        val userInfo = uri.userInfo
        val path = uri.path ?: ""

        if (scheme != "https") {
            throw IllegalStateException("Production URL must use HTTPS scheme, got '$scheme'")
        }
        if (host != "api.ryda.bhushanparab.com") {
            throw IllegalStateException("Invalid Production hostname '$host'. Expected exactly 'api.ryda.bhushanparab.com'")
        }
        if (port != -1 && port != 443) {
            throw IllegalStateException("Invalid Production port '$port'. Expected standard HTTPS port 443.")
        }
        if (!userInfo.isNullOrBlank()) {
            throw IllegalStateException("Production URL cannot contain user information.")
        }
        if (!path.startsWith("/api/v1")) {
            throw IllegalStateException("Production URL path must start with '/api/v1/'. Got '$path'")
        }
        return trimmed
    }

    fun validateProductionWebSocketOrigin(originStr: String): String {
        val trimmed = originStr.trim()
        if (trimmed.isBlank()) {
            throw IllegalStateException("Production WebSocket origin is blank.")
        }
        val uri = try {
            java.net.URI(trimmed)
        } catch (e: Exception) {
            throw IllegalStateException("Malformed Production WebSocket origin '$trimmed': ${e.message}", e)
        }

        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        val port = uri.port

        if (scheme != "https" && scheme != "wss") {
            throw IllegalStateException("Production WebSocket origin must use HTTPS/WSS scheme, got '$scheme'")
        }
        if (host != "api.ryda.bhushanparab.com") {
            throw IllegalStateException("Invalid Production WebSocket hostname '$host'. Expected exactly 'api.ryda.bhushanparab.com'")
        }
        if (port != -1 && port != 443) {
            throw IllegalStateException("Invalid Production WebSocket port '$port'. Expected standard HTTPS/WSS port 443.")
        }
        return "wss://api.ryda.bhushanparab.com"
    }

    /**
     * Obtains the API base URL depending on the build environment:
     * - Production (Release builds): Fail-closed. Validates BuildConfig.PROD_BASE_URL.
     * - Development (Debug builds): Auto-detects emulator (10.0.2.2) vs physical device via ADB reverse (127.0.0.1).
     */
    private val BASE_URL: String get() {
        if (BuildConfig.IS_PRODUCTION) {
            return validateProductionUrl(BuildConfig.PROD_BASE_URL)
        }
        return try {
            val isEmulator = android.os.Build.FINGERPRINT.startsWith("generic")
                || android.os.Build.FINGERPRINT.startsWith("unknown")
                || android.os.Build.MODEL.contains("google_sdk")
                || android.os.Build.MODEL.contains("Emulator")
                || android.os.Build.MODEL.contains("Android SDK built for x86")
                || android.os.Build.MANUFACTURER.contains("Genymotion")
                || (android.os.Build.BRAND.startsWith("generic") && android.os.Build.DEVICE.startsWith("generic"))
                || "google_sdk" == android.os.Build.PRODUCT
                || (java.net.NetworkInterface.getNetworkInterfaces()?.toList() ?: emptyList()).any { iface ->
                    iface.inetAddresses.toList().any { addr -> addr.hostAddress?.startsWith("10.0.2.") == true }
                }
            if (isEmulator) BASE_URL_EMULATOR else BASE_URL_DEVICE
        } catch (e: Exception) {
            BASE_URL_DEVICE
        }
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun getServerOrigin(): String {
        val url = BASE_URL
        if (BuildConfig.IS_PRODUCTION) {
            validateProductionUrl(url)
            return "https://api.ryda.bhushanparab.com"
        }
        return try {
            val uri = java.net.URI(url)
            val scheme = uri.scheme ?: "http"
            val host = uri.host ?: "127.0.0.1"
            val port = if (uri.port != -1) ":${uri.port}" else ""
            "$scheme://$host$port"
        } catch (_: Exception) {
            "http://127.0.0.1:8000"
        }
    }

    fun resolveMediaUrl(path: String?): String {
        if (path.isNullOrBlank()) return ""
        if (path.startsWith("http://") || path.startsWith("https://") || path.startsWith("content://") || path.startsWith("file://")) {
            return path
        }
        val origin = getServerOrigin()
        return if (path.startsWith("/")) {
            "$origin$path"
        } else {
            "$origin/$path"
        }
    }

    @Volatile private var instance: RydaApiService? = null

    fun getService(tokenDataStore: TokenDataStore): RydaApiService =
        instance ?: synchronized(this) {
            instance ?: build(tokenDataStore).also { instance = it }
        }

    private fun build(tokenDataStore: TokenDataStore): RydaApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.IS_PRODUCTION) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenDataStore))
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RydaApiService::class.java)
    }
}
