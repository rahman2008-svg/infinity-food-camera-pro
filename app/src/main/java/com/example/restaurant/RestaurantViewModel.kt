package com.example.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FoodRepository
import com.example.data.MenuDesign
import com.example.data.MenuItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestaurantViewModel(private val repository: FoodRepository) : ViewModel() {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val menuItemsType = Types.newParameterizedType(List::class.java, MenuItem::class.java)
    private val jsonAdapter = moshi.adapter<List<MenuItem>>(menuItemsType)

    // Saved Menus
    val savedMenus: StateFlow<List<MenuDesign>> = repository.allMenus
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Draft State
    private val _draftRestaurantName = MutableStateFlow("Cafe Infinity Pro")
    val draftRestaurantName: StateFlow<String> = _draftRestaurantName.asStateFlow()

    private val _draftTagline = MutableStateFlow("Savor the Infinite Taste")
    val draftTagline: StateFlow<String> = _draftTagline.asStateFlow()

    private val _draftItems = MutableStateFlow<List<MenuItem>>(
        listOf(
            MenuItem("Gourmet Pepperoni Pizza", "Sizzling cheese and crisp pepperoni crust", "৳ ৫৫০"),
            MenuItem("Gourmet Cheese Burger", "Juicy beef patty with melting Swiss cheese", "৳ ৩৫০"),
            MenuItem("Cream Latte Art Coffee", "Rich espresso shot with steamed creamy milk", "৳ ২৫০")
        )
    )
    val draftItems: StateFlow<List<MenuItem>> = _draftItems.asStateFlow()

    private val _draftTheme = MutableStateFlow("Warm Golden 🍯")
    val draftTheme: StateFlow<String> = _draftTheme.asStateFlow()

    // View selected menu detail
    private val _selectedMenu = MutableStateFlow<MenuDesign?>(null)
    val selectedMenu: StateFlow<MenuDesign?> = _selectedMenu.asStateFlow()

    val themesList = listOf("Warm Golden 🍯", "Royal Mint 🌿", "Midnight Slate 🌑", "Vintage Roast ☕")

    fun updateRestaurantName(name: String) {
        _draftRestaurantName.value = name
    }

    fun updateTagline(tag: String) {
        _draftTagline.value = tag
    }

    fun updateTheme(theme: String) {
        _draftTheme.value = theme
    }

    fun addDraftItem(name: String, desc: String, price: String) {
        _draftItems.value = _draftItems.value + MenuItem(name, desc, price)
    }

    fun removeDraftItem(index: Int) {
        _draftItems.value = _draftItems.value.filterIndexed { idx, _ -> idx != index }
    }

    fun selectMenu(menu: MenuDesign?) {
        _selectedMenu.value = menu
    }

    fun parseItemsJson(json: String): List<MenuItem> {
        return try {
            jsonAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveDraftMenu() {
        viewModelScope.launch {
            val itemsJsonStr = jsonAdapter.toJson(_draftItems.value)
            val menu = MenuDesign(
                restaurantName = _draftRestaurantName.value,
                tagLine = _draftTagline.value,
                itemsJson = itemsJsonStr,
                themeName = _draftTheme.value,
                qrCodeContent = "https://infinity-food-camera/menu/${_draftRestaurantName.value.replace(" ", "-")}"
            )
            repository.insertMenu(menu)
            // Reset items list to sample
            _draftItems.value = listOf(
                MenuItem("Gourmet Pepperoni Pizza", "Sizzling cheese and crisp pepperoni crust", "৳ ৫৫০"),
                MenuItem("Gourmet Cheese Burger", "Juicy beef patty with melting Swiss cheese", "৳ ৩৫০")
            )
        }
    }

    fun deleteMenu(menu: MenuDesign) {
        viewModelScope.launch {
            if (_selectedMenu.value?.id == menu.id) {
                _selectedMenu.value = null
            }
            repository.deleteMenu(menu)
        }
    }
}

class RestaurantViewModelFactory(private val repository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RestaurantViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RestaurantViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
