package com.betososah.gastos.data.repository

import com.betososah.gastos.data.local.dao.CategoryDao
import com.betososah.gastos.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<CategoryEntity>>
    suspend fun add(category: CategoryEntity)
    suspend fun update(category: CategoryEntity)
    suspend fun delete(category: CategoryEntity)
}

class CategoryRepositoryImpl(private val dao: CategoryDao) : CategoryRepository {
    override fun observeAll(): Flow<List<CategoryEntity>> = dao.observeAll()
    override suspend fun add(category: CategoryEntity) { dao.insert(category) }
    override suspend fun update(category: CategoryEntity) = dao.update(category)
    override suspend fun delete(category: CategoryEntity) = dao.delete(category)
}
