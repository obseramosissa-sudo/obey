package com.example.ethiospot.data.repository

import com.example.ethiospot.data.database.EthioSpotDatabase
import com.example.ethiospot.data.database.entity.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository orchestrating local Room persistence with Foreign Key provenance
 * across businesses, business sources, import jobs, duplicates, and verification claims.
 */
class EthioSpotDatabaseRepository(
    private val database: EthioSpotDatabase
) {
    private val businessDao = database.businessDao()
    private val businessSourceDao = database.businessSourceDao()
    private val importJobDao = database.importJobDao()
    private val possibleDuplicateDao = database.possibleDuplicateDao()
    private val verificationRequestDao = database.verificationRequestDao()

    // -------------------------------------------------------------------------
    // Businesses & Provenance
    // -------------------------------------------------------------------------
    val allBusinesses: Flow<List<BusinessEntity>> = businessDao.getAllBusinesses()
    val allBusinessesWithProvenance: Flow<List<BusinessWithProvenance>> = businessDao.getAllBusinessesWithProvenance()

    fun getBusinessById(id: String): Flow<BusinessEntity?> = businessDao.getBusinessById(id)
    fun getBusinessWithProvenance(id: String): Flow<BusinessWithProvenance?> = businessDao.getBusinessWithProvenanceById(id)
    fun getBusinessesByCategory(categorySlug: String): Flow<List<BusinessEntity>> = businessDao.getBusinessesByCategory(categorySlug)
    fun searchBusinesses(query: String): Flow<List<BusinessEntity>> = businessDao.searchBusinesses(query)

    suspend fun saveBusinessWithSource(
        business: BusinessEntity,
        source: BusinessSourceEntity?
    ) {
        if (source != null) {
            businessSourceDao.insertSource(source)
        }
        businessDao.insertBusiness(business)
    }

    suspend fun saveBusinesses(businesses: List<BusinessEntity>) = businessDao.insertBusinesses(businesses)
    suspend fun updateBusiness(business: BusinessEntity) = businessDao.updateBusiness(business)
    suspend fun deleteBusiness(id: String) = businessDao.deleteBusinessById(id)

    // -------------------------------------------------------------------------
    // Import Jobs
    // -------------------------------------------------------------------------
    val allImportJobs: Flow<List<ImportJobEntity>> = importJobDao.getAllJobs()

    fun getJobById(id: String): Flow<ImportJobEntity?> = importJobDao.getJobById(id)
    fun getJobWithSources(id: String): Flow<ImportJobWithSources?> = importJobDao.getJobWithSources(id)

    suspend fun createImportJob(job: ImportJobEntity) = importJobDao.insertJob(job)
    suspend fun updateJobProgress(
        id: String,
        status: String,
        completedAt: Long?,
        acceptedCount: Int,
        rejectedCount: Int,
        duplicatedCount: Int,
        needsReviewCount: Int
    ) = importJobDao.updateJobProgress(id, status, completedAt, acceptedCount, rejectedCount, duplicatedCount, needsReviewCount)

    // -------------------------------------------------------------------------
    // Business Sources
    // -------------------------------------------------------------------------
    val allSources: Flow<List<BusinessSourceEntity>> = businessSourceDao.getAllSources()

    fun getSourcesByJobId(jobId: String): Flow<List<BusinessSourceEntity>> = businessSourceDao.getSourcesByJobId(jobId)
    suspend fun saveSource(source: BusinessSourceEntity) = businessSourceDao.insertSource(source)
    suspend fun saveSources(sources: List<BusinessSourceEntity>) = businessSourceDao.insertSources(sources)

    // -------------------------------------------------------------------------
    // Possible Duplicates
    // -------------------------------------------------------------------------
    val pendingDuplicatesWithDetails: Flow<List<PossibleDuplicateWithDetails>> = possibleDuplicateDao.getPendingDuplicatesWithDetails()
    val allDuplicatesWithDetails: Flow<List<PossibleDuplicateWithDetails>> = possibleDuplicateDao.getAllDuplicatesWithDetails()

    suspend fun recordDuplicateCandidate(duplicate: PossibleDuplicateEntity) = possibleDuplicateDao.insertDuplicate(duplicate)
    suspend fun recordDuplicateCandidates(duplicates: List<PossibleDuplicateEntity>) = possibleDuplicateDao.insertDuplicates(duplicates)

    suspend fun resolveDuplicate(
        id: String,
        status: String,
        resolvedByUserId: String?,
        notes: String?
    ) = possibleDuplicateDao.updateResolution(id, status, resolvedByUserId, notes, System.currentTimeMillis())

    // -------------------------------------------------------------------------
    // Verification Requests
    // -------------------------------------------------------------------------
    val pendingVerificationRequests: Flow<List<VerificationRequestWithDetails>> = verificationRequestDao.getRequestsByStatus("PENDING")
    val allVerificationRequests: Flow<List<VerificationRequestWithDetails>> = verificationRequestDao.getAllRequestsWithDetails()

    suspend fun submitVerificationRequest(request: VerificationRequestEntity) = verificationRequestDao.insertRequest(request)

    suspend fun reviewVerificationRequest(
        id: String,
        status: String,
        reviewerId: String?,
        reviewerNotes: String?,
        rejectionReason: String?
    ) = verificationRequestDao.updateReview(id, status, reviewerId, reviewerNotes, rejectionReason, System.currentTimeMillis())
}
