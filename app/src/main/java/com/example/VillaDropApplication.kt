package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.VillaStopRepository

class VillaDropApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val repository: VillaStopRepository by lazy {
        VillaStopRepository(database.villaStopDao())
    }
}
