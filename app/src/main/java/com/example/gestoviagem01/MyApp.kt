package com.example.gestoviagem01

import android.app.Application
import com.example.gestoviagem01.data.local.AppDatabase
import com.example.gestoviagem01.data.repository.AuthRepository

class MyApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val authRepository by lazy { AuthRepository(database.userDao()) }
}

