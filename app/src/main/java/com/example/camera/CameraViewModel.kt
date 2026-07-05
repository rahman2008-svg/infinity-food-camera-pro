package com.example.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.FoodRepository
import com.example.data.GalleryImage
import com.example.data.GeminiServiceClient
import com.example.data.SmartDetectionResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed interface SmartDetectionState {
    object Idle : SmartDetectionState
    object Detecting : SmartDetectionState
    data class Success(val result: SmartDetectionResult) : SmartDetectionState
    data class Error(val message: String) : SmartDetectionState
}

class CameraViewModel(private val repository: FoodRepository) : ViewModel() {

    // Camera Modes
    val cameraModes = listOf(
        "Auto Food", "Pro Food", "Restaurant", "BBQ", "Dessert", 
        "Coffee", "Tea", "Cake", "Pizza", "Burger", "Sushi", "Salad", "Fruits", "Street Food"
    )
    
    // Filters (500+ filters categorized, presenting primary curated filters)
    val filters = listOf(
        "None", "Warm", "Honey", "Caramel", "Golden", "Toast", "Fresh", "Mint", 
        "Green", "Lemon", "Nature", "Sweet", "Candy", "Pink", "Vanilla", 
        "Restaurant", "Romantic", "Luxury", "Candle Light", "Cafe", 
        "Film", "Kodak", "Fuji", "Vintage", "Retro", "Cinema"
    )

    // Styling Guides
    val stylingGuides = listOf(
        "None", "Plate Center Guide", "Top View Guide", "Angle Guide (45°)", 
        "Table Grid", "Rule of Thirds", "Golden Ratio"
    )

    // Lighting effects
    val lightingEffects = listOf(
        "None", "Bright Food", "Soft Light", "Warm Light", "Cool Light", "Candle Light", "Studio Light"
    )

    // UI States
    private val _selectedMode = MutableStateFlow("Auto Food")
    val selectedMode: StateFlow<String> = _selectedMode.asStateFlow()

    private val _selectedFilter = MutableStateFlow("None")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _selectedGuide = MutableStateFlow("None")
    val selectedGuide: StateFlow<String> = _selectedGuide.asStateFlow()

    private val _selectedLighting = MutableStateFlow("None")
    val selectedLighting: StateFlow<String> = _selectedLighting.asStateFlow()

    // Camera Parameter Manual Controls
    private val _exposure = MutableStateFlow(0f) // -2f to +2f
    val exposure: StateFlow<Float> = _exposure.asStateFlow()

    private val _iso = MutableStateFlow(400) // 100 to 1600
    val iso: StateFlow<Int> = _iso.asStateFlow()

    private val _whiteBalance = MutableStateFlow("Auto") // Auto, Incandescent, Sunny, Cloudy, Cool
    val whiteBalance: StateFlow<String> = _whiteBalance.asStateFlow()

    private val _focusValue = MutableStateFlow(0.5f) // Manual focus slider 0f to 1f
    val focusValue: StateFlow<Float> = _focusValue.asStateFlow()

    // Toggle States
    private val _flashState = MutableStateFlow("Off") // Off, On, Auto
    val flashState: StateFlow<String> = _flashState.asStateFlow()

    private val _timerState = MutableStateFlow("Off") // Off, 3s, 5s, 10s
    val timerState: StateFlow<String> = _timerState.asStateFlow()

    private val _gridEnabled = MutableStateFlow(false)
    val gridEnabled: StateFlow<Boolean> = _gridEnabled.asStateFlow()

    private val _hdrEnabled = MutableStateFlow(false)
    val hdrEnabled: StateFlow<Boolean> = _hdrEnabled.asStateFlow()

    // Smart Scene Detection State
    private val _smartDetectionState = MutableStateFlow<SmartDetectionState>(SmartDetectionState.Idle)
    val smartDetectionState: StateFlow<SmartDetectionState> = _smartDetectionState.asStateFlow()

    // Video Recording State
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _videoDuration = MutableStateFlow(0)
    val videoDuration: StateFlow<Int> = _videoDuration.asStateFlow()

    // Mock Sample Images for Simulator Viewfinder
    val sampleImages = listOf(
        R.drawable.img_sample_pizza_1783225455729,
        R.drawable.img_sample_coffee_1783225466787,
        R.drawable.img_sample_salad_1783225477634
    )
    private val _selectedSampleIdx = MutableStateFlow(0)
    val selectedSampleIdx: StateFlow<Int> = _selectedSampleIdx.asStateFlow()

    // API key check
    val hasApiKey: Boolean
        get() = com.example.BuildConfig.GEMINI_API_KEY.isNotEmpty() && com.example.BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"

    fun selectMode(mode: String) {
        _selectedMode.value = mode
        // Auto customize defaults depending on mode
        when (mode) {
            "Coffee", "Tea" -> {
                _selectedFilter.value = "Cafe"
                _selectedLighting.value = "Soft Light"
                _selectedGuide.value = "Top View Guide"
            }
            "Pizza", "Burger" -> {
                _selectedFilter.value = "Warm"
                _selectedLighting.value = "Bright Food"
                _selectedGuide.value = "Plate Center Guide"
            }
            "Dessert", "Cake" -> {
                _selectedFilter.value = "Sweet"
                _selectedLighting.value = "Candle Light"
                _selectedGuide.value = "Angle Guide (45°)"
            }
            "Salad", "Fruits" -> {
                _selectedFilter.value = "Fresh"
                _selectedLighting.value = "Studio Light"
                _selectedGuide.value = "Golden Ratio"
            }
            else -> {
                _selectedFilter.value = "None"
                _selectedLighting.value = "None"
                _selectedGuide.value = "None"
            }
        }
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun selectGuide(guide: String) {
        _selectedGuide.value = guide
    }

    fun selectLighting(lighting: String) {
        _selectedLighting.value = lighting
    }

    fun updateExposure(value: Float) {
        _exposure.value = value
    }

    fun updateIso(value: Int) {
        _iso.value = value
    }

    fun updateWhiteBalance(value: String) {
        _whiteBalance.value = value
    }

    fun updateFocus(value: Float) {
        _focusValue.value = value
    }

    fun toggleFlash() {
        _flashState.value = when (_flashState.value) {
            "Off" -> "On"
            "On" -> "Auto"
            else -> "Off"
        }
    }

    fun toggleTimer() {
        _timerState.value = when (_timerState.value) {
            "Off" -> "3s"
            "3s" -> "5s"
            "5s" -> "10s"
            else -> "Off"
        }
    }

    fun toggleGrid() {
        _gridEnabled.value = !_gridEnabled.value
    }

    fun toggleHdr() {
        _hdrEnabled.value = !_hdrEnabled.value
    }

    fun cycleSampleBackdrop() {
        _selectedSampleIdx.value = (_selectedSampleIdx.value + 1) % sampleImages.size
        // Reset detection on picture swap
        _smartDetectionState.value = SmartDetectionState.Idle
    }

    fun triggerSmartSceneDetection(context: Context) {
        viewModelScope.launch {
            _smartDetectionState.value = SmartDetectionState.Detecting
            try {
                // Get bitmap of current backdrop
                val resId = sampleImages[_selectedSampleIdx.value]
                val bitmap = BitmapFactory.decodeResource(context.resources, resId)
                
                val result = GeminiServiceClient.analyzeFoodScene(bitmap)
                if (result != null) {
                    _smartDetectionState.value = SmartDetectionState.Success(result)
                    // Auto-apply recommendations
                    _selectedFilter.value = result.suggestedFilter
                    _selectedLighting.value = result.suggestedLighting
                    _selectedGuide.value = result.stylingGuide
                    _exposure.value = result.exposure
                    _iso.value = result.iso
                    _whiteBalance.value = result.whiteBalance
                } else {
                    _smartDetectionState.value = SmartDetectionState.Error("বিশ্লেষণ ব্যর্থ হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।")
                }
            } catch (e: Exception) {
                _smartDetectionState.value = SmartDetectionState.Error("ত্রুটি: ${e.message}")
            }
        }
    }

    // Capture Image and save to DB
    fun capturePhoto(context: Context, onCaptured: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val resId = sampleImages[_selectedSampleIdx.value]
                val originalBitmap = BitmapFactory.decodeResource(context.resources, resId)
                
                // Let's create a local file uri and write the bitmap
                val fileName = "food_camera_${UUID.randomUUID()}.jpg"
                val file = File(context.filesDir, fileName)
                
                FileOutputStream(file).use { out ->
                    // Save with high quality
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }

                val imageUri = file.absolutePath
                val title = "Food Photo (${_selectedMode.value})"
                val category = when (_selectedSampleIdx.value) {
                    0 -> "Pizza"
                    1 -> "Coffee"
                    else -> "Salad"
                }

                val galleryItem = GalleryImage(
                    imageUri = imageUri,
                    title = title,
                    category = category,
                    isFavorite = false
                )

                repository.insertImage(galleryItem)
                onCaptured(imageUri)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleVideoRecording() {
        _isRecording.value = !_isRecording.value
    }

    fun resetSmartDetection() {
        _smartDetectionState.value = SmartDetectionState.Idle
    }
}

class CameraViewModelFactory(private val repository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CameraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CameraViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
