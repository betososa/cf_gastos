package com.betososah.gastos.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.betososah.gastos.data.repository.ExpenseRepository
import com.betososah.gastos.domain.statistics.StatisticsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class DashboardUiState(
    val monthTotal: Double = 0.0,
    val monthCount: Int = 0,
    val averageDaily: Double = 0.0,
    val monthLabel: String = ""
)

class DashboardViewModel(
    expenseRepository: ExpenseRepository
) : ViewModel() {

    val uiState = expenseRepository.observeAll()
        .map { all ->
            val (start, end) = currentMonthRange()
            val inMonth = all.filter { it.expense.timestamp in start..end }
            val total = inMonth.sumOf { it.expense.amount }
            val days = StatisticsCalculator.totalDays(start, end)
            DashboardUiState(
                monthTotal = total,
                monthCount = inMonth.size,
                averageDaily = if (days > 0) total / days else 0.0,
                monthLabel = monthLabel()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    companion object {
        fun currentMonthRange(): Pair<Long, Long> {
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            val start = cal.timeInMillis
            cal.add(Calendar.MONTH, 1)
            val end = cal.timeInMillis - 1
            return start to end
        }

        private fun monthLabel(): String {
            val cal = Calendar.getInstance()
            val fmt = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale("es", "MX"))
            return fmt.format(cal.time).replaceFirstChar { it.uppercase() }
        }
    }
}
