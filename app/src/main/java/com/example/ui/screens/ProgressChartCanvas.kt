package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.data.TrainingSession
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.RadarObsidian
import com.example.ui.theme.RadarOutline
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProgressChartCard(sessions: List<TrainingSession>) {
    val scores = remember(sessions) {
        if (sessions.isEmpty()) listOf(100L, 180L, 240L, 320L)
        else sessions.take(10).reversed().map { it.score }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RadarObsidian),
        border = BorderStroke(1.dp, RadarOutline),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TÜRGENLEŞIK ÖSÜŞ GRAFIGI (RECHARTS / D3 STYLE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TelemetryCyan
                )
                Text(
                    text = "Iň соňky ${scores.size} syn",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            val textPaint = remember {
                android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#94A3B8")
                    textSize = 22f
                    typeface = android.graphics.Typeface.MONOSPACE
                    isAntiAlias = true
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val w = size.width
                val h = size.height
                val padBottom = 28f
                val padTop = 16f
                val padLeft = 32f
                val chartW = w - padLeft - 16f
                val chartH = h - padBottom - padTop

                val maxScore = (scores.maxOrNull() ?: 500L).coerceAtLeast(100L).toFloat()
                val minScore = 0f

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = padTop + (chartH * i / 3f)
                    drawLine(
                        color = PhosphorMint.copy(alpha = 0.12f),
                        start = Offset(padLeft, y),
                        end = Offset(w - 16f, y),
                        strokeWidth = 1f
                    )
                    val labelVal = ((3 - i) * maxScore / 3f).toInt()
                    drawContext.canvas.nativeCanvas.drawText("$labelVal", 4f, y + 8f, textPaint)
                }

                if (scores.size > 1) {
                    val stepX = chartW / (scores.size - 1).toFloat()
                    val path = Path()

                    scores.forEachIndexed { index, score ->
                        val x = padLeft + (index * stepX)
                        val norm = (score - minScore) / (maxScore - minScore).coerceAtLeast(1f)
                        val y = padTop + chartH - (norm * chartH)

                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)

                        drawCircle(
                            color = PhosphorMint,
                            radius = 5f,
                            center = Offset(x, y)
                        )
                    }

                    drawPath(
                        path = path,
                        color = PhosphorMint,
                        style = Stroke(width = 3f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Başlangyç", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("Häzirki Netije", style = MaterialTheme.typography.labelSmall, color = PhosphorMint)
            }
        }
    }
}
