package com.betososah.gastos.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betososah.gastos.data.local.entity.ExpenseWithRelations
import com.betososah.gastos.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    // Ya viene ordenado DESC por timestamp (milisegundos) desde el DAO.
    val expenses = expenseRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(item: ExpenseWithRelations) {
        viewModelScope.launch { expenseRepository.delete(item.expense) }
    }
}
