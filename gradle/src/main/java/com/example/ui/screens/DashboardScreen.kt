@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import android.widget.Toast
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.SleekLavender
import com.example.ui.theme.SleekDarkPurple
import com.example.ui.theme.SleekGray
import com.example.ui.theme.SleekMediumGray
import com.example.ui.theme.SleekDarkGray
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.VideoProject
import com.example.ui.StudioViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Dashboard),
    CREATE("Create", Icons.Default.VideoCall),
    PROJECTS("Projects", Icons.Default.FolderOpen),
    TEMPLATES("Presets", Icons.Default.Palette),
    MODELS("AI Models", Icons.Default.Memory),
    HELP("Help Center", Icons.AutoMirrored.Filled.HelpOutline),
    SETTINGS("Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: StudioViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    
    // Database states
    val allProjects by viewModel.videoProjects.collectAsStateWithLifecycle()
    val favoritesList by viewModel.favoriteProjects.collectAsStateWithLifecycle()
    
    // Generating pipeline states
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val progress by viewModel.renderingProgress.collectAsStateWithLifecycle()
    val activeGenerating by viewModel.currentGeneratingProject.collectAsStateWithLifecycle()
    val selectedPlayProject by viewModel.selectedProject.collectAsStateWithLifecycle()

    // Form states for creation
    var promptInput by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Cinematic") }
    var selectedResolution by remember { mutableStateOf("1080P") }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }
    var selectedFrameRate by remember { mutableStateOf("30 FPS") }
    var selectedLength by remember { mutableStateOf("10 Seconds") }
    var selectedModel by remember { mutableStateOf("Veo 3") }
    var generationMode by remember { mutableStateOf("Quality Mode") }
    
    // Sliders
    var motionStrength by remember { mutableFloatStateOf(6f) }
    var cameraZoom by remember { mutableFloatStateOf(0f) }
    var cameraPan by remember { mutableFloatStateOf(0f) }
    var cameraRotate by remember { mutableFloatStateOf(0f) }
    var slowMotion by remember { mutableStateOf(false) }
    var hyperMotion by remember { mutableStateOf(false) }
    var faceLock by remember { mutableStateOf(false) }
    var characterConsistency by remember { mutableStateOf(false) }
    var styleLock by remember { mutableStateOf(false) }
    var backgroundLock by remember { mutableStateOf(false) }
    var promptStrength by remember { mutableFloatStateOf(7.5f) }
    var seedValue by remember { mutableStateOf("-1") }
    var negativePrompt by remember { mutableStateOf("") }

    // Audio features
    var voiceOverEnabled by remember { mutableStateOf(false) }
    var voiceOverText by remember { mutableStateOf("") }
    var voiceOverVoice by remember { mutableStateOf("Stella") }
    var backgroundMusicStyle by remember { mutableStateOf("") }
    var soundEffectsEnabled by remember { mutableStateOf(true) }
    var lipSyncEnabled by remember { mutableStateOf(false) }

    // Selected simulation background file path/starter
    var activeCustomImage by remember { mutableStateOf("cosmos_astro") }

    // Floating dialog or sheet details
    var showingProjectPlayer by remember { mutableStateOf(false) }

    // Adaptive screen configuration
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTablet = maxWidth > 680.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                SleekLavender,
                                                SleekDarkPurple
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AllInclusive,
                                    contentDescription = "Infinity Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp).testTag("infinity_logo")
                                )
                            }
                            Column {
                                Text(
                                    text = "Infinity AI Studio",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "UNLIMITED ACCESS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.2.sp,
                                    color = SleekLavender
                                )
                            }
                        }
                    },
                    actions = {
                        if (isGenerating) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Rendering ${(progress * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                // If it is mobile, show bottom navigation bar
                if (!isTablet) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        // Display primary 5 tabs to preserve visual breathing room on smaller screens
                        AppTab.values().take(5).forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // If tablet, display beautiful Side Navigation Rail (All 7 tabs fits perfectly)
                if (isTablet) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.height(8.dp))
                            FloatingActionButton(
                                onClick = { activeTab = AppTab.CREATE },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Create")
                            }
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AppTab.values().forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f),
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                )
                            )
                        }
                    }
                }

                // Main screen view switcher with slide animations
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeTab) {
                        AppTab.HOME -> HomeScreen(
                            onSelectTemplate = { prompt, style, imgPath ->
                                promptInput = prompt
                                selectedStyle = style
                                activeCustomImage = imgPath
                                activeTab = AppTab.CREATE
                                Toast.makeText(context, "Preset style loaded to Studio", Toast.LENGTH_SHORT).show()
                            },
                            allProjects = allProjects,
                            onPlayProject = { proj ->
                                viewModel.selectProject(proj)
                                showingProjectPlayer = true
                            },
                            onTriggerHelp = { activeTab = AppTab.HELP },
                            onTriggerModels = { activeTab = AppTab.MODELS }
                        )

                        AppTab.CREATE -> CreateScreen(
                            promptInput = promptInput,
                            onPromptChange = { promptInput = it },
                            selectedStyle = selectedStyle,
                            onStyleChange = { selectedStyle = it },
                            selectedResolution = selectedResolution,
                            onResolutionChange = { selectedResolution = it },
                            selectedAspectRatio = selectedAspectRatio,
                            onAspectRatioChange = { selectedAspectRatio = it },
                            selectedFrameRate = selectedFrameRate,
                            onFrameRateChange = { selectedFrameRate = it },
                            selectedLength = selectedLength,
                            onLengthChange = { selectedLength = it },
                            selectedModel = selectedModel,
                            onModelChange = { selectedModel = it },
                            generationMode = generationMode,
                            onGenerationModeChange = { generationMode = it },
                            motionStrength = motionStrength,
                            onMotionStrengthChange = { motionStrength = it },
                            cameraZoom = cameraZoom,
                            onCameraZoomChange = { cameraZoom = it },
                            cameraPan = cameraPan,
                            onCameraPanChange = { cameraPan = it },
                            cameraRotate = cameraRotate,
                            onCameraRotateChange = { cameraRotate = it },
                            slowMotion = slowMotion,
                            onSlowMotionChange = { slowMotion = it },
                            hyperMotion = hyperMotion,
                            onHyperMotionChange = { hyperMotion = it },
                            faceLock = faceLock,
                            onFaceLockChange = { faceLock = it },
                            characterConsistency = characterConsistency,
                            onCharacterConsistencyChange = { characterConsistency = it },
                            styleLock = styleLock,
                            onStyleLockChange = { styleLock = it },
                            backgroundLock = backgroundLock,
                            onBackgroundLockChange = { backgroundLock = it },
                            promptStrength = promptStrength,
                            onPromptStrengthChange = { promptStrength = it },
                            seedValue = seedValue,
                            onSeedValueChange = { seedValue = it },
                            negativePrompt = negativePrompt,
                            onNegativePromptChange = { negativePrompt = it },
                            voiceOverEnabled = voiceOverEnabled,
                            onVoiceOverEnabledChange = { voiceOverEnabled = it },
                            voiceOverText = voiceOverText,
                            onVoiceOverTextChange = { voiceOverText = it },
                            voiceOverVoice = voiceOverVoice,
                            onVoiceOverVoiceChange = { voiceOverVoice = it },
                            backgroundMusicStyle = backgroundMusicStyle,
                            onBackgroundMusicStyleChange = { backgroundMusicStyle = it },
                            soundEffectsEnabled = soundEffectsEnabled,
                            onSoundEffectsEnabledChange = { soundEffectsEnabled = it },
                            lipSyncEnabled = lipSyncEnabled,
                            onLipSyncEnabledChange = { lipSyncEnabled = it },
                            activeCustomImage = activeCustomImage,
                            onActiveCustomImageChange = { activeCustomImage = it },
                            isGenerating = isGenerating,
                            progress = progress,
                            activeGenerating = activeGenerating,
                            onTriggerGenerate = {
                                viewModel.generateVideo(
                                    prompt = promptInput,
                                    style = selectedStyle,
                                    resolution = selectedResolution,
                                    aspectRatio = selectedAspectRatio,
                                    frameRate = selectedFrameRate,
                                    length = selectedLength,
                                    modelSelected = selectedModel,
                                    generationMode = generationMode,
                                    motionStrength = motionStrength,
                                    cameraZoom = cameraZoom,
                                    cameraPan = cameraPan,
                                    cameraRotate = cameraRotate,
                                    slowMotion = slowMotion,
                                    hyperMotion = hyperMotion,
                                    faceLock = faceLock,
                                    characterConsistency = characterConsistency,
                                    styleLock = styleLock,
                                    backgroundLock = backgroundLock,
                                    promptStrength = promptStrength,
                                    seed = seedValue.toLongOrNull() ?: -1L,
                                    voiceOverText = if (voiceOverEnabled) voiceOverText else "",
                                    voiceOverVoice = if (voiceOverEnabled) voiceOverVoice else "",
                                    backgroundMusic = backgroundMusicStyle,
                                    soundEffects = if (soundEffectsEnabled) "HQ FX On" else "Off",
                                    imageLocalPath = activeCustomImage,
                                    onComplete = { proj ->
                                        showingProjectPlayer = true
                                    }
                                )
                            },
                            onOptimizePrompt = {
                                val improvements = listOf(
                                    "Add photorealistic volumetric sun shafts grazing through detailed textures.",
                                    "Stellar orbital slow slide, 8K, highly detailed matte painting backdrop.",
                                    "Shifting neon shadows, sharp anamorphic camera flares, IMAX dynamic scale.",
                                    "Cozy atmospheric embers floating gently up with dramatic high-contrast focus."
                                )
                                promptInput += ", " + improvements.random()
                                Toast.makeText(context, "AI Prompt Expanded!", Toast.LENGTH_SHORT).show()
                            },
                            onTriggerModels = { activeTab = AppTab.MODELS }
                        )

                        AppTab.PROJECTS -> ProjectsScreen(
                            allProjects = allProjects,
                            favoritesList = favoritesList,
                            onPlayProject = { proj ->
                                viewModel.selectProject(proj)
                                showingProjectPlayer = true
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onRemixSettings = { proj ->
                                promptInput = proj.prompt
                                selectedStyle = proj.style
                                selectedResolution = proj.resolution
                                selectedAspectRatio = proj.aspectRatio
                                selectedFrameRate = proj.frameRate
                                selectedLength = proj.length
                                selectedModel = proj.modelSelected
                                generationMode = proj.generationMode
                                motionStrength = proj.motionStrength
                                cameraZoom = proj.cameraZoom
                                cameraPan = proj.cameraPan
                                cameraRotate = proj.cameraRotate
                                slowMotion = proj.slowMotion
                                hyperMotion = proj.hyperMotion
                                faceLock = proj.faceLock
                                characterConsistency = proj.characterConsistency
                                styleLock = proj.styleLock
                                backgroundLock = proj.backgroundLock
                                promptStrength = proj.promptStrength
                                seedValue = proj.seed.toString()
                                negativePrompt = proj.negativePrompt
                                activeCustomImage = proj.imageLocalPath
                                voiceOverEnabled = proj.voiceOverText.isNotEmpty()
                                voiceOverText = proj.voiceOverText
                                voiceOverVoice = proj.voiceOverVoice
                                backgroundMusicStyle = proj.backgroundMusic
                                
                                activeTab = AppTab.CREATE
                                Toast.makeText(context, "Configuration remixed to Canvas Studio!", Toast.LENGTH_SHORT).show()
                            }
                        )

                        AppTab.TEMPLATES -> PresetsScreen(
                            onSelectPreset = { prompt, style, imgPath ->
                                promptInput = prompt
                                selectedStyle = style
                                activeCustomImage = imgPath
                                activeTab = AppTab.CREATE
                                Toast.makeText(context, "Loaded into Studio", Toast.LENGTH_SHORT).show()
                            }
                        )

                        AppTab.MODELS -> ModelsScreen()
                        AppTab.HELP -> HelpCenterScreen()
                        AppTab.SETTINGS -> SettingsScreen(
                            onClearHistory = { viewModel.clearAllHistory() }
                        )
                    }
                }
            }
        }

        // Expanded player overlay (Modal Dialog when selectedPlayProject != null)
        if (showingProjectPlayer && selectedPlayProject != null) {
            val projectToPlay = selectedPlayProject!!
            AlertDialog(
                onDismissRequest = {
                    showingProjectPlayer = false
                    viewModel.selectProject(null)
                },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = projectToPlay.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(onClick = {
                            showingProjectPlayer = false
                            viewModel.selectProject(null)
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Close Player", tint = Color.LightGray)
                        }
                    }
                },
                text = {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp)
                    ) {
                        item {
                            StudioCanvasPlayer(project = projectToPlay)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        item {
                            Text(
                                text = "CINEMA PRODUCTION SCRIPT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = projectToPlay.directorScript,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    lineHeight = 22.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        item {
                            Text(
                                text = "METRICS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val chips = listOf(
                                    "Model: ${projectToPlay.modelSelected}",
                                    "Style: ${projectToPlay.style}",
                                    "Aspect: ${projectToPlay.aspectRatio}",
                                    "Rate: ${projectToPlay.frameRate}"
                                )
                                chips.forEach { chipText ->
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = chipText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        item {
                            Button(
                                onClick = {
                                    Toast.makeText(context, "Exporting raw stream to MP4...", Toast.LENGTH_SHORT).show()
                                    Toast.makeText(context, "Video exported successfully to secure device gallery!", Toast.LENGTH_LONG).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("export_video_mp4")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export MP4 & Download (Free Limitless)")
                            }
                        }
                    }
                },
                confirmButton = {},
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

// ---------------- HOME DASHBOARD SUB-SCREEN ----------------
@Composable
fun HomeScreen(
    onSelectTemplate: (String, String, String) -> Unit,
    allProjects: List<VideoProject>,
    onPlayProject: (VideoProject) -> Unit,
    onTriggerHelp: () -> Unit,
    onTriggerModels: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Billboard Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.primary
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "UNLIMITED FREE GENERATION SYSTEM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Unleash Cinematic Imagination",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Compile custom prompts, style grids, cinematic movements, and high-fidelity soundtracks into real-feel video compositions instantly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        // Quick Buttons Rows
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    onClick = onTriggerModels,
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Memory, contentDescription = "Models", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Model Central", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Veo 3, Grok AI, Flow", style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }

                Card(
                    onClick = onTriggerHelp,
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Help", tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Help Glossary", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("Camera motion & Tips", style = MaterialTheme.typography.bodySmall, fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Quick Preset Templates Slider
        item {
            Text(
                text = "FEATURED CONCEPT STARTERS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        item {
            // Horizontal scroll row of templates
            val templates = listOf(
                TemplateDesc("Neon Cyberpunk Run", "A futuristic cyber sports car driving through wet Tokyo underpass with detailed neon reflections.", "cyberpunk"),
                TemplateDesc("Cosmic Ghibli Ruins", "An explorer astronaut sitting gently in ancient overgrown castle ruins, watercolor style.", "ghibli"),
                TemplateDesc("Mythic Golden Dragon", "A majestic glowing golden dragon soaring above snowcapped mountains under full moon.", "fantasy"),
                TemplateDesc("Pixar Bot Curiosity", "A tiny cute metallic utility robot looking amazed at a tiny glowing neon butterfly.", "pixar")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                templates.forEach { temp ->
                    Card(
                        onClick = { onSelectTemplate(temp.prompt, temp.style, temp.imagePath) },
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = temp.style,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column {
                                Text(
                                    text = temp.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = temp.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 10.sp,
                                    color = Color.LightGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Styles Showcase Grid Header
        item {
            Text(
                text = "SUPPORTED STUDIO STYLES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Style Badges List
        item {
            val supportedStyles = listOf(
                "Realistic", "Cinematic", "Anime", "Pixar", "Disney",
                "Ghibli", "3D Animation", "Cyberpunk", "Fantasy",
                "Horror", "Action Movie", "Documentary"
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                supportedStyles.forEach { style ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .clickable { onSelectTemplate("High-resolution studio frame, detailed setting.", style, "cosmos_astro") }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = style,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Recent Generations history segment
        item {
            Text(
                text = "RECENT GENERATED PROJECTS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (allProjects.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.VideocamOff,
                            contentDescription = "Empty",
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No render history found. Build your first movie in the Create Tab!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(allProjects.take(4)) { project ->
                Card(
                    onClick = { onPlayProject(project) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), Color.Black)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Prompt: ${project.prompt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.outline)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = project.style,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

data class TemplateDesc(val label: String, val prompt: String, val imagePath: String, val style: String = "Cinematic")


// ---------------- CREATE / GENERATOR SUB-SCREEN ----------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateScreen(
    promptInput: String,
    onPromptChange: (String) -> Unit,
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    selectedResolution: String,
    onResolutionChange: (String) -> Unit,
    selectedAspectRatio: String,
    onAspectRatioChange: (String) -> Unit,
    selectedFrameRate: String,
    onFrameRateChange: (String) -> Unit,
    selectedLength: String,
    onLengthChange: (String) -> Unit,
    selectedModel: String,
    onModelChange: (String) -> Unit,
    generationMode: String,
    onGenerationModeChange: (String) -> Unit,
    motionStrength: Float,
    onMotionStrengthChange: (Float) -> Unit,
    cameraZoom: Float,
    onCameraZoomChange: (Float) -> Unit,
    cameraPan: Float,
    onCameraPanChange: (Float) -> Unit,
    cameraRotate: Float,
    onCameraRotateChange: (Float) -> Unit,
    slowMotion: Boolean,
    onSlowMotionChange: (Boolean) -> Unit,
    hyperMotion: Boolean,
    onHyperMotionChange: (Boolean) -> Unit,
    faceLock: Boolean,
    onFaceLockChange: (Boolean) -> Unit,
    characterConsistency: Boolean,
    onCharacterConsistencyChange: (Boolean) -> Unit,
    styleLock: Boolean,
    onStyleLockChange: (Boolean) -> Unit,
    backgroundLock: Boolean,
    onBackgroundLockChange: (Boolean) -> Unit,
    promptStrength: Float,
    onPromptStrengthChange: (Float) -> Unit,
    seedValue: String,
    onSeedValueChange: (String) -> Unit,
    negativePrompt: String,
    onNegativePromptChange: (String) -> Unit,
    voiceOverEnabled: Boolean,
    onVoiceOverEnabledChange: (Boolean) -> Unit,
    voiceOverText: String,
    onVoiceOverTextChange: (String) -> Unit,
    voiceOverVoice: String,
    onVoiceOverVoiceChange: (String) -> Unit,
    backgroundMusicStyle: String,
    onBackgroundMusicStyleChange: (String) -> Unit,
    soundEffectsEnabled: Boolean,
    onSoundEffectsEnabledChange: (Boolean) -> Unit,
    lipSyncEnabled: Boolean,
    onLipSyncEnabledChange: (Boolean) -> Unit,
    activeCustomImage: String,
    onActiveCustomImageChange: (String) -> Unit,
    isGenerating: Boolean,
    progress: Float,
    activeGenerating: VideoProject?,
    onTriggerGenerate: () -> Unit,
    onOptimizePrompt: () -> Unit,
    onTriggerModels: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        item {
            Column {
                Text(
                    text = "STUDIO RENDER CANVAS",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Configure parameters, custom styles, camera movements, and audio overlays to generate local cinema streams.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // Live generation progress overlay
        if (isGenerating && activeGenerating != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("rendering_loading_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(16.dp),
                    border = borderParent(MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "AI GENERATION PIPELINE ACTIVE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Model: ${activeGenerating.modelSelected} • Speed: ${activeGenerating.generationMode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        val percentage = (progress * 100).toInt()
                        val currentStepInfo = when {
                            percentage < 20 -> "Initializing neural node configurations..."
                            percentage < 40 -> "Uploading initial image keyframe..."
                            percentage < 60 -> "Expanding prompt weights via Gemini Studio..."
                            percentage < 80 -> "Synthesizing frame camera pan coordinates..."
                            else -> "Finalizing audio lipsync spectrum..."
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = currentStepInfo, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Text(text = "$percentage%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Section: 1. Image Upload Simulation Layer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. IMAGE TO VIDEO KEYFRAME",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Main image canvas showcase box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clickable {
                                Toast.makeText(context, "Selecting image from system gallery...", Toast.LENGTH_SHORT).show()
                                onActiveCustomImageChange("custom_uploaded_photo")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (activeCustomImage.contains("custom")) Icons.Default.CloudDone else Icons.Default.CloudUpload,
                                contentDescription = "Upload icon",
                                tint = if (activeCustomImage.contains("custom")) MaterialTheme.colorScheme.primary else Color.Gray,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (activeCustomImage.contains("custom")) "Custom Photo Uploaded Successfully!" else "Drag & drop image here or select from files",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (activeCustomImage.contains("custom")) MaterialTheme.colorScheme.primary else Color.LightGray
                            )
                            Text(
                                text = "High-fidelity faces and environment will be locked & preserved.",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 9.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Concepts Starters List
                    Text(
                        text = "Select Concept Background Starter:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    val starters = listOf(
                        ConceptPair("cosmos_astro", "Astronaut"),
                        ConceptPair("neon_cyber", "Cyber Car"),
                        ConceptPair("dragon_pagoda", "Mythic Dragon"),
                        ConceptPair("pixar_bot", "Cute Bot"),
                        ConceptPair("oasis_pool", "Ancient Oasis")
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        starters.forEach { item ->
                            val isSelected = activeCustomImage == item.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                    .clickable { onActiveCustomImageChange(item.id) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section: 2. Prompts and Style Grid
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "2. CINEMA DESCRIPTIVE PROMPT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                .clickable { onOptimizePrompt() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = Color.LightGray, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Expand Prompt with AI", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextField(
                        value = promptInput,
                        onValueChange = onPromptChange,
                        placeholder = { Text("E.g., An elaborate detailed portrait of galactic traveler, soft sunset flare...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("studio_prompt_input"),
                        minLines = 3,
                        maxLines = 5,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Visual Aesthetic Style Selection:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val stylesList = listOf(
                        "Cinematic", "Realistic", "Anime", "Pixar", "Ghibli",
                        "3D Animation", "Cyberpunk", "Fantasy", "Action Movie", "Documentary"
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stylesList.forEach { style ->
                            val isSelected = selectedStyle == style
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                                    .clickable { onStyleChange(style) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = style,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Expandable Settings Accordion
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "3. ASPECT RATIO & RENDER SETTINGS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Resolutions
                    Text("Output Resolution Presets:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val resolutions = listOf("720P", "1080P", "2K", "4K Ultra HD")
                        resolutions.forEach { res ->
                            val isSelected = selectedResolution == res
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onResolutionChange(res) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = res, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Aspect Ratios with Shapes!
                    Text("Viewport Aspect Ratios:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val ratios = listOf("16:9", "9:16", "1:1", "4:5", "21:9")
                        ratios.forEach { ratio ->
                            val isSelected = selectedAspectRatio == ratio
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onAspectRatioChange(ratio) }
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    // Custom visual Aspect Box Ratio Representation
                                    Box(
                                        modifier = Modifier
                                            .size(
                                                width = when (ratio) {
                                                    "16:9" -> 22.dp
                                                    "9:16" -> 12.dp
                                                    "1:1" -> 18.dp
                                                    "4:5" -> 16.dp
                                                    "21:9" -> 26.dp
                                                    else -> 18.dp
                                                },
                                                height = when (ratio) {
                                                    "16:9" -> 12.dp
                                                    "9:16" -> 22.dp
                                                    "1:1" -> 18.dp
                                                    "4:5" -> 20.dp
                                                    "21:9" -> 11.dp
                                                    else -> 18.dp
                                                }
                                            )
                                            .background(if (isSelected) Color.Black else Color.LightGray)
                                            .border(1.dp, Color.White.copy(alpha = 0.5f))
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = ratio,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sequence Time length:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(4.dp))
                            val lengths = listOf("5 Seconds", "10 Seconds", "20 Seconds", "30 Seconds", "1 Minute", "2 Minutes")
                            var lengthIndex by remember(selectedLength) {
                                val idx = lengths.indexOf(selectedLength)
                                mutableStateOf(if (idx >= 0) idx else 1)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        lengthIndex = (lengthIndex + 1) % lengths.size
                                        onLengthChange(lengths[lengthIndex])
                                    }
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = selectedLength, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown", tint = Color.White)
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rendering Frame Rate:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(4.dp))
                            val rates = listOf("24 FPS", "30 FPS", "60 FPS")
                            var rateIndex by remember(selectedFrameRate) {
                                val idx = rates.indexOf(selectedFrameRate)
                                mutableStateOf(if (idx >= 0) idx else 1)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        rateIndex = (rateIndex + 1) % rates.size
                                        onFrameRateChange(rates[rateIndex])
                                    }
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = selectedFrameRate, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "dropdown", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Advanced Sliders (Zoom, Rotate, Pan, Locks)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                var advancedExpanded by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { advancedExpanded = !advancedExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "4. ADVANCED CAMERA MOTION & LOCKS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (advancedExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand controls",
                            tint = Color.White
                        )
                    }

                    if (advancedExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Motion Strength
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Motion Strength multiplier:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                            Text("${motionStrength.toInt()}/10", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = motionStrength,
                            onValueChange = onMotionStrengthChange,
                            valueRange = 0f..10f,
                            steps = 10
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Camera Actions
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Zoom: ${cameraZoom.toInt()}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Slider(value = cameraZoom, onValueChange = onCameraZoomChange, valueRange = -5f..5f)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pan: ${cameraPan.toInt()}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Slider(value = cameraPan, onValueChange = onCameraPanChange, valueRange = -5f..5f)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth(0.5f)) {
                                Text("Rotate: ${cameraRotate.toInt()}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Slider(value = cameraRotate, onValueChange = onCameraRotateChange, valueRange = -5f..5f)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            // Prompt weights
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cfg scale: $promptStrength", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Slider(value = promptStrength, onValueChange = onPromptStrengthChange, valueRange = 1f..15f)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Semantic Locking Buttons Grid
                        Text("Environment & Integrity Locks:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                LockToggleOption("Face Lock", faceLock, onFaceLockChange, Modifier.weight(1f))
                                LockToggleOption("Char Consistency", characterConsistency, onCharacterConsistencyChange, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                LockToggleOption("Style Lock", styleLock, onStyleLockChange, Modifier.weight(1f))
                                LockToggleOption("BG Integrity Lock", backgroundLock, onBackgroundLockChange, Modifier.weight(1f))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Seed + Negative Prompt Fields
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TextField(
                                value = seedValue,
                                onValueChange = onSeedValueChange,
                                label = { Text("Seed number (-1 flat)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            TextField(
                                value = negativePrompt,
                                onValueChange = onNegativePromptChange,
                                label = { Text("Negative Prompt", fontSize = 10.sp) },
                                modifier = Modifier.weight(1.5f),
                                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )
                        }
                    }
                }
            }
        }

        // Section 5: Voice & Soundtrack
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                var audioExpanded by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { audioExpanded = !audioExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "5. SOUNDTRACK & AI VOICEOVER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (audioExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = Color.White
                        )
                    }

                    if (audioExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Master Toggle for voice over
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AI Speech Voiceover Generation", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Text("Uses synthesis algorithms with lip sync", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Switch(checked = voiceOverEnabled, onCheckedChange = onVoiceOverEnabledChange)
                        }

                        if (voiceOverEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            TextField(
                                value = voiceOverText,
                                onValueChange = onVoiceOverTextChange,
                                placeholder = { Text("Enter script for AI narrator speech segment...") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Select Speech Voice:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                            Spacer(modifier = Modifier.height(4.dp))
                            val voices = listOf("Stella", "Nova", "Kore", "Orion")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                voices.forEach { voice ->
                                    val isSelected = voiceOverVoice == voice
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { onVoiceOverVoiceChange(voice) }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = voice, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.Black else Color.White)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Background Music
                        Text("Soundtrack Music Style Theme:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val themes = listOf("Synthwave", "Orchestral", "Cyberpunk", "Lofi Ambient")
                            themes.forEach { musicStyle ->
                                val isSelected = backgroundMusicStyle == musicStyle
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onBackgroundMusicStyleChange(if (isSelected) "" else musicStyle) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = musicStyle, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.Black else Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Auto Lip Sync toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Auto Lip-Sync Synthesis", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Text("Map voice peaks directly to lips structures", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Switch(checked = lipSyncEnabled, onCheckedChange = onLipSyncEnabledChange)
                        }
                    }
                }
            }
        }

        // Section 6: AI Model Selector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                var modelDetailsExpanded by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { modelDetailsExpanded = !modelDetailsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "6. AI ENGINE MODELS SELECTOR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (modelDetailsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand models",
                            tint = Color.White
                        )
                    }

                    if (modelDetailsExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Models list selection
                        val models = listOf("Veo 3", "Grok AI", "Flow", "Auto System Select")
                        models.forEach { model ->
                            val isSelected = selectedModel == model
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
                                    .clickable { onModelChange(model) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = isSelected, onClick = { onModelChange(model) })
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = model, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    val label = when (model) {
                                        "Veo 3" -> "High fidelity fluid cinematic model (Veo-3.1-generate-preview)"
                                        "Grok AI" -> "Hyper consistency and detailed lighting gradients"
                                        "Flow" -> "Ultra fast generation with temporal stability"
                                        else -> "Optimal smart dispatch system based on prompts"
                                    }
                                    Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Fast Mode, Quality mode options
                        Text("Execution Strategy Preset:", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(4.dp))
                        val modes = listOf("Fast Mode", "Quality Mode", "Ultra Quality Mode")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modes.forEach { mode ->
                                val isSelected = generationMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onGenerationModeChange(mode) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = mode, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Flow v2 Active Status Indicator Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SleekDarkGray)
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Pulsating dot simulation
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SleekLavender)
                        )
                        Text(
                            text = "Flow v2 Active",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SleekDarkPurple)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "STABLE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SleekLavender,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // Space before the generate CTA button
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onTriggerGenerate,
                enabled = !isGenerating,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("render_video_studio_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "RENDERING VIDEO...",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MovieFilter,
                        contentDescription = "compile",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "GENERATE VIDEO",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LockToggleOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (checked) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (checked) MaterialTheme.colorScheme.secondary else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Icon(
                imageVector = if (checked) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = "Lock",
                tint = if (checked) MaterialTheme.colorScheme.secondary else Color.Gray,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

data class ConceptPair(val id: String, val label: String)


// ---------------- PROJECTS SUB-SCREEN ----------------
@Composable
fun ProjectsScreen(
    allProjects: List<VideoProject>,
    favoritesList: List<VideoProject>,
    onPlayProject: (VideoProject) -> Unit,
    onToggleFavorite: (VideoProject) -> Unit,
    onDeleteProject: (VideoProject) -> Unit,
    onRemixSettings: (VideoProject) -> Unit
) {
    var selectedFilterTab by remember { mutableIntStateOf(0) } // 0 = All history, 1 = Favorites
    val projectsToDisplay = if (selectedFilterTab == 1) favoritesList else allProjects

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "PROJECTS & RENDER HISTORY",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Track historical outputs, play cinematic board previews, bookmark, or duplicate preset conditions to re-enter the main pipeline.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedFilterTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                    .clickable { selectedFilterTab = 0 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "History (${allProjects.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (selectedFilterTab == 0) Color.Black else Color.White
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedFilterTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                    .clickable { selectedFilterTab = 1 }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Favorites (${favoritesList.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (selectedFilterTab == 1) Color.Black else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (projectsToDisplay.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.FilterFrames,
                        contentDescription = "Empty list",
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (selectedFilterTab == 1) "No locked favorites found. Star projects to show them here!" else "No generated video projects found in database history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projectsToDisplay) { project ->
                    Card(
                        onClick = { onPlayProject(project) },
                        modifier = Modifier.fillMaxWidth().testTag("video_project_item_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Style: ${project.style} • Model: ${project.modelSelected}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }

                                Row {
                                    IconButton(onClick = { onToggleFavorite(project) }) {
                                        Icon(
                                            imageVector = if (project.isFavorite) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = "Star",
                                            tint = if (project.isFavorite) MaterialTheme.colorScheme.tertiary else Color.Gray,
                                            modifier = Modifier.testTag("favorite_star_button")
                                        )
                                    }
                                    IconButton(onClick = { onDeleteProject(project) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Prompt: ${project.prompt}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.outline)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = project.resolution, fontSize = 8.sp, color = Color.LightGray)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.outline)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = project.aspectRatio, fontSize = 8.sp, color = Color.LightGray)
                                    }
                                }

                                Button(
                                    onClick = { onRemixSettings(project) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                                    modifier = Modifier.height(28.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.EditNote, contentDescription = "Remix", tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Load Config Details", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ---------------- PRESETS/TEMPLATES SUB-SCREEN ----------------
@Composable
fun PresetsScreen(
    onSelectPreset: (String, String, String) -> Unit
) {
    val presets = listOf(
        PresetItem("The Dark Knight Rise", "Detailed drone sweep across an expansive gothic city canyon under cascading thunderstorms, hyper-realistic IMAX.", "realistic_sunset", "Realistic"),
        PresetItem("Ghibli Sunset Canopy", "A beautiful cozy field of daisies waving in sunset wind in front of a giant magical cloud tree.", "ghibli_jungle", "Ghibli"),
        PresetItem("Stellar Orbit Departure", "An epic massive space dreadnought folding dimensions above bright neon-blue rings of Saturn, Pixar lighting.", "cosmos_astro", "Pixar"),
        PresetItem("Anamorphic Rain Rider", "Heavy cinematic tracking shot following a neon motorcyclist gliding across wet Shibuya underpasses, action movie colors.", "cyber_pursuit", "Cyberpunk"),
        PresetItem("Mystic Dream Oasis", "Photorealistic hidden oasis lagoon surrounded by giant pink quartz crystals and dynamic glowing fireflies.", "oasis_pool", "Fantasy"),
        PresetItem("Anime Sakura Academy", "Sunlit balcony overlooking cherry blossom petals drifting with wind into an endless blue horizon valley.", "sakura_balcony", "Anime"),
        PresetItem("Ancient Mayan Citadel", "Moody cinematic archaeological sweep showing lost stone monuments popping out of heavy steam jungles.", "citadel_ Mayan", "Documentary"),
        PresetItem("Nightmare Horror Mist", "A terrifying tall hooded shadow silhouette slowly creeping through an abandoned foggy gothic cathedral, 4K horror.", "ghost_mist", "Horror")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "CINEMATIC PRESETS & STARTERS",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Tap any preset cinematic template to pre-load professional prompt sequences, ratios, and stylistic anchors into the render module.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(presets) { preset ->
                Card(
                    onClick = { onSelectPreset(preset.prompt, preset.style, preset.imagePath) },
                    modifier = Modifier.height(145.dp).testTag("preset_template_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = preset.style,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(Icons.Default.Palette, contentDescription = "Preset", tint = Color.Gray, modifier = Modifier.size(12.dp))
                        }

                        Column {
                            Text(
                                text = preset.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                color = Color.LightGray,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

data class PresetItem(val title: String, val prompt: String, val imagePath: String, val style: String)


// ---------------- CONFIG/AI MODELS CENTRAL SUB-SCREEN ----------------
@Composable
fun ModelsScreen() {
    val enginesList = listOf(
        ModelInfo(
            name = "Veo 3.1 Fast",
            status = "Online • Primary Engine",
            details = "Google's ultra-advanced cinema rendering model optimizing temporal consistency across fluid shapes.",
            speedPercent = 0.95f,
            qualityPercent = 0.88f,
            consistencyPercent = 0.92f,
            color = NeonCyan
        ),
        ModelInfo(
            name = "Grok AI Studio",
            status = "Online • Secondary Engine",
            details = "Superior structural layout locking and sharp high-contrast lighting ray calculations.",
            speedPercent = 0.76f,
            qualityPercent = 0.96f,
            consistencyPercent = 0.94f,
            color = CyberPurple
        ),
        ModelInfo(
            name = "Flow Rendering",
            status = "Online • Secondary Engine",
            details = "Optimized for lightning fast frame iterations with stable motion trajectories.",
            speedPercent = 0.99f,
            qualityPercent = 0.72f,
            consistencyPercent = 0.78f,
            color = NeonAmber
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "MULTIPLE AI MODELS INDEX",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Analyze speed and quality index capabilities of active cloud rendering pipelines. Use Auto mode to dispatch automatically.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(enginesList) { engine ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = engine.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(engine.color.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = engine.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = engine.color
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = engine.details, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress comparisons
                        ComparativeBar("Processing Speed", engine.speedPercent, engine.color)
                        Spacer(modifier = Modifier.height(6.dp))
                        ComparativeBar("High Rendering Quality", engine.qualityPercent, engine.color)
                        Spacer(modifier = Modifier.height(6.dp))
                        ComparativeBar("Temporal Consistency", engine.consistencyPercent, engine.color)
                    }
                }
            }
        }
    }
}

@Composable
fun ComparativeBar(label: String, fraction: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 10.sp)
            Text(text = "${(fraction * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { fraction },
            color = color,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
        )
    }
}

data class ModelInfo(val name: String, val status: String, val details: String, val speedPercent: Float, val qualityPercent: Float, val consistencyPercent: Float, val color: Color)


// ---------------- SETTINGS SUB-SCREEN ----------------
@Composable
fun SettingsScreen(
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "SYSTEM PREFERENCES",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Manage global system configurations, check api connection, or reset the local persistent cache database.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "HARDWARE & RENDERING DEFAULTS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Hardware Acceleration Core", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("GPU cloud dispatching mode active", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("H-265 Video Compression Encoding", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("Optimize output download filesize by 45%", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Switch(checked = true, onCheckedChange = {})
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "SECURITY & STORAGE INTEGRITY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Free Access System active with secure local sandbox. All movie outputs and parameters are strictly confidential and stored on device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )

                // API Status
                val apiKey = try { com.example.BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
                val isApiLinked = apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gemini Studio Engine Connection:", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isApiLinked) Color.Green.copy(alpha = 0.15f) else Color.Yellow.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isApiLinked) "SECURE API LINKED" else "OFFLINE EMULATION ACTIVE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isApiLinked) Color.Green else Color.Yellow
                        )
                    }
                }
            }
        }

        // Database clear controls
        Button(
            onClick = {
                onClearHistory()
                Toast.makeText(context, "Render project database history wiped successfully!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("clear_history_database")
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = "Wipe API")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear Render History & Starred Cache")
        }
    }
}


// ---------------- HELP CENTER & GLOSSARY SUB-SCREEN ----------------
@Composable
fun HelpCenterScreen() {
    val glossary = listOf(
        GlossaryEntry("Motion Strength multiplier", "Sets prompt momentum amplitude. Low values isolate kinetic objects; high value triggers grand cinematic ambient shifts."),
        GlossaryEntry("Camera Zoom Pan Rotate controls", "Translates coordinate matrices into localized pixel flow direction drift layers. Multiplies dynamic perspective parallax."),
        GlossaryEntry("Face Lock system stability", "Saves facial keypoint embeddings inside early layers ensuring that the final rendering does not morph the main subject's features."),
        GlossaryEntry("Prompt CFG Strength scale", "Calculates how strictly the generation engine maps to the literal prompt tokens vs. creative stylistic freedom.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "INFINITY STUDIO HELP & GLOSSARY",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Review glossary notes and tips to harness camera trajectories and physical locks perfectly.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "FREQUENTLY ASKED QUESTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Is generation truly free?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Absolutely. There are no credits, limits, or subscriptions. All production-ready settings can be leveraged indefinitely with zero parameters blocked.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("How to maintain perfect character faces?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Switch the 'Face Lock' and 'Character Consistency' toggles on before starting final render. This structures the noise seed around face and costume integrity layers.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }

            item {
                Text(
                    text = "STUDIO FEATURE GLOSSARY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
            }

            items(glossary) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = item.term, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = item.desc, style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                    }
                }
            }
        }
    }
}

data class GlossaryEntry(val term: String, val desc: String)

// Simple helper functions
fun borderParent(color: Color) = BorderStroke(1.dp, color)
