package com.videoeditor.alightmotion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoeditor.alightmotion.model.Layer
import com.videoeditor.alightmotion.model.LayerType
import com.videoeditor.alightmotion.model.Project

/**
 * Timeline composable for displaying and editing the video timeline
 */
@Composable
fun TimelineComposable(
    project: Project,
    currentTimeMs: Long,
    onSeek: (Long) -> Unit,
    onLayerSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val timelineHeight = 60.dp
    val layerHeight = 40.dp
    
    // Calculate pixels per millisecond for timeline scaling
    val pixelsPerMs = remember(project.durationMs) {
        if (project.durationMs > 0) 1f / 1000f else 0f
    }
    
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(8.dp)
    ) {
        // Timeline header with time markers
        TimelineHeader(
            durationMs = project.durationMs,
            currentTimeMs = currentTimeMs,
            pixelsPerMs = pixelsPerMs,
            onSeek = onSeek,
            modifier = Modifier
                .fillMaxWidth()
                .height(timelineHeight)
        )
        
        // Layer tracks
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(project.layers) { layer ->
                LayerTrack(
                    layer = layer,
                    durationMs = project.durationMs,
                    currentTimeMs = currentTimeMs,
                    pixelsPerMs = pixelsPerMs,
                    onLayerSelected = { onLayerSelected(layer.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(layerHeight)
                )
            }
        }
    }
}

@Composable
private fun TimelineHeader(
    durationMs: Long,
    currentTimeMs: Long,
    pixelsPerMs: Float,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val timelineWidthPx = size.width
                    val clickedTimeMs = (change.position.x / timelineWidthPx * durationMs).toLong()
                    onSeek(clickedTimeMs.coerceIn(0L, durationMs))
                }
            }
    ) {
        drawTimelineHeader(
            durationMs = durationMs,
            currentTimeMs = currentTimeMs,
            density = density
        )
    }
}

private fun DrawScope.drawTimelineHeader(
    durationMs: Long,
    currentTimeMs: Long,
    density: androidx.compose.ui.unit.Density
) {
    val width = size.width
    val height = size.height
    
    // Draw background
    drawRect(
        color = Color.Gray.copy(alpha = 0.2f),
        size = size
    )
    
    // Draw time markers
    val markerInterval = 5000L // 5 seconds
    var timeMs = 0L
    while (timeMs <= durationMs) {
        val x = (timeMs.toFloat() / durationMs) * width
        
        drawLine(
            color = Color.Gray,
            start = Offset(x, 0f),
            end = Offset(x, height * 0.3f),
            strokeWidth = 1.dp.toPx()
        )
        
        timeMs += markerInterval
    }
    
    // Draw playhead
    if (durationMs > 0) {
        val playheadX = (currentTimeMs.toFloat() / durationMs) * width
        drawLine(
            color = Color.Red,
            start = Offset(playheadX, 0f),
            end = Offset(playheadX, height),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
private fun LayerTrack(
    layer: Layer,
    durationMs: Long,
    currentTimeMs: Long,
    pixelsPerMs: Float,
    onLayerSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layerColor = remember(layer.type) {
        when (layer.type) {
            LayerType.VIDEO -> Color.Blue
            LayerType.IMAGE -> Color.Green
            LayerType.TEXT -> Color.Magenta
            LayerType.SHAPE -> Color.Cyan
            LayerType.AUDIO -> Color(0xFFFF9800) // Orange color
        }
    }
    
    Box(
        modifier = modifier
            .background(Color.Gray.copy(alpha = 0.1f))
    ) {
        // Layer background track
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        )
        
        // Layer content block
        if (durationMs > 0) {
            val startPercent = layer.startTimeMs.toFloat() / durationMs
            val widthPercent = layer.durationMs.toFloat() / durationMs
            
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(widthPercent)
                    .offset(x = (startPercent * 100).dp) // Simplified offset calculation
                    .clip(RoundedCornerShape(4.dp))
                    .background(layerColor.copy(alpha = 0.7f))
                    .clickable { onLayerSelected() }
                    .padding(4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = layer.name,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
        
        // Layer selection indicator
        if (layer.isActiveAt(currentTimeMs)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.2f))
            )
        }
    }
}

/**
 * Convert milliseconds to a readable time format (MM:SS)
 */
private fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}