package com.betososah.gastos.ui.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betososah.gastos.data.local.entity.CategoryEntity
import com.betososah.gastos.data.local.entity.ExpenseEntity
import com.betososah.gastos.data.local.entity.FrequencyEntity
import com.betososah.gastos.data.repository.CategoryRepository
import com.betososah.gastos.data.repository.ExpenseRepository
import com.betososah.gastos.data.repository.FrequencyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EntryViewModel(
    private val expenseRepository: ExpenseRepository,
    categoryRepository: CategoryRepository,
    frequencyRepository: FrequencyRepository
) : ViewModel() {

    val categories = categoryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<CategoryEntity>())

    val frequencies = frequencyRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<FrequencyEntity>())

    /** Persiste el gasto usando el timestamp actual en milisegundos Unix. */
    fun save(
        amount: Double,
        categoryId: Int,
        frequencyId: Int,
        note: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            expenseRepository.add(
                ExpenseEntity(
                    amount = amount,
                    timestamp = System.currentTimeMillis(),
                    note = note.ifBlank { null },
                    categoryId = categoryId,
                    frequencyId = frequencyId
                )
            )
            onSaved()
        }
    }
}
