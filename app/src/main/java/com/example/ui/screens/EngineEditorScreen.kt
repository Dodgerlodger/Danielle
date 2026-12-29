package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.EnginePhysicsEvaluator
import com.example.data.catalog.MaterialsCatalog
import com.example.data.model.EngineLayout
import com.example.data.model.EnginePartSpec
import com.example.data.model.EnginePlatform
import com.example.data.model.FuelType
import com.example.data.model.InductionType
import com.example.data.model.StorageTier
import com.example.data.model.Subsystem
import com.example.ui.components.CompatibilityWarningsCard
import com.example.ui.components.DynoChartCard
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.LocalLetteringColor
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngineEditorScreen(
    isCreatingNew: Boolean,
    sourceEngine: EnginePlatform,
    onBack: () -> Unit,
    onSave: (EnginePlatform) -> Unit,
    onDeleteOrReset: (EnginePlatform) -> Unit,
    onOpenMaterialsLab: () -> Unit
) {
    BackHandler { onBack() }
    val letteringColor = LocalLetteringColor.current

    val draftId = remember(isCreatingNew, sourceEngine.id) {
        if (isCreatingNew) "custom_${UUID.randomUUID().toString().take(8)}" else sourceEngine.id
    }
    var name by remember(draftId) { mutableStateOf(if (isCreatingNew) "My Custom Street Build" else sourceEngine.name) }
    var code by remember(draftId) { mutableStateOf(if (isCreatingNew) "CS-24T" else sourceEngine.code) }
    var vehicleFitment by remember(draftId) { mutableStateOf(if (isCreatingNew) "Custom Project Car" else sourceEngine.vehicleFitment) }
    var layout by remember(draftId) { mutableStateOf(if (isCreatingNew) EngineLayout.INLINE_4 else sourceEngine.layout) }
    var boreMm by remember(draftId) { mutableFloatStateOf(if (isCreatingNew) 86f else sourceEngine.boreMm) }
    var strokeMm by remember(draftId) { mutableFloatStateOf(if (isCreatingNew) 88f else sourceEngine.strokeMm) }
    var compression by remember(draftId) { mutableFloatStateOf(if (isCreatingNew) 10.2f else sourceEngine.compressionValue) }
    var redlineRpm by remember(draftId) { mutableIntStateOf(if (isCreatingNew) 7200 else sourceEngine.redlineRpm) }
    var firingOrder by remember(draftId) { mutableStateOf(if (isCreatingNew) EngineLayout.INLINE_4.defaultFiringOrder else sourceEngine.firingOrder) }
    var induction by remember(draftId) { mutableStateOf(if (isCreatingNew) InductionType.TURBO else sourceEngine.inductionType) }
    var boostPsi by remember(draftId) { mutableFloatStateOf(if (isCreatingNew) 10f else sourceEngine.boostPsi) }
    var fuel by remember(draftId) { mutableStateOf(if (isCreatingNew) FuelType.OCT_91 else sourceEngine.fuelType) }
    var storageTier by remember(draftId) { mutableStateOf(sourceEngine.storageTier) }
    val materialIds = remember(draftId, sourceEngine.materialIds) {
        if (isCreatingNew) MaterialsCatalog.defaultStreetMap else sourceEngine.materialIds
    }

    val parts = remember(draftId) {
        mutableStateListOf<EnginePartSpec>().apply {
            addAll(sourceEngine.parts.map { it.copy() })
        }
    }
    var newPartName by remember { mutableStateOf("") }
    var newPartTorque by remember { mutableStateOf("25 Nm") }
    var newPartSubsystem by remember { mutableStateOf(Subsystem.BOTTOM_END) }

    val previewEngine = remember(
        draftId, name, code, vehicleFitment, layout, boreMm, strokeMm, compression,
        redlineRpm, firingOrder, induction, boostPsi, fuel, storageTier, materialIds, parts.size
    ) {
        val disp = EnginePhysicsEvaluator.calculateDisplacementLiters(boreMm, strokeMm, layout.cylinders)
        val raw = EnginePlatform(
            id = draftId,
            code = code.ifBlank { "CUSTOM" },
            name = name.ifBlank { "Custom Build" },
            vehicleFitment = vehicleFitment.ifBlank { "Custom Chassis" },
            layout = layout,
            displacementLiters = disp,
            compressionRatio = String.format("%.1f:1", compression),
            horsepower = 0,
            redlineRpm = redlineRpm,
            firingOrder = firingOrder.ifBlank { layout.defaultFiringOrder },
            storageTier = storageTier,
            parts = parts.toList(),
            isCustom = isCreatingNew || sourceEngine.isCustom,
            isModifiedFromStock = !isCreatingNew && !sourceEngine.isCustom,
            boreMm = boreMm,
            strokeMm = strokeMm,
            compressionValue = compression,
            inductionType = induction,
            boostPsi = if (induction == InductionType.NA) 0f else boostPsi,
            fuelType = fuel,
            materialIds = materialIds
        )
        raw
    }
    val dynoReport = remember(previewEngine) { EnginePhysicsEvaluator.evaluate(previewEngine) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Builder")
                    }
                    Column {
                        Text(
                            text = if (isCreatingNew) "NEW FROM SCRATCH" else if (sourceEngine.isCustom) "EDIT CUSTOM BUILD" else "MODIFY FACTORY PRESET",
                            style = MaterialTheme.typography.labelLarge,
                            color = letteringColor
                        )
                        Text(
                            text = if (isCreatingNew) "Create Engine" else "Edit ${sourceEngine.code}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (!isCreatingNew) {
                    OutlinedButton(onClick = onOpenMaterialsLab, modifier = Modifier.testTag("editor_open_materials")) {
                        Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Metals")
                    }
                }
            }
        }

        // Live Dyno Preview
        item {
            DynoChartCard(
                report = dynoReport,
                currentRpm = dynoReport.peakHpRpm,
                redlineRpm = redlineRpm
            )
        }

        // Live Compatibility Warnings
        item {
            CompatibilityWarningsCard(
                warnings = dynoReport.warnings,
                onOpenMaterialsLab = if (!isCreatingNew) onOpenMaterialsLab else null
            )
        }

        // Identity Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Engine Identity", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Engine Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("editor_name_input"))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(1f).testTag("editor_code_input"))
                        OutlinedTextField(value = vehicleFitment, onValueChange = { vehicleFitment = it }, label = { Text("Vehicle Fitment") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    }
                    OutlinedTextField(value = firingOrder, onValueChange = { firingOrder = it }, label = { Text("Firing Order") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Layout & Dimensions Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Layout & Geometry", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EngineLayout.entries.forEach { option ->
                            FilterChip(
                                selected = layout == option,
                                onClick = {
                                    layout = option
                                    firingOrder = option.defaultFiringOrder
                                },
                                label = { Text("${option.label} (${option.cylinders})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }
                    LabeledSlider("Bore", "${String.format("%.1f", boreMm)} mm", boreMm, 70f..108f, letteringColor) { boreMm = it }
                    LabeledSlider("Stroke", "${String.format("%.1f", strokeMm)} mm", strokeMm, 62f..106f, letteringColor) { strokeMm = it }
                    LabeledSlider("Compression Ratio", "${String.format("%.1f", compression)}:1", compression, 8.0f..13.5f, letteringColor) { compression = it }
                    LabeledSlider("Redline RPM", "$redlineRpm RPM", redlineRpm.toFloat(), 4800f..10500f, letteringColor) { redlineRpm = (it / 100f).roundToInt() * 100 }
                    Text(
                        text = "Calculated Displacement: ${String.format("%.2f", dynoReport.displacementLiters)} L",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                }
            }
        }

        // Induction, Fuel & Storage Tier
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Induction & Fuel", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InductionType.entries.forEach { ind ->
                            FilterChip(
                                selected = induction == ind,
                                onClick = {
                                    induction = ind
                                    if (ind == InductionType.NA) boostPsi = 0f else if (boostPsi < 4f) boostPsi = 10f
                                },
                                label = { Text(ind.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }
                    if (induction != InductionType.NA) {
                        LabeledSlider("Boost Pressure", "${boostPsi.roundToInt()} PSI", boostPsi, 2f..32f, letteringColor) { boostPsi = it }
                    }
                    Text("Fuel Octane", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FuelType.entries.forEach { f ->
                            FilterChip(
                                selected = fuel == f,
                                onClick = { fuel = f },
                                label = { Text(f.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }
                    Text("Storage Pack Tier", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StorageTier.entries.forEach { t ->
                            FilterChip(
                                selected = storageTier == t,
                                onClick = { storageTier = t },
                                label = { Text(t.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }
                }
            }
        }

        // Custom Parts & Torque Checklist Editor
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Custom Parts & Torque Specs (${parts.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newPartName,
                            onValueChange = { newPartName = it },
                            label = { Text("Part Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f).testTag("new_part_name_input")
                        )
                        OutlinedTextField(
                            value = newPartTorque,
                            onValueChange = { newPartTorque = it },
                            label = { Text("Torque") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Subsystem.entries.forEach { sub ->
                            FilterChip(
                                selected = newPartSubsystem == sub,
                                onClick = { newPartSubsystem = sub },
                                label = { Text(sub.displayName) }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (newPartName.isNotBlank()) {
                                parts.add(
                                    EnginePartSpec(
                                        id = "part_${UUID.randomUUID().toString().take(6)}",
                                        name = newPartName.trim(),
                                        subsystem = newPartSubsystem,
                                        orderIndex = parts.size + 1,
                                        material = "Custom Spec",
                                        torqueSpec = newPartTorque.ifBlank { "Per Spec" },
                                        roleSummary = "Custom user-defined component added inside Engine Editor.",
                                        failureSymptom = "Verify torque and clearance during periodic inspection."
                                    )
                                )
                                newPartName = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("add_custom_part_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Part to Build Sequence")
                    }
                }
            }
        }

        items(parts, key = { it.id }) { part ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${part.orderIndex}. ${part.name}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("${part.subsystem.displayName} · ${part.torqueSpec} · ${part.material}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (parts.size > 1) {
                        IconButton(onClick = {
                            parts.remove(part)
                        }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove part", tint = DangerCrimson)
                        }
                    }
                }
            }
        }

        // Save / Reset / Delete Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val finalEngine = previewEngine.copy(
                            horsepower = dynoReport.peakHorsepower,
                            parts = parts.mapIndexed { idx, p -> p.copy(orderIndex = idx + 1) }
                        )
                        onSave(finalEngine)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("save_engine_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isCreatingNew) "Save New Custom Engine" else "Save Engine Changes")
                }

                if (!isCreatingNew && (sourceEngine.isCustom || sourceEngine.isModifiedFromStock)) {
                    OutlinedButton(
                        onClick = { onDeleteOrReset(sourceEngine) },
                        modifier = Modifier.fillMaxWidth().testTag("delete_or_reset_engine_button")
                    ) {
                        Icon(
                            imageVector = if (sourceEngine.isCustom) Icons.Outlined.DeleteOutline else Icons.Outlined.Restore,
                            contentDescription = null,
                            tint = DangerCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (sourceEngine.isCustom) "Delete Custom Engine" else "Reset Preset to Factory Stock",
                            color = DangerCrimson
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accentColor: androidx.compose.ui.graphics.Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = accentColor)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
        )
    }
}
