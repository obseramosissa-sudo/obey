package com.example.ethiospot.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing business owner verification and claim requests.
 * Table: verification_requests
 * Foreign Keys:
 *  - business_id -> businesses(id) [ON DELETE CASCADE]
 *  - source_id -> business_sources(id) [ON DELETE SET NULL]
 */
@Entity(
    tableName = "verification_requests",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["business_id"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BusinessSourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["source_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["business_id"]),
        Index(value = ["source_id"]),
        Index(value = ["requester_user_id"]),
        Index(value = ["status"]),
        Index(value = ["submitted_at"])
    ]
)
data class VerificationRequestEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "business_id")
    val businessId: String,

    @ColumnInfo(name = "source_id")
    val sourceId: String? = null,

    @ColumnInfo(name = "requester_user_id")
    val requesterUserId: String,

    @ColumnInfo(name = "claimant_name")
    val claimantName: String,

    @ColumnInfo(name = "claimant_phone")
    val claimantPhone: String, // Normalized +251...

    @ColumnInfo(name = "claimant_email")
    val claimantEmail: String,

    @ColumnInfo(name = "claimant_role")
    val claimantRole: String = "OWNER", // "OWNER", "GENERAL_MANAGER", "MARKETING_DIRECTOR", "AUTHORIZED_AGENT"

    @ColumnInfo(name = "document_type")
    val documentType: String, // "TRADE_LICENSE_TIN", "COMMERCIAL_REGISTRATION", "LEASE_CONTRACT", "NATIONAL_ID_KEBELE"

    @ColumnInfo(name = "document_number")
    val documentNumber: String,

    @ColumnInfo(name = "document_image_uri")
    val documentImageUri: String? = null,

    @ColumnInfo(name = "status")
    val status: String = "PENDING", // "PENDING", "UNDER_REVIEW", "APPROVED", "REJECTED", "ADDITIONAL_INFO_REQUIRED"

    @ColumnInfo(name = "reviewer_id")
    val reviewerId: String? = null,

    @ColumnInfo(name = "reviewer_notes")
    val reviewerNotes: String? = null,

    @ColumnInfo(name = "rejection_reason")
    val rejectionReason: String? = null,

    @ColumnInfo(name = "submitted_at")
    val submittedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long? = null
)
