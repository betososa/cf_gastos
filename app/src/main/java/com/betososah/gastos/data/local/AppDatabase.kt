package com.betososah.gastos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.betososah.gastos.data.local.dao.CategoryDao
import com.betososah.gastos.data.local.dao.ExpenseDao
import com.betososah.gastos.data.local.dao.FrequencyDao
import com.betososah.gastos.data.local.entity.CategoryEntity
import com.betososah.gastos.data.local.entity.ExpenseEntity
import com.betososah.gastos.data.local.entity.FrequencyEntity

@Database(
    entities = [
        CategoryEntity::class,
        FrequencyEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun frequencyDao(): FrequencyDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gastos.db"
                )
                    .addCallback(DatabaseSeeder())
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
