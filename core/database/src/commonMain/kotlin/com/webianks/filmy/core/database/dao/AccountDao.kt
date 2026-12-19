package com.webianks.filmy.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.webianks.filmy.core.database.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ProfileEntity)

    @Delete
    suspend fun delete(profile: ProfileEntity): Int

    @Query("DELETE FROM profile")
    suspend fun deleteAll(): Int

    @Query("SELECT * FROM profile")
    suspend fun getProfile(): List<ProfileEntity>

    @Query("SELECT * FROM profile")
    fun getProfileFlow(): Flow<List<ProfileEntity>>
}
