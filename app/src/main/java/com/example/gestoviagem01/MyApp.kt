package com.example.gestoviagem01

import android.app.Application
import com.example.gestoviagem01.data.local.AppDatabase
import com.example.gestoviagem01.data.remote.NetworkModule
import com.example.gestoviagem01.data.repository.AuthRepository
import com.example.gestoviagem01.data.repository.FotosRepository
import com.example.gestoviagem01.data.repository.GastoRepository
import com.example.gestoviagem01.data.repository.RoteiroRepository
import com.example.gestoviagem01.data.repository.ViagemRepository

class MyApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val authRepository by lazy { AuthRepository(database.userDao()) }
    val viagemRepository by lazy { ViagemRepository(database.viagemDao()) }
    val fotosRepository by lazy { FotosRepository(database.fotoDao()) }
    val gastoRepository by lazy { GastoRepository(database.gastoDao()) }
    val roteiroRepository by lazy { RoteiroRepository(NetworkModule.geminiApiService) }
}
