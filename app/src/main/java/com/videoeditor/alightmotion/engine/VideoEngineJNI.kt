package com.videoeditor.alightmotion.engine

/**
 * JNI interface for the native VideoEngine
 */
class VideoEngineJNI {
    
    companion object {
        // Load the native library
        init {
            System.loadLibrary("videoeditor")
        }
    }
    
    // Engine lifecycle
    external fun initEngine(width: Int, height: Int, frameRate: Float): Long
    external fun destroyEngine(enginePtr: Long)
    
    // Media loading
    external fun loadVideo(enginePtr: Long, videoPath: String): Boolean
    
    // Layer management
    external fun addLayer(
        enginePtr: Long,
        layerId: String,
        layerType: Int,
        contentPath: String?,
        startTimeMs: Long,
        durationMs: Long
    ): Long
    
    // Playback control
    external fun seekTo(enginePtr: Long, timeMs: Long)
    external fun play(enginePtr: Long)
    external fun pause(enginePtr: Long)
    
    // Effects
    external fun setFilter(enginePtr: Long, layerHandle: Long, filterType: Int, intensity: Float)
    external fun updateLayerTransform(
        enginePtr: Long,
        layerHandle: Long,
        x: Float,
        y: Float,
        scaleX: Float,
        scaleY: Float,
        rotation: Float,
        opacity: Float
    )
    
    // Rendering
    external fun setSurface(enginePtr: Long, surface: Any)
    external fun renderFrame(enginePtr: Long)
    
    // Export
    external fun exportProject(
        enginePtr: Long,
        outputPath: String,
        width: Int,
        height: Int,
        frameRate: Float,
        bitrate: Int
    ): Boolean
    
    external fun getExportProgress(enginePtr: Long): Float
}