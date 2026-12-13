package com.eatme.app

import android.app.Application
import androidx.room.Room

class EatMeApplication : Application() {
    val database: FoodDatabase by lazy {
        Room.databaseBuilder(this, FoodDatabase::class.java, "eatme.db").build()
    }
}
