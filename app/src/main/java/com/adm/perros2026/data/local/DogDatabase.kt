package com.adm.perros2026.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "dog_favorites")
data class DogFavorite(
    @PrimaryKey val imageUrl: String,
    val breed: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface DogFavoriteDao {
    @Query("SELECT * FROM dog_favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<DogFavorite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(dog: DogFavorite)

    @Query("DELETE FROM dog_favorites WHERE imageUrl = :url")
    suspend fun deleteFavorite(url: String)

    @Query("SELECT EXISTS(SELECT 1 FROM dog_favorites WHERE imageUrl = :url)")
    fun isFavorite(url: String): Flow<Boolean>
}

@Database(entities = [DogFavorite::class], version = 1, exportSchema = false)
abstract class DogDatabase : RoomDatabase() {
    abstract fun dogFavoriteDao(): DogFavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: DogDatabase? = null

        fun getDatabase(context: Context): DogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DogDatabase::class.java,
                    "dog_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
