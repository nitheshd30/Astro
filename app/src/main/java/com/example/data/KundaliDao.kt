package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KundaliDao {
    @Query("SELECT * FROM kundali_profiles ORDER BY isPrimary DESC, createdAt DESC")
    fun getAllProfiles(): Flow<List<KundaliProfile>>

    @Query("SELECT * FROM kundali_profiles WHERE isPrimary = 1 LIMIT 1")
    fun getPrimaryProfile(): Flow<KundaliProfile?>

    @Query("SELECT * FROM kundali_profiles WHERE id = :id")
    fun getProfileById(id: Long): Flow<KundaliProfile?>

    @Query("SELECT * FROM kundali_profiles WHERE id = :id")
    suspend fun getProfileByIdDirect(id: Long): KundaliProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: KundaliProfile): Long

    @Update
    suspend fun updateProfile(profile: KundaliProfile)

    @Delete
    suspend fun deleteProfile(profile: KundaliProfile)

    @Query("UPDATE kundali_profiles SET isPrimary = 0")
    suspend fun clearPrimaryFlags()

    @Query("UPDATE kundali_profiles SET isPrimary = 1 WHERE id = :profileId")
    suspend fun setPrimaryFlag(profileId: Long)

    @Transaction
    suspend fun setPrimaryProfile(profileId: Long) {
        clearPrimaryFlags()
        setPrimaryFlag(profileId)
    }
}
