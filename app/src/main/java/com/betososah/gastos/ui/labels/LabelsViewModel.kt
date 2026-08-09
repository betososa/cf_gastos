package com.betososah.gastos.ui.labels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betososah.gastos.data.local.entity.CategoryEntity
import com.betososah.gastos.data.local.entity.FrequencyEntity
import com.betososah.gastos.data.repository.CategoryRepository
import com.betososah.gastos.data.repository.FrequencyInUseException
import com.betososah.gastos.data.repository.FrequencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LabelsViewModel(
    private val categoryRepository: CategoryRepository,
    private val frequencyRepository: FrequencyRepository
) : ViewModel() {

    val categories = categoryRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<CategoryEntity>())

    val frequencies = frequencyRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<FrequencyEntity>())

    /** Mensaje transitorio para el usuario (errores de validación / borrado). */
    val message = MutableStateFlow<String?>(null)
    fun clearMessage() { message.value = null }

    // ---- Categorías ----
    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (category.id == 0) categoryRepository.add(category)
            else categoryRepository.update(category)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { categoryRepository.delete(category) }
    }

    // ---- Frecuencias ----
    fun saveFrequency(frequency: FrequencyEntity) {
        // Validación: nombre y duración obligatorios.
        if (frequency.name.isBlank()) { message.value = "El nombre es obligatorio"; return }
        if (!frequency.isSporadic && frequency.durationDays <= 0) {
            message.value = "La duración en días debe ser mayor a 0"; return
        }
        viewModelScope.launch {
            if (frequency.id == 0) frequencyRepository.add(frequency)
            else frequencyRepository.update(frequency)
        }
    }

    fun deleteFrequency(frequency: FrequencyEntity) {
        viewModelScope.launch {
            try {
                frequencyRepository.delete(frequency)
            } catch (e: FrequencyInUseException) {
                message.value = e.message
            }
        }
    }
}
