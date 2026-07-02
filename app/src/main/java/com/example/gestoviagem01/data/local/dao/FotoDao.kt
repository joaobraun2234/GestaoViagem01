package com.example.gestoviagem01.data.local.dao

import androidx.room.*
import com.example.gestoviagem01.data.local.entity.FotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoDao {

    @Insert
    suspend fun insert(foto: FotoEntity): Long

    @Delete
    suspend fun delete(foto: FotoEntity)

    @Query("SELECT * FROM fotos WHERE viagemId = :viagemId ORDER BY timestamp DESC")
    fun observeByViagem(viagemId: Long): Flow<List<FotoEntity>>
}

