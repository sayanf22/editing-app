package com.videoeditor.alightmotion.model

/**
 * Represents a premade project template
 */
data class Template(
    val id: String,
    val name: String,
    val description: String,
    val thumbnailPath: String,
    val category: TemplateCategory,
    val width: Int = 1920,
    val height: Int = 1080,
    val frameRate: Float = 30f,
    val durationMs: Long = 10000L, // 10 seconds default
    val backgroundColor: Int = 0xFF000000.toInt(),
    val layers: List<TemplateLayer> = emptyList(),
    val tags: List<String> = emptyList(),
    val isPremium: Boolean = false
)

/**
 * Template categories
 */
enum class TemplateCategory {
    SOCIAL_MEDIA,    // Instagram, TikTok, YouTube Shorts
    PRESENTATION,    // Business, educational
    MUSIC_VIDEO,     // Music visualization
    TRAVEL,          // Travel vlogs
    BUSINESS,        // Corporate videos
    CREATIVE,        // Artistic projects
    WEDDING,         // Wedding videos
    EVENT,           // Event coverage
    PRODUCT,         // Product demos
    PERSONAL         // Personal projects
}

/**
 * A layer within a template
 */
data class TemplateLayer(
    val type: LayerType,
    val name: String,
    val startTimeMs: Long,
    val durationMs: Long,
    val zIndex: Int,
    val contentPath: String? = null,
    val textContent: String? = null,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f
)
