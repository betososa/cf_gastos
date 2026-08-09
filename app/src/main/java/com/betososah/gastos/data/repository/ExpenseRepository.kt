package com.betososah.gastos.data.repository

import com.betososah.gastos.data.local.dao.ExpenseDao
import com.betososah.gastos.data.local.entity.ExpenseEntity
import com.betososah.gastos.data.local.entity.ExpenseWithRelations
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeAll(): Flow<List<ExpenseWithRelations>>
    fun observeRange(start: Long, end: Long): Flow<List<ExpenseWithRelations>>
    suspend fun add(expense: ExpenseEntity)
    suspend fun update(expense: ExpenseEntity)
    suspend fun delete(expense: ExpenseEntity)
}

class ExpenseRepositoryImpl(private val dao: ExpenseDao) : ExpenseRepository {
    override fun observeAll(): Flow<List<ExpenseWithRelations>> = dao.observeAllWithRelations()
    override fun observeRange(start: Long, end: Long): Flow<List<ExpenseWithRelations>> =
        dao.observeRangeWithRelations(start, end)
    override suspend fun add(expense: ExpenseEntity) { dao.insert(expense) }
    override suspend fun update(expense: ExpenseEntity) = dao.update(expense)
    override suspend fun delete(expense: ExpenseEntity) = dao.delete(expense)
}
