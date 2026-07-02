package com.example.gestoviagem01.data.repository

import com.example.gestoviagem01.data.local.dao.FotoDao
import com.example.gestoviagem01.data.local.entity.FotoEntity
import kotlinx.coroutines.flow.Flow

class FotosRepository(private val fotoDao: FotoDao) {

    fun observeByViagem(viagemId: Long): Flow<List<FotoEntity>> =
        fotoDao.observeByViagem(viagemId)

    suspend fun salvar(foto: FotoEntity): Result<Unit> = try {
        fotoDao.insert(foto)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deletar(foto: FotoEntity): Result<Unit> = try {
        fotoDao.delete(foto)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

