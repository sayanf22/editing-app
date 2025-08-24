package com.videoeditor.alightmotion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videoeditor.alightmotion.engine.VideoEngineJNI
import com.videoeditor.alightmotion.model.*
import com.videoeditor.alightmotion.model.Shape
import com.videoeditor.alightmotion.model.ShapeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for the video editor using MVVM architecture
 */
class VideoEditorViewModel : ViewModel() {
    
    // Native engine instance
    private val engineJNI = VideoEngineJNI()
    private var enginePtr: Long = 0L
    
    // Current project state
    private val _project = MutableStateFlow<Project?>(null)
    val project: StateFlow<Project?> = _project.asStateFlow()
    
    // Playback state
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    
    private val _currentTimeMs = MutableStateFlow(0L)
    val currentTimeMs: StateFlow<Long> = _currentTimeMs.asStateFlow()
    
    // UI state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Export state
    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()
    
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()
    
    init {
        initializeEngine()
    }
    
    /**
     * Initialize the native video engine
     */
    private fun initializeEngine() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                enginePtr = engineJNI.initEngine(1920, 1080, 30f)
                if (enginePtr == 0L) {
                    _errorMessage.value = "Failed to initialize video engine"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error initializing engine: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Create a new project
     */
    fun createNewProject(name: String, width: Int = 1920, height: Int = 1080, frameRate: Float = 30f) {
        val newProject = Project(
            id = UUID.randomUUID().toString(),
            name = name,
            width = width,
            height = height,
            frameRate = frameRate
        )
        _project.value = newProject
        
        // Reinitialize engine with project settings
        if (enginePtr != 0L) {
            engineJNI.destroyEngine(enginePtr)
        }
        enginePtr = engineJNI.initEngine(width, height, frameRate)
    }
    
    /**
     * Load a video file
     */
    fun loadVideo(videoPath: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = engineJNI.loadVideo(enginePtr, videoPath)
                if (!success) {
                    _errorMessage.value = "Failed to load video: $videoPath"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error loading video: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Add video layer from imported media
     */
    fun addVideoLayer(videoPath: String) {
        viewModelScope.launch {
            try {
                val project = _project.value ?: return@launch
                val layer = Layer(
                    id = UUID.randomUUID().toString(),
                    name = "Video Layer",
                    type = LayerType.VIDEO,
                    contentPath = videoPath,
                    startTimeMs = currentTimeMs.value,
                    durationMs = 5000L, // Default 5 seconds, will be updated with actual duration
                    zIndex = project.layers.size
                )
                project.addLayer(layer)
                _project.value = project
                
                // Load video into engine
                if (enginePtr != 0L) {
                    engineJNI.loadVideo(enginePtr, videoPath)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error adding video layer: ${e.message}"
            }
        }
    }
    
    /**
     * Add image layer from imported media
     */
    fun addImageLayer(imagePath: String) {
        viewModelScope.launch {
            try {
                val project = _project.value ?: return@launch
                val layer = Layer(
                    id = UUID.randomUUID().toString(),
                    name = "Image Layer",
                    type = LayerType.IMAGE,
                    contentPath = imagePath,
                    startTimeMs = currentTimeMs.value,
                    durationMs = 3000L, // Default 3 seconds for images
                    zIndex = project.layers.size
                )
                project.addLayer(layer)
                _project.value = project
            } catch (e: Exception) {
                _errorMessage.value = "Error adding image layer: ${e.message}"
            }
        }
    }
    
    /**
     * Add audio layer from imported media
     */
    fun addAudioLayer(audioPath: String) {
        viewModelScope.launch {
            try {
                val project = _project.value ?: return@launch
                val layer = Layer(
                    id = UUID.randomUUID().toString(),
                    name = "Audio Layer",
                    type = LayerType.AUDIO,
                    contentPath = audioPath,
                    startTimeMs = currentTimeMs.value,
                    durationMs = 5000L, // Default 5 seconds, will be updated with actual duration
                    zIndex = project.layers.size
                )
                project.addLayer(layer)
                _project.value = project
            } catch (e: Exception) {
                _errorMessage.value = "Error adding audio layer: ${e.message}"
            }
        }
    }
    
    /**
     * Play the video
     */
    fun play() {
        if (enginePtr != 0L) {
            engineJNI.play(enginePtr)
            _isPlaying.value = true
        }
    }
    
    /**
     * Pause the video
     */
    fun pause() {
        if (enginePtr != 0L) {
            engineJNI.pause(enginePtr)
            _isPlaying.value = false
        }
    }
    
    /**
     * Seek to a specific time
     */
    fun seekTo(timeMs: Long) {
        if (enginePtr != 0L) {
            engineJNI.seekTo(enginePtr, timeMs)
            _currentTimeMs.value = timeMs
            
            // Update project current time
            _project.value?.let { project ->
                project.seekTo(timeMs)
                _project.value = project
            }
        }
    }
    
    /**
     * Set the surface for rendering
     */
    fun setSurface(surface: android.view.Surface) {
        if (enginePtr != 0L) {
            engineJNI.setSurface(enginePtr, surface)
        }
    }
    
    /**
     * Export the project
     */
    fun exportProject(outputPath: String, width: Int, height: Int, frameRate: Float, bitrate: Int) {
        if (enginePtr == 0L) {
            _errorMessage.value = "Engine not initialized"
            return
        }
        
        viewModelScope.launch {
            _isExporting.value = true
            _exportProgress.value = 0f
            
            try {
                val success = engineJNI.exportProject(
                    enginePtr, outputPath, width, height, frameRate, bitrate
                )
                
                if (success) {
                    _exportProgress.value = 1f
                } else {
                    _errorMessage.value = "Export failed"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Export error: ${e.message}"
            } finally {
                _isExporting.value = false
                _exportProgress.value = 0f
            }
        }
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Create project from template
     */
    fun createProjectFromTemplate(template: Template) {
        val newProject = Project(
            id = UUID.randomUUID().toString(),
            name = template.name,
            width = template.width,
            height = template.height,
            frameRate = template.frameRate,
            durationMs = template.durationMs,
            backgroundColor = template.backgroundColor
        )
        
        // Add template layers
        template.layers.forEach { templateLayer ->
            val layer = Layer(
                id = UUID.randomUUID().toString(),
                name = templateLayer.name,
                type = templateLayer.type,
                startTimeMs = templateLayer.startTimeMs,
                durationMs = templateLayer.durationMs,
                zIndex = templateLayer.zIndex,
                contentPath = templateLayer.contentPath,
                textContent = templateLayer.textContent
            )
            newProject.addLayer(layer)
        }
        
        _project.value = newProject
        
        // Reinitialize engine with project settings
        if (enginePtr != 0L) {
            engineJNI.destroyEngine(enginePtr)
        }
        enginePtr = engineJNI.initEngine(template.width, template.height, template.frameRate)
    }
    
    /**
     * Add shape to the project
     */
    fun addShape(shapeType: ShapeType) {
        viewModelScope.launch {
            try {
                val project = _project.value ?: return@launch
                val shape = Shape(
                    id = UUID.randomUUID().toString(),
                    name = "${shapeType.name.lowercase().capitalize()} Shape",
                    type = shapeType,
                    startTimeMs = currentTimeMs.value,
                    durationMs = 5000L, // Default 5 seconds
                    zIndex = project.layers.size
                )
                
                // Convert shape to layer
                val layer = Layer(
                    id = shape.id,
                    name = shape.name,
                    type = LayerType.SHAPE,
                    startTimeMs = shape.startTimeMs,
                    durationMs = shape.durationMs,
                    zIndex = shape.zIndex
                )
                
                project.addLayer(layer)
                _project.value = project
            } catch (e: Exception) {
                _errorMessage.value = "Error adding shape: ${e.message}"
            }
        }
    }
    
    /**
     * Add text layer to the project
     */
    fun addTextLayer(text: String) {
        viewModelScope.launch {
            try {
                val project = _project.value ?: return@launch
                val layer = Layer(
                    id = UUID.randomUUID().toString(),
                    name = "Text Layer",
                    type = LayerType.TEXT,
                    startTimeMs = currentTimeMs.value,
                    durationMs = 5000L, // Default 5 seconds
                    zIndex = project.layers.size,
                    textContent = text,
                    textStyle = TextStyle()
                )
                project.addLayer(layer)
                _project.value = project
            } catch (e: Exception) {
                _errorMessage.value = "Error adding text layer: ${e.message}"
            }
        }
    }
    
    /**
     * Undo last action
     */
    fun undo() {
        // TODO: Implement undo functionality
    }
    
    /**
     * Redo last action
     */
    fun redo() {
        // TODO: Implement redo functionality
    }
    
    /**
     * Check if undo is available
     */
    fun canUndo(): Boolean {
        // TODO: Implement undo state checking
        return false
    }
    
    /**
     * Check if redo is available
     */
    fun canRedo(): Boolean {
        // TODO: Implement redo state checking
        return false
    }
    
    /**
     * Export project
     */
    fun exportProject() {
        // TODO: Implement export functionality
    }
    
    override fun onCleared() {
        super.onCleared()
        if (enginePtr != 0L) {
            engineJNI.destroyEngine(enginePtr)
            enginePtr = 0L
        }
    }
}