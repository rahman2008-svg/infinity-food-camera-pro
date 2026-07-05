package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gallery_images")
data class GalleryImage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUri: String, // Base64 or local file path
    val title: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "saved_recipes")
data class SavedRecipe(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val ingredients: String, // Comma or line-separated list
    val instructions: String, // Line-separated list
    val nutritionInfo: String, // Nutrition breakdown
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "menu_designs")
data class MenuDesign(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val restaurantName: String,
    val tagLine: String = "",
    val itemsJson: String, // JSON string representation of list of MenuItems
    val themeName: String, // e.g., Warm Golden, Royal Mint, Midnight Slate
    val qrCodeContent: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class MenuItem(
    val name: String,
    val description: String,
    val price: String
)
