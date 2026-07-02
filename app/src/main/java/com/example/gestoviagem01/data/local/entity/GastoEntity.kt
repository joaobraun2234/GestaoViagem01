package com.example.gestoviagem01.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos")
data class GastoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val viagemId: Long,
    val descricao: String,
    val valor: Double,
    val categoria: String,
    val data: Long = System.currentTimeMillis()
)
