package com.example.ethiospot.data.database.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Composite model for a Business with its full provenance metadata:
 * - The primary data source provenance (business_sources)
 * - The original import batch job (import_jobs)
 */
data class BusinessWithProvenance(
    @Embedded
    val business: BusinessEntity,

    @Relation(
        parentColumn = "primary_source_id",
        entityColumn = "id"
    )
    val source: BusinessSourceEntity?,

    @Relation(
        parentColumn = "import_job_id",
        entityColumn = "id"
    )
    val importJob: ImportJobEntity?
)

/**
 * Composite model for an Import Job with all child ingested sources.
 */
data class ImportJobWithSources(
    @Embedded
    val job: ImportJobEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "job_id"
    )
    val sources: List<BusinessSourceEntity>
)

/**
 * Composite model for a Possible Duplicate candidate joined with
 * both the candidate business and the existing matched directory business.
 */
data class PossibleDuplicateWithDetails(
    @Embedded
    val duplicate: PossibleDuplicateEntity,

    @Relation(
        parentColumn = "source_business_id",
        entityColumn = "id"
    )
    val sourceBusiness: BusinessEntity,

    @Relation(
        parentColumn = "matched_business_id",
        entityColumn = "id"
    )
    val matchedBusiness: BusinessEntity,

    @Relation(
        parentColumn = "import_source_id",
        entityColumn = "id"
    )
    val source: BusinessSourceEntity?
)

/**
 * Composite model for a Verification/Claim Request with its associated
 * Business and Source provenance.
 */
data class VerificationRequestWithDetails(
    @Embedded
    val request: VerificationRequestEntity,

    @Relation(
        parentColumn = "business_id",
        entityColumn = "id"
    )
    val business: BusinessEntity,

    @Relation(
        parentColumn = "source_id",
        entityColumn = "id"
    )
    val source: BusinessSourceEntity?
)
