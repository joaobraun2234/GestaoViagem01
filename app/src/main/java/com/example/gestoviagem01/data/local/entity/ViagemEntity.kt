package com.example.gestoviagem01.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "viagens")
data class ViagemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val destino: String,
    val tipo: String,         // "LAZER" ou "NEGOCIOS"
    val dataInicio: Long,     // epoch milliseconds
    val dataFim: Long,        // epoch milliseconds
    val orcamento: Double,
    val userId: Long,
    val descricao: String
)

