package com.webianks.filmy.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.webianks.filmy.core.database.entity.MovieDetailsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDetailsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movieDetails: MovieDetailsEntity)

    @Delete
    suspend fun delete(movie: MovieDetailsEntity)

    @Query("SELECT * FROM movie_details")
    suspend fun getAllDetails(): List<MovieDetailsEntity>

    @Query("SELECT * FROM movie_details WHERE watched = 1")
    fun getAllWatched(): Flow<List<MovieDetailsEntity>>

    @Query("SELECT * FROM movie_details WHERE watchlist = 1")
    fun getAllWatchlist(): Flow<List<MovieDetailsEntity>>

    @Query("SELECT * FROM movie_details WHERE userRating IS NOT NULL")
    fun getAllRated(): Flow<List<MovieDetailsEntity>>

    @Query("SELECT * FROM movie_details WHERE watched = 1 AND userRating IS NULL")
    fun getWatchedUnrated(): Flow<List<MovieDetailsEntity>>

    @Query("SELECT * FROM movie_details WHERE id = :id AND type = :type")
    suspend fun getDetailsOfType(id: Int, type: Int = 0): MovieDetailsEntity?

    @Query("SELECT * FROM movie_details WHERE id = :id AND type = :type")
    fun getDetailsFlow(id: Int, type: Int = 0): Flow<MovieDetailsEntity?>

    @Update
    suspend fun updateDetails(movie: MovieDetailsEntity): Int
}
