package com.example.ethiospot.data.database.dao

import androidx.room.*
import com.example.ethiospot.data.database.entity.VerificationRequestEntity
import com.example.ethiospot.data.database.entity.VerificationRequestWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface VerificationRequestDao {

    @Query("SELECT * FROM verification_requests ORDER BY submitted_at DESC")
    fun getAllRequests(): Flow<List<VerificationRequestEntity>>

    @Transaction
    @Query("SELECT * FROM verification_requests ORDER BY submitted_at DESC")
    fun getAllRequestsWithDetails(): Flow<List<VerificationRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM verification_requests WHERE status = :status ORDER BY submitted_at DESC")
    fun getRequestsByStatus(status: String): Flow<List<VerificationRequestWithDetails>>

    @Query("SELECT * FROM verification_requests WHERE id = :id LIMIT 1")
    fun getRequestById(id: String): Flow<VerificationRequestEntity?>

    @Query("SELECT * FROM verification_requests WHERE business_id = :businessId ORDER BY submitted_at DESC")
    fun getRequestsForBusiness(businessId: String): Flow<List<VerificationRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: VerificationRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequests(requests: List<VerificationRequestEntity>)

    @Query("""
        UPDATE verification_requests 
        SET status = :status,
            reviewer_id = :reviewerId,
            reviewer_notes = :reviewerNotes,
            rejection_reason = :rejectionReason,
            reviewed_at = :reviewedAt
        WHERE id = :id
    """)
    suspend fun updateReview(
        id: String,
        status: String,
        reviewerId: String?,
        reviewerNotes: String?,
        rejectionReason: String?,
        reviewedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM verification_requests WHERE id = :id")
    suspend fun deleteRequestById(id: String)
}
