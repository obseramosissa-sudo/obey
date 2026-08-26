package com.example.ethiospot.data.supabase

import com.example.ethiospot.BuildConfig

/**
 * Supabase Client Configuration for EthioSpot.
 * Reads credentials securely from BuildConfig (populated from .env / .env.example / Secrets).
 */
object SupabaseConfig {

    /**
     * Base Supabase Project URL (e.g. https://your-project.supabase.co)
     */
    val supabaseUrl: String = BuildConfig.SUPABASE_URL

    /**
     * Supabase Publishable / Anon API Key (used for client requests and RLS policies)
     */
    val supabasePublishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    /**
     * Supabase Project ID identifier
     */
    val supabaseProjectId: String = BuildConfig.SUPABASE_PROJECT_ID

    /**
     * Checks if Supabase credentials are validly supplied.
     */
    val isConfigured: Boolean
        get() = supabaseUrl.isNotBlank() && supabasePublishableKey.isNotBlank()

    /**
     * Construct REST API endpoint for a database table.
     */
    fun getRestUrl(table: String): String {
        val baseUrl = supabaseUrl.trimEnd('/')
        return "$baseUrl/rest/v1/$table"
    }

    /**
     * Construct Auth API endpoint.
     */
    fun getAuthUrl(endpoint: String): String {
        val baseUrl = supabaseUrl.trimEnd('/')
        val path = endpoint.trimStart('/')
        return "$baseUrl/auth/v1/$path"
    }

    /**
     * Construct Storage API public download URL.
     */
    fun getStorageUrl(bucket: String, path: String): String {
        val baseUrl = supabaseUrl.trimEnd('/')
        val cleanPath = path.trimStart('/')
        return "$baseUrl/storage/v1/object/public/$bucket/$cleanPath"
    }

    /**
     * Generate standard HTTP headers for Supabase API requests.
     */
    fun getStandardHeaders(userAccessToken: String? = null): Map<String, String> {
        val bearerToken = if (!userAccessToken.isNullOrBlank()) userAccessToken else supabasePublishableKey
        return mapOf(
            "apikey" to supabasePublishableKey,
            "Authorization" to "Bearer $bearerToken",
            "Content-Type" to "application/json",
            "Accept" to "application/json",
            "Prefer" to "return=representation"
        )
    }
}
