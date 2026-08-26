package com.example.ethiospot.data.pipeline

import com.example.ethiospot.data.model.SourceType
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class OsmImportService {
    private val json = Json { ignoreUnknownKeys = true }
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://overpass-api.de/api/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
    
    private val api = retrofit.create(OsmApiService::class.java)

    suspend fun fetchCandidates(): List<ImportCandidateRaw> {
        // Query for cafes and restaurants in Addis Ababa
        val query = """
            [out:json][timeout:25];
            (
              node["amenity"~"cafe|restaurant"](around:10000,9.0105,38.7612);
              way["amenity"~"cafe|restaurant"](around:10000,9.0105,38.7612);
            );
            out body;
            >;
            out skel qt;
        """.trimIndent()
        
        return try {
            val response = api.fetchBusinesses(query)
            response.elements.filter { it.tags != null }.map { element ->
                val tags = element.tags!!
                ImportCandidateRaw(
                    externalId = "osm_${element.type}_${element.id}",
                    name = tags["name"] ?: "Unknown Business",
                    category = if (tags["amenity"] == "cafe") "Cafés & Coffee" else "Restaurants",
                    subcategory = tags["amenity"],
                    phone = tags["phone"],
                    address = tags["addr:street"] ?: "Unknown Address",
                    city = tags["addr:city"] ?: "Addis Ababa",
                    region = tags["addr:region"] ?: "Addis Ababa",
                    subCity = tags["addr:suburb"],
                    lat = element.lat ?: 0.0,
                    lng = element.lon ?: 0.0,
                    website = tags["website"],
                    socialLinks = mapOfNotNull("telegram" to tags["contact:telegram"], "instagram" to tags["contact:instagram"]),
                    sourceName = "OpenStreetMap Ethiopia",
                    sourceType = SourceType.OPEN_DATA,
                    sourceUrl = "https://www.openstreetmap.org/${element.type}/${element.id}",
                    licenseNote = "ODbL 1.0 (Data © OpenStreetMap contributors)",
                    attribution = "Data © OpenStreetMap contributors under ODbL"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

fun <K, V> mapOfNotNull(vararg pairs: Pair<K, V?>): Map<K, V> {
    return pairs.filter { it.second != null }.associate { it.first to it.second!! }
}
