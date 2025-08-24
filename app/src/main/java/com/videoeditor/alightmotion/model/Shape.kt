package com.videoeditor.alightmotion.model

/**
 * Represents a geometric shape that can be added to the project
 */
data class Shape(
    val id: String,
    val name: String,
    val type: ShapeType,
    val startTimeMs: Long,
    val durationMs: Long,
    val zIndex: Int,
    
    // Position and transform
    val positionX: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val positionY: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val scaleX: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    val scaleY: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    val rotation: AnimatableProperty = AnimatableProperty(defaultValue = 0f),
    val opacity: AnimatableProperty = AnimatableProperty(defaultValue = 1f),
    
    // Shape-specific properties
    val fillColor: Int = 0xFFFFFFFF.toInt(),
    val strokeColor: Int = 0xFF000000.toInt(),
    val strokeWidth: Float = 2f,
    val cornerRadius: Float = 0f, // For rounded rectangles
    
    // Size properties
    val width: Float = 100f,
    val height: Float = 100f,
    
    // State
    var isVisible: Boolean = true,
    var isLocked: Boolean = false
) {
    /**
     * Get the end time of this shape
     */
    val endTimeMs: Long
        get() = startTimeMs + durationMs
    
    /**
     * Check if this shape is active at a specific time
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
 * Types of shapes supported
 */
enum class ShapeType {
    RECTANGLE,
    CIRCLE,
    ELLIPSE,
    TRIANGLE,
    STAR,
    POLYGON,
    LINE,
    ARROW,
    HEART,
    CUSTOM
}

/**
 * Predefined shape presets for quick access
 */
object ShapePresets {
    val basicShapes = listOf(
        ShapeType.RECTANGLE,
        ShapeType.CIRCLE,
        ShapeType.TRIANGLE,
        ShapeType.LINE
    )
    
    val decorativeShapes = listOf(
        ShapeType.STAR,
        ShapeType.HEART,
        ShapeType.POLYGON,
        ShapeType.ARROW
    )
    
    val allShapes = ShapeType.values().toList()
}
