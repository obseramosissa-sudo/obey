package com.example.ethiospot.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing an automated deduplication candidate or merge conflict.
 * Table: possible_duplicates
 * Foreign Keys:
 *  - source_business_id -> businesses(id) [ON DELETE CASCADE]
 *  - matched_business_id -> businesses(id) [ON DELETE CASCADE]
 *  - import_source_id -> business_sources(id) [ON DELETE SET NULL]
 */
@Entity(
    tableName = "possible_duplicates",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["source_business_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["matched_business_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BusinessSourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["import_source_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["source_business_id"]),
        Index(value = ["matched_business_id"]),
        Index(value = ["import_source_id"]),
        Index(value = ["source_business_id", "matched_business_id"], unique = true),
        Index(value = ["resolution_status"]),
        Index(value = ["similarity_score"])
    ]
)
data class PossibleDuplicateEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "source_business_id")
    val sourceBusinessId: String,

    @ColumnInfo(name = "matched_business_id")
    val matchedBusinessId: String,

    @ColumnInfo(name = "import_source_id")
    val importSourceId: String? = null,

    @ColumnInfo(name = "similarity_score")
    val similarityScore: Double, // 0.0 to 1.0 (e.g. 0.85 = 85%)

    @ColumnInfo(name = "match_reasons_json")
    val matchReasonsJson: String, // e.g. "[\"EXACT_PHONE_MATCH\", \"NAME_FUZZY_92\", \"GEO_PROXIMITY_35M\"]"

    @ColumnInfo(name = "name_distance")
    val nameDistance: Double = 0.0,

    @ColumnInfo(name = "geo_distance_meters")
    val geoDistanceMeters: Double = 0.0,

    @ColumnInfo(name = "phone_matched")
    val phoneMatched: Boolean = false,

    @ColumnInfo(name = "resolution_status")
    val resolutionStatus: String = "PENDING_REVIEW", // "PENDING_REVIEW", "RESOLVED_MERGED", "RESOLVED_DISTINCT", "RESOLVED_REJECTED"

    @ColumnInfo(name = "resolved_by_user_id")
    val resolvedByUserId: String? = null,

    @ColumnInfo(name = "resolution_notes")
    val resolutionNotes: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "resolved_at")
    val resolvedAt: Long? = null
)
