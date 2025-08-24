package com.videoeditor.alightmotion.model

/**
 * Represents a layer in the timeline that can contain video, image, or text content
 */
data class Layer(
    val id: String,
    val name: String,
    val type: LayerType,
    val startTimeMs: Long,
    val durationMs: Long,
    val zIndex: Int = 0,
    
    // Transform properties (all animatable)
    val positionX: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val positionY: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val scaleX: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    val scaleY: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    val rotation: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val opacity: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    
    // Content-specific properties
    val contentPath: String? = null,    // File path for video/image layers
    val textContent: String? = null,    // Text content for text layers
    val textStyle: TextStyle? = null,   // Text styling properties
    
    // Filters and effects
    val colorFilters: MutableList<ColorFilter> = mutableListOf(),
    
    // State
    var isVisible: Boolean = true,
    var isLocked: Boolean = false
) {
    
    /**
     * Get the end time of this layer
     */
    val endTimeMs: Long
        get() = startTimeMs + durationMs
    
    /**
     * Check if this layer is active at a specific time
     */
    fun isActiveAt(timeMs: Long): Boolean {
        return timeMs >= startTimeMs && timeMs < endTimeMs && isVisible
    }
    
    /**
     * Get transform values at a specific time
     */
    fun getTransformAt(timeMs: Long): Transform {
        return Transform(
            x = positionX.getValueAtTime(timeMs),
            y = positionY.getValueAtTime(timeMs),
            scaleX = scaleX.getValueAtTime(timeMs),
            scaleY = scaleY.getValueAtTime(timeMs),
            rotation = rotation.getValueAtTime(timeMs),
            opacity = opacity.getValueAtTime(timeMs)
        )
    }
}

/**
 * Types of layers supported
 */
enum class LayerType {
    VIDEO,
    IMAGE,
    TEXT,
    SHAPE,
    AUDIO
}

/**
 * Transform data at a specific time
 */
data class Transform(
    val x: Float = 0f,
    val y: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f
)

/**
 * Text styling properties
 */
data class TextStyle(
    val fontFamily: String = "Arial",
    val fontSize: Float = 48f,
    val color: Int = 0xFFFFFFFF.toInt(),
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val alignment: TextAlignment = TextAlignment.CENTER
)

/**
 * Text alignment options
 */
enum class TextAlignment {
    LEFT,
    CENTER,
    RIGHT
}

/**
 * Color filter properties
 */
data class ColorFilter(
    val type: FilterType,
    val intensity: AnimatableProperty = AnimatableProperty(defaultValue = 0f)
)

/**
 * Available color filter types
 */
enum class FilterType {
    BRIGHTNESS,
    CONTRAST,
    SATURATION,
    HUE,
    SEPIA,
    BLUR
}