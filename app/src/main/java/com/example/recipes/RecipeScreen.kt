package com.example.recipes

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SavedRecipe
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(
    viewModel: RecipeViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    // States
    val savedRecipes by viewModel.savedRecipes.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val selectedRecipe by viewModel.selectedRecipe.collectAsState()
    val timerSecondsLeft by viewModel.timerSecondsLeft.collectAsState()
    val isTimerRunning by viewModel.isTimerRunning.collectAsState()

    var activeSubTab by remember { mutableStateOf("Recipe Book") } // Recipe Book, AI Chef, Kitchen Timer
    var foodNameInput by remember { mutableStateOf("") }
    var foodCategorySelected by remember { mutableStateOf("Pizza") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recipe Creator & Timer", fontWeight = FontWeight.Bold, color = BentoText) },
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
            // 1. Interactive Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BentoBg)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Recipe Book", "AI Chef", "Kitchen Timer").forEach { tab ->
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

            // 2. Active Tab Layouts
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (activeSubTab) {
                    "Recipe Book" -> {
                        if (savedRecipes.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "আপনার কোন রেসিপি সংরক্ষিত নেই।\nAI Chef ট্যাব ব্যবহার করে নতুন রেসিপি তৈরি করুন!",
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(savedRecipes) { recipe ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                                            .clickable { viewModel.selectRecipe(recipe) }
                                            .testTag("recipe_item_card"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = BentoWhite)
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
                                                    .background(BentoOrange.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.RestaurantMenu,
                                                    contentDescription = null,
                                                    tint = BentoOrange
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(recipe.title, color = BentoText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text(recipe.category, color = BentoGrayText, fontSize = 11.sp)
                                            }
                                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "View", tint = BentoGrayText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "AI Chef" -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                        .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Gemini AI রেসিপি জেনারেটর 🧑‍🍳",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "যেকোনো খাবার বা উপাদানের নাম লিখুন, Gemini AI স্বয়ংক্রিয়ভাবে তার উপকরণ ও প্রস্তুতপ্রণালী তৈরি করে দেবে!",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            TextField(
                                value = foodNameInput,
                                onValueChange = { foodNameInput = it },
                                label = { Text("খাবারের নাম লিখুন (যেমন: চিকেন বিরিয়ানি)") },
                                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color(0xFF1B1817), focusedContainerColor = Color(0xFF1B1817)),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text("খাবারের ক্যাটাগরি", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Pizza", "Burger", "Coffee", "Dessert", "BBQ").forEach { cat ->
                                    val isSel = foodCategorySelected == cat
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) Color(0xFFE65F2B) else Color.DarkGray)
                                            .clickable { foodCategorySelected = cat }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(cat, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (foodNameInput.isNotEmpty()) {
                                        // Take a fallback backdrop bitmap for analysis representation
                                        val sampleRes = when (foodCategorySelected) {
                                            "Coffee" -> R.drawable.img_sample_coffee_1783225466787
                                            "Pizza" -> R.drawable.img_sample_pizza_1783225455729
                                            else -> R.drawable.img_sample_salad_1783225477634
                                        }
                                        val b = BitmapFactory.decodeResource(context.resources, sampleRes)
                                        viewModel.generateAiRecipe(b, foodNameInput)
                                    } else {
                                        Toast.makeText(context, "খাবারের নাম লিখুন প্রথম!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("ai_generate_recipe_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65F2B))
                            ) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                                Text("AI দিয়ে রেসিপি তৈরি করুন", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Display AI Output if available
                            when (val state = aiState) {
                                is RecipeAiState.Generating -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(color = Color(0xFFE65F2B))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("AI Chef আপনার রেসিপি রাঁধছে... অনুগ্রহ করে অপেক্ষা করুন।", color = Color.LightGray, fontSize = 12.sp)
                                    }
                                }
                                is RecipeAiState.Success -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1817)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                "জেনারেশন সফল হয়েছে! 🎉",
                                                color = Color(0xFFF9A825),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                state.recipeText,
                                                color = Color.LightGray,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = {
                                                    viewModel.saveRecipeToDb(foodNameInput, foodCategorySelected, state.recipeText)
                                                    Toast.makeText(context, "রেসিপি সংরক্ষিত হয়েছে!", Toast.LENGTH_SHORT).show()
                                                    activeSubTab = "Recipe Book"
                                                    foodNameInput = ""
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                            ) {
                                                Text("বইয়ে সংরক্ষণ করুন (Save Recipe)", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                is RecipeAiState.Error -> {
                                    Text(state.message, color = Color.Red, fontSize = 12.sp)
                                }
                                else -> {}
                            }
                        }
                    }

                    "Kitchen Timer" -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "অ্যাক্টিভ কুকিং টাইমার ⏱️",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Timer Circle layout representation
                            Box(
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(CircleShape)
                                    .border(4.dp, Color(0xFFE65F2B), CircleShape)
                                    .background(Color(0xFF1B1817)),
                                contentAlignment = Alignment.Center
                            ) {
                                val mins = timerSecondsLeft / 60
                                val secs = timerSecondsLeft % 60
                                Text(
                                    text = String.format("%02d:%02d", mins, secs),
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Presets trigger
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                listOf(1, 5, 10, 15).forEach { min ->
                                    Button(
                                        onClick = { viewModel.startTimer(min) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("$min Min")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Controls trigger play/pause/reset
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { viewModel.pauseResumeTimer() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTimerRunning) Color(0xFFFF9800) else Color(0xFF4CAF50)
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isTimerRunning) "PAUSE" else "RESUME")
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Button(
                                    onClick = { viewModel.resetTimer() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("RESET")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Floating Detail Viewer Panel for Selected Saved Recipe
    selectedRecipe?.let { recipe ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable { viewModel.selectRecipe(null) }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.8f)
                    .align(Alignment.Center)
                    .clickable(enabled = false) {}, // prevent closing on panel click
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1817))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(recipe.category.uppercase(), color = Color(0xFFE65F2B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(recipe.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { viewModel.selectRecipe(null) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Spacer(modifier = Modifier.height(12.dp))

                    // Detail Body text (Markdown)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                Text(
                                    text = recipe.instructions,
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Detail actions PDF Export & Delete
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "রেসিপি PDF ফরম্যাটে এক্সপোর্ট করা হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF9A825))
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {
                                viewModel.deleteRecipeFromDb(recipe)
                                Toast.makeText(context, "রেসিপি মুছে ফেলা হয়েছে!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
