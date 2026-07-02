package com.example.gestoviagem01.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.gestoviagem01.data.local.dao.FotoDao
import com.example.gestoviagem01.data.local.dao.GastoDao
import com.example.gestoviagem01.data.local.dao.UserDao
import com.example.gestoviagem01.data.local.dao.ViagemDao
import com.example.gestoviagem01.data.local.entity.FotoEntity
import com.example.gestoviagem01.data.local.entity.GastoEntity
import com.example.gestoviagem01.data.local.entity.UserEntity
import com.example.gestoviagem01.data.local.entity.ViagemEntity

@Database(
    entities = [UserEntity::class, ViagemEntity::class, FotoEntity::class, GastoEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun viagemDao(): ViagemDao
    abstract fun fotoDao(): FotoDao
    abstract fun gastoDao(): GastoDao

    companion object {

        // epoch millis for sample dates
        // 2024-03-01 = 1709251200000  /  2024-03-10 = 1710028800000
        // 2024-06-15 = 1718409600000  /  2024-06-22 = 1719014400000
        // 2025-01-05 = 1735948800000  /  2025-01-12 = 1736553600000
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS viagens (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        destino TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        dataInicio INTEGER NOT NULL,
                        dataFim INTEGER NOT NULL,
                        orcamento REAL NOT NULL,
                        userId INTEGER NOT NULL,
                        descricao TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                // Pre-populated records
                db.execSQL(
                    "INSERT INTO viagens (destino, tipo, dataInicio, dataFim, orcamento, userId, descricao) " +
                    "VALUES ('Paris, França', 'LAZER', 1709251200000, 1710028800000, 5000.0, 1, 'Viagem romântica à Cidade Luz')"
                )
                db.execSQL(
                    "INSERT INTO viagens (destino, tipo, dataInicio, dataFim, orcamento, userId, descricao) " +
                    "VALUES ('São Paulo, Brasil', 'NEGOCIOS', 1718409600000, 1719014400000, 1500.0, 1, 'Reunião anual de diretores')"
                )
                db.execSQL(
                    "INSERT INTO viagens (destino, tipo, dataInicio, dataFim, orcamento, userId, descricao) " +
                    "VALUES ('Cancún, México', 'LAZER', 1735948800000, 1736553600000, 8000.0, 1, 'Férias de verão na praia')"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS fotos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        viagemId INTEGER NOT NULL,
                        uri TEXT NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS gastos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        viagemId INTEGER NOT NULL,
                        descricao TEXT NOT NULL,
                        valor REAL NOT NULL,
                        categoria TEXT NOT NULL,
                        data INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gestao_viagem.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build().also { INSTANCE = it }
            }
    }
}
