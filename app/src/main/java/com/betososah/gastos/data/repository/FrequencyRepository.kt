package com.betososah.gastos.data.repository

import com.betososah.gastos.data.local.dao.FrequencyDao
import com.betososah.gastos.data.local.entity.FrequencyEntity
import kotlinx.coroutines.flow.Flow

/** Se lanza al intentar borrar una frecuencia con gastos asociados. */
class FrequencyInUseException(val expenseCount: Int) :
    Exception("La frecuencia tiene $expenseCount gasto(s) asociado(s) y no puede eliminarse.")

interface FrequencyRepository {
    fun observeAll(): Flow<List<FrequencyEntity>>
    suspend fun add(frequency: FrequencyEntity)
    suspend fun update(frequency: FrequencyEntity)
    /** @throws FrequencyInUseException si existen gastos asociados. */
    suspend fun delete(frequency: FrequencyEntity)
}

class FrequencyRepositoryImpl(private val dao: FrequencyDao) : FrequencyRepository {
    override fun observeAll(): Flow<List<FrequencyEntity>> = dao.observeAll()
    override suspend fun add(frequency: FrequencyEntity) { dao.insert(frequency) }
    override suspend fun update(frequency: FrequencyEntity) = dao.update(frequency)

    override suspend fun delete(frequency: FrequencyEntity) {
        val count = dao.expenseCountFor(frequency.id)
        if (count > 0) throw FrequencyInUseException(count)
        dao.delete(frequency)
    }
}
