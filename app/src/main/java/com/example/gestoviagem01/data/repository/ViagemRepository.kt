package com.example.gestoviagem01.data.repository

import com.example.gestoviagem01.data.local.dao.ViagemDao
import com.example.gestoviagem01.data.local.entity.ViagemEntity
import kotlinx.coroutines.flow.Flow

class ViagemRepository(private val viagemDao: ViagemDao) {

    fun observeAll(): Flow<List<ViagemEntity>> = viagemDao.observeAll()

    fun observeByUser(userId: Long): Flow<List<ViagemEntity>> = viagemDao.observeByUser(userId)

    suspend fun salvar(viagem: ViagemEntity): Result<Unit> {
        return try {
            if (viagem.id == 0L) viagemDao.insert(viagem)
            else viagemDao.update(viagem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findById(id: Long): ViagemEntity? = viagemDao.findById(id)

    suspend fun findViagemAtualPorCidade(city: String, userId: Long): ViagemEntity? =
        viagemDao.findViagemAtualPorCidade(city, System.currentTimeMillis(), userId)

    suspend fun deletar(viagem: ViagemEntity): Result<Unit> {
        return try {
            viagemDao.delete(viagem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

