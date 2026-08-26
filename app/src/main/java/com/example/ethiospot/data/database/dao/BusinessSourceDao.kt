package com.example.ethiospot.data.database.dao

import androidx.room.*
import com.example.ethiospot.data.database.entity.BusinessSourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessSourceDao {

    @Query("SELECT * FROM business_sources ORDER BY imported_at DESC")
    fun getAllSources(): Flow<List<BusinessSourceEntity>>

    @Query("SELECT * FROM business_sources WHERE id = :id LIMIT 1")
    fun getSourceById(id: String): Flow<BusinessSourceEntity?>

    @Query("SELECT * FROM business_sources WHERE job_id = :jobId ORDER BY imported_at DESC")
    fun getSourcesByJobId(jobId: String): Flow<List<BusinessSourceEntity>>

    @Query("SELECT * FROM business_sources WHERE source_type = :sourceType AND external_id = :externalId LIMIT 1")
    suspend fun getSourceByExternalId(sourceType: String, externalId: String): BusinessSourceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSource(source: BusinessSourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSources(sources: List<BusinessSourceEntity>)

    @Update
    suspend fun updateSource(source: BusinessSourceEntity)

    @Query("DELETE FROM business_sources WHERE id = :id")
    suspend fun deleteSourceById(id: String)

    @Query("SELECT COUNT(*) FROM business_sources")
    fun getSourceCount(): Flow<Int>
}
