package com.videoeditor.alightmotion.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoeditor.alightmotion.model.Template
import com.videoeditor.alightmotion.model.TemplateCategory
import com.videoeditor.alightmotion.model.ShapeType
import java.util.UUID

/**
 * Modern welcome screen with smooth animations and template selection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    onCreateBlankProject: () -> Unit,
    onImportProject: () -> Unit,
    onUseTemplate: (Template) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(TemplateCategory.SOCIAL_MEDIA) }
    var showCreateOptions by remember { mutableStateOf(false) }
    
    // Animated background gradient
    val infiniteTransition = rememberInfiniteTransition()
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Animated background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1A1A2E),
                            Color(0xFF16213E),
                            Color(0xFF0F3460),
                            Color(0xFF533483)
                        ),
                        start = androidx.compose.ui.geometry.Offset(
                            gradientOffset * 1000f,
                            0f
                        ),
                        end = androidx.compose.ui.geometry.Offset(
                            (gradientOffset + 1f) * 1000f,
                            1000f
                        )
                    )
                )
        )
        
        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // Header
            item {
                WelcomeHeader()
            }
            
            // Quick Actions
            item {
                QuickActionsSection(
                    onCreateBlankProject = onCreateBlankProject,
                    onImportProject = onImportProject,
                    showCreateOptions = showCreateOptions,
                    onToggleCreateOptions = { showCreateOptions = !showCreateOptions }
                )
            }
            
            // Template Categories
            item {
                TemplateCategoriesSection(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it }
                )
            }
            
            // Templates Grid
            item {
                TemplatesGrid(
                    category = selectedCategory,
                    onTemplateSelected = onUseTemplate
                )
            }
            
            // Recent Projects (placeholder)
            item {
                RecentProjectsSection()
            }
        }
    }
}

@Composable
private fun WelcomeHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Animated logo/icon
        val infiniteTransition = rememberInfiniteTransition()
        val logoScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutCubic),
                repeatMode = RepeatMode.Reverse
            )
        )
        
        Icon(
            imageVector = Icons.Default.VideoLibrary,
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .scale(logoScale),
            tint = Color.White
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Video Editor Pro",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        
        Text(
            text = "Create stunning videos with professional tools",
            fontSize = 16.sp,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun QuickActionsSection(
    onCreateBlankProject: () -> Unit,
    onImportProject: () -> Unit,
    showCreateOptions: Boolean,
    onToggleCreateOptions: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Get Started",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Main action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Create New Project Button
            Button(
                onClick = onToggleCreateOptions,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New", fontSize = 16.sp)
            }
            
            // Import Project Button
            OutlinedButton(
                onClick = onImportProject,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Default.Upload,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import", fontSize = 16.sp)
            }
        }
        
        // Expanded create options
        AnimatedVisibility(
            visible = showCreateOptions,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                CreateOptionCard(
                    icon = Icons.Default.VideoLibrary,
                    title = "Blank Video Project",
                    subtitle = "Start with a clean canvas",
                    onClick = onCreateBlankProject,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                CreateOptionCard(
                    icon = Icons.Default.Image,
                    title = "Photo Slideshow",
                    subtitle = "Create from your photos",
                    onClick = { /* TODO */ },
                    color = MaterialTheme.colorScheme.secondary
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                CreateOptionCard(
                    icon = Icons.Default.AudioFile,
                    title = "Audio Visualizer",
                    subtitle = "Sync with your music",
                    onClick = { /* TODO */ },
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun CreateOptionCard(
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
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = color.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                tint = color
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun TemplateCategoriesSection(
    selectedCategory: TemplateCategory,
    onCategorySelected: (TemplateCategory) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Templates",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(TemplateCategory.values()) { category ->
                CategoryChip(
                    category = category,
                    isSelected = selectedCategory == category,
                    onClick = { onCategorySelected(category) }
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: TemplateCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.White.copy(alpha = 0.1f)
    }
    
    val textColor = if (isSelected) {
        Color.White
    } else {
        Color.White.copy(alpha = 0.8f)
    }
    
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
        }
    ) {
        Text(
            text = category.name.replace("_", " "),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun TemplatesGrid(
    category: TemplateCategory,
    onTemplateSelected: (Template) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "${category.name.replace("_", " ")} Templates",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Generate sample templates for the selected category
        val templates = remember(category) {
            generateSampleTemplates(category)
        }
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(templates) { template ->
                TemplateCard(
                    template = template,
                    onClick = { onTemplateSelected(template) }
                )
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: Template,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // Template thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (template.category) {
                        TemplateCategory.SOCIAL_MEDIA -> Icons.Default.Share
                        TemplateCategory.PRESENTATION -> Icons.Default.Presentation
                        TemplateCategory.MUSIC_VIDEO -> Icons.Default.MusicNote
                        TemplateCategory.TRAVEL -> Icons.Default.Flight
                        TemplateCategory.BUSINESS -> Icons.Default.Business
                        TemplateCategory.CREATIVE -> Icons.Default.Palette
                        TemplateCategory.WEDDING -> Icons.Default.Favorite
                        TemplateCategory.EVENT -> Icons.Default.Event
                        TemplateCategory.PRODUCT -> Icons.Default.ShoppingCart
                        TemplateCategory.PERSONAL -> Icons.Default.Person
                    },
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = Color.White
                )
            }
            
            // Template info
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = template.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Text(
                    text = template.description,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = "${template.durationMs / 1000}s",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Text(
                        text = "${template.width}×${template.height}",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentProjectsSection() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Recent Projects",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Placeholder for recent projects
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.05f)
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = Color.White.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = "No recent projects",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

/**
 * Generate sample templates for different categories
 */
private fun generateSampleTemplates(category: TemplateCategory): List<Template> {
    return when (category) {
        TemplateCategory.SOCIAL_MEDIA -> listOf(
            Template(
                id = UUID.randomUUID().toString(),
                name = "Instagram Story",
                description = "Perfect for social media stories",
                thumbnailPath = "",
                category = category,
                width = 1080,
                height = 1920,
                durationMs = 15000L
            ),
            Template(
                id = UUID.randomUUID().toString(),
                name = "TikTok Video",
                description = "Optimized for short-form content",
                thumbnailPath = "",
                category = category,
                width = 1080,
                height = 1920,
                durationMs = 60000L
            )
        )
        TemplateCategory.PRESENTATION -> listOf(
            Template(
                id = UUID.randomUUID().toString(),
                name = "Business Presentation",
                description = "Professional business slides",
                thumbnailPath = "",
                category = category,
                width = 1920,
                height = 1080,
                durationMs = 300000L
            )
        )
        TemplateCategory.MUSIC_VIDEO -> listOf(
            Template(
                id = UUID.randomUUID().toString(),
                name = "Music Visualizer",
                description = "Sync with your music",
                thumbnailPath = "",
                category = category,
                width = 1920,
                height = 1080,
                durationMs = 180000L
            )
        )
        else -> listOf(
            Template(
                id = UUID.randomUUID().toString(),
                name = "Sample Template",
                description = "A sample template for ${category.name.lowercase()}",
                thumbnailPath = "",
                category = category
            )
        )
    }
}
