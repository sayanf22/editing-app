package com.videoeditor.alightmotion.model

/**
 * Represents the complete video editing project
 */
data class Project(
    val id: String,
    val name: String,
    val width: Int = 1920,          // Project resolution width
    val height: Int = 1080,         // Project resolution height
    val frameRate: Float = 30f,     // Frames per second
    var durationMs: Long = 0L,      // Total project duration
    val backgroundColor: Int = 0xFF000000.toInt(), // Background color
    
    // Timeline layers (ordered by z-index)
    val layers: MutableList<Layer> = mutableListOf(),
    
    // Playback state
    var currentTimeMs: Long = 0L,
    var isPlaying: Boolean = false,
    
    // Project metadata
    val createdAt: Long = System.currentTimeMillis(),
    var lastModified: Long = System.currentTimeMillis()
) {
    
    /**
     * Add a layer to the project
     */
    fun addLayer(layer: Layer) {
        layers.add(layer)
        sortLayersByZIndex()
        updateDuration()
        lastModified = System.currentTimeMillis()
    }
    
    /**
     * Remove a layer from the project
     */
    fun removeLayer(layerId: String) {
        layers.removeAll { it.id == layerId }
        updateDuration()
        lastModified = System.currentTimeMillis()
    }
    
    /**
     * Get a layer by ID
     */
    fun getLayer(layerId: String): Layer? {
        return layers.find { it.id == layerId }
    }
    
    /**
     * Get all layers that are active at a specific time
     */
    fun getActiveLayersAt(timeMs: Long): List<Layer> {
        return layers.filter { it.isActiveAt(timeMs) }
    }
    
    /**
     * Update project duration based on layers
     */
    private fun updateDuration() {
        val maxEndTime = layers.maxOfOrNull { it.endTimeMs } ?: 0L
        // Ensure minimum duration of 1 second
        durationMs = maxOf(maxEndTime, 1000L)
    }
    
    /**
     * Sort layers by z-index for correct rendering order
     */
    private fun sortLayersByZIndex() {
        layers.sortBy { it.zIndex }
    }
    
    /**
     * Move layer to a different z-index
     */
    fun moveLayerToIndex(layerId: String, newZIndex: Int) {
        val layer = getLayer(layerId)
        if (layer != null) {
            val index = layers.indexOf(layer)
            if (index != -1) {
                layers[index] = layer.copy(zIndex = newZIndex)
                sortLayersByZIndex()
                lastModified = System.currentTimeMillis()
            }
        }
    }
    
    /**
     * Seek to a specific time in the project
     */
    fun seekTo(timeMs: Long) {
        currentTimeMs = timeMs.coerceIn(0L, durationMs)
    }
    
    /**
     * Get the current playback position as a percentage (0.0 to 1.0)
     */
    fun getPlaybackProgress(): Float {
        return if (durationMs > 0) {
            (currentTimeMs.toFloat() / durationMs).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    
    /**
     * Set playback position by percentage (0.0 to 1.0)
     */
    fun setPlaybackProgress(progress: Float) {
        val clampedProgress = progress.coerceIn(0f, 1f)
        currentTimeMs = (durationMs * clampedProgress).toLong()
    }
    
    /**
     * Export settings for the final video
     */
    data class ExportSettings(
        val outputPath: String,
        val format: VideoFormat = VideoFormat.MP4,
        val quality: VideoQuality = VideoQuality.HIGH,
        val width: Int = 1920,
        val height: Int = 1080,
        val frameRate: Float = 30f,
        val bitrate: Int = 5000000 // 5 Mbps
    )
    
    /**
     * Supported video formats
     */
    enum class VideoFormat {
        MP4,
        MOV,
        AVI
    }
    
    /**
     * Video quality presets
     */
    enum class VideoQuality {
        LOW,     // 2 Mbps
        MEDIUM,  // 5 Mbps
        HIGH,    // 10 Mbps
        ULTRA    // 20 Mbps
    }
}