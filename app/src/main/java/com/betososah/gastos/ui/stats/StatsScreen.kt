package com.betososah.gastos.ui.stats

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.betososah.gastos.domain.statistics.CategoryEquivalence
import com.betososah.gastos.domain.statistics.PeriodSummary
import com.betososah.gastos.ui.GastosViewModelFactories
import com.betososah.gastos.ui.common.asMoney

/** Encuentra la Activity anfitriona para poder forzar la orientación. */
private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/** Fuerza landscape mientras la pantalla está activa; restaura portrait al salir. */
@Composable
private fun ForceLandscape() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val previous = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            activity?.requestedOrientation =
                previous ?: ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onBack: () -> Unit,
    viewModel: StatsViewModel = viewModel(factory = GastosViewModelFactories.stats)
) {
    ForceLandscape()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val frequencies by viewModel.frequencies.collectAsStateWithLifecycle()

    var showFilter by remember { mutableStateOf(false) }
    var showMonthly by remember { mutableStateOf(true) }
    var showAnnual by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estadísticas avanzadas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showFilter = true }) {
                        Icon(Icons.Filled.FilterAlt, contentDescription = "Filtro anti-ruido")
                    }
                }
            )
        }
    ) { padding ->
        val result = state.result
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Toggles de columnas ocultables
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(showMonthly, { showMonthly = !showMonthly }, { Text("Mensual") })
                FilterChip(showAnnual, { showAnnual = !showAnnual }, { Text("Anual") })
                if (state.excludedFrequencyIds.isNotEmpty()) {
                    AssistChip(
                        onClick = { showFilter = true },
                        label = { Text("${state.excludedFrequencyIds.size} excluida(s)") }
                    )
                }
            }

            if (result == null) {
                Text("Cargando…")
            } else {
                SummaryTable(result.summary)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Distribución de gastos", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        DistributionChart(result.distribution)
                    }
                }
                EquivalenceTable(result.equivalences, showMonthly, showAnnual)
            }
        }
    }

    if (showFilter) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showFilter = false },
            sheetState = sheetState
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Filtro anti-ruido", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Excluye frecuencias para evitar distorsiones en los cálculos.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                frequencies.forEach { freq ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = freq.id in state.excludedFrequencyIds,
                            onCheckedChange = { viewModel.toggleExclusion(freq.id) }
                        )
                        Text(freq.name)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SummaryTable(summary: PeriodSummary) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Resumen del período (${summary.totalDays} días)", fontWeight = FontWeight.Bold)
            HorizontalDivider()
            SummaryRow("Gasto total del período", summary.totalSpent.asMoney())
            SummaryRow("Gasto promedio diario", summary.averageDaily.asMoney())
            SummaryRow("Total gastos periódicos", summary.periodicTotal.asMoney())
            SummaryRow("Total gastos espontáneos", summary.sporadicTotal.asMoney())
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EquivalenceTable(
    rows: List<CategoryEquivalence>,
    showMonthly: Boolean,
    showAnnual: Boolean
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Matriz de equivalencias por categoría", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            // Encabezado
            Row(Modifier.fillMaxWidth()) {
                HeaderCell("Categoría", Modifier.weight(2f))
                HeaderCell("Diario", Modifier.weight(1f))
                if (showMonthly) HeaderCell("Mensual", Modifier.weight(1f))
                if (showAnnual) HeaderCell("Anual", Modifier.weight(1f))
            }
            HorizontalDivider()
            if (rows.isEmpty()) {
                Text("Sin gastos en el período", Modifier.padding(vertical = 8.dp))
            }
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    BodyCell(row.categoryName, Modifier.weight(2f), FontWeight.SemiBold)
                    BodyCell(row.dailyCost.asMoney(), Modifier.weight(1f))
                    if (showMonthly) BodyCell(row.monthlyCost.asMoney(), Modifier.weight(1f))
                    if (showAnnual) BodyCell(row.annualCost.asMoney(), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun BodyCell(text: String, modifier: Modifier, weight: FontWeight = FontWeight.Normal) {
    Text(text, modifier, style = MaterialTheme.typography.bodySmall, fontWeight = weight)
}
