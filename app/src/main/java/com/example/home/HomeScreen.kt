package com.example.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    hasApiKey: Boolean,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = BentoBg,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BentoBg)
        ) {
            // 1. Bento Header Bar (Logo and Custom Menu)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stylized Bento Camera Lens Icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BentoOrange)
                            .shadow(4.dp, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.White, CircleShape)
                            )
                        }
                    }

                    // Brand Headers
                    Column {
                        Text(
                            text = "Infinity Food",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoText,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "CAMERA PRO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOrange,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                // Interactive Hamburger Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, CircleShape)
                        .clickable {
                            Toast.makeText(context, "Infinity Premium Settings Active", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Box(modifier = Modifier.size(18.dp, 2.dp).background(BentoText, RoundedCornerShape(1.dp)))
                        Box(modifier = Modifier.size(12.dp, 2.dp).background(BentoText, RoundedCornerShape(1.dp)))
                    }
                }
            }

            // 2. Bento Scrollable Grid Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // TILE A: Primary Viewfinder Camera Card (Full Width)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .shadow(4.dp, RoundedCornerShape(32.dp))
                        .clickable { onNavigate("camera") }
                        .testTag("home_camera_card")
                ) {
                    // Preview Image Background
                    Image(
                        painter = painterResource(id = R.drawable.img_sample_pizza_1783225455729),
                        contentDescription = "Camera Viewfinder",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Cinematic shadow overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.2f),
                                        Color.Black.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )

                    // Smart Detection Badge (Top-Left)
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.25f))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF00FF00), CircleShape)
                            )
                            Text(
                                text = "🍔 Smart: Burger Mode",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Card Bottom Panel (Title and Shutter trigger)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT MODE",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Auto Food Lens",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Giant Camera Trigger Button
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(BentoOrange)
                                .border(4.dp, Color.White, CircleShape)
                                .shadow(6.dp, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Trigger",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // TILE B: Middle Bento Row containing Editor and Column (Recipes & Gallery)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LEFT: Advanced Food Editor Card (spans half, tall)
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .background(BentoWhite)
                            .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                            .clickable { onNavigate("editor") }
                            .testTag("home_editor_card")
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoOrange.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✨", fontSize = 20.sp)
                        }

                        Column {
                            Text(
                                text = "Advanced\nFood Editor",
                                color = BentoText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 18.sp
                            )
                            Text(
                                text = "Crisp & Juicy effects",
                                color = BentoGrayText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // RIGHT: Stacked Column (Recipe Book and My Gallery)
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Recipe Book Card (Contrast Dark Card)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(BentoDarkCard)
                                .clickable { onNavigate("recipes") }
                                .testTag("home_recipes_card")
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📖", fontSize = 16.sp)
                            }
                            Column {
                                Text(
                                    text = "Recipe Book",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AI Chef Cook",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                            }
                        }

                        // My Gallery Card (Clean White)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(BentoWhite)
                                .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                                .clickable { onNavigate("gallery") }
                                .testTag("home_gallery_card")
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Mini overlapping thumbnails
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(end = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .align(Alignment.TopStart)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFFFB067))
                                        .border(2.dp, Color.White, RoundedCornerShape(6.dp))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BentoOrange)
                                        .border(2.dp, Color.White, RoundedCornerShape(6.dp))
                                )
                            }
                            Column {
                                Text(
                                    text = "Gallery",
                                    color = BentoText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "My Captures",
                                    color = BentoGrayText,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                // TILE C: Restaurant Toolkit Banner (Full Width)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                        .clickable { onNavigate("restaurant") }
                        .testTag("home_restaurant_card")
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📊", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Restaurant Toolkit",
                                color = BentoText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Poster, Menu & QR Design",
                                color = BentoGrayText,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(BentoOrange)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PRO",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // TILE D: Premium Filters Presets Card (Full Width)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                        .clickable { onNavigate("camera") }
                        .testTag("home_presets_card")
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF3E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎨", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "Premium Presets",
                                color = BentoText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "500+ cinema food filters unlocked",
                                color = BentoGrayText,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Go",
                        tint = BentoOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // TILE E: API Secrets Status Panel (Full Width)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (hasApiKey) Color(0xFF4CAF50) else BentoOrange)
                    )
                    Column {
                        Text(
                            text = if (hasApiKey) "Gemini API Active (স্মার্ট মোড চালু)" else "Gemini API Key Missing (স্মার্ট মোড সীমিত)",
                            color = BentoText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasApiKey) 
                                "AI সিন ডিটেকশন ও রেসিপি জেনারেটর সম্পূর্ণ সচল!" 
                            else 
                                "AI ফিচারগুলোর জন্য AI Studio Secrets প্যানেলে GEMINI_API_KEY বসান!",
                            color = BentoGrayText,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // 3. Floating Bottom Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, RoundedCornerShape(28.dp))
                        .shadow(8.dp, RoundedCornerShape(28.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Home (Active)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                Toast.makeText(context, "Already on Home screen", Toast.LENGTH_SHORT).show()
                            }
                            .padding(8.dp)
                    ) {
                        Text("🏠", fontSize = 18.sp)
                        Text(
                            text = "HOME",
                            color = BentoOrange,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Camera (Quick Access)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("camera") }
                            .padding(8.dp)
                    ) {
                        Text("🎥", fontSize = 18.sp)
                        Text(
                            text = "CAMERA",
                            color = BentoGrayText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(BentoBorder)
                    )

                    // Filter Quick Mode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("camera") }
                            .padding(8.dp)
                    ) {
                        Text("🎨", fontSize = 18.sp)
                        Text(
                            text = "FILTER",
                            color = BentoGrayText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Favorites Quick Filter (Goes to Gallery with favorite)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onNavigate("gallery") }
                            .padding(8.dp)
                    ) {
                        Text("⭐", fontSize = 18.sp)
                        Text(
                            text = "FAVES",
                            color = BentoGrayText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
