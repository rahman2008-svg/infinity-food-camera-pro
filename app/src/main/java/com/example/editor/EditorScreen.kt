package com.example.editor

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    // States from ViewModel
    val brightness by viewModel.brightness.collectAsState()
    val contrast by viewModel.contrast.collectAsState()
    val saturation by viewModel.saturation.collectAsState()
    val warmth by viewModel.warmth.collectAsState()
    val vibrance by viewModel.vibrance.collectAsState()
    val sharpness by viewModel.sharpness.collectAsState()

    val activeEnhancers by viewModel.activeEnhancers.collectAsState()
    val selectedBackground by viewModel.selectedBackground.collectAsState()
    val placedOverlays by viewModel.placedOverlays.collectAsState()
    val sourceImageUri by viewModel.sourceImageUri.collectAsState()
    val sourceImageRes by viewModel.sourceImageRes.collectAsState()
    val visibleLayers by viewModel.visibleLayers.collectAsState()

    // Editor Tabs State
    var activeTab by remember { mutableStateOf("Adjust") } // Adjust, Enhance, Background, Props, Stickers, Text, Layers
    var customText by remember { mutableStateOf("") }
    var selectedFont by remember { mutableStateOf("Gourmet Display") }
    var selectedExportAspect by remember { mutableStateOf("Instagram Post (1:1)") }
    var selectedExportFormat by remember { mutableStateOf("JPG") }
    var activeSelectedOverlayId by remember { mutableStateOf<String?>(null) }

    // Decode / Prepare background Bitmap
    val imageBitmap = remember(sourceImageUri, sourceImageRes) {
        if (sourceImageUri != null) {
            val file = File(sourceImageUri!!)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath).asImageBitmap()
            } else {
                null
            }
        } else {
            null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Editor Pro", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetEditor() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", tint = Color.LightGray)
                    }
                    Button(
                        onClick = {
                            viewModel.saveEditedPhoto(context, selectedExportAspect, selectedExportFormat) { path ->
                                Toast.makeText(context, "এডিটেড ফটো গ্যালারিতে সেভ করা হয়েছে!", Toast.LENGTH_LONG).show()
                                onNavigateBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B)),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("SAVE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1B1817))
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Image Viewport / Editing Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.1f)
                    .background(Color.DarkGray)
                    .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background replaces simulation layer
                if (visibleLayers.contains("Background") && selectedBackground != "Original") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                when (selectedBackground) {
                                    "Wooden Table 🪵" -> Color(0xFF5D4037)
                                    "Marble Table 🪨" -> Color(0xFFE0E0E0)
                                    "Restaurant Table 🍽️" -> Color(0xFF8D6E63)
                                    "Kitchen 🍳" -> Color(0xFF263238)
                                    "Dark Slate 🖤" -> Color(0xFF212121)
                                    else -> Color.White
                                }
                            )
                    ) {
                        // Ambient texture drawing
                        Text(
                            text = selectedBackground.takeLast(2),
                            fontSize = 120.sp,
                            modifier = Modifier.align(Alignment.Center).scale(2.5f).rotate(15f),
                            color = Color.White.copy(alpha = 0.08f)
                        )
                    }
                }

                // Primary Food Photo layer
                if (visibleLayers.contains("Food Layer")) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (selectedExportAspect.contains("1:1")) 0.85f else 0.7f)
                            .aspectRatio(
                                when {
                                    selectedExportAspect.contains("1:1") -> 1f
                                    selectedExportAspect.contains("9:16") -> 9f / 16f
                                    selectedExportAspect.contains("4:3") -> 4f / 3f
                                    selectedExportAspect.contains("16:9") -> 16f / 9f
                                    else -> 3f / 4f
                                }
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .testTag("editor_canvas")
                    ) {
                        // Display primary source image
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "Editor Source",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawWithContent {
                                        drawContent()
                                        // Visual parameters simulations
                                        if (brightness != 0f) {
                                            val bColor = if (brightness > 0) Color.White else Color.Black
                                            drawRect(bColor.copy(alpha = (kotlin.math.abs(brightness) / 200f).coerceIn(0f, 0.7f)), blendMode = if (brightness > 0) BlendMode.Screen else BlendMode.ColorBurn)
                                        }
                                        if (warmth != 0f) {
                                            val wColor = if (warmth > 0) Color(0xFFFFB74D) else Color(0xFF64B5F6)
                                            drawRect(wColor.copy(alpha = (kotlin.math.abs(warmth) / 250f).coerceIn(0f, 0.4f)), blendMode = BlendMode.Overlay)
                                        }
                                        if (vibrance > 0f) {
                                            drawRect(Color.White.copy(alpha = 0.05f), blendMode = BlendMode.Luminosity)
                                        }
                                    },
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = sourceImageRes),
                                contentDescription = "Editor Source Fallback",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawWithContent {
                                        drawContent()
                                        // Visual parameters simulations
                                        if (brightness != 0f) {
                                            val bColor = if (brightness > 0) Color.White else Color.Black
                                            drawRect(bColor.copy(alpha = (kotlin.math.abs(brightness) / 200f).coerceIn(0f, 0.7f)), blendMode = if (brightness > 0) BlendMode.Screen else BlendMode.ColorBurn)
                                        }
                                        if (warmth != 0f) {
                                            val wColor = if (warmth > 0) Color(0xFFFFB74D) else Color(0xFF64B5F6)
                                            drawRect(wColor.copy(alpha = (kotlin.math.abs(warmth) / 250f).coerceIn(0f, 0.4f)), blendMode = BlendMode.Overlay)
                                        }
                                        if (vibrance > 0f) {
                                            drawRect(Color.White.copy(alpha = 0.05f), blendMode = BlendMode.Luminosity)
                                        }
                                    },
                                contentScale = ContentScale.Crop
                            )
                        }

                        // Enhancers and Specialists text labels indicators overlay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .align(Alignment.TopStart),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            activeEnhancers.forEach { enhancer ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFE65F2B).copy(alpha = 0.85f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = enhancer.replace("🍟", "").replace("🥩", "").replace("🧁", "").replace("🧀", "").replace("🥬", "").replace("💨", "").trim(),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Render Interactive Placed Overlays (Stickers, Texts, Props)
                        placedOverlays.forEach { overlay ->
                            // Check visibility layers
                            val isVisible = when (overlay.type) {
                                "sticker" -> visibleLayers.contains("Sticker")
                                "text" -> visibleLayers.contains("Text")
                                else -> visibleLayers.contains("Sticker")
                            }

                            if (isVisible) {
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                overlay.posX.roundToInt(),
                                                overlay.posY.roundToInt()
                                            )
                                        }
                                        .pointerInput(overlay.id) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                viewModel.updateOverlayPosition(
                                                    overlay.id,
                                                    overlay.posX + dragAmount.x,
                                                    overlay.posY + dragAmount.y
                                                )
                                                activeSelectedOverlayId = overlay.id
                                            }
                                        }
                                        .border(
                                            1.dp,
                                            if (activeSelectedOverlayId == overlay.id) Color(0xFFE65F2B) else Color.Transparent,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .clickable { activeSelectedOverlayId = overlay.id }
                                        .padding(8.dp)
                                ) {
                                    if (overlay.type == "text") {
                                        Text(
                                            text = overlay.content,
                                            color = if (selectedFont == "Price Tag") Color(0xFFF9A825) else Color.White,
                                            fontSize = (18f * overlay.scale).sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = when (overlay.fontName) {
                                                "Gourmet Display" -> FontFamily.Serif
                                                "Restaurant Modern" -> FontFamily.SansSerif
                                                "Recipe Brush" -> FontFamily.Cursive
                                                else -> FontFamily.Monospace
                                            },
                                            modifier = if (selectedFont == "Price Tag") {
                                                Modifier
                                                    .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                                    .border(1.dp, Color(0xFFF9A825), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            } else {
                                                Modifier
                                            }
                                        )
                                    } else {
                                        // Sticker / Prop Emoji icon
                                        Text(
                                            text = overlay.content,
                                            fontSize = (32f * overlay.scale).sp
                                        )
                                    }

                                    // Small Close Delete trigger floating on active item
                                    if (activeSelectedOverlayId == overlay.id) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color.Red)
                                                .align(Alignment.TopEnd)
                                                .clickable { viewModel.removeOverlay(overlay.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Delete",
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Editor Dashboard Section (Tabs + Controllers)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.9f)
                    .background(Color(0xFF1B1817))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 2a. Tabs selectors categories row
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF141211))
                            .padding(vertical = 4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf("Adjust", "Enhance", "Background", "Props", "Stickers", "Text", "Layers", "Export")) { tab ->
                            val isSelected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFE65F2B) else Color.Transparent)
                                    .clickable { activeTab = tab }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tab,
                                    color = if (isSelected) Color.White else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // 2b. Tab Contents
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp)
                    ) {
                        when (activeTab) {
                            "Adjust" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Brightness
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("BRIGHTNESS", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(80.dp))
                                        Slider(
                                            value = brightness,
                                            onValueChange = { viewModel.setBrightness(it) },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B))
                                        )
                                    }
                                    // Contrast
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("CONTRAST", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(80.dp))
                                        Slider(
                                            value = contrast,
                                            onValueChange = { viewModel.setContrast(it) },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B))
                                        )
                                    }
                                    // Saturation
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("SATURATION", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(80.dp))
                                        Slider(
                                            value = saturation,
                                            onValueChange = { viewModel.setSaturation(it) },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B))
                                        )
                                    }
                                    // Warmth
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("WARMTH", color = Color.Gray, fontSize = 9.sp, modifier = Modifier.width(80.dp))
                                        Slider(
                                            value = warmth,
                                            onValueChange = { viewModel.setWarmth(it) },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = Color(0xFFE65F2B), activeTrackColor = Color(0xFFE65F2B))
                                        )
                                    }
                                }
                            }

                            "Enhance" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Gourmet Food Enhancers", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("Crisp Food 🍟", "Juicy Meat 🥩", "Cream Effect 🧁", "Melted Cheese 🧀").forEach { enhancer ->
                                            val isActive = activeEnhancers.contains(enhancer)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isActive) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { viewModel.toggleEnhancer(enhancer) }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                            ) {
                                                Text(enhancer, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            "Background" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Replace Scene Backdrop", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(viewModel.backgrounds) { bg ->
                                            val isSel = selectedBackground == bg
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { viewModel.selectBackground(bg) }
                                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                            ) {
                                                Text(bg, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            "Props" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Tap to place photo props (Dine Styling)", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(viewModel.propsLibrary) { prop ->
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.DarkGray)
                                                    .clickable { viewModel.addOverlay("prop", prop) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(prop, fontSize = 24.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            "Stickers" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Tap to place fun food stamps", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        items(viewModel.stickerLibrary) { sticker ->
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.DarkGray)
                                                    .clickable { viewModel.addOverlay("sticker", sticker) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(sticker, fontSize = 24.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            "Text" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Add custom typography layers", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        TextField(
                                            value = customText,
                                            onValueChange = { customText = it },
                                            placeholder = { Text("মজার বার্গার! 🍔", fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.DarkGray, focusedContainerColor = Color.DarkGray)
                                        )
                                        Button(
                                            onClick = {
                                                if (customText.isNotEmpty()) {
                                                    viewModel.addOverlay("text", customText, selectedFont)
                                                    customText = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                                        ) {
                                            Text("STAMP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(listOf("Gourmet Display", "Restaurant Modern", "Recipe Brush", "Price Tag")) { font ->
                                            val isSel = selectedFont == font
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { selectedFont = font }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(font, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            "Layers" -> {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Text("Canvas Layer Control (Toggle visibility)", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("Food Layer", "Background", "Sticker", "Text").forEach { layer ->
                                            val isVis = visibleLayers.contains(layer)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isVis) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { viewModel.toggleLayerVisibility(layer) }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text(layer, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            "Export" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Preset Crop & Sizing Aspect", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        viewModel.exportAspects.forEach { aspect ->
                                            val isSel = selectedExportAspect == aspect
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { selectedExportAspect = aspect }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(aspect.substringBefore(" ("), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("Output Format", color = Color(0xFFF9A825), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("JPG", "PNG", "PDF (High-Res)").forEach { format ->
                                            val isSel = selectedExportFormat == format
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                                    .clickable { selectedExportFormat = format }
                                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                            ) {
                                                Text(format, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
}
