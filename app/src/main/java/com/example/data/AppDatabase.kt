package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    // Gallery Queries
    @Query("SELECT * FROM gallery_images ORDER BY timestamp DESC")
    fun getAllImages(): Flow<List<GalleryImage>>

    @Query("SELECT * FROM gallery_images WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteImages(): Flow<List<GalleryImage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: GalleryImage): Long

    @Update
    suspend fun updateImage(image: GalleryImage)

    @Delete
    suspend fun deleteImage(image: GalleryImage)

    // Recipe Queries
    @Query("SELECT * FROM saved_recipes ORDER BY timestamp DESC")
    fun getAllRecipes(): Flow<List<SavedRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: SavedRecipe): Long

    @Delete
    suspend fun deleteRecipe(recipe: SavedRecipe)

    // Menu Designs
    @Query("SELECT * FROM menu_designs ORDER BY timestamp DESC")
    fun getAllMenus(): Flow<List<MenuDesign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenu(menu: MenuDesign): Long

    @Delete
    suspend fun deleteMenu(menu: MenuDesign)
}

@Database(
    entities = [GalleryImage::class, SavedRecipe::class, MenuDesign::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "infinity_food_camera_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
