package com.example.recipes

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FoodRepository
import com.example.data.GeminiServiceClient
import com.example.data.SavedRecipe
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface RecipeAiState {
    object Idle : RecipeAiState
    object Generating : RecipeAiState
    data class Success(val recipeText: String) : RecipeAiState
    data class Error(val message: String) : RecipeAiState
}

class RecipeViewModel(private val repository: FoodRepository) : ViewModel() {

    // Reactive list of saved recipes from Room database
    val savedRecipes: StateFlow<List<SavedRecipe>> = repository.allRecipes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Gemini API states
    private val _aiState = MutableStateFlow<RecipeAiState>(RecipeAiState.Idle)
    val aiState: StateFlow<RecipeAiState> = _aiState.asStateFlow()

    // Selected recipe detail view state
    private val _selectedRecipe = MutableStateFlow<SavedRecipe?>(null)
    val selectedRecipe: StateFlow<SavedRecipe?> = _selectedRecipe.asStateFlow()

    // Kitchen timer states
    private val _timerSecondsLeft = MutableStateFlow(0)
    val timerSecondsLeft: StateFlow<Int> = _timerSecondsLeft.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private var timerJob: Job? = null

    fun selectRecipe(recipe: SavedRecipe?) {
        _selectedRecipe.value = recipe
    }

    // Invoke Gemini model to generate recipe
    fun generateAiRecipe(bitmap: Bitmap, foodName: String) {
        viewModelScope.launch {
            _aiState.value = RecipeAiState.Generating
            try {
                val result = GeminiServiceClient.generateRecipe(bitmap, foodName)
                _aiState.value = RecipeAiState.Success(result)
            } catch (e: Exception) {
                _aiState.value = RecipeAiState.Error("রেসিপি তৈরি ব্যর্থ হয়েছে: ${e.message}")
            }
        }
    }

    // Save recipe to local Room database
    fun saveRecipeToDb(title: String, category: String, text: String, imageUri: String? = null) {
        viewModelScope.launch {
            // Parsed components or simple text dump
            val recipe = SavedRecipe(
                title = title,
                category = category,
                ingredients = "রেসিপি বিস্তারিত দেখুন",
                instructions = text,
                nutritionInfo = "Gemini AI Estimated Nutrition included in details",
                imageUri = imageUri
            )
            repository.insertRecipe(recipe)
            _aiState.value = RecipeAiState.Idle
        }
    }

    fun deleteRecipeFromDb(recipe: SavedRecipe) {
        viewModelScope.launch {
            if (_selectedRecipe.value?.id == recipe.id) {
                _selectedRecipe.value = null
            }
            repository.deleteRecipe(recipe)
        }
    }

    // Active Cooking Timer operations
    fun startTimer(minutes: Int) {
        timerJob?.cancel()
        _timerSecondsLeft.value = minutes * 60
        _isTimerRunning.value = true
        runTimerLoop()
    }

    fun pauseResumeTimer() {
        if (_isTimerRunning.value) {
            _isTimerRunning.value = false
            timerJob?.cancel()
        } else if (_timerSecondsLeft.value > 0) {
            _isTimerRunning.value = true
            runTimerLoop()
        }
    }

    fun resetTimer() {
        _isTimerRunning.value = false
        _timerSecondsLeft.value = 0
        timerJob?.cancel()
    }

    private fun runTimerLoop() {
        timerJob = viewModelScope.launch {
            while (_timerSecondsLeft.value > 0) {
                delay(1000)
                _timerSecondsLeft.value = _timerSecondsLeft.value - 1
            }
            _isTimerRunning.value = false
        }
    }

    fun clearAiState() {
        _aiState.value = RecipeAiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

class RecipeViewModelFactory(private val repository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecipeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecipeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
