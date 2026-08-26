package com.example.ethiospot.data.model

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem

/**
 * Standard business source provenance types according to EthioSpot Data Policy.
 */
enum class SourceType(val label: String) {
    OFFICIAL_API("Official API"),
    OPEN_DATA("Open Data"),
    GOVERNMENT("Government / Public Registry"),
    BUSINESS_OWNER("Business Owner Submission"),
    PARTNER("Official Partner"),
    LICENSED_DATASET("Licensed Dataset"),
    MANUAL_RESEARCH("Manual Verified Research"),
    USER_SUBMISSION("User Community Submission")
}

/**
 * Separate state concepts:
 * Source discovery status, human moderation, EthioSpot verification, and ownership.
 */
enum class BusinessStatus(val label: String) {
    DISCOVERED("discovered"),
    PENDING_REVIEW("pending_review"),
    PENDING_OWNER_VERIFICATION("pending_owner_verification"),
    APPROVED("approved"),
    REJECTED("rejected"),
    SUSPENDED("suspended"),
    CLAIMED("claimed"),
    VERIFIED("verified")
}

/**
 * Business information freshness status.
 */
enum class DataFreshnessStatus(val label: String) {
    FRESH("Fresh"),
    NEEDS_CONFIRMATION("Needs confirmation"),
    STALE("Stale"),
    UNKNOWN("Unknown")
}

/**
 * Reason for user data quality reporting.
 */
enum class ReportReason(val label: String) {
    CLOSED("Business permanently or temporarily closed"),
    WRONG_LOCATION("Incorrect location or map pin"),
    WRONG_PHONE("Wrong or unreachable phone number"),
    WRONG_CATEGORY("Incorrect category or classification"),
    DUPLICATE("Duplicate listing"),
    INCORRECT_NAME("Spelling or incorrect business name"),
    SPAM("Spam or misleading content"),
    OTHER("Other data issue")
}

/**
 * Import Job execution status.
 */
enum class ImportJobStatus(val label: String) {
    PENDING("Pending"),
    RUNNING("Running"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled")
}

/**
 * Progression of owner claim lifecycle: Unclaimed -> Claim Requested -> Verified Owner -> Claimed
 */
enum class ListingClaimState(val label: String) {
    UNCLAIMED("Unclaimed Listing"),
    CLAIM_REQUESTED("Claim Requested"),
    VERIFIED_OWNER("Verified Owner"),
    CLAIMED("Claimed Profile")
}

/**
 * Verification methods supported by EthioSpot.
 */
enum class VerificationMethod(val label: String, val description: String) {
    TRADE_LICENSE_TIN("Trade License / TIN Certificate", "Upload Ethiopian Ministry of Trade license or TIN registration certificate."),
    PHONE_SMS_OTP("Official Phone SMS Verification Code", "Instant 6-digit OTP sent to the business's public Ethiopian phone number."),
    BUSINESS_EMAIL_DOMAIN("Official Business Email Domain", "Verification link/code sent to the company's verified email domain."),
    COMMERCIAL_LEASE_UTILITY("Commercial Lease / Utility Bill", "Commercial municipal utility bill or registered commercial lease agreement."),
    GOVERNMENT_ID_AUTHORIZATION("Government ID & Authorization Letter", "Official Ethiopian National ID / Passport with signed owner proxy authorization.")
}

/**
 * Owner claim verification review status.
 */
enum class ClaimStatus(val label: String) {
    PENDING("Pending Review"),
    ADDITIONAL_INFO_REQUESTED("Additional Verification Requested"),
    APPROVED("Approved & Claimed"),
    REJECTED("Rejected")
}

/**
 * Provenance metadata for every imported business.
 */
data class BusinessSource(
    val id: String,
    val sourceName: String,
    val sourceType: SourceType,
    val sourceUrl: String,
    val externalId: String? = null,
    val importedAt: String,
    val lastCheckedAt: String,
    val licenseOrUsageNote: String,
    val confidenceScore: Int = 85,
    val attribution: String
)

/**
 * Category & Subcategory definition.
 */
data class SubcategoryItem(
    val slug: String,
    val name: String
)

data class CategoryItem(
    val slug: String,
    val name: String,
    val icon: String,
    val count: Int,
    val subcategories: List<SubcategoryItem> = emptyList()
)

data class BusinessHour(
    val day: String,
    val time: String
)

data class MenuItem(
    val name: String,
    val price: String,
    val note: String? = null
)

data class StoreProduct(
    val id: String,
    val name: String,
    val description: String?,
    val price: Double,
    val currency: String = "ETB",
    val imageRes: Int? = null,
    val category: String? = null
)

data class BusinessOffer(
    val id: String,
    val title: String,
    val description: String,
    val discountBadge: String? = null,
    val validUntil: String,
    val code: String? = null,
    val ctaText: String = "Claim Offer"
)

/**
 * Call-To-Action types for Instagram-style Visual Service Posts.
 */
enum class ServicePostCta(val label: String, val defaultActionText: String) {
    BOOK_NOW("Book Now", "Book Appointment"),
    CALL("Call", "Call to Inquire"),
    WHATSAPP("WhatsApp", "Chat on WhatsApp"),
    GET_QUOTE("Get Quote", "Request Price Quote"),
    GET_DIRECTIONS("Directions", "Visit Location")
}

/**
 * Instagram-style Visual Service Post entity with high-impact imagery, pricing, discounts & direct CTA.
 */
data class ServicePost(
    val id: String,
    val businessId: String,
    val serviceName: String,
    val description: String,
    val price: Double,
    val currency: String = "ETB",
    val discountBadge: String? = null, // e.g. "20% OFF", "Habesha Combo Deal"
    val ctaType: ServicePostCta = ServicePostCta.BOOK_NOW,
    val ctaCustomText: String? = null,
    val imageRes: Int = com.example.ethiospot.R.drawable.biz_coffee,
    val isFeatured: Boolean = false,
    val isHidden: Boolean = false,
    val likesCount: Int = 24,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val sharesCount: Int = 6,
    val createdAt: String = "2 hours ago",
    val duration: String? = null,
    val tags: List<String> = listOf("EthioSpot", "AddisServices")
)

data class BusinessService(
    val id: String,
    val name: String,
    val description: String? = null,
    val priceFrom: Double? = null,
    val currency: String = "ETB",
    val duration: String? = null,
    val iconName: String? = null
)

data class JobPost(
    val id: String,
    val title: String,
    val description: String,
    val employmentType: String,
    val location: String?,
    val salaryMin: Double?,
    val salaryMax: Double?,
    val currency: String = "ETB",
    val applyContact: String?,
    val closesAt: String?,
    val createdAt: String
)

data class User(
    val id: String,
    val email: String,
    val name: String = "",
    val role: String = "owner", // "user", "owner", "admin"
    val phone: String? = null,
    val bio: String? = null,
    val avatarInitial: String = "U",
    val memberSince: String = "August 2026"
)

data class Review(
    val id: String,
    val businessId: String,
    val author: String,
    val avatar: String,
    val rating: Double,
    val text: String,
    val date: String,
    var helpful: Int,
    val tags: List<String> = emptyList(),
    val authorId: String = "",
    val businessName: String = ""
)

/**
 * Core Business entity with full provenance, geographic hierarchy, and freshness metadata.
 */
data class Business(
    val id: String,
    val slug: String,
    val name: String,
    val category: String,
    val categorySlug: String,
    val subcategory: String? = null,
    val region: String = "Addis Ababa",
    val zone: String? = null,
    val city: String = "Addis Ababa",
    val subCity: String? = "Bole",
    val woreda: String? = null,
    val neighborhood: String? = null,
    val address: String,
    val rating: Double = 4.5,
    val reviews: Int = 0,
    val priceLevel: Int = 2, // 1, 2, or 3
    val imageRes: Int,
    val photos: List<Int> = emptyList(),
    val logoRes: Int? = null,
    val tagline: String? = null,
    val description: String,
    val phone: String,
    val whatsapp: String? = null,
    val email: String? = null,
    val website: String = "",
    val yearEstablished: Int? = null,
    val socialLinks: Map<String, String> = emptyMap(), // "tiktok", "instagram", "telegram", "facebook", "website"
    val hours: List<BusinessHour> = emptyList(),
    val paymentMethods: List<String> = listOf("Cash", "Telebirr", "CBE Birr"),
    val languages: List<String> = listOf("Amharic", "English"),
    val menuItems: List<MenuItem> = emptyList(),
    val services: List<String> = emptyList(),
    val detailedServices: List<BusinessService> = emptyList(),
    val lat: Double,
    val lng: Double,
    val distanceKm: Double? = null,
    val isOpenNow: Boolean = true,
    val featured: Boolean = false,
    val verified: Boolean = false,
    val status: String = "approved", // "discovered", "pending_review", "approved", "rejected", "verified", "claimed"
    val claimState: ListingClaimState = ListingClaimState.CLAIMED,
    val source: BusinessSource? = null,
    val confidenceScore: Int = 85,
    val ownerId: String? = null,
    val claimedByOwnerId: String? = null,
    val tags: List<String> = emptyList(),
    val amenities: List<String> = emptyList(),
    val products: List<StoreProduct> = emptyList(),
    val offers: List<BusinessOffer> = emptyList(),
    val servicePosts: List<ServicePost> = emptyList(),
    val jobs: List<JobPost> = emptyList(),
    val createdAt: String = "2026-08-01",
    val updatedAt: String = "2026-08-20",
    val lastVerifiedAt: String? = "2026-08-15",
    val lastSourceCheckAt: String? = "2026-08-20",
    val dataFreshnessStatus: DataFreshnessStatus = DataFreshnessStatus.FRESH,
    val possibleDuplicatesCount: Int = 0
) : ClusterItem {
    override fun getPosition(): LatLng = LatLng(lat, lng)
    override fun getTitle(): String? = name
    override fun getSnippet(): String? = address
    override fun getZIndex(): Float? = null

    val isUnclaimed: Boolean
        get() = claimState == ListingClaimState.UNCLAIMED || (ownerId == null && claimedByOwnerId == null && !verified)
}



data class CollectionItem(
    val id: String,
    val slug: String,
    val title: String,
    val description: String,
    val coverRes: Int,
    val businessIds: List<String>,
    val featured: Boolean = true,
    val curatedBy: String = "Ethio Spot Team"
)

enum class ViewSource(val label: String) {
    SEARCH("Search"),
    COLLECTIONS("Collections"),
    CATEGORY("Category pages"),
    DIRECT("Direct links")
}

data class KeywordStat(
    val term: String,
    val count: Int,
    val position: Int
)

data class ListingAnalytics(
    val businessId: String,
    val views: Int,
    val viewsChange: Double,
    val saves: Int,
    val savesChange: Double,
    val directions: Int,
    val calls: Int,
    val trend: List<Int>,
    val sources: Map<ViewSource, Int>,
    val keywords: List<KeywordStat>
)

data class ModerationReport(
    val id: String,
    val title: String,
    val businessName: String,
    val timeAgo: String,
    val details: String,
    val businessId: String = "",
    val reason: ReportReason = ReportReason.OTHER
)

/**
 * Import Pipeline Record (for staging, deduplication, scoring and human approval).
 */
data class ImportedRecord(
    val id: String,
    val jobId: String,
    val rawName: String,
    val normalizedName: String,
    val rawPhone: String?,
    val normalizedPhone: String?,
    val category: String,
    val subcategory: String? = null,
    val region: String = "Addis Ababa",
    val city: String = "Addis Ababa",
    val subCity: String? = null,
    val address: String,
    val lat: Double,
    val lng: Double,
    val website: String? = null,
    val socialLinks: Map<String, String> = emptyMap(),
    val source: BusinessSource,
    val confidenceScore: Int,
    val confidenceBreakdown: Map<String, Int> = emptyMap(),
    val status: BusinessStatus = BusinessStatus.PENDING_REVIEW,
    val possibleDuplicateOfId: String? = null,
    val possibleDuplicateName: String? = null,
    val similarityScore: Double? = null,
    val reviewNotes: String? = null
)

/**
 * Import Job Tracker for Safe Import Pipeline.
 */
data class ImportJob(
    val id: String,
    val sourceName: String,
    val sourceType: SourceType,
    val connectorId: String,
    val status: ImportJobStatus,
    val totalDiscovered: Int,
    val acceptedCount: Int,
    val rejectedCount: Int,
    val duplicatedCount: Int,
    val needsReviewCount: Int,
    val startedAt: String,
    val completedAt: String? = null,
    val errors: List<String> = emptyList(),
    val rateLimitNote: String = "Rate limited to 1 req/sec max to respect provider terms",
    val licenseAttribution: String,
    val estimatedApiCost: String = "$0.00 (Open / Permitted Dataset)"
)

/**
 * Business Owner Claim Request with document proof and verification method.
 */
data class BusinessClaimRequest(
    val id: String,
    val businessId: String,
    val businessName: String,
    val claimantUserId: String = "",
    val claimantName: String,
    val claimantPhone: String,
    val claimantEmail: String,
    val claimantRole: String = "Managing Owner",
    val verificationMethod: VerificationMethod = VerificationMethod.TRADE_LICENSE_TIN,
    val proofDocumentType: String = "Trade License / TIN Certificate", // "Trade License / TIN Certificate", "Phone SMS OTP", "Lease Contract", "Manager ID"
    val proofDocumentNumber: String = "",
    val proofDocumentUrlOrFileName: String? = null,
    val additionalNotes: String = "",
    val adminFeedback: String? = null,
    val isOtpVerified: Boolean = false,
    val status: ClaimStatus = ClaimStatus.PENDING,
    val submittedAt: String,
    val reviewedAt: String? = null
)

/**
 * Ethiopian Administrative Structure.
 */
data class EthiopianSubCity(
    val name: String,
    val woredas: List<String> = emptyList()
)

data class EthiopianCity(
    val name: String,
    val subCities: List<EthiopianSubCity> = emptyList()
)

data class EthiopianRegion(
    val code: String,
    val name: String,
    val majorCities: List<EthiopianCity> = emptyList()
)
