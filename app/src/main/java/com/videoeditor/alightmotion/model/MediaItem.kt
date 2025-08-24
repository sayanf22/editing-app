package com.videoeditor.alightmotion.model

import android.net.Uri

/**
 * Represents a media file (video, image, or audio)
 */
data class MediaItem(
    val id: String,
    val name: String,
    val uri: Uri,
    val type: MediaType,
    val duration: Long, // Duration in milliseconds
    val size: Long, // File size in bytes
    val width: Int, // Width in pixels (0 for audio)
    val height: Int, // Height in pixels (0 for audio)
    val path: String, // File path
    val thumbnailUri: Uri? = null, // Thumbnail for preview
    val metadata: Map<String, Any> = emptyMap() // Additional metadata
) {
    /**
     * Get formatted duration string
     */
    fun getFormattedDuration(): String {
        if (duration <= 0) return "00:00"
        
        val seconds = (duration / 1000).toInt()
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        
        return String.format("%02d:%02d", minutes, remainingSeconds)
    }
    
    /**
     * Get formatted file size
     */
    fun getFormattedSize(): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${(size / 1024.0).toInt()} KB"
            size < 1024 * 1024 * 1024 -> "${(size / (1024.0 * 1024.0)).toInt()} MB"
            else -> "${(size / (1024.0 * 1024.0 * 1024.0)).toInt()} GB"
        }
    }
    
    /**
     * Get formatted dimensions
     */
    fun getFormattedDimensions(): String {
        return if (width > 0 && height > 0) {
            "${width}×${height}"
        } else {
            "N/A"
        }
    }
    
    /**
     * Check if this is a video file
     */
    fun isVideo(): Boolean = type == MediaType.VIDEO
    
    /**
     * Check if this is an image file
     */
    fun isImage(): Boolean = type == MediaType.IMAGE
    
    /**
     * Check if this is an audio file
     */
    fun isAudio(): Boolean = type == MediaType.AUDIO
}

/**
 * Types of media files
 */
enum class MediaType {
    VIDEO,
    IMAGE,
    AUDIO
}
