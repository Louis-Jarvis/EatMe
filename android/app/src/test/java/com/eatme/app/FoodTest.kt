package com.eatme.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FoodTest {
    @Test
    fun foodSurvivesDatabaseReopenAndIsSortedByExpiryThenName() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "persistence-test.db"
        context.deleteDatabase(databaseName)
        fun open() = Room.databaseBuilder(context, FoodDatabase::class.java, databaseName).build()
        val database = open()
        val date = LocalDate.of(2026, 12, 13).toEpochDay()
        try {
            database.foodDao().insert(Food(name = "Yoghurt", expiryEpochDay = date + 1))
            database.foodDao().insert(Food(name = "Milk", expiryEpochDay = date))
            database.foodDao().insert(Food(name = "apples", expiryEpochDay = date))
        } finally {
            database.close()
        }
        val reopened = open()
        try {
            val foods = reopened.foodDao().observeAll().first()
            assertEquals(listOf("apples", "Milk", "Yoghurt"), foods.map { it.name })
            assertEquals(3, foods.map { it.id }.toSet().size)
            assertEquals(date, foods.first().expiryEpochDay)
        } finally {
            reopened.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun expiryGroupsIncludeAllBoundaries() {
        val today = LocalDate.of(2026, 12, 13)
        val expected = mapOf(-1L to ExpiryGroup.EXPIRED, 0L to ExpiryGroup.TODAY,
            1L to ExpiryGroup.SOON, 3L to ExpiryGroup.SOON, 4L to ExpiryGroup.FRESH)
        expected.forEach { (days, group) ->
            assertEquals(group, ExpiryGroup.forFood(Food(name = "Milk", expiryEpochDay = today.toEpochDay() + days), today))
        }
    }
}
