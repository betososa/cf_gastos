package com.betososah.gastos.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betososah.gastos.data.local.entity.FrequencyEntity
import com.betososah.gastos.data.repository.ExpenseRepository
import com.betososah.gastos.data.repository.FrequencyRepository
import com.betososah.gastos.domain.statistics.StatisticsCalculator
import com.betososah.gastos.domain.statistics.StatisticsResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class StatsUiState(
    val result: StatisticsResult? = null,
    val startMillis: Long = 0L,
    val endMillis: Long = 0L,
    val excludedFrequencyIds: Set<Int> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    expenseRepository: ExpenseRepository,
    frequencyRepository: FrequencyRepository
) : ViewModel() {

    private val range = MutableStateFlow(currentMonthRange())
    private val excluded = MutableStateFlow<Set<Int>>(emptySet())

    val frequencies = frequencyRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<FrequencyEntity>())

    val uiState = combine(range, excluded) { r, e -> r to e }
        .flatMapLatest { (r, e) ->
            expenseRepository.observeRange(r.first, r.second).map { list ->
                StatsUiState(
                    result = StatisticsCalculator.compute(list, r.first, r.second, e),
                    startMillis = r.first,
                    endMillis = r.second,
                    excludedFrequencyIds = e
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun toggleExclusion(frequencyId: Int) {
        excluded.value = excluded.value.toMutableSet().apply {
            if (!add(frequencyId)) remove(frequencyId)
        }
    }

    fun setPresetThisMonth() { range.value = currentMonthRange() }
    fun setPresetLast30Days() { range.value = lastNDaysRange(30) }
    fun setPresetThisYear() { range.value = currentYearRange() }

    companion object {
        private fun startOfDay(cal: Calendar): Calendar = cal.apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }

        fun currentMonthRange(): Pair<Long, Long> {
            val cal = startOfDay(Calendar.getInstance())
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val start = cal.timeInMillis
            cal.add(Calendar.MONTH, 1)
            return start to (cal.timeInMillis - 1)
        }

        fun lastNDaysRange(n: Int): Pair<Long, Long> {
            val end = Calendar.getInstance().timeInMillis
            val cal = startOfDay(Calendar.getInstance())
            cal.add(Calendar.DAY_OF_YEAR, -(n - 1))
            return cal.timeInMillis to end
        }

        fun currentYearRange(): Pair<Long, Long> {
            val cal = startOfDay(Calendar.getInstance())
            cal.set(Calendar.DAY_OF_YEAR, 1)
            val start = cal.timeInMillis
            cal.add(Calendar.YEAR, 1)
            return start to (cal.timeInMillis - 1)
        }
    }
}
