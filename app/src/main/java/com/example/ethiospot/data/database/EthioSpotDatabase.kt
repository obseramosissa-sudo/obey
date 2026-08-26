package com.example.ethiospot.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ethiospot.data.database.dao.*
import com.example.ethiospot.data.database.entity.*

/**
 * Main Room Database for EthioSpot business directory and import pipeline.
 * Incorporates:
 * - businesses
 * - business_sources
 * - import_jobs
 * - possible_duplicates
 * - verification_requests
 * with strict foreign key constraints and provenance tracing.
 */
@Database(
    entities = [
        ImportJobEntity::class,
        BusinessSourceEntity::class,
        BusinessEntity::class,
        PossibleDuplicateEntity::class,
        VerificationRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class EthioSpotDatabase : RoomDatabase() {

    abstract fun businessDao(): BusinessDao
    abstract fun businessSourceDao(): BusinessSourceDao
    abstract fun importJobDao(): ImportJobDao
    abstract fun possibleDuplicateDao(): PossibleDuplicateDao
    abstract fun verificationRequestDao(): VerificationRequestDao

    companion object {
        @Volatile
        private var INSTANCE: EthioSpotDatabase? = null

        fun getDatabase(context: Context): EthioSpotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EthioSpotDatabase::class.java,
                    "ethiospot_database.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
