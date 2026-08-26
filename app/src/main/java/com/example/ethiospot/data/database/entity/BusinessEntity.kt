package com.example.ethiospot.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Primary business entity representing canonical business records in EthioSpot.
 * Table: businesses
 * Foreign Keys:
 *  - primary_source_id -> business_sources(id) [ON DELETE SET NULL] for data provenance
 *  - import_job_id -> import_jobs(id) [ON DELETE SET NULL] for batch ingestion provenance
 */
@Entity(
    tableName = "businesses",
    foreignKeys = [
        ForeignKey(
            entity = BusinessSourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["primary_source_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ImportJobEntity::class,
            parentColumns = ["id"],
            childColumns = ["import_job_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["primary_source_id"]),
        Index(value = ["import_job_id"]),
        Index(value = ["slug"], unique = true),
        Index(value = ["canonical_name"]),
        Index(value = ["phone"]),
        Index(value = ["category_slug"]),
        Index(value = ["city", "sub_city"]),
        Index(value = ["lat", "lng"]),
        Index(value = ["status"]),
        Index(value = ["is_verified"]),
        Index(value = ["is_featured"]),
        Index(value = ["rating"])
    ]
)
data class BusinessEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "primary_source_id")
    val primarySourceId: String? = null,

    @ColumnInfo(name = "import_job_id")
    val importJobId: String? = null,

    @ColumnInfo(name = "slug")
    val slug: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "canonical_name")
    val canonicalName: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "category_slug")
    val categorySlug: String,

    @ColumnInfo(name = "subcategory")
    val subcategory: String? = null,

    @ColumnInfo(name = "region")
    val region: String = "Addis Ababa",

    @ColumnInfo(name = "zone")
    val zone: String? = null,

    @ColumnInfo(name = "city")
    val city: String = "Addis Ababa",

    @ColumnInfo(name = "sub_city")
    val subCity: String? = "Bole",

    @ColumnInfo(name = "woreda")
    val woreda: String? = null,

    @ColumnInfo(name = "neighborhood")
    val neighborhood: String? = null,

    @ColumnInfo(name = "address")
    val address: String,

    @ColumnInfo(name = "lat")
    val lat: Double,

    @ColumnInfo(name = "lng")
    val lng: Double,

    @ColumnInfo(name = "phone")
    val phone: String, // Normalized +251...

    @ColumnInfo(name = "raw_phone")
    val rawPhone: String? = null,

    @ColumnInfo(name = "whatsapp")
    val whatsapp: String? = null,

    @ColumnInfo(name = "email")
    val email: String? = null,

    @ColumnInfo(name = "website")
    val website: String = "",

    @ColumnInfo(name = "tagline")
    val tagline: String? = null,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "rating")
    val rating: Double = 4.5,

    @ColumnInfo(name = "reviews_count")
    val reviewsCount: Int = 0,

    @ColumnInfo(name = "price_level")
    val priceLevel: Int = 2,

    @ColumnInfo(name = "image_res")
    val imageRes: Int = 0,

    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,

    @ColumnInfo(name = "photos_json")
    val photosJson: String? = null,

    @ColumnInfo(name = "hours_json")
    val hoursJson: String? = null,

    @ColumnInfo(name = "social_links_json")
    val socialLinksJson: String? = null,

    @ColumnInfo(name = "payment_methods_json")
    val paymentMethodsJson: String? = null,

    @ColumnInfo(name = "amenities_json")
    val amenitiesJson: String? = null,

    @ColumnInfo(name = "tags_json")
    val tagsJson: String? = null,

    @ColumnInfo(name = "is_open_now")
    val isOpenNow: Boolean = true,

    @ColumnInfo(name = "is_featured")
    val isFeatured: Boolean = false,

    @ColumnInfo(name = "is_verified")
    val isVerified: Boolean = false,

    @ColumnInfo(name = "status")
    val status: String = "approved", // "discovered", "pending_review", "approved", "rejected", "verified", "claimed"

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Int = 85,

    @ColumnInfo(name = "owner_id")
    val ownerId: String? = null,

    @ColumnInfo(name = "claimed_by_owner_id")
    val claimedByOwnerId: String? = null,

    @ColumnInfo(name = "data_freshness_status")
    val dataFreshnessStatus: String = "FRESH", // "FRESH", "NEEDS_CONFIRMATION", "STALE", "UNKNOWN"

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_verified_at")
    val lastVerifiedAt: Long? = null,

    @ColumnInfo(name = "last_source_check_at")
    val lastSourceCheckAt: Long? = null
)
