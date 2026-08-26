package com.example.ethiospot.data.supabase

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Data structures for Supabase Auth and User sessions.
 */
data class SupabaseUser(
    val id: String,
    val email: String?,
    val phone: String? = null,
    val role: String? = null,
    val userMetadata: Map<String, Any?> = emptyMap(),
    val appMetadata: Map<String, Any?> = emptyMap(),
    val createdAt: String? = null
)

data class SupabaseSession(
    val accessToken: String,
    val tokenType: String = "bearer",
    val expiresIn: Long = 3600,
    val refreshToken: String? = null,
    val user: SupabaseUser
)

sealed class SupabaseResult<out T> {
    data class Success<T>(val data: T) : SupabaseResult<T>()
    data class Error(val message: String, val statusCode: Int? = null) : SupabaseResult<Nothing>()
}

/**
 * Supabase Authentication Service (SignUp, SignIn, OTP, SignOut, Refresh).
 */
class SupabaseAuthService(private val config: SupabaseConfig) {

    private var currentSession: SupabaseSession? = null

    val currentAccessToken: String?
        get() = currentSession?.accessToken

    val currentUser: SupabaseUser?
        get() = currentSession?.user

    /**
     * Sign Up with Email and Password.
     */
    suspend fun signUpWithEmail(email: String, password: String, data: Map<String, Any> = emptyMap()): SupabaseResult<SupabaseSession> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("signup")
            val payload = JSONObject().apply {
                put("email", email)
                put("password", password)
                if (data.isNotEmpty()) {
                    put("data", JSONObject(data))
                }
            }

            val response = executeHttpRequest("POST", endpoint, payload.toString(), null)
            parseAuthResponse(response)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "SignUp failed", e)
            SupabaseResult.Error(e.message ?: "Sign up failed")
        }
    }

    /**
     * Sign In with Email and Password.
     */
    suspend fun signInWithPassword(email: String, password: String): SupabaseResult<SupabaseSession> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("token?grant_type=password")
            val payload = JSONObject().apply {
                put("email", email)
                put("password", password)
            }

            val response = executeHttpRequest("POST", endpoint, payload.toString(), null)
            parseAuthResponse(response)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "SignIn failed", e)
            SupabaseResult.Error(e.message ?: "Sign in failed")
        }
    }

    /**
     * Sign In / Sign Up with Phone SMS OTP (for Ethiopian Mobile numbers).
     */
    suspend fun signInWithOtp(phone: String): SupabaseResult<Boolean> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("otp")
            val payload = JSONObject().apply {
                put("phone", phone)
            }
            val response = executeHttpRequest("POST", endpoint, payload.toString(), null)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(true)
            } else {
                SupabaseResult.Error(response.body ?: "Failed to send OTP", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "OTP request failed", e)
            SupabaseResult.Error(e.message ?: "Failed to send OTP")
        }
    }

    /**
     * Send Password Reset Email.
     */
    suspend fun resetPasswordForEmail(email: String): SupabaseResult<Boolean> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("recover")
            val payload = JSONObject().apply {
                put("email", email)
            }
            val response = executeHttpRequest("POST", endpoint, payload.toString(), null)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(true)
            } else {
                SupabaseResult.Error(response.body ?: "Failed to send reset email", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Reset password request failed", e)
            SupabaseResult.Error(e.message ?: "Failed to send reset email")
        }
    }

    /**
     * Update current user's password.
     */
    suspend fun updateUserPassword(newPassword: String): SupabaseResult<Boolean> = withContext(Dispatchers.IO) {
        val token = currentAccessToken
            ?: return@withContext SupabaseResult.Error("User not signed in")
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("user")
            val payload = JSONObject().apply {
                put("password", newPassword)
            }
            val response = executeHttpRequest("PUT", endpoint, payload.toString(), token)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(true)
            } else {
                SupabaseResult.Error(response.body ?: "Failed to update password", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Update password failed", e)
            SupabaseResult.Error(e.message ?: "Failed to update password")
        }
    }

    /**
     * Verify Phone SMS OTP.
     */
    suspend fun verifyOtp(phone: String, token: String, type: String = "sms"): SupabaseResult<SupabaseSession> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getAuthUrl("verify")
            val payload = JSONObject().apply {
                put("phone", phone)
                put("token", token)
                put("type", type)
            }
            val response = executeHttpRequest("POST", endpoint, payload.toString(), null)
            parseAuthResponse(response)
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Verify OTP failed", e)
            SupabaseResult.Error(e.message ?: "Failed to verify OTP")
        }
    }

    /**
     * Sign Out current user and clear local session.
     */
    suspend fun signOut(): SupabaseResult<Unit> = withContext(Dispatchers.IO) {
        val token = currentAccessToken
        currentSession = null
        if (token != null && config.isConfigured) {
            try {
                val endpoint = config.getAuthUrl("logout")
                executeHttpRequest("POST", endpoint, null, token)
            } catch (e: Exception) {
                Log.w("SupabaseAuth", "SignOut remote notification error", e)
            }
        }
        SupabaseResult.Success(Unit)
    }

    private fun parseAuthResponse(response: HttpResponse): SupabaseResult<SupabaseSession> {
        if (response.statusCode !in 200..299 || response.body.isNullOrBlank()) {
            return SupabaseResult.Error(response.body ?: "Authentication error", response.statusCode)
        }

        return try {
            val json = JSONObject(response.body)
            val accessToken = json.optString("access_token")
            val tokenType = json.optString("token_type", "bearer")
            val expiresIn = json.optLong("expires_in", 3600)
            val refreshToken = json.optString("refresh_token").ifBlank { null }

            val userObj = json.optJSONObject("user") ?: json
            val user = SupabaseUser(
                id = userObj.optString("id"),
                email = userObj.optString("email").ifBlank { null },
                phone = userObj.optString("phone").ifBlank { null },
                role = userObj.optString("role").ifBlank { null },
                createdAt = userObj.optString("created_at").ifBlank { null }
            )

            val session = SupabaseSession(
                accessToken = accessToken,
                tokenType = tokenType,
                expiresIn = expiresIn,
                refreshToken = refreshToken,
                user = user
            )
            this.currentSession = session
            SupabaseResult.Success(session)
        } catch (e: Exception) {
            SupabaseResult.Error("Failed to parse auth payload: ${e.message}")
        }
    }
}

/**
 * Supabase PostgREST Database Service for Table CRUD operations.
 */
class SupabaseDatabaseService(
    private val config: SupabaseConfig,
    private val authService: SupabaseAuthService
) {

    /**
     * Query records from a table with PostgREST query parameters (e.g., select=*, category=eq.Restaurants).
     */
    suspend fun fromTable(
        table: String,
        select: String = "*",
        filterParams: Map<String, String> = emptyMap(),
        order: String? = null,
        limit: Int? = null,
        offset: Int? = null
    ): SupabaseResult<JSONArray> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val queryBuilder = StringBuilder("select=${URLEncoder.encode(select, "UTF-8")}")
            filterParams.forEach { (k, v) ->
                queryBuilder.append("&${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}")
            }
            if (!order.isNullOrBlank()) {
                queryBuilder.append("&order=${URLEncoder.encode(order, "UTF-8")}")
            }
            if (limit != null) {
                queryBuilder.append("&limit=$limit")
            }
            if (offset != null) {
                queryBuilder.append("&offset=$offset")
            }

            val endpoint = "${config.getRestUrl(table)}?$queryBuilder"
            val response = executeHttpRequest("GET", endpoint, null, authService.currentAccessToken)

            if (response.statusCode in 200..299 && response.body != null) {
                val jsonArray = if (response.body.trim().startsWith("[")) {
                    JSONArray(response.body)
                } else {
                    JSONArray().put(JSONObject(response.body))
                }
                SupabaseResult.Success(jsonArray)
            } else {
                SupabaseResult.Error(response.body ?: "Database query failed", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseDb", "Select query failed on $table", e)
            SupabaseResult.Error(e.message ?: "Database query error")
        }
    }

    /**
     * Insert a JSON object or array of objects into a table.
     */
    suspend fun insert(table: String, payload: Any): SupabaseResult<String> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = config.getRestUrl(table)
            val jsonString = when (payload) {
                is JSONObject -> payload.toString()
                is JSONArray -> payload.toString()
                is String -> payload
                else -> JSONObject(payload as? Map<*, *> ?: emptyMap<String, Any>()).toString()
            }

            val response = executeHttpRequest("POST", endpoint, jsonString, authService.currentAccessToken)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(response.body ?: "OK")
            } else {
                SupabaseResult.Error(response.body ?: "Insert failed", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseDb", "Insert failed on $table", e)
            SupabaseResult.Error(e.message ?: "Insert failed")
        }
    }

    /**
     * Update records in a table matching filter criteria.
     */
    suspend fun update(
        table: String,
        matchColumn: String,
        matchValue: String,
        payload: JSONObject
    ): SupabaseResult<String> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = "${config.getRestUrl(table)}?$matchColumn=eq.${URLEncoder.encode(matchValue, "UTF-8")}"
            val response = executeHttpRequest("PATCH", endpoint, payload.toString(), authService.currentAccessToken)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(response.body ?: "OK")
            } else {
                SupabaseResult.Error(response.body ?: "Update failed", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseDb", "Update failed on $table", e)
            SupabaseResult.Error(e.message ?: "Update failed")
        }
    }

    /**
     * Delete records from a table matching filter criteria.
     */
    suspend fun delete(
        table: String,
        matchColumn: String,
        matchValue: String
    ): SupabaseResult<Boolean> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        try {
            val endpoint = "${config.getRestUrl(table)}?$matchColumn=eq.${URLEncoder.encode(matchValue, "UTF-8")}"
            val response = executeHttpRequest("DELETE", endpoint, null, authService.currentAccessToken)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(true)
            } else {
                SupabaseResult.Error(response.body ?: "Delete failed", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseDb", "Delete failed on $table", e)
            SupabaseResult.Error(e.message ?: "Delete failed")
        }
    }
}

/**
 * Supabase Storage Service for uploading, downloading, and deleting files (logos, photos, documents).
 */
class SupabaseStorageService(
    private val config: SupabaseConfig,
    private val authService: SupabaseAuthService
) {
    /**
     * Upload binary image / document bytes to a Supabase bucket.
     * @param bucket Name of bucket (e.g. "business-media")
     * @param path Storage path (e.g. "logos/tomoca.png")
     * @param data Raw byte array
     * @param mimeType MIME type (e.g. "image/jpeg", "image/png", "image/webp")
     */
    suspend fun uploadFile(
        bucket: String,
        path: String,
        data: ByteArray,
        mimeType: String = "image/jpeg"
    ): SupabaseResult<String> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        // File validation
        if (data.size > 5 * 1024 * 1024) {
            return@withContext SupabaseResult.Error("File exceeds maximum allowed size of 5MB.")
        }
        val cleanPath = path.trimStart('/')
        val baseUrl = config.supabaseUrl.trimEnd('/')
        val endpoint = "$baseUrl/storage/v1/object/$bucket/$cleanPath"

        try {
            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 20000
                doInput = true
                doOutput = true

                val token = authService.currentAccessToken ?: config.supabasePublishableKey
                setRequestProperty("apikey", config.supabasePublishableKey)
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", mimeType)
                setRequestProperty("x-upsert", "true")

                outputStream.use { os ->
                    os.write(data)
                    os.flush()
                }
            }

            val statusCode = conn.responseCode
            val inputStream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
            val responseBody = inputStream?.let { stream ->
                BufferedReader(InputStreamReader(stream, "UTF-8")).use { it.readText() }
            }
            conn.disconnect()

            if (statusCode in 200..299) {
                val publicUrl = config.getStorageUrl(bucket, cleanPath)
                SupabaseResult.Success(publicUrl)
            } else {
                SupabaseResult.Error(responseBody ?: "Storage upload failed", statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseStorage", "Upload failed for $bucket/$cleanPath", e)
            SupabaseResult.Error(e.message ?: "Storage upload error")
        }
    }

    /**
     * Delete a file from Supabase storage bucket.
     */
    suspend fun deleteFile(bucket: String, path: String): SupabaseResult<Boolean> = withContext(Dispatchers.IO) {
        if (!config.isConfigured) {
            return@withContext SupabaseResult.Error("Supabase credentials are not configured in environment.")
        }
        val cleanPath = path.trimStart('/')
        val baseUrl = config.supabaseUrl.trimEnd('/')
        val endpoint = "$baseUrl/storage/v1/object/$bucket/$cleanPath"

        try {
            val response = executeHttpRequest("DELETE", endpoint, null, authService.currentAccessToken)
            if (response.statusCode in 200..299) {
                SupabaseResult.Success(true)
            } else {
                SupabaseResult.Error(response.body ?: "Delete file failed", response.statusCode)
            }
        } catch (e: Exception) {
            Log.e("SupabaseStorage", "Delete failed for $bucket/$cleanPath", e)
            SupabaseResult.Error(e.message ?: "Delete file error")
        }
    }

    /**
     * Get Public URL for an asset.
     */
    fun getPublicUrl(bucket: String, path: String): String {
        return config.getStorageUrl(bucket, path)
    }
}

/**
 * Main Supabase Client entry point for the application.
 */
object SupabaseClient {

    val config = SupabaseConfig

    val auth: SupabaseAuthService = SupabaseAuthService(config)

    val database: SupabaseDatabaseService = SupabaseDatabaseService(config, auth)

    val storage: SupabaseStorageService = SupabaseStorageService(config, auth)

    val isConfigured: Boolean
        get() = config.isConfigured
}

// Internal HTTP execution helper
private data class HttpResponse(val statusCode: Int, val body: String?)

private fun executeHttpRequest(
    method: String,
    urlStr: String,
    body: String?,
    userToken: String?
): HttpResponse {
    val url = URL(urlStr)
    val conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = 15000
        readTimeout = 15000
        doInput = true

        val headers = SupabaseConfig.getStandardHeaders(userToken)
        headers.forEach { (k, v) -> setRequestProperty(k, v) }

        if (!body.isNullOrBlank() && (method == "POST" || method == "PUT" || method == "PATCH")) {
            doOutput = true
            OutputStreamWriter(outputStream, "UTF-8").use { writer ->
                writer.write(body)
                writer.flush()
            }
        }
    }

    val statusCode = conn.responseCode
    val inputStream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
    val responseBody = inputStream?.let { stream ->
        BufferedReader(InputStreamReader(stream, "UTF-8")).use { reader ->
            reader.readText()
        }
    }
    conn.disconnect()
    return HttpResponse(statusCode, responseBody)
}
