package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApi
import com.example.data.AppDatabase
import com.example.data.VideoProject
import com.example.data.VideoProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VideoProjectRepository
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = VideoProjectRepository(database.videoProjectDao())
    }

    // Reactive streams from database
    val videoProjects: StateFlow<List<VideoProject>> = repository.allVideoProjects
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteProjects: StateFlow<List<VideoProject>> = repository.favoriteVideoProjects
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Generation State Tracking
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _renderingProgress = MutableStateFlow(0f)
    val renderingProgress: StateFlow<Float> = _renderingProgress.asStateFlow()

    private val _currentGeneratingProject = MutableStateFlow<VideoProject?>(null)
    val currentGeneratingProject: StateFlow<VideoProject?> = _currentGeneratingProject.asStateFlow()

    // Active project player state
    private val _selectedProject = MutableStateFlow<VideoProject?>(null)
    val selectedProject: StateFlow<VideoProject?> = _selectedProject.asStateFlow()

    fun selectProject(project: VideoProject?) {
        _selectedProject.value = project
    }

    // Starter simulation configurations helper
    val defaultTemplates = listOf(
        TemplateData("Cosmic Astronaut", "An astronaut drifting gracefully in ancient overgrown jungle ruins, Ghibli colors.", "ghibli_jungle", "Ghibli"),
        TemplateData("Neon Pursuit", "Sleek high-tech cyberpunk sports car speeding down wet underpass with reflections.", "cyberpunk_pursuit", "Cyberpunk"),
        TemplateData("Mystic Guardian", "Majestic dragon wrapping around a neon Kyoto pagoda under golden rain.", "fantasy_dragon", "Fantasy"),
        TemplateData("Playful Bot", "A curious tiny round Pixar-style robot examining a glowing magical blue butterfly.", "pixar_bot", "Pixar"),
        TemplateData("Ancient Oasis", "Golden-hour photorealistic view of a hidden desert canyon pool surrounded by palm trees.", "realistic_canyon", "Realistic"),
        TemplateData("Anime Sky Academy", "Sun-drenched anime school balcony overlooking endless floating clouds, detailed.", "anime_balcony", "Anime")
    )

    fun duplicateProjectForEditing(project: VideoProject): VideoProject {
        return project.copy(
            id = 0, // Clears id for generating a new project copy
            title = "Remix of " + project.title,
            timestamp = System.currentTimeMillis()
        )
    }

    fun toggleFavorite(project: VideoProject) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateVideoProject(project.copy(isFavorite = !project.isFavorite))
            // Update active selection to reflect changes
            _selectedProject.value?.let { selected ->
                if (selected.id == project.id) {
                    _selectedProject.value = selected.copy(isFavorite = !selected.isFavorite)
                }
            }
        }
    }

    fun updateProjectTitle(project: VideoProject, newTitle: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = project.copy(title = newTitle)
            repository.updateVideoProject(updated)
            if (_selectedProject.value?.id == project.id) {
                _selectedProject.value = updated
            }
        }
    }

    fun deleteProject(project: VideoProject) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteVideoProjectById(project.id)
            if (_selectedProject.value?.id == project.id) {
                _selectedProject.value = null
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllVideoProjects()
            _selectedProject.value = null
        }
    }

    fun generateVideo(
        prompt: String,
        style: String,
        resolution: String,
        aspectRatio: String,
        frameRate: String,
        length: String,
        modelSelected: String,
        generationMode: String,
        motionStrength: Float,
        cameraZoom: Float,
        cameraPan: Float,
        cameraRotate: Float,
        slowMotion: Boolean,
        hyperMotion: Boolean,
        faceLock: Boolean,
        characterConsistency: Boolean,
        styleLock: Boolean,
        backgroundLock: Boolean,
        promptStrength: Float,
        seed: Long,
        voiceOverText: String,
        voiceOverVoice: String,
        backgroundMusic: String,
        soundEffects: String,
        imageLocalPath: String,
        onComplete: (VideoProject) -> Unit
    ) {
        if (_isGenerating.value) return

        _isGenerating.value = true
        _renderingProgress.value = 0f

        val initialProject = VideoProject(
            title = if (prompt.isNotEmpty()) prompt.take(15) + "..." else "AI Sequence Render",
            prompt = prompt,
            style = style,
            resolution = resolution,
            aspectRatio = aspectRatio,
            frameRate = frameRate,
            length = length,
            modelSelected = modelSelected,
            generationMode = generationMode,
            motionStrength = motionStrength,
            cameraZoom = cameraZoom,
            cameraPan = cameraPan,
            cameraRotate = cameraRotate,
            slowMotion = slowMotion,
            hyperMotion = hyperMotion,
            faceLock = faceLock,
            characterConsistency = characterConsistency,
            styleLock = styleLock,
            backgroundLock = backgroundLock,
            promptStrength = promptStrength,
            seed = if (seed == -1L) Random.nextLong(100000, 9999999) else seed,
            voiceOverText = voiceOverText,
            voiceOverVoice = voiceOverVoice,
            backgroundMusic = backgroundMusic,
            soundEffects = soundEffects,
            imageLocalPath = imageLocalPath,
            status = "GENERATING",
            timestamp = System.currentTimeMillis(),
            localVideoSimulationId = Random.nextInt(1, 5) // Chooses variant simulation layout
        )

        _currentGeneratingProject.value = initialProject

        viewModelScope.launch {
            // Save initial status to database
            var savedId = 0L
            withContext(Dispatchers.IO) {
                savedId = repository.insertVideoProject(initialProject)
            }
            val activeGeneratingProject = initialProject.copy(id = savedId.toInt())
            _currentGeneratingProject.value = activeGeneratingProject

            // Track progress emulation smoothly
            launch {
                for (p in 1..100) {
                    if (!_isGenerating.value) break
                    _renderingProgress.value = p / 100f
                    // Smooth visual speed scaling for real-feel generation pipeline
                    val delayMs = when {
                        p < 15 -> 70L
                        p < 45 -> 140L
                        p < 80 -> 210L
                        else -> 90L
                    }
                    delay(delayMs)
                }
            }

            // Call Gemini REST API backend in parallel
            val apiStartTime = System.currentTimeMillis()
            val apiResult = try {
                GeminiApi.generateVideoDirectorNotes(
                    prompt = prompt,
                    style = style,
                    resolution = resolution,
                    aspectRatio = aspectRatio,
                    frameRate = frameRate,
                    length = length,
                    motionStrength = motionStrength,
                    cameraZoom = cameraZoom,
                    cameraPan = cameraPan,
                    cameraRotate = cameraRotate,
                    voiceOverText = voiceOverText,
                    backgroundMusic = backgroundMusic,
                    soundEffects = soundEffects
                )
            } catch (e: Exception) {
                GeminiApi.generateMockNotes(prompt, style, aspectRatio)
            }

            // Ensure our loading is complete and realistic minimum time of 3.8s is maintained
            val elapsed = System.currentTimeMillis() - apiStartTime
            if (elapsed < 3800) {
                delay(3800 - elapsed)
            }

            // Finalize Project State with parsed outcomes
            val finalProject = activeGeneratingProject.copy(
                title = apiResult.title,
                directorScript = apiResult.directorScript,
                storyboardFrames = apiResult.storyboardFrames.joinToString("||"),
                status = "SUCCESS",
                timestamp = System.currentTimeMillis()
            )

            withContext(Dispatchers.IO) {
                repository.updateVideoProject(finalProject)
            }

            _currentGeneratingProject.value = null
            _isGenerating.value = false
            _selectedProject.value = finalProject
            onComplete(finalProject)
        }
    }
}

data class TemplateData(
    val label: String,
    val prompt: String,
    val drawableId: String,
    val style: String
)
