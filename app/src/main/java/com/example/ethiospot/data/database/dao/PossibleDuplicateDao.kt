package com.example.ethiospot.data.database.dao

import androidx.room.*
import com.example.ethiospot.data.database.entity.PossibleDuplicateEntity
import com.example.ethiospot.data.database.entity.PossibleDuplicateWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface PossibleDuplicateDao {

    @Query("SELECT * FROM possible_duplicates ORDER BY similarity_score DESC")
    fun getAllDuplicates(): Flow<List<PossibleDuplicateEntity>>

    @Transaction
    @Query("SELECT * FROM possible_duplicates WHERE resolution_status = 'PENDING_REVIEW' ORDER BY similarity_score DESC")
    fun getPendingDuplicatesWithDetails(): Flow<List<PossibleDuplicateWithDetails>>

    @Transaction
    @Query("SELECT * FROM possible_duplicates ORDER BY similarity_score DESC")
    fun getAllDuplicatesWithDetails(): Flow<List<PossibleDuplicateWithDetails>>

    @Query("SELECT * FROM possible_duplicates WHERE source_business_id = :businessId OR matched_business_id = :businessId")
    fun getDuplicatesForBusiness(businessId: String): Flow<List<PossibleDuplicateEntity>>

    @Query("SELECT * FROM possible_duplicates WHERE source_business_id = :sourceId AND matched_business_id = :matchedId LIMIT 1")
    suspend fun findPair(sourceId: String, matchedId: String): PossibleDuplicateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuplicate(duplicate: PossibleDuplicateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuplicates(duplicates: List<PossibleDuplicateEntity>)

    @Query("""
        UPDATE possible_duplicates 
        SET resolution_status = :status,
            resolved_by_user_id = :resolvedBy,
            resolution_notes = :notes,
            resolved_at = :resolvedAt
        WHERE id = :id
    """)
    suspend fun updateResolution(
        id: String,
        status: String,
        resolvedBy: String?,
        notes: String?,
        resolvedAt: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM possible_duplicates WHERE id = :id")
    suspend fun deleteDuplicateById(id: String)
}
