package com.example.ethiospot.data.pipeline

import com.example.ethiospot.data.model.SourceType

data class ConfidenceScoreResult(
    val score: Int,
    val grade: String,
    val breakdown: Map<String, Int>
)

object ConfidenceCalculator {

    /**
     * Computes a strict 0-100 confidence score based on data provenance, field completeness,
     * geo-validity, phone validation, and duplicate risk.
     */
    fun calculateConfidence(
        sourceType: SourceType,
        name: String,
        phone: String?,
        address: String,
        lat: Double,
        lng: Double,
        category: String,
        website: String?,
        hasHours: Boolean,
        isDuplicateRisk: Boolean,
        similarityScore: Double = 0.0
    ): ConfidenceScoreResult {
        val breakdown = mutableMapOf<String, Int>()

        // 1. Source Reliability (Max 25 pts)
        val sourceScore = when (sourceType) {
            SourceType.BUSINESS_OWNER -> 25
            SourceType.GOVERNMENT -> 25
            SourceType.OFFICIAL_API -> 23
            SourceType.LICENSED_DATASET -> 22
            SourceType.OPEN_DATA -> 20
            SourceType.PARTNER -> 20
            SourceType.MANUAL_RESEARCH -> 18
            SourceType.USER_SUBMISSION -> 10
        }
        breakdown["Source Reliability"] = sourceScore

        // 2. Geographic & Location Accuracy (Max 25 pts)
        var geoScore = 0
        if (lat != 0.0 && lng != 0.0 && DataNormalizationService.isWithinEthiopia(lat, lng)) {
            geoScore += 15
        }
        if (address.isNotBlank() && address.length > 5) {
            geoScore += 10
        }
        breakdown["Location Accuracy"] = geoScore

        // 3. Contact & Phone Validity (Max 20 pts)
        var contactScore = 0
        if (!phone.isNullOrBlank()) {
            val digits = phone.filter { it.isDigit() }
            if (phone.startsWith("+251") && digits.length == 12) {
                contactScore += 15 // Valid verified Ethiopian mobile/landline format
            } else if (digits.length in 9..12) {
                contactScore += 10
            } else {
                contactScore += 5
            }
        }
        if (!website.isNullOrBlank() && website.contains(".")) {
            contactScore += 5
        }
        breakdown["Contact Completeness"] = contactScore.coerceAtMost(20)

        // 4. Category & Profile Metadata Completeness (Max 15 pts)
        var profileScore = 0
        if (category.isNotBlank() && category != "Uncategorized") profileScore += 8
        if (hasHours) profileScore += 4
        if (name.length in 3..60) profileScore += 3
        breakdown["Profile Completeness"] = profileScore.coerceAtMost(15)

        // 5. Duplicate Risk Deduction (Max 15 pts base)
        var duplicateIntegrityScore = 15
        if (isDuplicateRisk) {
            val penalty = (similarityScore * 15).toInt().coerceIn(4, 15)
            duplicateIntegrityScore = (15 - penalty).coerceAtLeast(0)
        }
        breakdown["Duplicate Integrity"] = duplicateIntegrityScore

        val totalScore = (sourceScore + geoScore + contactScore.coerceAtMost(20) + profileScore.coerceAtMost(15) + duplicateIntegrityScore).coerceIn(0, 100)

        val grade = when {
            totalScore >= 90 -> "High Confidence (90–100)"
            totalScore >= 70 -> "Good (70–89)"
            totalScore >= 50 -> "Needs Review (50–69)"
            else -> "Manual Verification Required (<50)"
        }

        return ConfidenceScoreResult(
            score = totalScore,
            grade = grade,
            breakdown = breakdown
        )
    }
}
