package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.EnginePhysicsEvaluator
import com.example.data.catalog.MaterialsCatalog
import com.example.data.model.ComponentGroup
import com.example.data.model.EnginePlatform
import com.example.data.model.MaterialSpec
import com.example.ui.components.CompatibilityWarningsCard
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun MaterialsLabScreen(
    engine: EnginePlatform,
    onBack: () -> Unit,
    onApplyMaterial: (EnginePlatform, ComponentGroup, String) -> Unit
) {
    BackHandler { onBack() }
    val letteringColor = LocalLetteringColor.current

    var selectedGroup by remember { mutableStateOf(ComponentGroup.PISTONS) }
    val currentMaterial = remember(engine.materialIds, selectedGroup) {
        MaterialsCatalog.byId(engine.materialIds[selectedGroup], selectedGroup)
    }
    val groupOptions = remember(selectedGroup) { MaterialsCatalog.forGroup(selectedGroup) }
    var candidateId by remember(selectedGroup, currentMaterial.id) { mutableStateOf(currentMaterial.id) }
    val candidateMaterial = remember(candidateId, selectedGroup) {
        MaterialsCatalog.byId(candidateId, selectedGroup)
    }

    val comparison = remember(selectedGroup, currentMaterial, candidateMaterial) {
        EnginePhysicsEvaluator.compareMaterials(selectedGroup, currentMaterial, candidateMaterial)
    }

    val currentDyno = remember(engine) { EnginePhysicsEvaluator.evaluate(engine) }
    val stagedEngine = remember(engine, selectedGroup, candidateId) {
        val nextMats = engine.materialIds.toMutableMap().apply { put(selectedGroup, candidateId) }
        engine.copy(materialIds = nextMats)
    }
    val stagedDyno = remember(stagedEngine) { EnginePhysicsEvaluator.evaluate(stagedEngine) }
    val hpDelta = stagedDyno.peakHorsepower - currentDyno.peakHorsepower
    val tqDelta = stagedDyno.peakTorqueLbFt - currentDyno.peakTorqueLbFt

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("materials_back_button")) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Builder")
                }
                Column {
                    Text(
                        text = "METALLURGY & ALLOY LAB",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                    Text(
                        text = "${engine.code} Internal Metals",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Component Group Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ComponentGroup.entries) { group ->
                    val activeMat = MaterialsCatalog.byId(engine.materialIds[group], group)
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = { Text("${group.shortLabel}: ${activeMat.costTier.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = letteringColor
                        ),
                        modifier = Modifier.testTag("material_group_${group.name.lowercase()}")
                    )
                }
            }
        }

        // Candidate Material Cards
        item {
            Text(
                text = "Select ${selectedGroup.displayName} Material to Compare",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(groupOptions, key = { it.id }) { mat ->
            val isInstalled = mat.id == currentMaterial.id
            val isPreviewed = mat.id == candidateMaterial.id
            MaterialOptionCard(
                material = mat,
                isInstalled = isInstalled,
                isPreviewed = isPreviewed,
                accentColor = letteringColor,
                onClick = { candidateId = mat.id }
            )
        }

        // Dedicated "What Would Change If You Used This Material?" Panel
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, letteringColor.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = letteringColor)
                            Text(
                                text = "What Would Change?",
                                style = MaterialTheme.typography.titleLarge,
                                color = letteringColor
                            )
                        }
                        Text(
                            text = "${currentMaterial.name.substringBefore(" ")} → ${candidateMaterial.name.substringBefore(" ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = candidateMaterial.tradeOffSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Key numeric delta chips
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeltaTile("Weight", formatSigned(comparison.weightDeltaKg, "kg"), inverseGood = true, modifier = Modifier.weight(1f))
                        DeltaTile("Boost Cap", formatSignedInt(comparison.boostDeltaPsi, "PSI"), inverseGood = false, modifier = Modifier.weight(1f))
                        DeltaTile("Max RPM", formatSignedInt(comparison.rpmDelta, ""), inverseGood = false, modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeltaTile("Est. HP", formatSignedInt(hpDelta, "HP"), inverseGood = false, modifier = Modifier.weight(1f))
                        DeltaTile("Est. TQ", formatSignedInt(tqDelta, "lb-ft"), inverseGood = false, modifier = Modifier.weight(1f))
                        DeltaTile("Heat Cap", formatSignedInt(comparison.tempDeltaC, "°C"), inverseGood = false, modifier = Modifier.weight(1f))
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        comparison.impactBullets.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Button(
                        onClick = { onApplyMaterial(engine, selectedGroup, candidateMaterial.id) },
                        enabled = candidateMaterial.id != currentMaterial.id,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apply_material_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                    ) {
                        Icon(
                            imageVector = if (candidateMaterial.id == currentMaterial.id) Icons.Outlined.CheckCircle else Icons.Outlined.Science,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (candidateMaterial.id == currentMaterial.id) {
                                "Currently Installed"
                            } else {
                                "Apply ${candidateMaterial.name}"
                            }
                        )
                    }
                }
            }
        }

        // Preview how Compatibility Warnings shift with the candidate metal
        item {
            Text(
                text = "Projected Warnings With ${candidateMaterial.name}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            CompatibilityWarningsCard(warnings = stagedDyno.warnings)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MaterialOptionCard(
    material: MaterialSpec,
    isInstalled: Boolean,
    isPreviewed: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_option_${material.id}")
            .clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        color = if (isPreviewed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPreviewed) 1.5.dp else 1.dp,
            color = if (isPreviewed) accentColor else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(material.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isInstalled) {
                        Surface(shape = RoundedCornerShape(999.dp), color = SuccessEmerald.copy(alpha = 0.16f)) {
                            Text(
                                "INSTALLED",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(material.costTier.label, style = MaterialTheme.typography.labelLarge, color = accentColor)
                }
            }
            Text(
                text = "Boost ${material.maxBoostPsi} PSI · RPM ${material.maxSafeRpm} · Temp ${material.maxTempC}°C · Expansion: ${material.thermalExpansionLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = material.dailyReliabilityNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DeltaTile(
    label: String,
    value: String,
    inverseGood: Boolean,
    modifier: Modifier = Modifier
) {
    val isPositive = value.startsWith("+")
    val isZero = value.startsWith("0")
    val color = when {
        isZero -> MaterialTheme.colorScheme.onSurfaceVariant
        (isPositive && !inverseGood) || (!isPositive && inverseGood) -> SuccessEmerald
        else -> WarningAmber
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}

private fun formatSigned(value: Float, unit: String): String {
    if (kotlin.math.abs(value) < 0.05f) return "0 $unit".trim()
    val sign = if (value > 0) "+" else ""
    return "$sign${String.format("%.1f", value)} $unit".trim()
}

private fun formatSignedInt(value: Int, unit: String): String {
    if (value == 0) return "0 $unit".trim()
    val sign = if (value > 0) "+" else ""
    return "$sign$value $unit".trim()
}
