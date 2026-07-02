package com.example.gestoviagem01.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fotos")
data class FotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val viagemId: Long,
    val uri: String,
    val timestamp: Long = System.currentTimeMillis()
)

