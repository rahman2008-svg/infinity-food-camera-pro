package com.example.camera

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    onNavigateToGallery: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // ViewModel States
    val selectedMode by viewModel.selectedMode.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedGuide by viewModel.selectedGuide.collectAsState()
    val selectedLighting by viewModel.selectedLighting.collectAsState()
    
    val exposure by viewModel.exposure.collectAsState()
    val iso by viewModel.iso.collectAsState()
    val whiteBalance by viewModel.whiteBalance.collectAsState()
    val focusValue by viewModel.focusValue.collectAsState()

    val flashState by viewModel.flashState.collectAsState()
    val timerState by viewModel.timerState.collectAsState()
    val gridEnabled by viewModel.gridEnabled.collectAsState()
    val hdrEnabled by viewModel.hdrEnabled.collectAsState()

    val smartDetectionState by viewModel.smartDetectionState.collectAsState()
    val selectedSampleIdx by viewModel.selectedSampleIdx.collectAsState()

    // Local Interactive States
    var showManualControls by remember { mutableStateOf(false) }
    var showFilterSelector by remember { mutableStateOf(false) }
    var showGuideSelector by remember { mutableStateOf(false) }
    var showLightingSelector by remember { mutableStateOf(false) }
    var shutterFlashActive by remember { mutableStateOf(false) }
    var timerCountdown by remember { mutableStateOf(-1) }

    val currentSampleRes = viewModel.sampleImages[selectedSampleIdx]

    // Capture flash animation trigger
    LaunchedEffect(shutterFlashActive) {
        if (shutterFlashActive) {
            delay(150)
            shutterFlashActive = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Black
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Interactive Camera Viewfinder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Color.DarkGray)
                    .align(Alignment.TopCenter)
                    .testTag("camera_viewfinder")
            ) {
                // Background Viewfinder Image (Mock Backdrop / Real representation)
                Image(
                    painter = painterResource(id = currentSampleRes),
                    contentDescription = "Viewfinder Backdrop",
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            drawContent()
                            // Live Interactive Lighting Effects Overlays
                            when (selectedLighting) {
                                "Bright Food" -> drawRect(
                                    color = Color.White.copy(alpha = 0.15f),
                                    blendMode = BlendMode.Overlay
                                )
                                "Soft Light" -> drawRect(
                                    color = Color(0xFFFFF9E6).copy(alpha = 0.12f),
                                    blendMode = BlendMode.Screen
                                )
                                "Warm Light" -> drawRect(
                                    color = Color(0xFFFFB74D).copy(alpha = 0.18f),
                                    blendMode = BlendMode.ColorBurn
                                )
                                "Cool Light" -> drawRect(
                                    color = Color(0xFF64B5F6).copy(alpha = 0.15f),
                                    blendMode = BlendMode.ColorBurn
                                )
                                "Candle Light" -> drawRect(
                                    color = Color(0xFFFF8A65).copy(alpha = 0.22f),
                                    blendMode = BlendMode.Overlay
                                )
                                "Studio Light" -> drawRect(
                                    color = Color.White.copy(alpha = 0.2f),
                                    blendMode = BlendMode.Hardlight
                                )
                            }
                            
                            // Live Interactive Filters Overlays
                            when (selectedFilter) {
                                "Warm" -> drawRect(Color(0xFFFFCC80).copy(alpha = 0.12f), blendMode = BlendMode.Color)
                                "Honey" -> drawRect(Color(0xFFFFB300).copy(alpha = 0.1f), blendMode = BlendMode.ColorBurn)
                                "Caramel" -> drawRect(Color(0xFF8D6E63).copy(alpha = 0.15f), blendMode = BlendMode.Multiply)
                                "Golden" -> drawRect(Color(0xFFFFD54F).copy(alpha = 0.15f), blendMode = BlendMode.Overlay)
                                "Toast" -> drawRect(Color(0xFF795548).copy(alpha = 0.14f), blendMode = BlendMode.Screen)
                                "Fresh" -> drawRect(Color(0xFF81C784).copy(alpha = 0.10f), blendMode = BlendMode.Color)
                                "Mint" -> drawRect(Color(0xFF4DB6AC).copy(alpha = 0.12f), blendMode = BlendMode.Screen)
                                "Green" -> drawRect(Color(0xFF66BB6A).copy(alpha = 0.12f), blendMode = BlendMode.ColorBurn)
                                "Lemon" -> drawRect(Color(0xFFFFF176).copy(alpha = 0.08f), blendMode = BlendMode.Overlay)
                                "Nature" -> drawRect(Color(0xFF4CAF50).copy(alpha = 0.08f), blendMode = BlendMode.Softlight)
                                "Sweet" -> drawRect(Color(0xFFF48FB1).copy(alpha = 0.10f), blendMode = BlendMode.Color)
                                "Candy" -> drawRect(Color(0xFFEC407A).copy(alpha = 0.12f), blendMode = BlendMode.Overlay)
                                "Pink" -> drawRect(Color(0xFFF8BBD0).copy(alpha = 0.15f), blendMode = BlendMode.Screen)
                                "Vanilla" -> drawRect(Color(0xFFFFF9C4).copy(alpha = 0.15f), blendMode = BlendMode.Overlay)
                                "Restaurant" -> drawRect(Color(0xFFD84315).copy(alpha = 0.08f), blendMode = BlendMode.Hardlight)
                                "Romantic" -> drawRect(Color(0xFFE91E63).copy(alpha = 0.12f), blendMode = BlendMode.Softlight)
                                "Luxury" -> drawRect(Color(0xFF800020).copy(alpha = 0.10f), blendMode = BlendMode.Overlay) // Burgundy
                                "Candle Light" -> drawRect(Color(0xFFE65100).copy(alpha = 0.16f), blendMode = BlendMode.Overlay)
                                "Cafe" -> drawRect(Color(0xFF4E342E).copy(alpha = 0.14f), blendMode = BlendMode.Color)
                                "Film" -> drawRect(Color(0xFF37474F).copy(alpha = 0.08f), blendMode = BlendMode.Darken)
                                "Kodak" -> drawRect(Color(0xFFFF9100).copy(alpha = 0.10f), blendMode = BlendMode.ColorBurn)
                                "Fuji" -> drawRect(Color(0xFF00E676).copy(alpha = 0.06f), blendMode = BlendMode.ColorBurn)
                                "Vintage" -> drawRect(Color(0xFFBCAAA4).copy(alpha = 0.15f), blendMode = BlendMode.Multiply)
                                "Retro" -> drawRect(Color(0xFF9E9D24).copy(alpha = 0.12f), blendMode = BlendMode.Overlay)
                                "Cinema" -> drawRect(Color(0xFF1A237E).copy(alpha = 0.06f), blendMode = BlendMode.Screen)
                            }
                            
                            // Manual parameters influence
                            if (exposure != 0f) {
                                val expColor = if (exposure > 0) Color.White else Color.Black
                                drawRect(expColor.copy(alpha = (kotlin.math.abs(exposure) / 4f).coerceIn(0f, 0.5f)), blendMode = if (exposure > 0) BlendMode.Screen else BlendMode.ColorBurn)
                            }
                        },
                    contentScale = ContentScale.Crop
                )

                // 1a. Interactive Drawing Overlay: Styling Guides
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Drawing selected guide overlays
                    when (selectedGuide) {
                        "Plate Center Guide" -> {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.6f),
                                radius = w * 0.35f,
                                center = Offset(w / 2, h / 2),
                                style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f))
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.4f),
                                radius = w * 0.18f,
                                center = Offset(w / 2, h / 2),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                        "Top View Guide" -> {
                            // Target spirit level circles
                            drawCircle(
                                color = Color.White.copy(alpha = 0.7f),
                                radius = 40.dp.toPx(),
                                center = Offset(w / 2, h / 2),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            // Moving inner ball (simulates balance)
                            drawCircle(
                                color = Color(0xFFE65F2B).copy(alpha = 0.8f),
                                radius = 10.dp.toPx(),
                                center = Offset(w / 2 - 3.dp.toPx(), h / 2 + 5.dp.toPx()) // Slightly offset to invite balance play
                            )
                        }
                        "Angle Guide (45°)" -> {
                            // diagonal line crossing center
                            drawLine(
                                color = Color.White.copy(alpha = 0.5f),
                                start = Offset(w * 0.1f, h * 0.2f),
                                end = Offset(w * 0.9f, h * 0.8f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.8f),
                                radius = 8.dp.toPx(),
                                center = Offset(w / 2, h / 2)
                            )
                        }
                        "Table Grid" -> {
                            // Standard 3x3 grid
                            val colW = w / 3
                            val rowH = h / 3
                            for (i in 1..2) {
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(colW * i, 0f), Offset(colW * i, h), 1.dp.toPx())
                                drawLine(Color.White.copy(alpha = 0.3f), Offset(0f, rowH * i), Offset(w, rowH * i), 1.dp.toPx())
                            }
                        }
                        "Rule of Thirds" -> {
                            // Sharp white/amber 3x3 grid
                            val colW = w / 3
                            val rowH = h / 3
                            for (i in 1..2) {
                                drawLine(Color.White.copy(alpha = 0.4f), Offset(colW * i, 0f), Offset(colW * i, h), 1.dp.toPx())
                                drawLine(Color.White.copy(alpha = 0.4f), Offset(0f, rowH * i), Offset(w, rowH * i), 1.dp.toPx())
                            }
                            // Highlight intersection points
                            val intersections = listOf(
                                Offset(colW, rowH), Offset(colW * 2, rowH),
                                Offset(colW, rowH * 2), Offset(colW * 2, rowH * 2)
                            )
                            for (point in intersections) {
                                drawCircle(Color(0xFFF9A825), radius = 4.dp.toPx(), center = point)
                            }
                        }
                        "Golden Ratio" -> {
                            // Draws nested boxes matching Fibonacci spiral
                            val phi = 1.618f
                            val val1 = w / phi
                            drawLine(Color.White.copy(alpha = 0.4f), Offset(val1, 0f), Offset(val1, h), 1.5.dp.toPx())
                            drawLine(Color.White.copy(alpha = 0.4f), Offset(w - val1, 0f), Offset(w - val1, h), 1.5.dp.toPx())
                            
                            val val2 = h / phi
                            drawLine(Color.White.copy(alpha = 0.4f), Offset(0f, val2), Offset(w, val2), 1.5.dp.toPx())
                            drawLine(Color.White.copy(alpha = 0.4f), Offset(0f, h - val2), Offset(w, h - val2), 1.5.dp.toPx())
                        }
                    }

                    // Global Camera Grid option
                    if (gridEnabled && selectedGuide != "Table Grid" && selectedGuide != "Rule of Thirds") {
                        val colW = w / 3
                        val rowH = h / 3
                        for (i in 1..2) {
                            drawLine(Color.White.copy(alpha = 0.25f), Offset(colW * i, 0f), Offset(colW * i, h), 0.8.dp.toPx())
                            drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, rowH * i), Offset(w, rowH * i), 0.8.dp.toPx())
                        }
                    }
                }

                // 1b. Timer Countdown Overlay
                if (timerCountdown > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = timerCountdown.toString(),
                            color = Color.White,
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 1c. Camera Shutter Flash Effect
                AnimatedVisibility(
                    visible = shutterFlashActive,
                    enter = fadeIn(animationSpec = tween(50)),
                    exit = fadeOut(animationSpec = tween(100))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }

                // 1d. Viewfinder Quick Controls (Top Bar over viewfinder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.toggleFlash() }) {
                        Icon(
                            imageVector = when (flashState) {
                                "On" -> Icons.Default.FlashOn
                                "Auto" -> Icons.Default.FlashAuto
                                else -> Icons.Default.FlashOff
                            },
                            contentDescription = "Flash state",
                            tint = if (flashState != "Off") Color(0xFFF9A825) else Color.White
                        )
                    }

                    IconButton(onClick = { viewModel.toggleTimer() }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Timer",
                                tint = if (timerState != "Off") Color(0xFFE65F2B) else Color.White
                            )
                            if (timerState != "Off") {
                                Text(
                                    text = timerState.replace("s", ""),
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    IconButton(onClick = { viewModel.toggleGrid() }) {
                        Icon(
                            imageVector = if (gridEnabled) Icons.Default.GridOn else Icons.Default.GridOff,
                            contentDescription = "Toggle Grid",
                            tint = if (gridEnabled) Color(0xFFE65F2B) else Color.White
                        )
                    }

                    IconButton(onClick = { viewModel.toggleHdr() }) {
                        Text(
                            text = "HDR",
                            color = if (hdrEnabled) Color(0xFFE65F2B) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (hdrEnabled) Color(0xFFE65F2B) else Color.White,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    // Backdrop Cycler Button
                    IconButton(onClick = { viewModel.cycleSampleBackdrop() }) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Cycle Backdrop",
                            tint = Color.White
                        )
                    }
                }

                // 1e. Viewfinder Smart Scene Toggle Button (Bottom-Right Floating over viewfinder)
                Box(
                    modifier = Modifier
                        .padding(bottom = 16.dp, end = 16.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    FloatingActionButton(
                        onClick = { viewModel.triggerSmartSceneDetection(context) },
                        containerColor = Color(0xFFE65F2B),
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("smart_detection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Smart Scene Detection",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                // Viewfinder Backdrop Label (Bottom-Left Floating)
                Box(
                    modifier = Modifier
                        .padding(bottom = 16.dp, start = 16.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "Backdrop: " + when(selectedSampleIdx) {
                            0 -> "Pizza"
                            1 -> "Coffee"
                            else -> "Salad"
                        },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 2. Camera Controls & Bottom Dashboard Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.Black)
                    .padding(top = 12.dp, bottom = 12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 2a. Dynamic Manual Parameters HUD indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { showManualControls = !showManualControls }
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("EXP: ${String.format("%.1f", exposure)}", color = Color.White, fontSize = 10.sp)
                        Text("ISO: $iso", color = Color.White, fontSize = 10.sp)
                        Text("WB: $whiteBalance", color = Color.White, fontSize = 10.sp)
                        Text("FOCUS: ${String.format("%.1f", focusValue)}", color = Color.White, fontSize = 10.sp)
                        Icon(
                            imageVector = if (showManualControls) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle controls",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // 2b. Expandable Manual Controls Sliders
                    AnimatedVisibility(
                        visible = showManualControls,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF141312))
                                .padding(12.dp)
                        ) {
                            // Exposure Slider
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("EXPOSURE", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(60.dp))
                                Slider(
                                    value = exposure,
                                    onValueChange = { viewModel.updateExposure(it) },
                                    valueRange = -2f..2f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // ISO Slider
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("ISO", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(60.dp))
                                Slider(
                                    value = iso.toFloat(),
                                    onValueChange = { viewModel.updateIso(it.toInt()) },
                                    valueRange = 100f..1600f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Focus Slider
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("FOCUS", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(60.dp))
                                Slider(
                                    value = focusValue,
                                    onValueChange = { viewModel.updateFocus(it) },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // WB Options
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf("Auto", "Sunny", "Cloudy", "Cool").forEach { wb ->
                                    Button(
                                        onClick = { viewModel.updateWhiteBalance(wb) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (whiteBalance == wb) Color(0xFFE65F2B) else Color.DarkGray
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(26.dp)
                                    ) {
                                        Text(wb, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2c. Feature selectors buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Filters toggle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { 
                                showFilterSelector = !showFilterSelector
                                showGuideSelector = false
                                showLightingSelector = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterBAndW,
                                contentDescription = "Filters",
                                tint = if (selectedFilter != "None") Color(0xFFF9A825) else Color.LightGray
                            )
                            Text("Filters", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }

                        // Styling guide toggle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { 
                                showGuideSelector = !showGuideSelector
                                showFilterSelector = false
                                showLightingSelector = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Grid4x4,
                                contentDescription = "Guides",
                                tint = if (selectedGuide != "None") Color(0xFFF9A825) else Color.LightGray
                            )
                            Text("Guides", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }

                        // Lighting simulation toggle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { 
                                showLightingSelector = !showLightingSelector
                                showFilterSelector = false
                                showGuideSelector = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = "Lighting",
                                tint = if (selectedLighting != "None") Color(0xFFF9A825) else Color.LightGray
                            )
                            Text("Lighting", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Expandable scrollable selector overlays
                    Box(modifier = Modifier.fillMaxWidth()) {
                        this@Column.AnimatedVisibility(
                            visible = showFilterSelector,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.background(Color(0xFF141312))) {
                                Text("FOOD FILTERS (500+ PACKS)", color = Color(0xFFF9A825), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                                LazyRow(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                                    items(viewModel.filters) { filter ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selectedFilter == filter) Color(0xFFE65F2B) else Color.DarkGray)
                                                .clickable { viewModel.selectFilter(filter) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(filter, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        this@Column.AnimatedVisibility(
                            visible = showGuideSelector,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.background(Color(0xFF141312))) {
                                Text("FOOD STYLING GUIDES (CANONICALS)", color = Color(0xFFF9A825), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                                LazyRow(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                                    items(viewModel.stylingGuides) { guide ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selectedGuide == guide) Color(0xFFE65F2B) else Color.DarkGray)
                                                .clickable { viewModel.selectGuide(guide) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(guide, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        this@Column.AnimatedVisibility(
                            visible = showLightingSelector,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.background(Color(0xFF141312))) {
                                Text("LIGHTING AMBIENTS", color = Color(0xFFF9A825), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                                LazyRow(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                                    items(viewModel.lightingEffects) { light ->
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selectedLighting == light) Color(0xFFE65F2B) else Color.DarkGray)
                                                .clickable { viewModel.selectLighting(light) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(light, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2d. Horizontal Modes List
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(viewModel.cameraModes) { mode ->
                            val isSelected = selectedMode == mode
                            Text(
                                text = mode.uppercase(),
                                color = if (isSelected) Color(0xFFE65F2B) else Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { viewModel.selectMode(mode) }
                                    .padding(bottom = 4.dp)
                                    .drawBehind {
                                        if (isSelected) {
                                            drawLine(
                                                color = Color(0xFFE65F2B),
                                                start = Offset(0f, this.size.height),
                                                end = Offset(this.size.width, this.size.height),
                                                strokeWidth = 6f
                                            )
                                        }
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2e. Capture Action Panel (Big Button + Gallery Link + Mode toggle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Gallery Shortcut Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { onNavigateToGallery() }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Gallery",
                                tint = Color.White
                            )
                        }

                        // Center: Capture Button (With Timer countdown trigger)
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape)
                                .background(Color.Transparent)
                                .clickable {
                                    val secs = when (timerState) {
                                        "3s" -> 3
                                        "5s" -> 5
                                        "10s" -> 10
                                        else -> 0
                                    }
                                    if (secs > 0) {
                                        scope.launch {
                                            timerCountdown = secs
                                            while (timerCountdown > 0) {
                                                delay(1000)
                                                timerCountdown--
                                            }
                                            timerCountdown = -1
                                            // Trigger shutter
                                            shutterFlashActive = true
                                            viewModel.capturePhoto(context) { path ->
                                                Toast
                                                    .makeText(
                                                        context,
                                                        "ফটো সেভ হয়েছে গ্যালারিতে!",
                                                        Toast.LENGTH_SHORT
                                                    )
                                                    .show()
                                            }
                                        }
                                    } else {
                                        shutterFlashActive = true
                                        viewModel.capturePhoto(context) { path ->
                                            Toast
                                                .makeText(
                                                    context,
                                                    "ফটো সেভ হয়েছে গ্যালারিতে!",
                                                    Toast.LENGTH_SHORT
                                                )
                                                .show()
                                        }
                                    }
                                }
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE65F2B))
                        )

                        // Right: Video Toggle (Simulated)
                        val isRecording by viewModel.isRecording.collectAsState()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isRecording) Color.Red else Color.White.copy(alpha = 0.1f))
                                .clickable {
                                    viewModel.toggleVideoRecording()
                                    Toast
                                        .makeText(
                                            context,
                                            if (!isRecording) "ভিডিও রেকর্ডিং শুরু হয়েছে!" else "ভিডিও রেকর্ডিং সেভ হয়েছে!",
                                            Toast.LENGTH_SHORT
                                        )
                                        .show()
                                }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Videocam,
                                contentDescription = "Video",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 3. Smart Scene Detection Results Panel (Floating Bottom Sheet Style Dialog)
            if (smartDetectionState !is SmartDetectionState.Idle) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { viewModel.resetSmartDetection() } // tap outside to dismiss
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .testTag("smart_detection_panel"),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1817))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFF9A825),
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "Smart Scene Detection",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { viewModel.resetSmartDetection() }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            when (val state = smartDetectionState) {
                                is SmartDetectionState.Idle -> {}
                                is SmartDetectionState.Detecting -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFFE65F2B))
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            "Gemini AI ছবি বিশ্লেষণ করছে...",
                                            color = Color.LightGray,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                                is SmartDetectionState.Success -> {
                                    val result = state.result
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("DETECTED FOOD", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Text(result.foodType, color = Color(0xFFF9A825), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0xFF4CAF50).copy(alpha = 0.2f))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    "Confidence: " + result.confidence,
                                                    color = Color(0xFF4CAF50),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Divider(color = Color.White.copy(alpha = 0.1f))

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text("AUTO-APPLIED SETTINGS (অপ্টিমাইজড)", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Suggested Filter", color = Color.Gray, fontSize = 9.sp)
                                                Text(result.suggestedFilter, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Suggested Lighting", color = Color.Gray, fontSize = 9.sp)
                                                Text(result.suggestedLighting, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Styling Guide", color = Color.Gray, fontSize = 9.sp)
                                                Text(result.stylingGuide, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text("ANALYSIS ANALYSIS", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = result.reasons,
                                            color = Color.LightGray,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp
                                        )

                                        Spacer(modifier = Modifier.height(24.dp))

                                        Button(
                                            onClick = { viewModel.resetSmartDetection() },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                                        ) {
                                            Text("ধন্যবাদ! শুট করুন", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                is SmartDetectionState.Error -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = Color.Red, modifier = Modifier.size(48.dp))
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(state.message, color = Color.Red, textAlign = TextAlign.Center)
                                        
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = { viewModel.triggerSmartSceneDetection(context) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                                        ) {
                                            Text("আবার চেষ্টা করুন")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
