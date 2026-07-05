package com.example.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FoodRepository
import com.example.data.GalleryImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GalleryViewModel(private val repository: FoodRepository) : ViewModel() {

    // Saved images flow from SQLite database
    val galleryImages: StateFlow<List<GalleryImage>> = repository.allImages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedImage = MutableStateFlow<GalleryImage?>(null)
    val selectedImage: StateFlow<GalleryImage?> = _selectedImage.asStateFlow()

    fun selectImage(image: GalleryImage?) {
        _selectedImage.value = image
    }

    fun toggleFavorite(image: GalleryImage) {
        viewModelScope.launch {
            val updated = image.copy(isFavorite = !image.isFavorite)
            repository.updateImage(updated)
            if (_selectedImage.value?.id == image.id) {
                _selectedImage.value = updated
            }
        }
    }

    fun deleteImage(image: GalleryImage) {
        viewModelScope.launch {
            if (_selectedImage.value?.id == image.id) {
                _selectedImage.value = null
            }
            repository.deleteImage(image)
        }
    }
}

class GalleryViewModelFactory(private val repository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GalleryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GalleryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
