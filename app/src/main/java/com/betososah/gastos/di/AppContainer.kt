package com.betososah.gastos.di

import android.content.Context
import com.betososah.gastos.data.local.AppDatabase
import com.betososah.gastos.data.repository.CategoryRepository
import com.betososah.gastos.data.repository.CategoryRepositoryImpl
import com.betososah.gastos.data.repository.ExpenseRepository
import com.betososah.gastos.data.repository.ExpenseRepositoryImpl
import com.betososah.gastos.data.repository.FrequencyRepository
import com.betososah.gastos.data.repository.FrequencyRepositoryImpl

/**
 * Contenedor de dependencias manual (Service Locator). Expone interfaces de
 * repositorio para respetar el principio de inversión de dependencias (SOLID)
 * y facilitar sustitución en tests o fases futuras.
 */
class AppContainer(context: Context) {
    private val db = AppDatabase.get(context)

    val categoryRepository: CategoryRepository = CategoryRepositoryImpl(db.categoryDao())
    val frequencyRepository: FrequencyRepository = FrequencyRepositoryImpl(db.frequencyDao())
    val expenseRepository: ExpenseRepository = ExpenseRepositoryImpl(db.expenseDao())
}
