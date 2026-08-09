package com.betososah.gastos.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.betososah.gastos.data.local.entity.ExpenseEntity
import com.betososah.gastos.data.local.entity.ExpenseWithRelations
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    /** Historial: orden cronológico estricto descendente por milisegundos. */
    @Transaction
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun observeAllWithRelations(): Flow<List<ExpenseWithRelations>>

    /** Gastos dentro de un rango [start, end] inclusivo, para estadísticas. */
    @Transaction
    @Query("SELECT * FROM expenses WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    fun observeRangeWithRelations(start: Long, end: Long): Flow<List<ExpenseWithRelations>>

    @Query("SELECT * FROM expenses WHERE timestamp BETWEEN :start AND :end")
    fun observeRange(start: Long, end: Long): Flow<List<ExpenseEntity>>

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)
}
