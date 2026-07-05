package com.example.gallery

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GalleryImage
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEditor: (String) -> Unit
) {
    val context = LocalContext.current

    // States
    val galleryImages by viewModel.galleryImages.collectAsState()
    val selectedImage by viewModel.selectedImage.collectAsState()

    var activeCategoryFilter by remember { mutableStateOf("All") }

    // Filter images locally
    val filteredImages = remember(galleryImages, activeCategoryFilter) {
        galleryImages.filter { img ->
            when (activeCategoryFilter) {
                "All" -> true
                "Favorites" -> img.isFavorite
                else -> img.category == activeCategoryFilter
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "My Gourmet Gallery", 
                        fontWeight = FontWeight.ExtraBold, 
                        color = BentoText,
                        fontSize = 18.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack, 
                            contentDescription = "Back", 
                            tint = BentoText
                        )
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
            // 1. Bento Category Filter Chips Scrollable Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pizza", "Coffee", "Salad", "Edited", "Favorites").forEach { filter ->
                    val isSelected = activeCategoryFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) BentoOrange else BentoWhite)
                            .border(1.dp, if (isSelected) BentoOrange else BentoBorder, RoundedCornerShape(12.dp))
                            .clickable { activeCategoryFilter = filter }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = filter,
                            color = if (isSelected) Color.White else BentoText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Bento Grid List Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                if (filteredImages.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary, 
                            contentDescription = null, 
                            tint = BentoGrayText.copy(alpha = 0.5f), 
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "কোন ফটো পাওয়া যায়নি।\nক্যামেরা দিয়ে নতুন স্ন্যাপ নিয়ে শুরু করুন!",
                            color = BentoGrayText,
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredImages) { img ->
                            val bitmap = remember(img.imageUri) {
                                try {
                                    BitmapFactory.decodeFile(img.imageUri)?.asImageBitmap()
                                } catch (e: Exception) {
                                    null
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                                    .clickable { viewModel.selectImage(img) }
                                    .testTag("gallery_item_grid_card"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = BentoWhite)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = img.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        // fallback box
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFFE8F5E9)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Restaurant, 
                                                contentDescription = null, 
                                                tint = BentoOrange
                                            )
                                        }
                                    }

                                    // Small Favorite indicator badge
                                    if (img.isFavorite) {
                                        Box(
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White)
                                                .align(Alignment.TopEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Fav",
                                                tint = Color.Red,
                                                modifier = Modifier.size(12.dp)
                                            )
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

    // 3. Floating Detail Viewer Modal Sheet (Bento Style)
    selectedImage?.let { img ->
        val fullBitmap = remember(img.imageUri) {
            try {
                BitmapFactory.decodeFile(img.imageUri)?.asImageBitmap()
            } catch (e: Exception) {
                null
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable { viewModel.selectImage(null) }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.8f)
                    .align(Alignment.Center)
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoWhite)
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
                            Text(
                                text = img.category.uppercase(), 
                                color = BentoOrange, 
                                fontSize = 10.sp, 
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = img.title, 
                                color = BentoText, 
                                fontSize = 18.sp, 
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        IconButton(onClick = { viewModel.selectImage(null) }) {
                            Icon(
                                imageVector = Icons.Default.Close, 
                                contentDescription = "Close", 
                                tint = BentoGrayText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Detail Photo Render box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BentoBg)
                            .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                    ) {
                        if (fullBitmap != null) {
                            Image(
                                bitmap = fullBitmap,
                                contentDescription = img.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("ফটো লোড করা যায়নি", color = BentoGrayText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Detail Actions Panel: Delete, Favorite, and EDIT IN EDITOR WORKBENCH
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(img) },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoBg)
                                    .border(1.dp, BentoBorder, RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = if (img.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (img.isFavorite) Color.Red else BentoGrayText
                                )
                            }
                            IconButton(
                                onClick = {
                                    viewModel.deleteImage(img)
                                    Toast.makeText(context, "ফটো মুছে ফেলা হয়েছে!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoBg)
                                    .border(1.dp, BentoBorder, RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete, 
                                    contentDescription = "Delete", 
                                    tint = Color.Red
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.selectImage(null)
                                onNavigateToEditor(img.imageUri)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoOrange),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brush, 
                                contentDescription = null, 
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EDIT WORKBENCH", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
