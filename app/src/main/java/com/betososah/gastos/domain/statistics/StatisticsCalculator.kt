package com.betososah.gastos.domain.statistics

import com.betososah.gastos.data.local.entity.ExpenseWithRelations
import kotlin.math.max

/**
 * Motor puro de cálculo (sin dependencias de Android ni de Room) — apto para
 * pruebas unitarias directas y reutilización en fases futuras (export, predicción).
 *
 * Reglas de amortización (Pantalla 4):
 *  - Frecuencia periódica  (is_sporadic = false): impactoDiario = monto / duration_days
 *  - Frecuencia esporádica (is_sporadic = true) : impactoDiario = monto / Días_Totales
 */
object StatisticsCalculator {

    const val DAY_MILLIS: Long = 86_400_000L
    const val MONTH_FACTOR: Double = 30.41   // promedio de días por mes
    const val YEAR_FACTOR: Double = 365.0

    /** Días exactos del rango [startMillis, endMillis]; nunca menor a 1 para evitar /0. */
    fun totalDays(startMillis: Long, endMillis: Long): Long =
        max(1L, (endMillis - startMillis) / DAY_MILLIS)

    /**
     * @param expenses gastos ya acotados al rango por Room.
     * @param excludedFrequencyIds filtro anti-ruido: frecuencias a excluir del cálculo.
     */
    fun compute(
        expenses: List<ExpenseWithRelations>,
        startMillis: Long,
        endMillis: Long,
        excludedFrequencyIds: Set<Int>
    ): StatisticsResult {
        val days = totalDays(startMillis, endMillis)
        val filtered = expenses.filter { it.frequency.id !in excludedFrequencyIds }

        val total = filtered.sumOf { it.expense.amount }
        val periodic = filtered.filter { !it.frequency.isSporadic }.sumOf { it.expense.amount }
        val sporadic = filtered.filter { it.frequency.isSporadic }.sumOf { it.expense.amount }

        val summary = PeriodSummary(
            totalSpent = total,
            averageDaily = total / days,
            periodicTotal = periodic,
            sporadicTotal = sporadic,
            totalDays = days
        )

        val equivalences = filtered
            .groupBy { it.category.id }
            .map { (_, rows) ->
                val cat = rows.first().category
                val daily = rows.sumOf { dailyImpact(it, days) }
                CategoryEquivalence(
                    categoryId = cat.id,
                    categoryName = cat.name,
                    categoryColorHex = cat.colorHex,
                    dailyCost = daily,
                    monthlyCost = daily * MONTH_FACTOR,
                    annualCost = daily * YEAR_FACTOR
                )
            }
            .sortedByDescending { it.dailyCost }

        val distribution = filtered
            .groupBy { it.category.id }
            .map { (_, rows) ->
                val cat = rows.first().category
                val amount = rows.sumOf { it.expense.amount }
                Triple(cat.name, cat.colorHex, amount)
            }
            .map { (name, color, amount) ->
                DistributionSlice(name, color, amount, if (total > 0) amount / total else 0.0)
            }
            .sortedByDescending { it.amount }

        return StatisticsResult(summary, equivalences, distribution)
    }

    /** Impacto diario amortizado de un gasto individual. */
    private fun dailyImpact(row: ExpenseWithRelations, totalDays: Long): Double {
        val amount = row.expense.amount
        val freq = row.frequency
        return if (freq.isSporadic || freq.durationDays <= 0) {
            amount / totalDays
        } else {
            amount / freq.durationDays
        }
    }
}
