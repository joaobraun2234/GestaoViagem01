package com.example.gestoviagem01.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gestoviagem01.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email AND senha = :senha LIMIT 1")
    suspend fun login(email: String, senha: String): UserEntity?

    @Query("UPDATE users SET senha = :novaSenha WHERE email = :email")
    suspend fun updatePasswordByEmail(email: String, novaSenha: String): Int

    @Query("SELECT * FROM users ORDER BY nome ASC")
    fun observeAll(): Flow<List<UserEntity>>
}

