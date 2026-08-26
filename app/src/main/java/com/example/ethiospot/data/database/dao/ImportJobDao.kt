package com.example.ethiospot.data.database.dao

import androidx.room.*
import com.example.ethiospot.data.database.entity.ImportJobEntity
import com.example.ethiospot.data.database.entity.ImportJobWithSources
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportJobDao {

    @Query("SELECT * FROM import_jobs ORDER BY started_at DESC")
    fun getAllJobs(): Flow<List<ImportJobEntity>>

    @Query("SELECT * FROM import_jobs WHERE id = :id LIMIT 1")
    fun getJobById(id: String): Flow<ImportJobEntity?>

    @Query("SELECT * FROM import_jobs WHERE status = :status ORDER BY started_at DESC")
    fun getJobsByStatus(status: String): Flow<List<ImportJobEntity>>

    @Transaction
    @Query("SELECT * FROM import_jobs WHERE id = :id LIMIT 1")
    fun getJobWithSources(id: String): Flow<ImportJobWithSources?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: ImportJobEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<ImportJobEntity>)

    @Update
    suspend fun updateJob(job: ImportJobEntity)

    @Query("""
        UPDATE import_jobs 
        SET status = :status,
            completed_at = :completedAt,
            accepted_count = :acceptedCount,
            rejected_count = :rejectedCount,
            duplicated_count = :duplicatedCount,
            needs_review_count = :needsReviewCount
        WHERE id = :id
    """)
    suspend fun updateJobProgress(
        id: String,
        status: String,
        completedAt: Long?,
        acceptedCount: Int,
        rejectedCount: Int,
        duplicatedCount: Int,
        needsReviewCount: Int
    )

    @Query("DELETE FROM import_jobs WHERE id = :id")
    suspend fun deleteJobById(id: String)
}
