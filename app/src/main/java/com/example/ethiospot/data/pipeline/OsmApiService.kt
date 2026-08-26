package com.example.ethiospot.data.pipeline

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

@Serializable
data class OsmResponse(val elements: List<OsmElement>)

@Serializable
data class OsmElement(
    val type: String,
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val tags: Map<String, String>? = null
)

interface OsmApiService {
    @GET("interpreter")
    suspend fun fetchBusinesses(@Query("data") query: String): OsmResponse
}
