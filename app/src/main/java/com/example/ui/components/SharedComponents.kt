package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OnlineSyncPill(
    isOnline: Boolean,
    pendingCount: Int,
    modifier: Modifier = Modifier
) {
    val dotColor = if (isOnline) SuccessEmerald else WarningAmber
    val label = if (isOnline) {
        if (pendingCount > 0) "ONLINE · $pendingCount QUEUED" else "ONLINE"
    } else {
        "OFFLINE · $pendingCount SAVED"
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(dotColor, CircleShape)
            )
            Icon(
                imageVector = if (isOnline) Icons.Outlined.CloudQueue else Icons.Outlined.CloudOff,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AiPlaceholderNoticeBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = WarningAmber.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Sample AI notice",
                tint = WarningAmber,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.ai_firebase_notice),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Interactive 4-stroke cutaway engine animation showing piston motion, connecting rod,
 * rotating crank journal, intake/exhaust valves, airflow charge, and ignition flash.
 */
@Composable
fun EngineCutawayCanvas(
    isRunning: Boolean,
    rpm: Int,
    cylinderCount: Int,
    installedRatio: Float,
    modifier: Modifier = Modifier
) {
    val accentColor = LocalLetteringColor.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline
    val secondaryColor = MaterialTheme.colorScheme.secondary

    var crankAngle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isRunning, rpm) {
        var lastNanos = 0L
        while (isRunning) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    // Scaled visual speed so 4-stroke timing remains clear and readable
                    val visualRadPerSec = (rpm / 600f).coerceIn(1.2f, 11.5f) * 1.4f
                    crankAngle = (crankAngle + deltaSec * visualRadPerSec) % (4f * PI.toFloat())
                }
                lastNanos = frameNanos
            }
        }
    }

    val cycleDeg = ((crankAngle * 180f / PI.toFloat()) % 720f)
    val strokePhase = when {
        cycleDeg < 180f -> "INTAKE"
        cycleDeg < 360f -> "COMPRESSION"
        cycleDeg < 540f -> "POWER"
        else -> "EXHAUST"
    }
    val strokeColor = when (strokePhase) {
        "INTAKE" -> secondaryColor
        "COMPRESSION" -> WarningAmber
        "POWER" -> accentColor
        else -> Color(0xFF94A3B8)
    }

    val visibleCylinders = cylinderCount.coerceIn(1, 4)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = surfaceColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(if (isRunning) strokeColor else borderColor, CircleShape)
                    )
                    Text(
                        text = if (isRunning) "CYL 1 · $strokePhase" else "CUTAWAY PAUSED",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
                Text(
                    text = "${rpm} RPM · ${(installedRatio * 100).toInt()}% BUILT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0A0F16),
                                Color(0xFF121A26),
                                Color(0xFF0B1018)
                            )
                        ),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle blueprint grid
                    val gridStep = 28f
                    var gx = 0f
                    while (gx < w) {
                        drawLine(
                            color = Color(0xFF1F2B3D).copy(alpha = 0.45f),
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1f
                        )
                        gx += gridStep
                    }
                    var gy = 0f
                    while (gy < h) {
                        drawLine(
                            color = Color(0xFF1F2B3D).copy(alpha = 0.45f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f
                        )
                        gy += gridStep
                    }

                    val slotWidth = w / visibleCylinders
                    val crankY = h * 0.78f
                    val crankRadius = h * 0.11f
                    val rodLen = h * 0.28f
                    val boreWidth = (slotWidth * 0.56f).coerceAtMost(96f)
                    val cylTopY = h * 0.18f
                    val cylBottomY = h * 0.67f
                    val pistonHeight = h * 0.13f

                    // Shared crank centerline
                    drawLine(
                        color = Color(0xFF475569),
                        start = Offset(slotWidth * 0.3f, crankY),
                        end = Offset(w - slotWidth * 0.3f, crankY),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )

                    val phaseOffsets = when (visibleCylinders) {
                        4 -> listOf(0f, PI.toFloat(), PI.toFloat(), 0f)
                        3 -> listOf(0f, 2f * PI.toFloat() / 3f, 4f * PI.toFloat() / 3f)
                        2 -> listOf(0f, PI.toFloat())
                        else -> listOf(0f)
                    }
                    val strokeOffsets = when (visibleCylinders) {
                        4 -> listOf(0f, 180f, 540f, 360f)
                        else -> List(visibleCylinders) { idx -> (idx * 180f) % 720f }
                    }

                    for (i in 0 until visibleCylinders) {
                        val cx = slotWidth * i + slotWidth / 2f
                        val theta = crankAngle + phaseOffsets[i]
                        val cylCycle = ((cycleDeg + strokeOffsets[i]) % 720f)

                        val pinX = cx + sin(theta) * crankRadius
                        val pinY = crankY - cos(theta) * crankRadius
                        val pistonPinY = pinY - kotlin.math.sqrt(
                            (rodLen * rodLen - (pinX - cx) * (pinX - cx)).coerceAtLeast(1f)
                        )
                        val pistonTopY = (pistonPinY - pistonHeight * 0.45f).coerceIn(cylTopY + 8f, cylBottomY - pistonHeight)

                        // Combustion chamber glow
                        val chamberHeight = (pistonTopY - cylTopY).coerceAtLeast(4f)
                        val chamberColor = when {
                            cylCycle < 180f -> secondaryColor.copy(alpha = 0.28f)
                            cylCycle < 360f -> WarningAmber.copy(alpha = 0.18f + (cylCycle - 180f) / 180f * 0.32f)
                            cylCycle < 540f -> accentColor.copy(alpha = (0.75f - (cylCycle - 360f) / 180f * 0.5f).coerceAtLeast(0.15f))
                            else -> Color(0xFF64748B).copy(alpha = 0.28f)
                        }
                        drawRect(
                            color = chamberColor,
                            topLeft = Offset(cx - boreWidth / 2f + 2f, cylTopY),
                            size = Size(boreWidth - 4f, chamberHeight)
                        )

                        // Cylinder walls
                        drawRoundRect(
                            color = Color(0xFF64748B).copy(alpha = 0.72f),
                            topLeft = Offset(cx - boreWidth / 2f, cylTopY),
                            size = Size(boreWidth, cylBottomY - cylTopY),
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(width = 3.5f)
                        )

                        // Valves (left intake, right exhaust)
                        val intakeDrop = if (cylCycle < 180f) sin(cylCycle / 180f * PI).toFloat() * 14f else 0f
                        val exhaustDrop = if (cylCycle >= 540f) sin((cylCycle - 540f) / 180f * PI).toFloat() * 14f else 0f

                        // Intake valve
                        drawLine(
                            color = secondaryColor,
                            start = Offset(cx - boreWidth * 0.24f, cylTopY - 22f + intakeDrop),
                            end = Offset(cx - boreWidth * 0.24f, cylTopY + 3f + intakeDrop),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = secondaryColor,
                            start = Offset(cx - boreWidth * 0.36f, cylTopY + 3f + intakeDrop),
                            end = Offset(cx - boreWidth * 0.12f, cylTopY + 3f + intakeDrop),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )

                        // Exhaust valve
                        drawLine(
                            color = Color(0xFF94A3B8),
                            start = Offset(cx + boreWidth * 0.24f, cylTopY - 22f + exhaustDrop),
                            end = Offset(cx + boreWidth * 0.24f, cylTopY + 3f + exhaustDrop),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color(0xFF94A3B8),
                            start = Offset(cx + boreWidth * 0.12f, cylTopY + 3f + exhaustDrop),
                            end = Offset(cx + boreWidth * 0.36f, cylTopY + 3f + exhaustDrop),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )

                        // Spark plug center
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(cx, cylTopY - 24f),
                            end = Offset(cx, cylTopY + 4f),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                        // Spark flash near TDC power ignition
                        if (cylCycle in 348f..392f) {
                            val flash = Path().apply {
                                moveTo(cx, cylTopY + 5f)
                                lineTo(cx - 8f, cylTopY + 18f)
                                lineTo(cx + 3f, cylTopY + 18f)
                                lineTo(cx - 3f, cylTopY + 30f)
                            }
                            drawPath(flash, color = Color(0xFFFFFFFF), style = Stroke(width = 3.5f))
                            drawCircle(
                                color = accentColor.copy(alpha = 0.55f),
                                radius = 18f,
                                center = Offset(cx, cylTopY + 14f)
                            )
                        }

                        // Connecting rod
                        drawLine(
                            color = Color(0xFFCBD5E1),
                            start = Offset(cx, pistonTopY + pistonHeight * 0.45f),
                            end = Offset(pinX, pinY),
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )

                        // Crank throw arm + journal
                        drawCircle(
                            color = Color(0xFF334155),
                            radius = crankRadius * 0.95f,
                            center = Offset(cx, crankY)
                        )
                        drawLine(
                            color = Color(0xFF94A3B8),
                            start = Offset(cx, crankY),
                            end = Offset(pinX, pinY),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 6f,
                            center = Offset(pinX, pinY)
                        )

                        // Piston body + compression rings
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))
                            ),
                            topLeft = Offset(cx - boreWidth / 2f + 5f, pistonTopY),
                            size = Size(boreWidth - 10f, pistonHeight),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawLine(
                            color = Color(0xFF1E293B),
                            start = Offset(cx - boreWidth / 2f + 8f, pistonTopY + 6f),
                            end = Offset(cx + boreWidth / 2f - 8f, pistonTopY + 6f),
                            strokeWidth = 2.5f
                        )
                        drawLine(
                            color = Color(0xFF1E293B),
                            start = Offset(cx - boreWidth / 2f + 8f, pistonTopY + 12f),
                            end = Offset(cx + boreWidth / 2f - 8f, pistonTopY + 12f),
                            strokeWidth = 2.5f
                        )
                        // Wrist pin
                        drawCircle(
                            color = Color(0xFF334155),
                            radius = 5f,
                            center = Offset(cx, pistonTopY + pistonHeight * 0.56f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot("Intake", secondaryColor)
                LegendDot("Compress", WarningAmber)
                LegendDot("Power", accentColor)
                LegendDot("Exhaust", Color(0xFF94A3B8))
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
