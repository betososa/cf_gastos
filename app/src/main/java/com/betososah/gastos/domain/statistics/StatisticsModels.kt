package com.betososah.gastos.domain.statistics

/** TABLA 1 — Resumen del período. */
data class PeriodSummary(
    val totalSpent: Double,
    val averageDaily: Double,
    val periodicTotal: Double,   // gastos con is_sporadic = false
    val sporadicTotal: Double,   // gastos con is_sporadic = true
    val totalDays: Long
)

/** Una fila de la TABLA 2 — Matriz de equivalencias cruzadas por categoría. */
data class CategoryEquivalence(
    val categoryId: Int,
    val categoryName: String,
    val categoryColorHex: String,
    val dailyCost: Double,     // Costo Diario Total de la categoría (amortizado)
    val monthlyCost: Double,   // dailyCost * 30.41
    val annualCost: Double     // dailyCost * 365
)

/** Segmento para la gráfica de distribución (porción del gasto total filtrado). */
data class DistributionSlice(
    val categoryName: String,
    val colorHex: String,
    val amount: Double,
    val fraction: Double       // 0.0 .. 1.0
)

data class StatisticsResult(
    val summary: PeriodSummary,
    val equivalences: List<CategoryEquivalence>,
    val distribution: List<DistributionSlice>
)
