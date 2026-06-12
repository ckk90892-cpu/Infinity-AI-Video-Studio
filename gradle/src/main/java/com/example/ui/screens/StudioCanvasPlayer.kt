package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoProject
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun StudioCanvasPlayer(
    project: VideoProject,
    modifier: Modifier = Modifier
) {
    val frames = remember(project) {
        if (project.storyboardFrames.isNotEmpty()) {
            project.storyboardFrames.split("||")
        } else {
            listOf(
                "Loading sequence coordinates...",
                "Synthesizing primary keyframe visual layers...",
                "Assembling deep optical flow channels...",
                "Finalizing high-resolution rendering filters..."
            )
        }
    }

    var isPlaying by remember { mutableStateOf(true) }
    var currentProgress by remember { mutableFloatStateOf(0f) }

    // Convert length to seconds
    val maxSeconds = remember(project.length) {
        when {
            project.length.contains("5 Second") -> 5
            project.length.contains("10 Second") -> 10
            project.length.contains("20 Second") -> 20
            project.length.contains("30 Second") -> 30
            project.length.contains("1 Min") -> 60
            project.length.contains("2 Min") -> 120
            project.length.contains("5 Min") -> 300
            else -> 10
        }
    }

    // Progression timer loop
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            val stepTimeMs = 100L
            val stepSize = stepTimeMs.toFloat() / (maxSeconds * 1000f)
            while (isPlaying) {
                delay(stepTimeMs)
                currentProgress = (currentProgress + stepSize)
                if (currentProgress >= 1.0f) {
                    currentProgress = 0f
                }
            }
        }
    }

    // Determine active frame based on progress
    val activeFrameIndex = remember(currentProgress, frames.size) {
        val calculated = (currentProgress * frames.size).toInt().coerceIn(0, frames.lastIndex)
        calculated
    }

    // Canvas panning/zooming animation values based on settings
    val cameraDriftX = remember(project.cameraPan) { project.cameraPan * 18f }
    val cameraDriftY = remember(project.cameraZoom) { project.cameraZoom * 12f }
    val cameraSpin = remember(project.cameraRotate) { project.cameraRotate * 9f }

    // Pulsing audio animation state
    val infiniteTransition = rememberInfiniteTransition(label = "audio_spec")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .testTag("cinematic_canvas_player")
    ) {
        // Player header with tags
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(if (isPlaying) Color.Green else Color.Red, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "INFINITY CINEMA ENGINE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.2.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = project.resolution,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Ratio adaptive container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            // Simulated Video Stream
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Apply simulated camera motion based on advanced controls
                        translationX = cameraDriftX * currentProgress
                        translationY = cameraDriftY * currentProgress
                        rotationZ = cameraSpin * currentProgress
                        scaleX = 1.0f + (project.cameraZoom * 0.05f * currentProgress)
                        scaleY = 1.0f + (project.cameraZoom * 0.05f * currentProgress)
                    },
                contentAlignment = Alignment.Center
            ) {
                // Rich background gradient shifting corresponding to selected style
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = when (project.style) {
                                    "Realistic" -> listOf(Color(0xFF2C3E50), Color(0xFF0F2027))
                                    "Cinematic" -> listOf(Color(0xFF1F1C2C), Color(0xFF928DAB).copy(alpha = 0.2f))
                                    "Anime" -> listOf(Color(0xFFFF5F6D), Color(0xFFFFC371).copy(alpha = 0.2f))
                                    "Pixar", "Disney" -> listOf(Color(0xFF11998e), Color(0xFF38ef7d).copy(alpha = 0.2f))
                                    "Ghibli" -> listOf(Color(0xFF1D976C), Color(0xFF93F9B9).copy(alpha = 0.2f))
                                    "Cyberpunk" -> listOf(Color(0xFF8A2387), Color(0xFFE94057).copy(alpha = 0.2f))
                                    "Fantasy" -> listOf(Color(0xFF4A0E4E), Color(0xFFE44D26).copy(alpha = 0.2f))
                                    "Horror" -> listOf(Color(0xFF430807), Color(0xFF000000))
                                    else -> listOf(Color(0xFF141E30), Color(0xFF243B55))
                                },
                                center = Offset(400f, 300f),
                                radius = 600f
                            )
                        )
                )

                // Dynamic background atmospheric graphics mimicking camera drifting motion
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pointsCount = 15
                    for (i in 0 until pointsCount) {
                        val phase = (currentProgress * 2f * Math.PI + i).toFloat()
                        val x = (size.width / (pointsCount + 1)) * (i + 1) + sin(phase) * 45f
                        val y = (size.height / 2f) + sin(phase + i) * 60f
                        drawCircle(
                            color = when (project.style) {
                                "Cyberpunk" -> Color(0xFF00E5FF).copy(alpha = 0.15f)
                                "Ghibli" -> Color(0xFF76FF03).copy(alpha = 0.15f)
                                "Anime" -> Color(0xFFFF4081).copy(alpha = 0.15f)
                                "Fantasy" -> Color(0xFFE040FB).copy(alpha = 0.15f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                            radius = 16f + (phase % 12f) * 2f,
                            center = Offset(x, y)
                        )
                    }
                }

                // Storyboard subtitle text frame with slide animations
                Crossfade(
                    targetState = activeFrameIndex,
                    animationSpec = tween(600),
                    label = "story_frame"
                ) { index ->
                    val frameText = frames.getOrNull(index) ?: ""
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = frameText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp,
                                lineHeight = 24.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }

            // Aspect Ratio Crop Overlays (16:9, 9:16, 1:1, etc.)
            // We draw custom cropping boxes directly based on chosen aspect ratio to simulate professional layout viewfinders
            val activeRatio = project.getAspectRatioFloat()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                // If Aspect Ratio is 9:16, overlay dark panels left & right
                if (project.aspectRatio == "9:16") {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                        Box(
                            modifier = Modifier
                                .width(135.dp)
                                .fillMaxHeight()
                                .border(1.dp, Color.White.copy(alpha = 0.2f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                    }
                } else if (project.aspectRatio == "1:1") {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                        Box(
                            modifier = Modifier
                                .width(240.dp)
                                .fillMaxHeight()
                                .border(1.dp, Color.White.copy(alpha = 0.2f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                    }
                } else if (project.aspectRatio == "21:9") {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                        Box(
                            modifier = Modifier
                                .height(102.dp)
                                .fillMaxWidth()
                                .border(1.dp, Color.White.copy(alpha = 0.2f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.82f))
                        )
                    }
                }
            }

            // Live Timecode Overlay
            val totalSec = maxSeconds
            val currentSec = (currentProgress * totalSec).toInt()
            val currentMs = ((currentProgress * totalSec * 1000) % 1000).toInt() / 10
            val timecodeStr = String.format("%02d:%02d.%02d", currentSec / 60, currentSec % 60, currentMs)
            
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "TC $timecodeStr",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFF5252),
                    fontWeight = FontWeight.Bold
                )
            }

            // Watermark Logo
            Text(
                text = "INFINITY AI STUDIO",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Black,
                fontSize = 8.sp,
                letterSpacing = 2.sp,
                color = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )

            // Live Audio Spectrum Visualizer (Simulates lip sync, voiceover or background music)
            if (isPlaying && (project.voiceOverText.isNotEmpty() || project.backgroundMusic.isNotEmpty())) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Audio track active",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(end = 2.dp)
                    )
                    repeat(6) { index ->
                        val itemHeight = remember(index) { (10 + (index * 6) % 16).dp }
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(itemHeight * pulseScale)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Progress playbar slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { isPlaying = !isPlaying },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause video" else "Play video",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Time Slider Channel
            Slider(
                value = currentProgress,
                onValueChange = {
                    isPlaying = false
                    currentProgress = it
                },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Text timer
            val totalSec = maxSeconds
            val currentSec = (currentProgress * totalSec).toInt()
            Text(
                text = "${currentSec}s / ${totalSec}s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Storyboard frames stepping indicator dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(frames.size) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (activeFrameIndex == index) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeFrameIndex == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                        .clickable {
                            isPlaying = false
                            currentProgress = index.toFloat() / frames.size.toFloat()
                        }
                )
            }
        }
    }
}
