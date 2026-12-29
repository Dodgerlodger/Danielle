package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.EnginePhysicsEvaluator
import com.example.data.local.EngineBuildEntity
import com.example.data.model.EnginePartSpec
import com.example.data.model.EnginePlatform
import com.example.ui.components.CompatibilityWarningsCard
import com.example.ui.components.DynoChartCard
import com.example.ui.components.EngineCutawayCanvas
import com.example.ui.components.OnlineSyncPill
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber
import com.example.util.NotificationAndShareHelper

@Composable
fun BuilderScreen(
    engines: List<EnginePlatform>,
    selectedEngineId: String,
    engineBuilds: List<EngineBuildEntity>,
    isOnline: Boolean,
    pendingSyncCount: Int,
    isEngineRunning: Boolean,
    currentRpm: Int,
    feedbackMessage: String?,
    onDismissFeedback: () -> Unit,
    onSelectEngine: (String) -> Unit,
    onCreateNewEngine: () -> Unit,
    onEditActiveEngine: () -> Unit,
    onOpenMaterialsLab: () -> Unit,
    onToggleRunning: () -> Unit,
    onRpmChange: (Int) -> Unit,
    onRpmCommit: () -> Unit,
    onTogglePart: (EnginePlatform, String) -> Unit,
    onInstallNext: (EnginePlatform) -> Unit,
    onResetEngine: (EnginePlatform) -> Unit,
    buildShareSummary: (EnginePlatform) -> String
) {
    val context = LocalContext.current
    val letteringColor = LocalLetteringColor.current
    val activeEngine = remember(engines, selectedEngineId) {
        engines.firstOrNull { it.id == selectedEngineId } ?: engines.first()
    }
    val dynoReport = remember(activeEngine) { EnginePhysicsEvaluator.evaluate(activeEngine) }
    val buildEntity = engineBuilds.firstOrNull { it.engineId == activeEngine.id }
    val installedIds = remember(buildEntity) {
        buildEntity?.installedPartIdsCsv
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet() ?: emptySet()
    }
    var inspectedPartId by remember(activeEngine.id) { mutableStateOf<String?>(activeEngine.parts.firstOrNull()?.id) }
    val installedRatio = if (activeEngine.parts.isEmpty()) 0f else installedIds.size.toFloat() / activeEngine.parts.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "APEX ENGINE",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                    Text(
                        text = "Engine Builder Lab",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                OnlineSyncPill(isOnline = isOnline, pendingCount = pendingSyncCount)
            }
        }

        if (feedbackMessage != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, letteringColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().clickable { onDismissFeedback() }
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = letteringColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Visual Hero Cutaway Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_engine_hero),
                    contentDescription = "Gasoline engine cutaway hero banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE60B1018),
                                    Color(0x880B1018),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${activeEngine.code} · ${activeEngine.layout.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = letteringColor
                        )
                        if (activeEngine.isCustom || activeEngine.isModifiedFromStock) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (activeEngine.isCustom) letteringColor.copy(alpha = 0.25f) else WarningAmber.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = if (activeEngine.isCustom) "CUSTOM" else "MODIFIED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = activeEngine.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${dynoReport.peakHorsepower} hp · ${String.format("%.1f", dynoReport.displacementLiters)}L · ${activeEngine.inductionType.label} · ${activeEngine.fuelType.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD0DAE5)
                    )
                }
            }
        }

        // Studio Action Strip: + New Engine | Edit Specs | Materials Lab
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCreateNewEngine,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_new_engine_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onEditActiveEngine,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_engine_specs_button")
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Specs", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onOpenMaterialsLab,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("open_materials_lab_button")
                ) {
                    Icon(Icons.Outlined.Science, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Metals", maxLines = 1)
                }
            }
        }

        // Engine Platform Selector (Presets + Custom Builds)
        item {
            val filterOptions = remember {
                listOf("All", "I4", "I5", "I6", "V6", "V8", "V10", "Boxer", "Custom")
            }
            var selectedFilter by remember { mutableStateOf("All") }
            val filteredEngines = remember(engines, selectedFilter) {
                when (selectedFilter) {
                    "I4" -> engines.filter { it.layout == com.example.data.model.EngineLayout.INLINE_4 }
                    "I5" -> engines.filter { it.layout == com.example.data.model.EngineLayout.INLINE_5 }
                    "I6" -> engines.filter { it.layout == com.example.data.model.EngineLayout.INLINE_6 }
                    "V6" -> engines.filter { it.layout == com.example.data.model.EngineLayout.V6 }
                    "V8" -> engines.filter { it.layout == com.example.data.model.EngineLayout.V8 }
                    "V10" -> engines.filter { it.layout == com.example.data.model.EngineLayout.V10 }
                    "Boxer" -> engines.filter {
                        it.layout == com.example.data.model.EngineLayout.BOXER_4 ||
                            it.layout == com.example.data.model.EngineLayout.BOXER_6
                    }
                    "Custom" -> engines.filter { it.isCustom || it.isModifiedFromStock }
                    else -> engines
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Factory Presets & My Builds (${filteredEngines.size}/${engines.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filterOptions) { filter ->
                        androidx.compose.material3.FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = letteringColor
                            )
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredEngines, key = { it.id }) { engine ->
                        val isSelected = engine.id == activeEngine.id
                        val count = engineBuilds.firstOrNull { it.engineId == engine.id }
                            ?.installedPartIdsCsv
                            ?.split(",")
                            ?.count { it.isNotBlank() } ?: 0
                        Surface(
                            modifier = Modifier
                                .width(176.dp)
                                .testTag("engine_card_${engine.id}")
                                .clickable { onSelectEngine(engine.id) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) letteringColor else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = engine.code,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) letteringColor else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$count/${engine.parts.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (count >= engine.parts.size) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (engine.isCustom) "Custom · ${engine.vehicleFitment}"
                                    else if (engine.isModifiedFromStock) "Modified · ${engine.vehicleFitment}"
                                    else engine.vehicleFitment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Storage,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${engine.storageTier.label} (${engine.storageTier.sizeLabel})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated 4-stroke engine cutaway simulator
        item {
            EngineCutawayCanvas(
                isRunning = isEngineRunning,
                rpm = currentRpm,
                cylinderCount = activeEngine.layout.cylinders,
                installedRatio = installedRatio
            )
        }

        // Live Dyno Chart synced with RPM throttle slider
        item {
            DynoChartCard(
                report = dynoReport,
                currentRpm = currentRpm,
                redlineRpm = activeEngine.redlineRpm
            )
        }

        // Live Compatibility & Stress Warnings (tap any metal warning to open Materials Lab)
        item {
            CompatibilityWarningsCard(
                warnings = dynoReport.warnings,
                onOpenMaterialsLab = onOpenMaterialsLab
            )
        }

        // Factory Year / Make / Model Fitments & How It's Made
        if (activeEngine.factoryFitments.isNotEmpty() || activeEngine.howItsMade.isNotBlank()) {
            item {
                var expandedHistory by remember(activeEngine.id) { mutableStateOf(true) }
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, letteringColor.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("factory_history_card")
                        .clickable { expandedHistory = !expandedHistory }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "FACTORY BUILD & HOW IT'S MADE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = letteringColor
                                )
                                if (activeEngine.factoryYears.isNotBlank()) {
                                    Text(
                                        text = activeEngine.factoryYears,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = if (expandedHistory) "Hide" else "Show",
                                style = MaterialTheme.typography.labelMedium,
                                color = letteringColor
                            )
                        }

                        if (expandedHistory) {
                            if (activeEngine.factoryFitments.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Factory Year · Make · Model Fitments",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = letteringColor
                                    )
                                    activeEngine.factoryFitments.forEach { fitment ->
                                        Text(
                                            text = "• $fitment",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            if (activeEngine.howItsMade.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "How It's Made",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = letteringColor
                                    )
                                    Text(
                                        text = activeEngine.howItsMade,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (activeEngine.knownProblems.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            com.example.ui.theme.DangerCrimson.copy(alpha = 0.11f),
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "Known Problems & What To Watch For",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = com.example.ui.theme.DangerCrimson
                                    )
                                    activeEngine.knownProblems.forEach { problem ->
                                        Text(
                                            text = "⚠ $problem",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // RPM Throttle & Playback Controls
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Throttle & Timing Control",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Redline ${activeEngine.redlineRpm} RPM · Firing ${activeEngine.firingOrder}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onToggleRunning,
                            modifier = Modifier.testTag("toggle_engine_button")
                        ) {
                            Icon(
                                imageVector = if (isEngineRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (isEngineRunning) "Pause simulator" else "Start simulator",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEngineRunning) "Pause" else "Run")
                        }
                    }

                    Slider(
                        value = currentRpm.toFloat().coerceIn(700f, activeEngine.redlineRpm.toFloat()),
                        onValueChange = { onRpmChange(it.toInt()) },
                        onValueChangeFinished = onRpmCommit,
                        valueRange = 700f..activeEngine.redlineRpm.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = letteringColor,
                            activeTrackColor = letteringColor
                        ),
                        modifier = Modifier.testTag("rpm_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onInstallNext(activeEngine) },
                            enabled = installedIds.size < activeEngine.parts.size,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("install_next_part_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                        ) {
                            Icon(Icons.Outlined.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (installedIds.size >= activeEngine.parts.size) "Assembled" else "Install Next")
                        }
                        OutlinedButton(
                            onClick = {
                                NotificationAndShareHelper.shareBuildSummary(
                                    context,
                                    buildShareSummary(activeEngine)
                                )
                            },
                            modifier = Modifier.testTag("share_build_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share build", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                        IconButton(
                            onClick = { onResetEngine(activeEngine) },
                            modifier = Modifier.testTag("reset_engine_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Reset build",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Assembly Progress Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Interactive Assembly Sequence",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${installedIds.size}/${activeEngine.parts.size} parts",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                }
                LinearProgressIndicator(
                    progress = { installedRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (installedRatio >= 1f) SuccessEmerald else letteringColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Part Cards
        items(activeEngine.parts, key = { it.id }) { part ->
            val isInstalled = part.id in installedIds
            val isExpanded = inspectedPartId == part.id
            EnginePartCard(
                part = part,
                isInstalled = isInstalled,
                isExpanded = isExpanded,
                accentColor = letteringColor,
                onInspect = { inspectedPartId = if (isExpanded) null else part.id },
                onToggleInstall = { onTogglePart(activeEngine, part.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun EnginePartCard(
    part: EnginePartSpec,
    isInstalled: Boolean,
    isExpanded: Boolean,
    accentColor: Color,
    onInspect: () -> Unit,
    onToggleInstall: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onInspect() },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isInstalled) SuccessEmerald.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(
                                if (isInstalled) SuccessEmerald.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${part.orderIndex}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isInstalled) SuccessEmerald else accentColor
                        )
                    }
                    Column {
                        Text(
                            text = part.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${part.subsystem.displayName} · ${part.torqueSpec}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onToggleInstall,
                    modifier = Modifier.testTag("part_toggle_${part.id}")
                ) {
                    Icon(
                        imageVector = if (isInstalled) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isInstalled) "Remove ${part.name}" else "Install ${part.name}",
                        tint = if (isInstalled) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Material: ${part.material}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                    Text(
                        text = part.roleSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Failure Clue: ${part.failureSymptom}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
