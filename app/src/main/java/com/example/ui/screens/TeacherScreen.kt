package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.EngineAndVehicleCatalog
import com.example.data.model.GeneratedLearningPath
import com.example.data.model.LearnerMetricsSnapshot
import com.example.data.model.LearningMethod
import com.example.data.model.LearningPace
import com.example.data.model.SkillLevel
import com.example.data.model.TeacherChatMessage
import com.example.data.model.UserPreferences
import com.example.ui.components.AiPlaceholderNoticeBanner
import com.example.ui.theme.LocalLetteringColor
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherScreen(
    preferences: UserPreferences,
    metrics: LearnerMetricsSnapshot,
    learningPath: GeneratedLearningPath?,
    isGeneratingPath: Boolean,
    chatMessages: List<TeacherChatMessage>,
    isTeacherThinking: Boolean,
    quizIndex: Int,
    quizFeedback: String?,
    onSkillLevelChange: (SkillLevel) -> Unit,
    onPaceChange: (LearningPace) -> Unit,
    onMethodChange: (LearningMethod) -> Unit,
    onGeneratePath: () -> Unit,
    onSendQuestion: (String) -> Unit,
    onAnswerQuiz: (Int) -> Unit,
    onNextQuiz: () -> Unit,
    onOpenTutorial: (String) -> Unit,
    onOpenEngine: (String) -> Unit
) {
    val letteringColor = LocalLetteringColor.current
    var draftQuestion by remember { mutableStateOf("") }
    val currentQuestion = EngineAndVehicleCatalog.quizQuestions[quizIndex % EngineAndVehicleCatalog.quizQuestions.size]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ADAPTIVE MENTOR",
                    style = MaterialTheme.typography.labelLarge,
                    color = letteringColor
                )
                Text(
                    text = "AI Engine Teacher",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Required Firebase notice when using placeholder AI responses
        item {
            AiPlaceholderNoticeBanner()
        }

        // Learning Profile & Dynamic Path Generator
        item {
            Surface(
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
                        Text(
                            text = "Personalized Learning Path",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Weak: ${metrics.weakestSubsystem.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = letteringColor
                        )
                    }

                    Text("Skill Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SkillLevel.entries.forEach { level ->
                            FilterChip(
                                selected = preferences.skillLevel == level,
                                onClick = { onSkillLevelChange(level) },
                                label = { Text(level.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }

                    Text("Pace", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LearningPace.entries.forEach { pace ->
                            FilterChip(
                                selected = preferences.pace == pace,
                                onClick = { onPaceChange(pace) },
                                label = { Text(pace.displayName.substringBefore(" ·")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }

                    Text("Learning Method", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LearningMethod.entries.forEach { method ->
                            FilterChip(
                                selected = preferences.method == method,
                                onClick = { onMethodChange(method) },
                                label = { Text(method.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = letteringColor
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onGeneratePath,
                        enabled = !isGeneratingPath,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_learning_path_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = letteringColor)
                    ) {
                        if (isGeneratingPath) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isGeneratingPath) "Evaluating Progress..." else "Generate Sample Learning Path")
                    }
                }
            }
        }

        // Generated Path Card
        if (learningPath != null) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, letteringColor.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = learningPath.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = letteringColor
                        )
                        Text(
                            text = learningPath.rationale,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        learningPath.steps.forEachIndexed { idx, step ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        when {
                                            step.relatedTutorialId != null -> onOpenTutorial(step.relatedTutorialId)
                                            step.relatedEngineId != null -> onOpenEngine(step.relatedEngineId)
                                        }
                                    },
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = letteringColor
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(step.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text(step.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(step.teachingTip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.OpenInNew,
                                        contentDescription = "Open lesson",
                                        modifier = Modifier.size(16.dp),
                                        tint = letteringColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick 4-Stroke Knowledge Check
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, tint = letteringColor, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Fundamentals Quick Quiz · ${currentQuestion.subsystem.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = letteringColor
                        )
                    }
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    currentQuestion.options.forEachIndexed { idx, opt ->
                        OutlinedButton(
                            onClick = { onAnswerQuiz(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx")
                        ) {
                            Text(opt, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (quizFeedback != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SuccessEmerald.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = quizFeedback,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onNextQuiz) {
                                Text("Next")
                            }
                        }
                    }
                }
            }
        }

        // Sample AI Teacher Chat
        item {
            Text(
                text = "Ask the Engine Coach (Offline Sample Mode)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(chatMessages, key = { it.id }) { message ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (message.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (message.fromUser) letteringColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (isTeacherThinking) {
            item {
                Text(
                    text = "Preparing sample answer...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftQuestion,
                    onValueChange = { draftQuestion = it },
                    placeholder = { Text("Ask about timing, spark plugs, torque...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("teacher_question_input")
                )
                IconButton(
                    onClick = {
                        if (draftQuestion.isNotBlank()) {
                            onSendQuestion(draftQuestion)
                            draftQuestion = ""
                        }
                    },
                    modifier = Modifier.testTag("teacher_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Send question",
                        tint = letteringColor
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
