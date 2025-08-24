package com.videoeditor.alightmotion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.videoeditor.alightmotion.model.MediaItem
import com.videoeditor.alightmotion.model.MediaType
import com.videoeditor.alightmotion.service.MediaPickerService

/**
 * Advanced import dialog with all professional features
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportDialog(
    onDismiss: () -> Unit,
    onMediaSelected: (List<MediaItem>) -> Unit
) {
    val context = LocalContext.current
    val mediaPickerService = remember { MediaPickerService(context) }
    
    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedMedia by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var allMedia by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    
    // Load all media on first launch
    LaunchedEffect(Unit) {
        allMedia = mediaPickerService.getAllMedia()
    }
    
    val filteredMedia = remember(allMedia, searchQuery) {
        if (searchQuery.isEmpty()) {
            allMedia
        } else {
            allMedia.filter { media ->
                media.name.contains(searchQuery, ignoreCase = true) ||
                media.path.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                ImportDialogHeader(
                    onDismiss = onDismiss,
                    onImport = {
                        if (selectedMedia.isNotEmpty()) {
                            onMediaSelected(selectedMedia)
                            onDismiss()
                        }
                    },
                    selectedCount = selectedMedia.size
                )
                
                // Tab Row
                ImportTabs(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
                
                // Search Bar
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
                
                // Content based on selected tab
                when (selectedTab) {
                    0 -> MediaLibraryTab(
                        media = filteredMedia,
                        selectedMedia = selectedMedia,
                        onMediaSelected = { media ->
                            selectedMedia = if (selectedMedia.contains(media)) {
                                selectedMedia - media
                            } else {
                                selectedMedia + media
                            }
                        }
                    )
                    1 -> ImportOptionsTab(
                        onVideoImport = {
                            // This would launch the video picker
                            // For now, we'll simulate it
                        },
                        onImageImport = {
                            // This would launch the image picker
                        },
                        onAudioImport = {
                            // This would launch the audio picker
                        },
                        onCameraCapture = {
                            // This would launch the camera
                        }
                    )
                    2 -> RecentMediaTab(
                        media = allMedia.take(20), // Show recent 20 items
                        selectedMedia = selectedMedia,
                        onMediaSelected = { media ->
                            selectedMedia = if (selectedMedia.contains(media)) {
                                selectedMedia - media
                            } else {
                                selectedMedia + media
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportDialogHeader(
    onDismiss: () -> Unit,
    onImport: () -> Unit,
    selectedCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Import Media",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedCount > 0) {
                Text(
                    text = "$selectedCount selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Button(
                onClick = onImport,
                enabled = selectedCount > 0
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Import")
            }
            
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }
    }
}

@Composable
private fun ImportTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf("Media Library", "Import Options", "Recent")
    
    TabRow(
        selectedTabIndex = selectedTab,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                text = { Text(title) }
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text("Search media files...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
            }
        },
        singleLine = true
    )
}

@Composable
private fun MediaLibraryTab(
    media: List<MediaItem>,
    selectedMedia: List<MediaItem>,
    onMediaSelected: (MediaItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(media) { mediaItem ->
            MediaItemCard(
                mediaItem = mediaItem,
                isSelected = selectedMedia.contains(mediaItem),
                onClick = { onMediaSelected(mediaItem) }
            )
        }
    }
}

@Composable
private fun ImportOptionsTab(
    onVideoImport: () -> Unit,
    onImageImport: () -> Unit,
    onAudioImport: () -> Unit,
    onCameraCapture: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Import Options",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        // Video Import
        ImportOptionCard(
            icon = Icons.Default.VideoLibrary,
            title = "Import Videos",
            subtitle = "Select videos from your gallery",
            onClick = onVideoImport,
            color = MaterialTheme.colorScheme.primary
        )
        
        // Image Import
        ImportOptionCard(
            icon = Icons.Default.Image,
            title = "Import Images",
            subtitle = "Select images from your gallery",
            onClick = onImageImport,
            color = MaterialTheme.colorScheme.secondary
        )
        
        // Audio Import
        ImportOptionCard(
            icon = Icons.Default.AudioFile,
            title = "Import Audio",
            subtitle = "Select audio files from your device",
            onClick = onAudioImport,
            color = MaterialTheme.colorScheme.tertiary
        )
        
        // Camera Capture
        ImportOptionCard(
            icon = Icons.Default.CameraAlt,
            title = "Capture New Media",
            subtitle = "Take photos or record videos",
            onClick = onCameraCapture,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun RecentMediaTab(
    media: List<MediaItem>,
    selectedMedia: List<MediaItem>,
    onMediaSelected: (MediaItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(media) { mediaItem ->
            MediaItemCard(
                mediaItem = mediaItem,
                isSelected = selectedMedia.contains(mediaItem),
                onClick = { onMediaSelected(mediaItem) }
            )
        }
    }
}

@Composable
private fun ImportOptionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = color.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                tint = color
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun MediaItemCard(
    mediaItem: MediaItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        color = when (mediaItem.type) {
                            MediaType.VIDEO -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            MediaType.IMAGE -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                            MediaType.AUDIO -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (mediaItem.type) {
                    MediaType.VIDEO -> Icon(
                        Icons.Default.VideoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    MediaType.IMAGE -> Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    MediaType.AUDIO -> Icon(
                        Icons.Default.AudioFile,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Media Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = mediaItem.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = mediaItem.getFormattedDuration(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    if (mediaItem.isVideo() || mediaItem.isImage()) {
                        Text(
                            text = mediaItem.getFormattedDimensions(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    
                    Text(
                        text = mediaItem.getFormattedSize(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            
            // Selection indicator
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
