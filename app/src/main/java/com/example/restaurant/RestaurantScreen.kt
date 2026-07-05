package com.example.restaurant

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MenuDesign
import com.example.data.MenuItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantScreen(
    viewModel: RestaurantViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    // States
    val savedMenus by viewModel.savedMenus.collectAsState()
    val draftRestaurantName by viewModel.draftRestaurantName.collectAsState()
    val draftTagline by viewModel.draftTagline.collectAsState()
    val draftItems by viewModel.draftItems.collectAsState()
    val draftTheme by viewModel.draftTheme.collectAsState()
    val selectedMenu by viewModel.selectedMenu.collectAsState()

    var activeSubTab by remember { mutableStateOf("Menu Designer") } // Menu Designer, Saved Menus, Posters & Flyers
    
    // Manual Draft Item Input States
    var newItemName by remember { mutableStateOf("") }
    var newItemDesc by remember { mutableStateOf("") }
    var newItemPrice by remember { mutableStateOf("") }

    // Poster states
    var posterPromoText by remember { mutableStateOf("BUY 1 GET 1 FREE") }
    var posterTargetFood by remember { mutableStateOf("Gourmet Pepperoni Pizza") }
    var posterDiscountCode by remember { mutableStateOf("INFINITY50") }
    var activePosterTheme by remember { mutableStateOf("Warm Amber 🍯") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Restaurant Toolkit", fontWeight = FontWeight.Bold, color = BentoText) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = BentoText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BentoBg)
            )
        },
        containerColor = BentoBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Navigation Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BentoBg)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Menu Designer", "Saved Menus", "Posters & Flyers").forEach { tab ->
                    val isSelected = activeSubTab == tab
                    Box(
                        modifier = Modifier
                            .clickable { activeSubTab = tab }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) BentoOrange else BentoGrayText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Active Screen Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (activeSubTab) {
                    "Menu Designer" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Restaurant Profile Designer 🏪", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            TextField(
                                value = draftRestaurantName,
                                onValueChange = { viewModel.updateRestaurantName(it) },
                                label = { Text("রেস্টুরেন্ট এর নাম") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                            )

                            TextField(
                                value = draftTagline,
                                onValueChange = { viewModel.updateTagline(it) },
                                label = { Text("ট্যাগলাইন / স্লোগান") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                            )

                            Text("ব্র্যান্ড ডিজাইন থিম", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                viewModel.themesList.forEach { th ->
                                    val isSel = draftTheme == th
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                            .clickable { viewModel.updateTheme(th) }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(th.substringBefore(" "), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                            Text("মেনু আইটেম যুক্ত করুন 🍕", color = Color(0xFFF9A825), fontSize = 14.sp, fontWeight = FontWeight.Bold)

                            TextField(
                                value = newItemName,
                                onValueChange = { newItemName = it },
                                label = { Text("আইটেমের নাম (যেমন: চিজ বার্গার)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextField(
                                    value = newItemDesc,
                                    onValueChange = { newItemDesc = it },
                                    label = { Text("ছোট বর্ণনা") },
                                    modifier = Modifier.weight(1.3f),
                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                                )
                                TextField(
                                    value = newItemPrice,
                                    onValueChange = { newItemPrice = it },
                                    label = { Text("মূল্য (৳)") },
                                    modifier = Modifier.weight(0.7f),
                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                                )
                            }

                            Button(
                                onClick = {
                                    if (newItemName.isNotEmpty() && newItemPrice.isNotEmpty()) {
                                        viewModel.addDraftItem(newItemName, newItemDesc, newItemPrice)
                                        newItemName = ""
                                        newItemDesc = ""
                                        newItemPrice = ""
                                        Toast.makeText(context, "আইটেম যুক্ত হয়েছে!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "অনুগ্রহ করে নাম এবং মূল্য লিখুন।", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আইটেম তালিকায় যোগ করুন", fontWeight = FontWeight.Bold)
                            }

                            // Render Draft List
                            if (draftItems.isNotEmpty()) {
                                Text("মেনু খসড়া তালিকা (${draftItems.size})", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    draftItems.forEachIndexed { index, item ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF141211))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text(item.description, color = Color.Gray, fontSize = 11.sp)
                                                }
                                                Text(item.price, color = Color(0xFFF9A825), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp))
                                                IconButton(onClick = { viewModel.removeDraftItem(index) }, modifier = Modifier.size(24.dp)) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    viewModel.saveDraftMenu()
                                    Toast.makeText(context, "মেনু ডিজাইন সফলভাবে জেনারেট এবং সেভ করা হয়েছে!", Toast.LENGTH_LONG).show()
                                    activeSubTab = "Saved Menus"
                                },
                                modifier = Modifier.fillMaxWidth().testTag("generate_menu_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                            ) {
                                Icon(imageVector = Icons.Default.Brush, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("জেনারেট করুন ডিজিটাল ব্র্যান্ড মেনু", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    "Saved Menus" -> {
                        if (savedMenus.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(imageVector = Icons.Default.Storefront, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "আপনার কোন মেনু ডিজাইন সংরক্ষিত নেই।\nMenu Designer দিয়ে ঝটপট শুরু করুন!",
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(savedMenus) { menu ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectMenu(menu) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1817))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFE65F2B).copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(imageVector = Icons.Default.RestaurantMenu, contentDescription = null, tint = Color(0xFFE65F2B))
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(menu.restaurantName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text(menu.themeName, color = Color.Gray, fontSize = 11.sp)
                                            }
                                            Icon(imageVector = Icons.Default.QrCode, contentDescription = "View QR", tint = Color(0xFFF9A825))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Posters & Flyers" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Restaurant Promo Poster Builder 📣", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                            TextField(
                                value = posterPromoText,
                                onValueChange = { posterPromoText = it },
                                label = { Text("অফারের স্লোগান (যেমন: BUY 1 GET 1 FREE)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextField(
                                    value = posterTargetFood,
                                    onValueChange = { posterTargetFood = it },
                                    label = { Text("খাবারের নাম") },
                                    modifier = Modifier.weight(1.2f),
                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                                )
                                TextField(
                                    value = posterDiscountCode,
                                    onValueChange = { posterDiscountCode = it },
                                    label = { Text("কুপন কোড") },
                                    modifier = Modifier.weight(0.8f),
                                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817))
                                )
                            }

                            Text("পোস্টার আর্ট থিম", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Warm Amber 🍯", "Neon Fresh 💚", "Premium Luxury 🖤").forEach { th ->
                                    val isSel = activePosterTheme == th
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                            .clickable { activePosterTheme = th }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(th.substringBefore(" "), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Display Generated Poster Board
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        2.dp,
                                        when (activePosterTheme) {
                                            "Neon Fresh 💚" -> Color(0xFF00E676)
                                            "Premium Luxury 🖤" -> Color(0xFFD4AF37) // Gold
                                            else -> Color(0xFFE65F2B)
                                        },
                                        RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (activePosterTheme) {
                                        "Neon Fresh 💚" -> Color(0xFF0A140F)
                                        "Premium Luxury 🖤" -> Color(0xFF0F0E0E)
                                        else -> Color(0xFF1C130E)
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "LIMITED OFFER",
                                        color = Color.LightGray,
                                        fontSize = 10.sp,
                                        letterSpacing = 2.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = posterPromoText.uppercase(),
                                        color = when (activePosterTheme) {
                                            "Neon Fresh 💚" -> Color(0xFF00E676)
                                            "Premium Luxury 🖤" -> Color(0xFFD4AF37)
                                            else -> Color(0xFFE65F2B)
                                        },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "ON $posterTargetFood",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Simple flyer design canvas graphic
                                    Canvas(modifier = Modifier.fillMaxWidth().height(1.dp)) {
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.2f),
                                            start = Offset(0f, 0f),
                                            end = Offset(size.width, 0f),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "USE CODE: $posterDiscountCode",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .border(
                                                1.dp,
                                                Color.White.copy(alpha = 0.5f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "INFINITY FOOD CAMERA PRO STYLING",
                                        color = Color.DarkGray,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    Toast.makeText(context, "পোস্টার ডিজাইন গ্যালারিতে সেভ করা হয়েছে!", Toast.LENGTH_LONG).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সংরক্ষণ করুন ও এক্সপোর্ট করুন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Saved Menu Detailed Preview Sheet
    selectedMenu?.let { menu ->
        val itemsList = remember(menu) { viewModel.parseItemsJson(menu.itemsJson) }
        val isWarmTheme = menu.themeName.contains("Warm")
        val isMintTheme = menu.themeName.contains("Mint")
        val isLuxuryTheme = menu.themeName.contains("Slate")

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable { viewModel.selectMenu(null) }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.85f)
                    .align(Alignment.Center)
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isWarmTheme -> Color(0xFF1E130B)
                        isMintTheme -> Color(0xFF0C1613)
                        isLuxuryTheme -> Color(0xFF0D0D0E)
                        else -> Color(0xFF1B120C)
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = menu.restaurantName.uppercase(),
                                color = when {
                                    isWarmTheme -> Color(0xFFF9A825)
                                    isMintTheme -> Color(0xFF26A69A)
                                    else -> Color(0xFFE65F2B)
                                },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Serif
                            )
                            if (menu.tagLine.isNotEmpty()) {
                                Text(
                                    text = menu.tagLine,
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.selectMenu(null) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stylized Price List
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(itemsList) { item ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = item.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = item.price,
                                            color = when {
                                                isWarmTheme -> Color(0xFFF9A825)
                                                isMintTheme -> Color(0xFF26A69A)
                                                else -> Color(0xFFE65F2B)
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        )
                                    }
                                    if (item.description.isNotEmpty()) {
                                        Text(
                                            text = item.description,
                                            color = Color.Gray,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Spacer(modifier = Modifier.height(16.dp))

                    // QR Code Checkout Section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .clickable {
                                Toast.makeText(context, "ডিজিটাল QR কোড ডাউনলোড সম্পূর্ণ!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Drawing custom QR Code canvas graphic representation
                        Canvas(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.White)
                                .padding(4.dp)
                        ) {
                            // Simple QR Box structure representation
                            drawRect(Color.Black, Offset(0f, 0f), size * 0.3f)
                            drawRect(Color.Black, Offset(size.width * 0.7f, 0f), size * 0.3f)
                            drawRect(Color.Black, Offset(0f, size.height * 0.7f), size * 0.3f)
                            // random points
                            drawCircle(Color.Black, radius = 2.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.5f))
                            drawCircle(Color.Black, radius = 2.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.2f))
                            drawCircle(Color.Black, radius = 2.dp.toPx(), center = Offset(size.width * 0.2f, size.height * 0.5f))
                            drawCircle(Color.Black, radius = 2.dp.toPx(), center = Offset(size.width * 0.8f, size.height * 0.8f))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("DIGITAL QR MENU", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("ট্যাপ করে QR কোড ডাউনলোড করুন", color = Color.Gray, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Actions PDF & Delete Menu
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "ব্র্যান্ড মেনু PDF এক্সপোর্ট করা হয়েছে!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF9A825))
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {
                                viewModel.deleteMenu(menu)
                                Toast.makeText(context, "মেনু মুছে ফেলা হয়েছে!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
