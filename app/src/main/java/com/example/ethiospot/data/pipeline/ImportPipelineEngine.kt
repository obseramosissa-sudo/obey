package com.example.ethiospot.data.pipeline

import com.example.ethiospot.R
import com.example.ethiospot.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object ImportPipelineEngine {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    private val _importJobs = MutableStateFlow<List<ImportJob>>(listOf(
        ImportJob(
            id = "job_osm_001",
            sourceName = "OpenStreetMap Ethiopia",
            sourceType = SourceType.OPEN_DATA,
            connectorId = "osm_ethiopia",
            status = ImportJobStatus.COMPLETED,
            totalDiscovered = 4,
            acceptedCount = 2,
            rejectedCount = 0,
            duplicatedCount = 1,
            needsReviewCount = 2,
            startedAt = "2026-08-20 10:15",
            completedAt = "2026-08-20 10:16",
            licenseAttribution = "Data © OpenStreetMap contributors under ODbL 1.0",
            estimatedApiCost = "$0.00 / Free Open Data"
        ),
        ImportJob(
            id = "job_gov_002",
            sourceName = "Ethiopian Public & Tourism Registry",
            sourceType = SourceType.GOVERNMENT,
            connectorId = "ethiopia_public_registry",
            status = ImportJobStatus.COMPLETED,
            totalDiscovered = 2,
            acceptedCount = 1,
            rejectedCount = 0,
            duplicatedCount = 0,
            needsReviewCount = 1,
            startedAt = "2026-08-21 08:30",
            completedAt = "2026-08-21 08:31",
            licenseAttribution = "Source: Ethiopian Public Directory & Tourism Registry",
            estimatedApiCost = "$0.00 / Public Domain"
        )
    ))
    val importJobs: StateFlow<List<ImportJob>> = _importJobs.asStateFlow()

    private val _importedRecords = MutableStateFlow<List<ImportedRecord>>(listOf(
        ImportedRecord(
            id = "rec_001",
            jobId = "job_osm_001",
            rawName = "Bole Medhanialem Pastry & Café",
            normalizedName = "Bole Medhanialem Pastry & Café",
            rawPhone = "0911452390",
            normalizedPhone = "+251911452390",
            category = "Cafés & Coffee",
            subcategory = "Bakery & Café",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            address = "Cameroon St, opposite Medhanialem Church",
            lat = 8.9984,
            lng = 38.7865,
            website = "https://bolemedhanialempastry.et",
            socialLinks = mapOf("telegram" to "@bolepastry", "instagram" to "@bolepastry_addis"),
            source = BusinessSource(
                id = "src_001",
                sourceName = "OpenStreetMap Ethiopia",
                sourceType = SourceType.OPEN_DATA,
                sourceUrl = "https://www.openstreetmap.org/node/94829101",
                externalId = "osm_node_94829101",
                importedAt = "2026-08-20 10:15",
                lastCheckedAt = "2026-08-20 10:15",
                licenseOrUsageNote = "ODbL 1.0 (Attribution required)",
                confidenceScore = 92,
                attribution = "Data © OpenStreetMap contributors under ODbL"
            ),
            confidenceScore = 92,
            confidenceBreakdown = mapOf(
                "Source Reliability" to 20,
                "Location Accuracy" to 25,
                "Contact Completeness" to 20,
                "Profile Completeness" to 12,
                "Duplicate Integrity" to 15
            ),
            status = BusinessStatus.PENDING_REVIEW,
            possibleDuplicateOfId = null,
            similarityScore = null,
            reviewNotes = "Ready for approval. High location precision and valid +251 phone number."
        ),
        ImportedRecord(
            id = "rec_002",
            jobId = "job_osm_001",
            rawName = "Kaldi's Coffee Bole Brass",
            normalizedName = "Kaldi's Coffee Bole Brass",
            rawPhone = "0911223344",
            normalizedPhone = "+251911223344",
            category = "Cafés & Coffee",
            subcategory = "Café",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Bole",
            address = "Bole Brass, Ring Road",
            lat = 8.9950,
            lng = 38.7820,
            website = "https://kaldiscoffeeethiopia.com",
            socialLinks = mapOf("instagram" to "@kaldiscoffee_et"),
            source = BusinessSource(
                id = "src_002",
                sourceName = "OpenStreetMap Ethiopia",
                sourceType = SourceType.OPEN_DATA,
                sourceUrl = "https://www.openstreetmap.org/node/64810291",
                externalId = "osm_node_64810291",
                importedAt = "2026-08-20 10:15",
                lastCheckedAt = "2026-08-20 10:15",
                licenseOrUsageNote = "ODbL 1.0 (Attribution required)",
                confidenceScore = 65,
                attribution = "Data © OpenStreetMap contributors under ODbL"
            ),
            confidenceScore = 65,
            confidenceBreakdown = mapOf(
                "Source Reliability" to 20,
                "Location Accuracy" to 25,
                "Contact Completeness" to 15,
                "Profile Completeness" to 10,
                "Duplicate Integrity" to 0 // Penalized due to potential duplicate
            ),
            status = BusinessStatus.PENDING_REVIEW,
            possibleDuplicateOfId = "kaldis-coffee",
            possibleDuplicateName = "Kaldi's Coffee",
            similarityScore = 0.78,
            reviewNotes = "Possible duplicate of existing listing 'Kaldi's Coffee' (78% match)."
        ),
        ImportedRecord(
            id = "rec_003",
            jobId = "job_gov_002",
            rawName = "St. Paul's Hospital Millennium Medical College Diagnostic Lab",
            normalizedName = "St. Paul's Hospital Millennium Medical College Diagnostic Lab",
            rawPhone = "0112750125",
            normalizedPhone = "+251112750125",
            category = "Healthcare",
            subcategory = "Diagnostic Center & Laboratory",
            region = "Addis Ababa",
            city = "Addis Ababa",
            subCity = "Gullele",
            address = "Swaziland St, Gullele",
            lat = 9.0570,
            lng = 38.7380,
            website = "https://sphmmc.edu.et",
            socialLinks = emptyMap(),
            source = BusinessSource(
                id = "src_003",
                sourceName = "Ethiopian Public Health Facility Registry",
                sourceType = SourceType.GOVERNMENT,
                sourceUrl = "https://moh.gov.et/registries/sphmmc",
                externalId = "gov_registry_40192",
                importedAt = "2026-08-21 08:30",
                lastCheckedAt = "2026-08-21 08:30",
                licenseOrUsageNote = "Open Government Public Health Directory",
                confidenceScore = 95,
                attribution = "Source: Ministry of Health Public Directory"
            ),
            confidenceScore = 95,
            confidenceBreakdown = mapOf(
                "Source Reliability" to 25,
                "Location Accuracy" to 25,
                "Contact Completeness" to 20,
                "Profile Completeness" to 10,
                "Duplicate Integrity" to 15
            ),
            status = BusinessStatus.PENDING_REVIEW,
            possibleDuplicateOfId = null,
            similarityScore = null,
            reviewNotes = "Official verified public healthcare diagnostic facility."
        )
    ))
    val importedRecords: StateFlow<List<ImportedRecord>> = _importedRecords.asStateFlow()

    /**
     * Executes an import job through the safe pipeline.
     */
    fun runImportJob(
        connectorId: String,
        existingBusinesses: List<Business>
    ): ImportJob {
        val connector = EthioSpotConnectors.availableConnectors.find { it.connectorId == connectorId }
            ?: throw IllegalArgumentException("Connector not found")

        val jobId = "job_" + UUID.randomUUID().toString().take(8)
        val now = dateFormat.format(Date())

        val errors = mutableListOf<String>()
        val rawCandidates = try {
             EthioSpotConnectors.discoverCandidates(connectorId)
        } catch (e: Exception) {
            errors.add(e.message ?: "Unknown error during candidate discovery")
            emptyList()
        }
        val newRecords = mutableListOf<ImportedRecord>()
        var duplicatesCount = 0
        var needsReviewCount = 0

        for (cand in rawCandidates) {
            // 1. Normalize
            val normName = DataNormalizationService.normalizeBusinessName(cand.name)
            val normPhone = DataNormalizationService.normalizeEthiopianPhone(cand.phone)
            val normWebsite = DataNormalizationService.normalizeWebsite(cand.website)
            val normAddress = DataNormalizationService.normalizeAddress(cand.address, cand.city, cand.subCity)

            // 2. Deduplicate
            val dupResult = DeduplicationEngine.findPotentialDuplicate(
                candidateName = normName,
                candidatePhone = normPhone,
                candidateWebsite = normWebsite,
                candidateLat = cand.lat,
                candidateLng = cand.lng,
                candidateCity = cand.city,
                existingBusinesses = existingBusinesses
            )

            if (dupResult.isDuplicate) {
                duplicatesCount++
            }

            // 3. Confidence Calculation
            val confResult = ConfidenceCalculator.calculateConfidence(
                sourceType = cand.sourceType,
                name = normName,
                phone = normPhone,
                address = normAddress,
                lat = cand.lat,
                lng = cand.lng,
                category = cand.category,
                website = normWebsite,
                hasHours = true,
                isDuplicateRisk = dupResult.isDuplicate,
                similarityScore = dupResult.similarityScore
            )

            if (confResult.score < 90 || dupResult.isDuplicate) {
                needsReviewCount++
            }

            val recordId = "rec_" + UUID.randomUUID().toString().take(8)
            val record = ImportedRecord(
                id = recordId,
                jobId = jobId,
                rawName = cand.name,
                normalizedName = normName,
                rawPhone = cand.phone,
                normalizedPhone = normPhone,
                category = cand.category,
                subcategory = cand.subcategory,
                region = cand.region,
                city = cand.city,
                subCity = cand.subCity,
                address = normAddress,
                lat = cand.lat,
                lng = cand.lng,
                website = normWebsite,
                socialLinks = cand.socialLinks,
                source = BusinessSource(
                    id = "src_" + UUID.randomUUID().toString().take(6),
                    sourceName = cand.sourceName,
                    sourceType = cand.sourceType,
                    sourceUrl = cand.sourceUrl,
                    externalId = cand.externalId,
                    importedAt = now,
                    lastCheckedAt = now,
                    licenseOrUsageNote = cand.licenseNote,
                    confidenceScore = confResult.score,
                    attribution = cand.attribution
                ),
                confidenceScore = confResult.score,
                confidenceBreakdown = confResult.breakdown,
                status = BusinessStatus.PENDING_REVIEW,
                possibleDuplicateOfId = dupResult.existingBusinessId,
                possibleDuplicateName = dupResult.existingBusinessName,
                similarityScore = if (dupResult.isDuplicate) dupResult.similarityScore else null,
                reviewNotes = if (dupResult.isDuplicate) "Possible duplicate of ${dupResult.existingBusinessName} (${(dupResult.similarityScore * 100).toInt()}% match)" else "Valid imported record. Grade: ${confResult.grade}"
            )
            newRecords.add(record)
        }

        val completedJob = ImportJob(
            id = jobId,
            sourceName = connector.sourceName,
            sourceType = connector.sourceType,
            connectorId = connector.connectorId,
            status = if (errors.isEmpty()) ImportJobStatus.COMPLETED else ImportJobStatus.FAILED,
            totalDiscovered = rawCandidates.size,
            acceptedCount = 0,
            rejectedCount = 0,
            duplicatedCount = duplicatesCount,
            needsReviewCount = rawCandidates.size,
            startedAt = now,
            completedAt = now,
            errors = errors,
            licenseAttribution = connector.requiredAttribution,
            estimatedApiCost = connector.apiCost
        )

        _importJobs.value = listOf(completedJob) + _importJobs.value
        _importedRecords.value = newRecords + _importedRecords.value
        return completedJob
    }

    /**
     * Approves an imported record and produces a live publishable Business entity.
     */
    fun approveRecord(recordId: String): Business? {
        val record = _importedRecords.value.find { it.id == recordId } ?: return null

        _importedRecords.value = _importedRecords.value.map {
            if (it.id == recordId) it.copy(status = BusinessStatus.APPROVED) else it
        }

        // Determine image resource based on category
        val defaultImg = when (record.category.lowercase()) {
            "cafés & coffee", "cafes" -> R.drawable.biz_coffee
            "restaurants" -> R.drawable.biz_restaurant
            "healthcare", "beauty & spa" -> R.drawable.biz_spa
            "shopping" -> R.drawable.biz_boutique
            "hotels", "accommodation" -> R.drawable.biz_spa
            else -> R.drawable.biz_boutique
        }

        val slug = record.normalizedName.lowercase()
            .replace("[^a-z0-9]+".toRegex(), "-")
            .trim('-') + "-" + record.id.takeLast(4)

        return Business(
            id = "biz_" + record.id,
            slug = slug,
            name = record.normalizedName,
            category = record.category,
            categorySlug = record.category.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-'),
            subcategory = record.subcategory,
            region = record.region,
            city = record.city,
            subCity = record.subCity,
            address = record.address,
            rating = 4.5,
            reviews = 1,
            priceLevel = 2,
            imageRes = defaultImg,
            photos = listOf(defaultImg),
            description = "Verified Ethiopian business discovered via ${record.source.sourceName}. Providing quality services in ${record.city}.",
            phone = record.normalizedPhone ?: "+251911000000",
            website = record.website ?: "",
            socialLinks = record.socialLinks,
            hours = listOf(
                BusinessHour("Mon-Sat", "08:30–19:30"),
                BusinessHour("Sun", "Closed")
            ),
            paymentMethods = listOf("Cash", "Telebirr", "CBE Birr"),
            languages = listOf("Amharic", "English"),
            lat = record.lat,
            lng = record.lng,
            featured = false,
            verified = record.source.sourceType == SourceType.BUSINESS_OWNER,
            status = if (record.source.sourceType == SourceType.BUSINESS_OWNER) "claimed" else "unclaimed",
            claimState = if (record.source.sourceType == SourceType.BUSINESS_OWNER) ListingClaimState.CLAIMED else ListingClaimState.UNCLAIMED,
            ownerId = if (record.source.sourceType == SourceType.BUSINESS_OWNER) "u_verified_owner" else null,
            claimedByOwnerId = null,
            source = record.source,
            confidenceScore = record.confidenceScore,
            tags = listOfNotNull(record.category, record.subcategory, record.subCity),
            dataFreshnessStatus = DataFreshnessStatus.FRESH,
            lastVerifiedAt = dateFormat.format(Date()),
            lastSourceCheckAt = dateFormat.format(Date())
        )
    }

    /**
     * Rejects an imported record.
     */
    fun rejectRecord(recordId: String, reason: String) {
        _importedRecords.value = _importedRecords.value.map {
            if (it.id == recordId) it.copy(status = BusinessStatus.REJECTED, reviewNotes = reason) else it
        }
    }

    /**
     * Merges an imported record with an existing listing.
     */
    fun mergeDuplicate(recordId: String, targetBusinessId: String) {
        _importedRecords.value = _importedRecords.value.map {
            if (it.id == recordId) it.copy(status = BusinessStatus.APPROVED, reviewNotes = "Merged with listing $targetBusinessId") else it
        }
    }

    fun pauseJob(jobId: String) {
        _importJobs.value = _importJobs.value.map {
            if (it.id == jobId) it.copy(status = ImportJobStatus.PAUSED) else it
        }
    }

    fun resumeJob(jobId: String) {
        _importJobs.value = _importJobs.value.map {
            if (it.id == jobId) it.copy(status = ImportJobStatus.RUNNING) else it
        }
    }

    fun cancelJob(jobId: String) {
        _importJobs.value = _importJobs.value.map {
            if (it.id == jobId) it.copy(status = ImportJobStatus.CANCELLED) else it
        }
    }
}
