package com.example.gestoviagem01.data.repository

import com.example.gestoviagem01.data.local.dao.GastoDao
import com.example.gestoviagem01.data.local.entity.GastoEntity
import kotlinx.coroutines.flow.Flow

class GastoRepository(private val gastoDao: GastoDao) {

    fun observeByViagem(viagemId: Long): Flow<List<GastoEntity>> = gastoDao.observeByViagem(viagemId)

    suspend fun salvar(gasto: GastoEntity): Result<Unit> {
        return try {
            if (gasto.id == 0L) gastoDao.insert(gasto)
            else gastoDao.update(gasto)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findByViagem(viagemId: Long): List<GastoEntity> = gastoDao.findByViagem(viagemId)

    suspend fun getTotalGastos(viagemId: Long): Double = gastoDao.getTotalGastos(viagemId)

    suspend fun deletar(gasto: GastoEntity): Result<Unit> {
        return try {
            gastoDao.delete(gasto)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
