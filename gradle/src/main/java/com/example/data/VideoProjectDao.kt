package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoProjectDao {
    @Query("SELECT * FROM video_projects ORDER BY timestamp DESC")
    fun getAllVideoProjects(): Flow<List<VideoProject>>

    @Query("SELECT * FROM video_projects WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteVideoProjects(): Flow<List<VideoProject>>

    @Query("SELECT * FROM video_projects WHERE id = :id")
    suspend fun getVideoProjectById(id: Int): VideoProject?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoProject(project: VideoProject): Long

    @Update
    suspend fun updateVideoProject(project: VideoProject)

    @Query("DELETE FROM video_projects WHERE id = :id")
    suspend fun deleteVideoProjectById(id: Int)

    @Query("DELETE FROM video_projects")
    suspend fun clearAllVideoProjects()
}
