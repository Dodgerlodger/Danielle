package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CompatibilityWarning
import com.example.data.model.DynoReport
import com.example.data.model.WarningSeverity
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun DynoChartCard(
    report: DynoReport,
    currentRpm: Int,
    redlineRpm: Int,
    modifier: Modifier = Modifier
) {
    val hpColor = LocalLetteringColor.current
    val tqColor = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ESTIMATED DYNO CURVE",
                        style = MaterialTheme.typography.labelLarge,
                        color = hpColor
                    )
                    Text(
                        text = "${String.format("%.1f", report.displacementLiters)}L · ${report.estimatedEngineWeightKg.toInt()} kg · Eff. ${String.format("%.1f", report.effectiveCompressionRatio)}:1 CR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${report.peakHorsepower} HP", style = MaterialTheme.typography.titleMedium, color = hpColor)
                        Text("@ ${report.peakHpRpm}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${report.peakTorqueLbFt} lb-ft", style = MaterialTheme.typography.titleMedium, color = tqColor)
                        Text("@ ${report.peakTorqueRpm}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF0A0F16), Color(0xFF101824))),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pts = report.points
                    if (pts.size < 2) return@Canvas

                    val w = size.width
                    val h = size.height
                    val minRpm = pts.first().rpm.toFloat()
                    val maxRpm = pts.last().rpm.toFloat().coerceAtLeast(minRpm + 100f)
                    val maxVal = maxOf(
                        pts.maxOf { it.horsepower },
                        pts.maxOf { it.torqueLbFt },
                        120f
                    ) * 1.14f

                    // Grid lines
                    for (i in 0..4) {
                        val y = h * i / 4f
                        drawLine(
                            color = Color(0xFF233044),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                    }
                    for (i in 0..4) {
                        val x = w * i / 4f
                        drawLine(
                            color = Color(0xFF233044).copy(alpha = 0.7f),
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1f
                        )
                    }

                    fun toOffset(rpm: Int, value: Float): Offset {
                        val nx = ((rpm - minRpm) / (maxRpm - minRpm)).coerceIn(0f, 1f)
                        val ny = (value / maxVal).coerceIn(0f, 1f)
                        return Offset(nx * w, h - ny * h)
                    }

                    val tqPath = Path()
                    val hpPath = Path()
                    pts.forEachIndexed { idx, pt ->
                        val tqOff = toOffset(pt.rpm, pt.torqueLbFt)
                        val hpOff = toOffset(pt.rpm, pt.horsepower)
                        if (idx == 0) {
                            tqPath.moveTo(tqOff.x, tqOff.y)
                            hpPath.moveTo(hpOff.x, hpOff.y)
                        } else {
                            val prev = pts[idx - 1]
                            val prevTq = toOffset(prev.rpm, prev.torqueLbFt)
                            val prevHp = toOffset(prev.rpm, prev.horsepower)
                            val midX = (prevTq.x + tqOff.x) / 2f
                            tqPath.cubicTo(midX, prevTq.y, midX, tqOff.y, tqOff.x, tqOff.y)
                            hpPath.cubicTo(midX, prevHp.y, midX, hpOff.y, hpOff.x, hpOff.y)
                        }
                    }

                    drawPath(
                        path = tqPath,
                        color = tqColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = hpPath,
                        color = hpColor,
                        style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // Live RPM marker synced with builder throttle slider
                    val rpmX = (((currentRpm - minRpm) / (maxRpm - minRpm)).coerceIn(0f, 1f)) * w
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(rpmX, 0f),
                        end = Offset(rpmX, h),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DynoLegend("Horsepower", hpColor)
                    DynoLegend("Torque (lb-ft)", tqColor)
                }
                Text(
                    text = "Piston ${String.format("%.1f", report.meanPistonSpeedMs)} m/s · Redline $redlineRpm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DynoLegend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CompatibilityWarningsCard(
    warnings: List<CompatibilityWarning>,
    onOpenMaterialsLab: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val criticalCount = warnings.count { it.severity == WarningSeverity.CRITICAL }
    val cautionCount = warnings.count { it.severity == WarningSeverity.CAUTION }
    val badgeColor = when {
        criticalCount > 0 -> DangerCrimson
        cautionCount > 0 -> WarningAmber
        else -> SuccessEmerald
    }
    val statusText = when {
        criticalCount > 0 -> "$criticalCount CRITICAL"
        cautionCount > 0 -> "$cautionCount CAUTION"
        else -> "ALL SAFE"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Compatibility & Stress Check",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            warnings.forEach { warning ->
                val tint = when (warning.severity) {
                    WarningSeverity.CRITICAL -> DangerCrimson
                    WarningSeverity.CAUTION -> WarningAmber
                    WarningSeverity.SAFE -> SuccessEmerald
                }
                val icon = when (warning.severity) {
                    WarningSeverity.CRITICAL -> Icons.Outlined.ErrorOutline
                    WarningSeverity.CAUTION -> Icons.Outlined.WarningAmber
                    WarningSeverity.SAFE -> Icons.Outlined.CheckCircle
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tint.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
                        .then(
                            if (onOpenMaterialsLab != null && warning.componentGroup != null) {
                                Modifier.clickable { onOpenMaterialsLab() }
                            } else Modifier
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = warning.severity.label, tint = tint, modifier = Modifier.size(18.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(warning.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(warning.detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (onOpenMaterialsLab != null && warning.componentGroup != null) {
                        Icon(
                            imageVector = Icons.Outlined.Science,
                            contentDescription = "Open Materials Lab",
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
