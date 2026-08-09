package com.betososah.gastos.ui.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.betososah.gastos.ui.GastosViewModelFactories
import com.betososah.gastos.ui.common.asMoney
import com.betososah.gastos.ui.common.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    onDismiss: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = GastosViewModelFactories.entry)
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val frequencies by viewModel.frequencies.collectAsStateWithLifecycle()

    var amountText by remember { mutableStateOf("0") }
    var selectedCategory by remember { mutableStateOf<Int?>(null) }
    var selectedFrequency by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = amount > 0.0 && selectedCategory != null && selectedFrequency != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro rápido") },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bloque superior: monto + teclado numérico
            Text(
                amount.asMoney(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            NumericKeypad(
                onDigit = { d ->
                    amountText = appendDigit(amountText, d)
                },
                onDot = { if (!amountText.contains('.')) amountText = "$amountText." },
                onBackspace = {
                    amountText = amountText.dropLast(1).ifEmpty { "0" }
                }
            )

            // Bloque central: cuadrícula de categorías
            Text("Categoría", style = MaterialTheme.typography.titleSmall)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(96.dp),
                modifier = Modifier.height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { selectedCategory = cat.id },
                        label = { Text(cat.name) },
                        leadingIcon = {
                            Surface(
                                color = parseHexColor(cat.colorHex),
                                shape = CircleShape,
                                modifier = Modifier.size(12.dp)
                            ) {}
                        }
                    )
                }
            }

            // Bloque inferior: carrusel horizontal de frecuencias
            Text("Frecuencia", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(frequencies, key = { it.id }) { freq ->
                    FilterChip(
                        selected = selectedFrequency == freq.id,
                        onClick = { selectedFrequency = freq.id },
                        label = { Text(freq.name) }
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Nota (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    viewModel.save(amount, selectedCategory!!, selectedFrequency!!, note) {
                        onDismiss()
                    }
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Guardar")
            }
        }
    }
}

private fun appendDigit(current: String, digit: String): String {
    val next = if (current == "0") digit else current + digit
    // Limita a 2 decimales
    val dot = next.indexOf('.')
    return if (dot >= 0 && next.length - dot > 3) current else next
}

@Composable
private fun NumericKeypad(
    onDigit: (String) -> Unit,
    onDot: () -> Unit,
    onBackspace: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "<")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        onClick = {
                            when (key) {
                                "<" -> onBackspace()
                                "." -> onDot()
                                else -> onDigit(key)
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "<") {
                                Icon(
                                    Icons.AutoMirrored.Filled.Backspace,
                                    contentDescription = "Borrar"
                                )
                            } else {
                                Text(key, style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
