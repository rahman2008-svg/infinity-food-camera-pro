package com.example.data

import kotlinx.coroutines.flow.Flow

class FoodRepository(private val foodDao: FoodDao) {
    val allImages: Flow<List<GalleryImage>> = foodDao.getAllImages()
    val favoriteImages: Flow<List<GalleryImage>> = foodDao.getFavoriteImages()
    val allRecipes: Flow<List<SavedRecipe>> = foodDao.getAllRecipes()
    val allMenus: Flow<List<MenuDesign>> = foodDao.getAllMenus()

    suspend fun insertImage(image: GalleryImage): Long {
        return foodDao.insertImage(image)
    }

    suspend fun updateImage(image: GalleryImage) {
        foodDao.updateImage(image)
    }

    suspend fun deleteImage(image: GalleryImage) {
        foodDao.deleteImage(image)
    }

    suspend fun insertRecipe(recipe: SavedRecipe): Long {
        return foodDao.insertRecipe(recipe)
    }

    suspend fun deleteRecipe(recipe: SavedRecipe) {
        foodDao.deleteRecipe(recipe)
    }

    suspend fun insertMenu(menu: MenuDesign): Long {
        return foodDao.insertMenu(menu)
    }

    suspend fun deleteMenu(menu: MenuDesign) {
        foodDao.deleteMenu(menu)
    }
}
