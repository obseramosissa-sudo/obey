package com.example.ethiospot.data.database.dao

import androidx.room.*
import com.example.ethiospot.data.database.entity.BusinessEntity
import com.example.ethiospot.data.database.entity.BusinessWithProvenance
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessDao {

    @Query("SELECT * FROM businesses ORDER BY rating DESC, reviews_count DESC")
    fun getAllBusinesses(): Flow<List<BusinessEntity>>

    @Transaction
    @Query("SELECT * FROM businesses ORDER BY rating DESC")
    fun getAllBusinessesWithProvenance(): Flow<List<BusinessWithProvenance>>

    @Query("SELECT * FROM businesses WHERE id = :id LIMIT 1")
    fun getBusinessById(id: String): Flow<BusinessEntity?>

    @Transaction
    @Query("SELECT * FROM businesses WHERE id = :id LIMIT 1")
    fun getBusinessWithProvenanceById(id: String): Flow<BusinessWithProvenance?>

    @Query("SELECT * FROM businesses WHERE slug = :slug LIMIT 1")
    suspend fun getBusinessBySlug(slug: String): BusinessEntity?

    @Query("SELECT * FROM businesses WHERE category_slug = :categorySlug AND status = 'approved' ORDER BY rating DESC")
    fun getBusinessesByCategory(categorySlug: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE status = :status ORDER BY updated_at DESC")
    fun getBusinessesByStatus(status: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE import_job_id = :jobId")
    fun getBusinessesByImportJob(jobId: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE primary_source_id = :sourceId")
    fun getBusinessesBySource(sourceId: String): Flow<List<BusinessEntity>>

    @Query("""
        SELECT * FROM businesses 
        WHERE name LIKE '%' || :query || '%' 
           OR canonical_name LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR address LIKE '%' || :query || '%'
           OR phone LIKE '%' || :query || '%'
        ORDER BY rating DESC
    """)
    fun searchBusinesses(query: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE canonical_name = :canonicalName OR phone = :phone LIMIT 1")
    suspend fun findExistingMatch(canonicalName: String, phone: String): BusinessEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: BusinessEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinesses(businesses: List<BusinessEntity>)

    @Update
    suspend fun updateBusiness(business: BusinessEntity)

    @Query("UPDATE businesses SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE businesses SET is_verified = :isVerified, last_verified_at = :verifiedAt WHERE id = :id")
    suspend fun updateVerification(id: String, isVerified: Boolean, verifiedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM businesses WHERE id = :id")
    suspend fun deleteBusinessById(id: String)

    @Query("SELECT COUNT(*) FROM businesses")
    fun getBusinessCount(): Flow<Int>
}
