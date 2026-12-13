package com.eatme.app

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Entity(tableName = "foods")
data class Food(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val expiryEpochDay: Long,
)

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY expiryEpochDay, name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<Food>>

    @Insert
    suspend fun insert(food: Food): Long
}

@Database(entities = [Food::class], version = 1, exportSchema = true)
abstract class FoodDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
}

enum class ExpiryGroup(val title: Int) {
    EXPIRED(R.string.expired),
    TODAY(R.string.expiring_today),
    SOON(R.string.expiring_soon),
    FRESH(R.string.fresh);

    companion object {
        fun forFood(food: Food, today: LocalDate): ExpiryGroup {
            val days = food.expiryEpochDay - today.toEpochDay()
            return when {
                days < 0 -> EXPIRED
                days == 0L -> TODAY
                days <= 3 -> SOON
                else -> FRESH
            }
        }
    }
}
