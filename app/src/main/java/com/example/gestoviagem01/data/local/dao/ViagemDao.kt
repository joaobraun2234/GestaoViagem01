package com.example.gestoviagem01.data.local.dao

import androidx.room.*
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ViagemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(viagem: ViagemEntity): Long

    @Update
    suspend fun update(viagem: ViagemEntity)

    @Delete
    suspend fun delete(viagem: ViagemEntity)

    @Query("SELECT * FROM viagens ORDER BY dataInicio DESC")
    fun observeAll(): Flow<List<ViagemEntity>>

    @Query("SELECT * FROM viagens WHERE userId = :userId ORDER BY dataInicio DESC")
    fun observeByUser(userId: Long): Flow<List<ViagemEntity>>

    @Query("SELECT * FROM viagens WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): ViagemEntity?

    @Query("""
        SELECT * FROM viagens 
        WHERE LOWER(destino) LIKE '%' || LOWER(:city) || '%'
        AND :now >= dataInicio 
        AND :now <= dataFim
        AND userId = :userId
        LIMIT 1
    """)
    suspend fun findViagemAtualPorCidade(city: String, now: Long, userId: Long): ViagemEntity?
}

