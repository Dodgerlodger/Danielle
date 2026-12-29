package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.EngineAndVehicleCatalog
import com.example.data.local.RepairStepProgressEntity
import com.example.data.model.VehicleRepairTutorial
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun TutorialsScreen(
    selectedTutorialId: String?,
    repairProgress: List<RepairStepProgressEntity>,
    onSelectTutorial: (String?) -> Unit,
    onToggleStep: (String, Int, Boolean) -> Unit
) {
    if (selectedTutorialId != null) {
        val tutorial = EngineAndVehicleCatalog.tutorialById(selectedTutorialId)
        TutorialDetailView(
            tutorial = tutorial,
            repairProgress = repairProgress,
            onBack = { onSelectTutorial(null) },
            onToggleStep = onToggleStep
        )
    } else {
        TutorialCatalogView(
            repairProgress = repairProgress,
            onSelectTutorial = onSelectTutorial
        )
    }
}

@Composable
private fun TutorialCatalogView(
    repairProgress: List<RepairStepProgressEntity>,
    onSelectTutorial: (String?) -> Unit
) {
    val letteringColor = LocalLetteringColor.current
    val makes = remember { listOf("All") + EngineAndVehicleCatalog.tutorials.map { it.make }.distinct() }
    var selectedMake by remember { mutableStateOf("All") }

    val filtered = remember(selectedMake) {
        if (selectedMake == "All") EngineAndVehicleCatalog.tutorials
        else EngineAndVehicleCatalog.tutorials.filter { it.make == selectedMake }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "VEHICLE GARAGE",
                    style = MaterialTheme.typography.labelLarge,
                    color = letteringColor
                )
                Text(
                    text = "Make & Model Repairs",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(R.drawable.img_garage_banner),
                    contentDescription = "Automotive workshop garage banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE00D1117), Color(0x660D1117), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "OFFLINE-READY CHECKLISTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = letteringColor
                    )
                    Text(
                        text = "Real torque specs & safety notes\nfor your driveway repairs.",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(makes) { make ->
                    FilterChip(
                        selected = selectedMake == make,
                        onClick = { selectedMake = make },
                        label = { Text(make) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = letteringColor
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { tutorial ->
            val doneCount = repairProgress.count { it.tutorialId == tutorial.id && it.isCompleted }
            val ratio = if (tutorial.steps.isEmpty()) 0f else doneCount.toFloat() / tutorial.steps.size
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutorial_card_${tutorial.id}")
                    .clickable { onSelectTutorial(tutorial.id) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tutorial.make.uppercase()} ${tutorial.model.uppercase()} · ${tutorial.years}",
                            style = MaterialTheme.typography.labelMedium,
                            color = letteringColor
                        )
                        Text(
                            text = tutorial.engineCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = tutorial.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = tutorial.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${tutorial.estimatedMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = tutorial.difficulty.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "$doneCount/${tutorial.steps.size} steps",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (ratio >= 1f) SuccessEmerald else letteringColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (ratio >= 1f) SuccessEmerald else letteringColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TutorialDetailView(
    tutorial: VehicleRepairTutorial,
    repairProgress: List<RepairStepProgressEntity>,
    onBack: () -> Unit,
    onToggleStep: (String, Int, Boolean) -> Unit
) {
    BackHandler { onBack() }
    val letteringColor = LocalLetteringColor.current
    val doneMap = remember(repairProgress, tutorial.id) {
        repairProgress
            .filter { it.tutorialId == tutorial.id }
            .associate { it.stepNumber to it.isCompleted }
    }
    val doneCount = doneMap.values.count { it }
    val ratio = if (tutorial.steps.isEmpty()) 0f else doneCount.toFloat() / tutorial.steps.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tutorial_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to tutorials"
                    )
                }
                Column {
                    Text(
                        text = "${tutorial.make} ${tutorial.model} · ${tutorial.engineCode}",
                        style = MaterialTheme.typography.labelLarge,
                        color = letteringColor
                    )
                    Text(
                        text = tutorial.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Tools card
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Handyman, contentDescription = null, modifier = Modifier.size(16.dp), tint = letteringColor)
                        Text("Required Tools", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tutorial.tools.forEach { tool ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = tool,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (ratio >= 1f) SuccessEmerald else letteringColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "$doneCount of ${tutorial.steps.size} steps completed offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(tutorial.steps, key = { it.stepNumber }) { step ->
            val checked = doneMap[step.stepNumber] == true
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("repair_step_${tutorial.id}_${step.stepNumber}")
                    .clickable { onToggleStep(tutorial.id, step.stepNumber, !checked) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (checked) SuccessEmerald.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (checked) "Completed" else "Mark completed",
                            tint = if (checked) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "STEP ${step.stepNumber} · ${step.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (checked) SuccessEmerald else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = step.instruction,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            step.torqueSpec?.let { spec ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Torque: $spec",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = letteringColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            step.safetyNote?.let { note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(WarningAmber.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = "Safety warning",
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = note,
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

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
