package com.example.gestoviagem01.data.repository

import com.example.gestoviagem01.data.local.dao.UserDao
import com.example.gestoviagem01.data.local.entity.UserEntity

class AuthRepository(private val userDao: UserDao) {

    suspend fun register(
        nome: String,
        email: String,
        fone: String,
        senha: String
    ): Result<Unit> {
        val existing = userDao.findByEmail(email.trim().lowercase())
        if (existing != null) return Result.failure(IllegalArgumentException("Email já cadastrado"))

        userDao.insert(
            UserEntity(
                nome = nome.trim(),
                email = email.trim().lowercase(),
                fone = fone.trim(),
                senha = senha
            )
        )
        return Result.success(Unit)
    }

    suspend fun login(email: String, senha: String): Result<UserEntity> {
        val user = userDao.login(email.trim().lowercase(), senha)
            ?: return Result.failure(IllegalArgumentException("Email ou senha inválidos"))
        return Result.success(user)
    }

    suspend fun resetPassword(email: String, novaSenha: String): Result<Unit> {
        val updated = userDao.updatePasswordByEmail(email.trim().lowercase(), novaSenha)
        if (updated == 0) return Result.failure(IllegalArgumentException("Email não encontrado"))
        return Result.success(Unit)
    }
}

