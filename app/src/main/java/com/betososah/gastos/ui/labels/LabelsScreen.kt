package com.betososah.gastos.ui.labels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.betososah.gastos.data.local.entity.CategoryEntity
import com.betososah.gastos.data.local.entity.FrequencyEntity
import com.betososah.gastos.ui.GastosViewModelFactories
import com.betososah.gastos.ui.common.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelsScreen(
    viewModel: LabelsViewModel = viewModel(factory = GastosViewModelFactories.labels)
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val frequencies by viewModel.frequencies.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var editingFrequency by remember { mutableStateOf<FrequencyEntity?>(null) }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Etiquetas") }) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (tab == 0) editingCategory = CategoryEntity(name = "", colorHex = "#2A9D8F", iconName = "label")
                else editingFrequency = FrequencyEntity(name = "", durationDays = 1, isSporadic = false)
            }) { Icon(Icons.Filled.Add, contentDescription = "Nuevo") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Conceptos") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Frecuencias") })
            }
            if (tab == 0) {
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    items(categories, key = { it.id }) { cat ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = parseHexColor(cat.colorHex),
                                    shape = CircleShape,
                                    modifier = Modifier.size(16.dp)
                                ) {}
                                Spacer(Modifier.size(12.dp))
                                Text(cat.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                IconButton(onClick = { editingCategory = cat }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { viewModel.deleteCategory(cat) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    items(frequencies, key = { it.id }) { freq ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(freq.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (freq.isSporadic) "Esporádico"
                                        else "${freq.durationDays} día(s)",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(onClick = { editingFrequency = freq }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { viewModel.deleteFrequency(freq) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingCategory?.let { cat ->
        CategoryDialog(
            initial = cat,
            onDismiss = { editingCategory = null },
            onSave = { viewModel.saveCategory(it); editingCategory = null }
        )
    }
    editingFrequency?.let { freq ->
        FrequencyDialog(
            initial = freq,
            onDismiss = { editingFrequency = null },
            onSave = { viewModel.saveFrequency(it); editingFrequency = null }
        )
    }
}

@Composable
private fun CategoryDialog(
    initial: CategoryEntity,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var color by remember { mutableStateOf(initial.colorHex) }
    var icon by remember { mutableStateOf(initial.iconName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0) "Nuevo concepto" else "Editar concepto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(color, { color = it }, label = { Text("Color (#RRGGBB)") }, singleLine = true)
                OutlinedTextField(icon, { icon = it }, label = { Text("Icono") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onSave(initial.copy(name = name.trim(), colorHex = color.trim(), iconName = icon.trim())) }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun FrequencyDialog(
    initial: FrequencyEntity,
    onDismiss: () -> Unit,
    onSave: (FrequencyEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var days by remember { mutableStateOf(if (initial.durationDays == 0) "" else initial.durationDays.toString()) }
    var sporadic by remember { mutableStateOf(initial.isSporadic) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id == 0) "Nueva frecuencia" else "Editar frecuencia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre *") }, singleLine = true)
                OutlinedTextField(
                    value = days,
                    onValueChange = { days = it.filter(Char::isDigit) },
                    label = { Text("Duración en días *") },
                    enabled = !sporadic,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sporadic, onCheckedChange = { sporadic = it })
                    Text("Esporádico (amortiza sobre el período)")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && (sporadic || days.toIntOrNull()?.let { it > 0 } == true),
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            durationDays = if (sporadic) 0 else (days.toIntOrNull() ?: 0),
                            isSporadic = sporadic
                        )
                    )
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
