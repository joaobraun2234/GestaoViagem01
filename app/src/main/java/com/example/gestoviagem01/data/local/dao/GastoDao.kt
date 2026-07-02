package com.example.gestoviagem01.data.local.dao

import androidx.room.*
import com.example.gestoviagem01.data.local.entity.GastoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(gasto: GastoEntity): Long

    @Update
    suspend fun update(gasto: GastoEntity)

    @Delete
    suspend fun delete(gasto: GastoEntity)

    @Query("SELECT * FROM gastos WHERE viagemId = :viagemId ORDER BY data DESC")
    fun observeByViagem(viagemId: Long): Flow<List<GastoEntity>>

    @Query("SELECT * FROM gastos WHERE viagemId = :viagemId ORDER BY data DESC")
    suspend fun findByViagem(viagemId: Long): List<GastoEntity>

    @Query("SELECT COALESCE(SUM(valor), 0.0) FROM gastos WHERE viagemId = :viagemId")
    suspend fun getTotalGastos(viagemId: Long): Double
}
