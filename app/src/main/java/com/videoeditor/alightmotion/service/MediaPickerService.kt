package com.videoeditor.alightmotion.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import com.videoeditor.alightmotion.model.MediaItem
import com.videoeditor.alightmotion.model.MediaType

/**
 * Service for picking media files from device storage
 * Supports videos, images, and audio files
 */
class MediaPickerService(private val context: Context) {
    
    /**
     * Launch video picker
     */
    fun pickVideos(activity: ComponentActivity, onVideosSelected: (List<MediaItem>) -> Unit) {
        val pickVideos = activity.registerForActivityResult(
            ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            val mediaItems = uris.mapNotNull { uri ->
                createMediaItem(uri, MediaType.VIDEO)
            }
            onVideosSelected(mediaItems)
        }
        
        pickVideos.launch("video/*")
    }
    
    /**
     * Launch image picker
     */
    fun pickImages(activity: ComponentActivity, onImagesSelected: (List<MediaItem>) -> Unit) {
        val pickImages = activity.registerForActivityResult(
            ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            val mediaItems = uris.mapNotNull { uri ->
                createMediaItem(uri, MediaType.IMAGE)
            }
            onImagesSelected(mediaItems)
        }
        
        pickImages.launch("image/*")
    }
    
    /**
     * Launch audio picker
     */
    fun pickAudio(activity: ComponentActivity, onAudioSelected: (List<MediaItem>) -> Unit) {
        val pickAudio = activity.registerForActivityResult(
            ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            val mediaItems = uris.mapNotNull { uri ->
                createMediaItem(uri, MediaType.AUDIO)
            }
            onAudioSelected(mediaItems)
        }
        
        pickAudio.launch("audio/*")
    }
    
    /**
     * Launch camera to capture new video
     */
    fun captureVideo(activity: ComponentActivity, onVideoCaptured: (MediaItem) -> Unit) {
        // This would need a proper file provider setup for production
        // For now, we'll use the gallery picker
        pickVideos(activity) { videos ->
            if (videos.isNotEmpty()) {
                onVideoCaptured(videos.first())
            }
        }
    }
    
    /**
     * Launch camera to capture new image
     */
    fun captureImage(activity: ComponentActivity, onImageCaptured: (MediaItem) -> Unit) {
        // This would need a proper file provider setup for production
        // For now, we'll use the gallery picker
        pickImages(activity) { images ->
            if (images.isNotEmpty()) {
                onImageCaptured(images.first())
            }
        }
    }
    
    /**
     * Create MediaItem from URI
     */
    private fun createMediaItem(uri: Uri, type: MediaType): MediaItem? {
        return try {
            val cursor = context.contentResolver.query(
                uri,
                arrayOf(
                    MediaStore.MediaColumns.DISPLAY_NAME,
                    MediaStore.MediaColumns.DURATION,
                    MediaStore.MediaColumns.SIZE,
                    MediaStore.MediaColumns.WIDTH,
                    MediaStore.MediaColumns.HEIGHT
                ),
                null,
                null,
                null
            )
            
            cursor?.use {
                if (it.moveToFirst()) {
                    val name = it.getString(0) ?: "Unknown"
                    val duration = it.getLong(1)
                    val size = it.getLong(2)
                    val width = it.getInt(3)
                    val height = it.getInt(4)
                    
                    MediaItem(
                        id = uri.toString(),
                        name = name,
                        uri = uri,
                        type = type,
                        duration = duration,
                        size = size,
                        width = width,
                        height = height,
                        path = uri.path ?: ""
                    )
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Get all media files from device storage
     */
    fun getAllMedia(): List<MediaItem> {
        val mediaItems = mutableListOf<MediaItem>()
        
        // Get videos
        val videoCursor = context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT
            ),
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )
        
        videoCursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val name = it.getString(1) ?: "Unknown Video"
                val duration = it.getLong(2)
                val size = it.getLong(3)
                val width = it.getInt(4)
                val height = it.getInt(5)
                
                val uri = Uri.withAppendedPath(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )
                
                mediaItems.add(
                    MediaItem(
                        id = id.toString(),
                        name = name,
                        uri = uri,
                        type = MediaType.VIDEO,
                        duration = duration,
                        size = size,
                        width = width,
                        height = height,
                        path = uri.path ?: ""
                    )
                )
            }
        }
        
        // Get images
        val imageCursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT
            ),
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )
        
        imageCursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val name = it.getString(1) ?: "Unknown Image"
                val size = it.getLong(2)
                val width = it.getInt(3)
                val height = it.getInt(4)
                
                val uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )
                
                mediaItems.add(
                    MediaItem(
                        id = id.toString(),
                        name = name,
                        uri = uri,
                        type = MediaType.IMAGE,
                        duration = 0, // Images don't have duration
                        size = size,
                        width = width,
                        height = height,
                        path = uri.path ?: ""
                    )
                )
            }
        }
        
        // Get audio files
        val audioCursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.SIZE
            ),
            null,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )
        
        audioCursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val name = it.getString(1) ?: "Unknown Audio"
                val duration = it.getLong(2)
                val size = it.getLong(3)
                
                val uri = Uri.withAppendedPath(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )
                
                mediaItems.add(
                    MediaItem(
                        id = id.toString(),
                        name = name,
                        uri = uri,
                        type = MediaType.AUDIO,
                        duration = duration,
                        size = size,
                        width = 0, // Audio doesn't have dimensions
                        height = 0,
                        path = uri.path ?: ""
                    )
                )
            }
        }
        
        return mediaItems
    }
}
