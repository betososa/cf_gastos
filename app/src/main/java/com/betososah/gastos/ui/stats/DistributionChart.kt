package com.betososah.gastos.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.betososah.gastos.domain.statistics.DistributionSlice
import com.betososah.gastos.ui.common.parseHexColor

/** Gráfica de distribución (dona) dibujada con Compose Canvas: sin dependencias externas. */
@Composable
fun DistributionChart(
    slices: List<DistributionSlice>,
    modifier: Modifier = Modifier
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
            if (slices.isEmpty()) {
                Text("Sin datos", style = MaterialTheme.typography.bodyMedium)
            } else {
                Canvas(Modifier.size(160.dp)) {
                    var startAngle = -90f
                    val stroke = Stroke(width = size.minDimension * 0.18f)
                    val inset = stroke.width / 2
                    val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                    slices.forEach { slice ->
                        val sweep = (slice.fraction * 360.0).toFloat()
                        drawArc(
                            color = parseHexColor(slice.colorHex),
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = arcSize,
                            style = stroke
                        )
                        startAngle += sweep
                    }
                }
            }
        }
        Spacer(Modifier.size(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            slices.forEach { slice ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = parseHexColor(slice.colorHex),
                        shape = CircleShape,
                        modifier = Modifier.size(10.dp)
                    ) {}
                    Spacer(Modifier.size(6.dp))
                    Text(
                        "${slice.categoryName} · ${(slice.fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
