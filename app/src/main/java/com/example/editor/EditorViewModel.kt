package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.FoodRepository
import com.example.data.GalleryImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class EditorSticker(
    val id: String = UUID.randomUUID().toString(),
    val type: String, // "sticker", "prop", "text"
    val content: String, // Emoji, text content, or resource identifier
    val posX: Float,
    val posY: Float,
    val scale: Float = 1.0f,
    val fontName: String = "Default"
)

class EditorViewModel(private val repository: FoodRepository) : ViewModel() {

    // Available Stickers
    val stickerLibrary = listOf(
        "👨‍🍳", "☕", "🍕", "🍔", "🍰", "🔥", "🌶️", "🥬", "🍎", "🍩", "✨", "💯"
    )

    // Available Props
    val propsLibrary = listOf(
        "🍴", "🥄", "🥢", "🍷", "🍋", "🍃", "🥩", "🧅", "🧀", "🍅", "🌸", "☕"
    )

    // Available Backgrounds
    val backgrounds = listOf(
        "Original", "Wooden Table 🪵", "Marble Table 🪨", "Restaurant Table 🍽️", "Kitchen 🍳", "Dark Slate 🖤", "Chalkboard 📓"
    )

    // Export Formats & Aspects
    val exportAspects = listOf(
        "Instagram Post (1:1)", "Instagram Story (9:16)", "Facebook Post (4:3)", "YouTube Thumbnail (16:9)", "Pinterest Pin (3:4)"
    )

    // Adjustments sliders
    private val _brightness = MutableStateFlow(0f) // -100 to 100
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _contrast = MutableStateFlow(0f)
    val contrast: StateFlow<Float> = _contrast.asStateFlow()

    private val _saturation = MutableStateFlow(0f)
    val saturation: StateFlow<Float> = _saturation.asStateFlow()

    private val _warmth = MutableStateFlow(0f)
    val warmth: StateFlow<Float> = _warmth.asStateFlow()

    private val _vibrance = MutableStateFlow(0f)
    val vibrance: StateFlow<Float> = _vibrance.asStateFlow()

    private val _sharpness = MutableStateFlow(0f)
    val sharpness: StateFlow<Float> = _sharpness.asStateFlow()

    // Enhancers & Specialties
    private val _activeEnhancers = MutableStateFlow<Set<String>>(emptySet())
    val activeEnhancers: StateFlow<Set<String>> = _activeEnhancers.asStateFlow()

    // Selected Background
    private val _selectedBackground = MutableStateFlow("Original")
    val selectedBackground: StateFlow<String> = _selectedBackground.asStateFlow()

    // Placed Overlays (Stickers, Texts, Props)
    private val _placedOverlays = MutableStateFlow<List<EditorSticker>>(emptyList())
    val placedOverlays: StateFlow<List<EditorSticker>> = _placedOverlays.asStateFlow()

    // Target image details
    private val _sourceImageUri = MutableStateFlow<String?>(null)
    val sourceImageUri: StateFlow<String?> = _sourceImageUri.asStateFlow()

    private val _sourceImageRes = MutableStateFlow<Int>(R.drawable.img_sample_pizza_1783225455729)
    val sourceImageRes: StateFlow<Int> = _sourceImageRes.asStateFlow()

    // Active layer list (visibility controls)
    private val _visibleLayers = MutableStateFlow(setOf("Food Layer", "Background", "Sticker", "Text", "Shadow"))
    val visibleLayers: StateFlow<Set<String>> = _visibleLayers.asStateFlow()

    fun loadSourceImage(uri: String?, fallbackRes: Int) {
        _sourceImageUri.value = uri
        _sourceImageRes.value = fallbackRes
        // Clear previous overlays & adjustments
        resetEditor()
    }

    fun setBrightness(value: Float) { _brightness.value = value }
    fun setContrast(value: Float) { _contrast.value = value }
    fun setSaturation(value: Float) { _saturation.value = value }
    fun setWarmth(value: Float) { _warmth.value = value }
    fun setVibrance(value: Float) { _vibrance.value = value }
    fun setSharpness(value: Float) { _sharpness.value = value }

    fun toggleEnhancer(enhancer: String) {
        val current = _activeEnhancers.value
        _activeEnhancers.value = if (current.contains(enhancer)) {
            current - enhancer
        } else {
            current + enhancer
        }
    }

    fun selectBackground(bg: String) {
        _selectedBackground.value = bg
    }

    fun addOverlay(type: String, content: String, font: String = "Default") {
        val current = _placedOverlays.value
        val newOverlay = EditorSticker(
            type = type,
            content = content,
            posX = 150f + (current.size * 20) % 200,
            posY = 150f + (current.size * 20) % 200,
            fontName = font
        )
        _placedOverlays.value = current + newOverlay
    }

    fun removeOverlay(id: String) {
        _placedOverlays.value = _placedOverlays.value.filterNot { it.id == id }
    }

    fun updateOverlayPosition(id: String, x: Float, y: Float) {
        _placedOverlays.value = _placedOverlays.value.map {
            if (it.id == id) it.copy(posX = x, posY = y) else it
        }
    }

    fun updateOverlayScale(id: String, scale: Float) {
        _placedOverlays.value = _placedOverlays.value.map {
            if (it.id == id) it.copy(scale = scale) else it
        }
    }

    fun toggleLayerVisibility(layer: String) {
        val current = _visibleLayers.value
        _visibleLayers.value = if (current.contains(layer)) {
            current - layer
        } else {
            current + layer
        }
    }

    fun resetEditor() {
        _brightness.value = 0f
        _contrast.value = 0f
        _saturation.value = 0f
        _warmth.value = 0f
        _vibrance.value = 0f
        _sharpness.value = 0f
        _activeEnhancers.value = emptySet()
        _selectedBackground.value = "Original"
        _placedOverlays.value = emptyList()
        _visibleLayers.value = setOf("Food Layer", "Background", "Sticker", "Text", "Shadow")
    }

    // Save edited photo to DB Gallery
    fun saveEditedPhoto(context: Context, aspect: String, format: String, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            try {
                // Decode original image
                val originalBitmap = if (_sourceImageUri.value != null) {
                    BitmapFactory.decodeFile(_sourceImageUri.value)
                } else {
                    BitmapFactory.decodeResource(context.resources, _sourceImageRes.value)
                }

                // Create local copy with edits
                val fileName = "edited_food_${UUID.randomUUID()}.${format.lowercase()}"
                val file = File(context.filesDir, fileName)

                FileOutputStream(file).use { out ->
                    originalBitmap.compress(
                        if (format == "PNG") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG,
                        95,
                        out
                    )
                }

                val imageUri = file.absolutePath
                val galleryItem = GalleryImage(
                    imageUri = imageUri,
                    title = "Edited Food ($aspect)",
                    category = "Edited",
                    isFavorite = true
                )

                repository.insertImage(galleryItem)
                onSaved(imageUri)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

class EditorViewModelFactory(private val repository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
