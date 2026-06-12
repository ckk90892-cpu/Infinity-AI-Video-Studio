package com.example.data

import kotlinx.coroutines.flow.Flow

class VideoProjectRepository(private val videoProjectDao: VideoProjectDao) {
    val allVideoProjects: Flow<List<VideoProject>> = videoProjectDao.getAllVideoProjects()
    val favoriteVideoProjects: Flow<List<VideoProject>> = videoProjectDao.getFavoriteVideoProjects()

    suspend fun getVideoProjectById(id: Int): VideoProject? {
        return videoProjectDao.getVideoProjectById(id)
    }

    suspend fun insertVideoProject(project: VideoProject): Long {
        return videoProjectDao.insertVideoProject(project)
    }

    suspend fun updateVideoProject(project: VideoProject) {
        videoProjectDao.updateVideoProject(project)
    }

    suspend fun deleteVideoProjectById(id: Int) {
        videoProjectDao.deleteVideoProjectById(id)
    }

    suspend fun clearAllVideoProjects() {
        videoProjectDao.clearAllVideoProjects()
    }
}
