package com.example.ethiospot.data.pipeline

import com.example.ethiospot.data.model.Business
import kotlin.math.*

data class DuplicateMatchResult(
    val isDuplicate: Boolean,
    val existingBusinessId: String? = null,
    val existingBusinessName: String? = null,
    val similarityScore: Double = 0.0,
    val matchReasons: List<String> = emptyList()
)

object DeduplicationEngine {

    /**
     * Checks if a candidate business possibly duplicates an existing business in the database.
     */
    fun findPotentialDuplicate(
        candidateName: String,
        candidatePhone: String?,
        candidateWebsite: String?,
        candidateLat: Double,
        candidateLng: Double,
        candidateCity: String,
        existingBusinesses: List<Business>
    ): DuplicateMatchResult {
        val normCandidateName = candidateName.lowercase().trim()
        val candidateDigits = candidatePhone?.filter { it.isDigit() }?.takeLast(9)

        var bestMatchScore = 0.0
        var bestMatchBiz: Business? = null
        val bestReasons = mutableListOf<String>()

        for (biz in existingBusinesses) {
            val reasons = mutableListOf<String>()
            var score = 0.0

            // 1. Phone matching (Strong indicator)
            val bizDigits = biz.phone.filter { it.isDigit() }.takeLast(9)
            if (!candidateDigits.isNullOrBlank() && bizDigits.isNotBlank() && candidateDigits == bizDigits) {
                score += 0.50
                reasons.add("Exact phone number match ($candidatePhone)")
            }

            // 2. Name similarity
            val nameSim = calculateNameSimilarity(normCandidateName, biz.name.lowercase().trim())
            if (nameSim >= 0.85) {
                score += (nameSim * 0.40)
                reasons.add("High name similarity (${(nameSim * 100).toInt()}%)")
            } else if (nameSim >= 0.65) {
                score += (nameSim * 0.25)
                reasons.add("Moderate name similarity (${(nameSim * 100).toInt()}%)")
            }

            // 3. Geographic proximity
            if (candidateLat != 0.0 && candidateLng != 0.0 && biz.lat != 0.0 && biz.lng != 0.0) {
                val distMeters = calculateDistanceMeters(candidateLat, candidateLng, biz.lat, biz.lng)
                if (distMeters < 150) {
                    score += 0.25
                    reasons.add("Close geographic proximity (${distMeters.toInt()}m apart)")
                } else if (distMeters < 500 && nameSim > 0.6) {
                    score += 0.15
                    reasons.add("Nearby location (${distMeters.toInt()}m)")
                }
            }

            // 4. Website match
            if (!candidateWebsite.isNullOrBlank() && biz.website.isNotBlank()) {
                val candDomain = extractDomain(candidateWebsite)
                val bizDomain = extractDomain(biz.website)
                if (candDomain.isNotBlank() && candDomain == bizDomain) {
                    score += 0.35
                    reasons.add("Identical website domain ($candDomain)")
                }
            }

            val finalScore = score.coerceAtMost(1.0)
            if (finalScore > bestMatchScore) {
                bestMatchScore = finalScore
                bestMatchBiz = biz
                bestReasons.clear()
                bestReasons.addAll(reasons)
            }
        }

        val isPossibleDuplicate = bestMatchScore >= 0.60
        return DuplicateMatchResult(
            isDuplicate = isPossibleDuplicate,
            existingBusinessId = if (isPossibleDuplicate) bestMatchBiz?.id else null,
            existingBusinessName = if (isPossibleDuplicate) bestMatchBiz?.name else null,
            similarityScore = bestMatchScore,
            matchReasons = if (isPossibleDuplicate) bestReasons else emptyList()
        )
    }

    private fun extractDomain(url: String): String {
        return url.replace("https://", "")
            .replace("http://", "")
            .replace("www.", "")
            .split("/").firstOrNull()?.trim() ?: ""
    }

    /**
     * Calculates Jaccard token similarity combined with Levenshtein ratio.
     */
    fun calculateNameSimilarity(s1: String, s2: String): Double {
        if (s1 == s2) return 1.0
        val clean1 = s1.replace("[^a-zA-Z0-9 ]".toRegex(), "").trim()
        val clean2 = s2.replace("[^a-zA-Z0-9 ]".toRegex(), "").trim()
        if (clean1.isEmpty() || clean2.isEmpty()) return 0.0

        val tokens1 = clean1.split(" ").filter { it.isNotBlank() }.toSet()
        val tokens2 = clean2.split(" ").filter { it.isNotBlank() }.toSet()

        val intersection = tokens1.intersect(tokens2).size.toDouble()
        val union = tokens1.union(tokens2).size.toDouble()
        val jaccard = if (union > 0) intersection / union else 0.0

        val levRatio = 1.0 - (levenshteinDistance(clean1, clean2).toDouble() / max(clean1.length, clean2.length))

        return (jaccard * 0.6) + (levRatio.coerceAtLeast(0.0) * 0.4)
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s1.length][s2.length]
    }

    /**
     * Haversine formula to calculate distance in meters between two lat/lng pairs.
     */
    fun calculateDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0 // Earth radius in meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
