package com.videoeditor.alightmotion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import com.videoeditor.alightmotion.ui.EditorCanvas
import com.videoeditor.alightmotion.ui.TimelineComposable
import com.videoeditor.alightmotion.ui.ImportDialog
import com.videoeditor.alightmotion.ui.WelcomeScreen
import com.videoeditor.alightmotion.ui.ModernToolbar
import com.videoeditor.alightmotion.viewmodel.VideoEditorViewModel
import com.videoeditor.alightmotion.ui.theme.VideoEditorTheme
import com.videoeditor.alightmotion.model.MediaItem
import com.videoeditor.alightmotion.model.Template
import com.videoeditor.alightmotion.model.ShapeType

class MainActivity : ComponentActivity() {
    
    private val viewModel: VideoEditorViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            VideoEditorTheme {
                VideoEditorApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorApp(viewModel: VideoEditorViewModel) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.WELCOME) }
    var showImportDialog by remember { mutableStateOf(false) }
    
    // Animated transitions between screens
    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            slideInHorizontally(
                animationSpec = tween(500, easing = EaseInOutCubic),
                initialOffsetX = { fullWidth -> fullWidth }
            ) + fadeIn(
                animationSpec = tween(500)
            ) with slideOutHorizontally(
                animationSpec = tween(500, easing = EaseInOutCubic),
                targetOffsetX = { fullWidth -> -fullWidth }
            ) + fadeOut(
                animationSpec = tween(500)
            )
        }
    ) { screen ->
        when (screen) {
            AppScreen.WELCOME -> {
                WelcomeScreen(
                    onCreateBlankProject = {
                        viewModel.createNewProject("New Project")
                        currentScreen = AppScreen.EDITOR
                    },
                    onImportProject = {
                        showImportDialog = true
                    },
                    onUseTemplate = { template ->
                        viewModel.createProjectFromTemplate(template)
                        currentScreen = AppScreen.EDITOR
                    }
                )
            }
            AppScreen.EDITOR -> {
                VideoEditorScreen(
                    viewModel = viewModel,
                    onBackToWelcome = {
                        currentScreen = AppScreen.WELCOME
                    },
                    onShowImportDialog = {
                        showImportDialog = true
                    }
                )
            }
        }
    }
    
    // Import Dialog (shown from both screens)
    if (showImportDialog) {
        ImportDialog(
            onDismiss = { showImportDialog = false },
            onMediaSelected = { mediaItems ->
                // Handle imported media
                mediaItems.forEach { mediaItem ->
                    when (mediaItem.type) {
                        com.videoeditor.alightmotion.model.MediaType.VIDEO -> {
                            viewModel.addVideoLayer(mediaItem.path)
                        }
                        com.videoeditor.alightmotion.model.MediaType.IMAGE -> {
                            viewModel.addImageLayer(mediaItem.path)
                        }
                        com.videoeditor.alightmotion.model.MediaType.AUDIO -> {
                            viewModel.addAudioLayer(mediaItem.path)
                        }
                    }
                }
                showImportDialog = false
                
                // If we're on welcome screen, go to editor
                if (currentScreen == AppScreen.WELCOME) {
                    currentScreen = AppScreen.EDITOR
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(
    viewModel: VideoEditorViewModel,
    onBackToWelcome: () -> Unit,
    onShowImportDialog: () -> Unit
) {
    val context = LocalContext.current
    val project by viewModel.project.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentTimeMs by viewModel.currentTimeMs.collectAsState()
    
    // Import dialog state
    var showImportDialog by remember { mutableStateOf(false) }
    
    // Initialize project if none exists
    LaunchedEffect(Unit) {
        if (project == null) {
            viewModel.createNewProject("New Project")
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Modern Toolbar
        ModernToolbar(
            onImportMedia = onShowImportDialog,
            onAddShape = { shapeType ->
                viewModel.addShape(shapeType)
            },
            onAddText = {
                viewModel.addTextLayer("New Text")
            },
            onAddAudio = onShowImportDialog,
            onUndo = { viewModel.undo() },
            onRedo = { viewModel.redo() },
            onExport = { viewModel.exportProject() },
            canUndo = viewModel.canUndo(),
            canRedo = viewModel.canRedo()
        )
        
        // Main content area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Video canvas
            AndroidView(
                factory = { context ->
                    EditorCanvas(context).apply {
                        setViewModel(viewModel)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // Loading indicator
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 4.dp
                    )
                }
            }
            
            // Back to welcome button (top-left corner)
            IconButton(
                onClick = onBackToWelcome,
                modifier = Modifier
                    .padding(16.dp)
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        androidx.compose.foundation.shape.CircleShape
                    )
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back to Welcome",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        
        // Playback controls
        PlaybackControls(
            isPlaying = isPlaying,
            currentTimeMs = currentTimeMs,
            duration = project?.durationMs ?: 0L,
            onPlayPause = {
                if (isPlaying) {
                    viewModel.pause()
                } else {
                    viewModel.play()
                }
            },
            onSeek = { timeMs ->
                viewModel.seekTo(timeMs)
            }
        )
        
        // Timeline
        project?.let { proj ->
            TimelineComposable(
                project = proj,
                currentTimeMs = currentTimeMs,
                onSeek = { timeMs ->
                    viewModel.seekTo(timeMs)
                },
                onLayerSelected = { layerId ->
                    // TODO: Handle layer selection
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        }
    }
    
    // Error handling
    errorMessage?.let { message ->
        LaunchedEffect(message) {
            // Show error snackbar or dialog
            viewModel.clearError()
        }
    }
    
    // Import Dialog
    if (showImportDialog) {
        ImportDialog(
            onDismiss = { showImportDialog = false },
            onMediaSelected = { mediaItems ->
                // Handle imported media
                mediaItems.forEach { mediaItem ->
                    when (mediaItem.type) {
                        com.videoeditor.alightmotion.model.MediaType.VIDEO -> {
                            // Add video layer
                            viewModel.addVideoLayer(mediaItem.path)
                        }
                        com.videoeditor.alightmotion.model.MediaType.IMAGE -> {
                            // Add image layer
                            viewModel.addImageLayer(mediaItem.path)
                        }
                        com.videoeditor.alightmotion.model.MediaType.AUDIO -> {
                            // Add audio layer
                            viewModel.addAudioLayer(mediaItem.path)
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    currentTimeMs: Long,
    duration: Long,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Seek bar
            if (duration > 0) {
                val progress = (currentTimeMs.toFloat() / duration).coerceIn(0f, 1f)
                
                Slider(
                    value = progress,
                    onValueChange = { newProgress ->
                        val newTime = (newProgress * duration).toLong()
                        onSeek(newTime)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Time display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(currentTimeMs),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = formatTime(duration),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                // Play/Pause button
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            androidx.compose.foundation.shape.CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isPlaying) {
                            Icons.Default.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(28.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VideoEditorScreenPreview() {
    VideoEditorTheme {
        // Preview with mock data
    }
}

/**
 * App screens
 */
sealed class AppScreen {
    object WELCOME : AppScreen()
    object EDITOR : AppScreen()
}

/**
 * Format time in MM:SS format
 */
private fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}