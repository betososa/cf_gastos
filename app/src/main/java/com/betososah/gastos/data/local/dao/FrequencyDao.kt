package com.betososah.gastos.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.betososah.gastos.data.local.entity.FrequencyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FrequencyDao {
    @Query("SELECT * FROM frequencies ORDER BY is_sporadic ASC, duration_days ASC")
    fun observeAll(): Flow<List<FrequencyEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(frequency: FrequencyEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(frequencies: List<FrequencyEntity>)

    @Update
    suspend fun update(frequency: FrequencyEntity)

    @Delete
    suspend fun delete(frequency: FrequencyEntity)

    /** Cuenta gastos asociados: se usa para impedir borrar una frecuencia en uso. */
    @Query("SELECT COUNT(*) FROM expenses WHERE frequency_id = :frequencyId")
    suspend fun expenseCountFor(frequencyId: Int): Int

    @Query("SELECT COUNT(*) FROM frequencies")
    suspend fun count(): Int
}
