package com.videoeditor.alightmotion.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoeditor.alightmotion.model.ShapeType
import com.videoeditor.alightmotion.model.ShapePresets

/**
 * Modern toolbar with smooth animations and professional tools
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernToolbar(
    onImportMedia: () -> Unit,
    onAddShape: (ShapeType) -> Unit,
    onAddText: () -> Unit,
    onAddAudio: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExport: () -> Unit,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    modifier: Modifier = Modifier
) {
    var showShapePanel by remember { mutableStateOf(false) }
    var showToolsPanel by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
            )
            .padding(16.dp)
    ) {
        // Main toolbar row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side - Project info and undo/redo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Project info
                ProjectInfoCard()
                
                // Undo/Redo buttons
                UndoRedoButtons(
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onUndo = onUndo,
                    onRedo = onRedo
                )
            }
            
            // Center - Main tools
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Import Media Button
                ToolbarButton(
                    icon = Icons.Default.Add,
                    label = "Import",
                    onClick = onImportMedia,
                    color = MaterialTheme.colorScheme.primary,
                    isPrimary = true
                )
                
                // Add Shape Button
                ToolbarButton(
                    icon = Icons.Default.ShapeLine,
                    label = "Shapes",
                    onClick = { showShapePanel = !showShapePanel },
                    color = MaterialTheme.colorScheme.secondary
                )
                
                // Add Text Button
                ToolbarButton(
                    icon = Icons.Default.TextFields,
                    label = "Text",
                    onClick = onAddText,
                    color = MaterialTheme.colorScheme.tertiary
                )
                
                // Add Audio Button
                ToolbarButton(
                    icon = Icons.Default.AudioFile,
                    label = "Audio",
                    onClick = onAddAudio,
                    color = MaterialTheme.colorScheme.error
                )
                
                // More Tools Button
                ToolbarButton(
                    icon = Icons.Default.MoreVert,
                    label = "More",
                    onClick = { showToolsPanel = !showToolsPanel },
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Right side - Export and settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Export Button
                ToolbarButton(
                    icon = Icons.Default.Download,
                    label = "Export",
                    onClick = onExport,
                    color = MaterialTheme.colorScheme.primary,
                    isPrimary = true
                )
                
                // Settings Button
                ToolbarButton(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    onClick = { /* TODO */ },
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        
        // Shape Panel
        AnimatedVisibility(
            visible = showShapePanel,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            ShapePanel(
                onShapeSelected = { shapeType ->
                    onAddShape(shapeType)
                    showShapePanel = false
                }
            )
        }
        
        // Tools Panel
        AnimatedVisibility(
            visible = showToolsPanel,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            ToolsPanel()
        }
    }
}

@Composable
private fun ProjectInfoCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.VideoLibrary,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column {
                Text(
                    text = "New Project",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "1920×1080 • 30fps",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun UndoRedoButtons(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onUndo,
            enabled = canUndo
        ) {
            Icon(
                Icons.Default.Undo,
                contentDescription = "Undo",
                tint = if (canUndo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
        
        IconButton(
            onClick = onRedo,
            enabled = canRedo
        ) {
            Icon(
                Icons.Default.Redo,
                contentDescription = "Redo",
                tint = if (canRedo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color,
    isPrimary: Boolean = false,
    modifier: Modifier = Modifier
) {
    val buttonColor = if (isPrimary) {
        color
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    val textColor = if (isPrimary) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    
    val borderColor = if (isPrimary) {
        Color.Transparent
    } else {
        color.copy(alpha = 0.3f)
    }
    
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = textColor
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

@Composable
private fun ShapePanel(
    onShapeSelected: (ShapeType) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Add Shapes",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Basic Shapes
            Text(
                text = "Basic Shapes",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                ShapePresets.basicShapes.forEach { shapeType ->
                    ShapeButton(
                        shapeType = shapeType,
                        onClick = { onShapeSelected(shapeType) }
                    )
                }
            }
            
            // Decorative Shapes
            Text(
                text = "Decorative Shapes",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ShapePresets.decorativeShapes) { shapeType ->
                    ShapeButton(
                        shapeType = shapeType,
                        onClick = { onShapeSelected(shapeType) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShapeButton(
    shapeType: ShapeType,
    onClick: () -> Unit
) {
    val shapeIcon = when (shapeType) {
        ShapeType.RECTANGLE -> Icons.Default.CropSquare
        ShapeType.CIRCLE -> Icons.Default.Circle
        ShapeType.TRIANGLE -> Icons.Default.ChangeHistory
        ShapeType.LINE -> Icons.Default.Remove
        ShapeType.STAR -> Icons.Default.Star
        ShapeType.HEART -> Icons.Default.Favorite
        ShapeType.POLYGON -> Icons.Default.Pentagon
        ShapeType.ARROW -> Icons.Default.ArrowForward
        ShapeType.ELLIPSE -> Icons.Default.Oval
        ShapeType.CUSTOM -> Icons.Default.Create
    }
    
    val shapeColor = when (shapeType) {
        ShapeType.RECTANGLE -> MaterialTheme.colorScheme.primary
        ShapeType.CIRCLE -> MaterialTheme.colorScheme.secondary
        ShapeType.TRIANGLE -> MaterialTheme.colorScheme.tertiary
        ShapeType.LINE -> MaterialTheme.colorScheme.error
        ShapeType.STAR -> Color(0xFFFFD700)
        ShapeType.HEART -> Color(0xFFFF69B4)
        ShapeType.POLYGON -> Color(0xFF9370DB)
        ShapeType.ARROW -> Color(0xFF32CD32)
        ShapeType.ELLIPSE -> Color(0xFFFF8C00)
        ShapeType.CUSTOM -> MaterialTheme.colorScheme.onSurface
    }
    
    Card(
        modifier = Modifier
            .size(60.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = shapeColor.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, shapeColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = shapeIcon,
                contentDescription = shapeType.name,
                modifier = Modifier.size(28.dp),
                tint = shapeColor
            )
        }
    }
}

@Composable
private fun ToolsPanel() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "More Tools",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tool categories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ToolCategory(
                    title = "Effects",
                    tools = listOf(
                        "Filters" to Icons.Default.FilterAlt,
                        "Transitions" to Icons.Default.Animation,
                        "Overlays" to Icons.Default.Layers
                    ),
                    modifier = Modifier.weight(1f)
                )
                
                ToolCategory(
                    title = "Audio",
                    tools = listOf(
                        "Music" to Icons.Default.MusicNote,
                        "Sound Effects" to Icons.Default.VolumeUp,
                        "Voice Over" to Icons.Default.Mic
                    ),
                    modifier = Modifier.weight(1f)
                )
                
                ToolCategory(
                    title = "Export",
                    tools = listOf(
                        "Video" to Icons.Default.VideoFile,
                        "GIF" to Icons.Default.Gif,
                        "Image Sequence" to Icons.Default.PhotoLibrary
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ToolCategory(
    title: String,
    tools: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        tools.forEach { (toolName, icon) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* TODO: Implement tool */ }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = toolName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}
