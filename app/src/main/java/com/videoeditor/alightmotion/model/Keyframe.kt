package com.videoeditor.alightmotion.model

/**
 * Represents a keyframe for animating layer properties over time
 */
data class Keyframe(
    val timeMs: Long,           // Time position in milliseconds
    val value: Float,           // The value at this keyframe
    val interpolationType: InterpolationType = InterpolationType.LINEAR
)

/**
 * Types of interpolation between keyframes
 */
enum class InterpolationType {
    LINEAR,
    EASE_IN,
    EASE_OUT,
    EASE_IN_OUT,
    BEZIER
}

/**
 * Represents an animatable property with keyframes
 */
data class AnimatableProperty(
    val keyframes: MutableList<Keyframe> = mutableListOf(),
    val defaultValue: Float = 0f
) {
    
    /**
     * Add a keyframe to this property
     */
    fun addKeyframe(keyframe: Keyframe) {
        keyframes.add(keyframe)
        keyframes.sortBy { it.timeMs }
    }
    
    /**
     * Remove a keyframe at specified time
     */
    fun removeKeyframe(timeMs: Long) {
        keyframes.removeAll { it.timeMs == timeMs }
    }
    
    /**
     * Get the interpolated value at a specific time
     */
    fun getValueAtTime(timeMs: Long): Float {
        if (keyframes.isEmpty()) return defaultValue
        
        // Find surrounding keyframes
        val before = keyframes.lastOrNull { it.timeMs <= timeMs }
        val after = keyframes.firstOrNull { it.timeMs > timeMs }
        
        return when {
            before == null -> keyframes.first().value
            after == null -> keyframes.last().value
            before.timeMs == timeMs -> before.value
            else -> {
                // Linear interpolation for now
                val progress = (timeMs - before.timeMs).toFloat() / (after.timeMs - before.timeMs)
                before.value + (after.value - before.value) * progress
            }
        }
    }
}