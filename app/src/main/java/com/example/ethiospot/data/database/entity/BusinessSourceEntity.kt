package com.example.ethiospot.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing the raw provenance record / origin of business data.
 * Table: business_sources
 * Foreign Key: job_id -> import_jobs(id) [ON DELETE SET NULL]
 */
@Entity(
    tableName = "business_sources",
    foreignKeys = [
        ForeignKey(
            entity = ImportJobEntity::class,
            parentColumns = ["id"],
            childColumns = ["job_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["job_id"]),
        Index(value = ["source_type", "external_id"]),
        Index(value = ["external_id"]),
        Index(value = ["imported_at"])
    ]
)
data class BusinessSourceEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "job_id")
    val jobId: String? = null,

    @ColumnInfo(name = "source_name")
    val sourceName: String,

    @ColumnInfo(name = "source_type")
    val sourceType: String, // "OFFICIAL_API", "OPEN_DATA", "GOVERNMENT", "BUSINESS_OWNER", "PARTNER", "LICENSED_DATASET", "MANUAL_RESEARCH"

    @ColumnInfo(name = "source_url")
    val sourceUrl: String? = null,

    @ColumnInfo(name = "external_id")
    val externalId: String? = null,

    @ColumnInfo(name = "raw_payload")
    val rawPayload: String? = null,

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Int = 85,

    @ColumnInfo(name = "license_or_usage_note")
    val licenseOrUsageNote: String = "ODbL 1.0 / Open Data",

    @ColumnInfo(name = "attribution")
    val attribution: String = "Data © OpenStreetMap contributors",

    @ColumnInfo(name = "imported_at")
    val importedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_checked_at")
    val lastCheckedAt: Long = System.currentTimeMillis()
)
