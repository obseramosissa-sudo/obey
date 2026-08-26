package com.example.ethiospot.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing an import batch run / data ingestion pipeline job.
 * Table: import_jobs
 */
@Entity(
    tableName = "import_jobs",
    indices = [
        Index(value = ["connector_id"]),
        Index(value = ["status"]),
        Index(value = ["started_at"])
    ]
)
data class ImportJobEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "connector_id")
    val connectorId: String,

    @ColumnInfo(name = "source_name")
    val sourceName: String,

    @ColumnInfo(name = "source_type")
    val sourceType: String, // e.g. "OPEN_DATA", "GOVERNMENT", "OFFICIAL_API", "PARTNER"

    @ColumnInfo(name = "status")
    val status: String = "PENDING", // "PENDING", "RUNNING", "COMPLETED", "FAILED", "CANCELLED"

    @ColumnInfo(name = "total_discovered")
    val totalDiscovered: Int = 0,

    @ColumnInfo(name = "accepted_count")
    val acceptedCount: Int = 0,

    @ColumnInfo(name = "rejected_count")
    val rejectedCount: Int = 0,

    @ColumnInfo(name = "duplicated_count")
    val duplicatedCount: Int = 0,

    @ColumnInfo(name = "needs_review_count")
    val needsReviewCount: Int = 0,

    @ColumnInfo(name = "started_at")
    val startedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null,

    @ColumnInfo(name = "license_attribution")
    val licenseAttribution: String = "Data © EthioSpot Public Directory",

    @ColumnInfo(name = "rate_limit_policy")
    val rateLimitPolicy: String = "Rate limited to 1 req/sec max to respect upstream terms",

    @ColumnInfo(name = "estimated_api_cost")
    val estimatedApiCost: String = "$0.00 / Open Dataset",

    @ColumnInfo(name = "error_log")
    val errorLog: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
