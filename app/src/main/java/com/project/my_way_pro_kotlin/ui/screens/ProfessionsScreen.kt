package com.project.my_way_pro_kotlin.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.project.my_way_pro_kotlin.data.api.models.Profession
import com.project.my_way_pro_kotlin.data.api.models.Task
import com.project.my_way_pro_kotlin.data.api.models.UserTask
import com.project.my_way_pro_kotlin.ui.components.GlassBottomNavBar
import com.project.my_way_pro_kotlin.ui.components.NavTab
import com.project.my_way_pro_kotlin.ui.components.SwipeableScreen
import com.project.my_way_pro_kotlin.ui.viewmodel.ProfessionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToProfessionTasks: (String, String) -> Unit,
    onNavigateToHabits: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToEvents: () -> Unit = {},
    onNavigateToDiary: () -> Unit = {},
    viewModel: ProfessionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var answerText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadProfessions()
    }

    LaunchedEffect(uiState.submissionMessage) {
        uiState.submissionMessage?.let {
            snackbarHostState.showSnackbar(it)
            answerText = ""
        }
    }

    LaunchedEffect(uiState.selectedTask, uiState.userTasks) {
        val selectedTask = uiState.selectedTask
        if (selectedTask == null) {
            answerText = ""
        } else {
            val storedAnswer = uiState.userTasks.firstOrNull { it.taskId == selectedTask.id }
            answerText = storedAnswer?.answer.orEmpty()
        }
    }

    val tasksForProfession = remember(uiState.selectedProfession, uiState.tasks) {
        filterTasksForProfession(uiState.tasks, uiState.selectedProfession)
    }
    val statusCounts = remember(tasksForProfession, uiState.userTasks) {
        calculateStatusCounts(tasksForProfession, uiState.userTasks)
    }

    SwipeableScreen(
        currentTab = NavTab.Tasks,
        onSwipeLeft = onNavigateToHabits,
        onSwipeRight = { } // Первый экран
    ) {
        Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💼 Задания",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                uiState.professions.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.errorMessage ?: "Нет доступных профессий",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { HeroCard() }

                        item {
                            StatusOverview(
                                pending = statusCounts.pending,
                                redo = statusCounts.redo,
                                todo = statusCounts.todo
                            )
                        }

                        item {
                            Text(
                                text = "Профессии",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(uiState.professions) { profession ->
                            ProfessionCard(
                                profession = profession,
                                onClick = {
                                    val id = profession.id ?: ""
                                    val name = profession.name ?: "Профессия"
                                    onNavigateToProfessionTasks(id, name)
                                }
                            )
                        }

                        item {
                            uiState.errorMessage?.let {
                                Text(
                                    text = it,
                                    color = Color(0xFFEF4444),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Bottom Navigation
        GlassBottomNavBar(
            selectedTab = NavTab.Tasks,
            onNavigateToTasks = { /* Уже здесь */ },
            onNavigateToHabits = onNavigateToHabits,
            onNavigateToHome = onNavigateToHome,
            onNavigateToEvents = onNavigateToEvents,
            onNavigateToDiary = onNavigateToDiary,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        
        // Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp)
        )
    }
    }

    uiState.selectedTask?.let { selected ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val userTask = uiState.userTasks.firstOrNull { it.taskId == selected.id }

        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = { viewModel.selectTask(null) }
        ) {
            TaskDetailSheet(
                task = selected,
                userTask = userTask,
                answer = answerText,
                onAnswerChange = { answerText = it },
                isSubmitting = uiState.isSubmitting,
                onSubmit = { viewModel.submitTaskAnswer(answerText) },
                onClose = { viewModel.selectTask(null) }
            )
        }
    }
}

@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Прокачай профессию",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Выбирай направление, выполняй задания и собирай баллы.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
            LinearProgressIndicator(
                progress = { 0.65f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f)
            )
            Text(
                text = "Шаг за шагом — к профессии мечты",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun StatusOverview(
    pending: Int,
    redo: Int,
    todo: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusSummary(title = "На проверке", count = pending, tint = MaterialTheme.colorScheme.tertiary)
            StatusSummary(title = "Доделать", count = redo, tint = MaterialTheme.colorScheme.error)
            StatusSummary(title = "Не сделано", count = todo, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun StatusSummary(title: String, count: Int, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = tint
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfessionCard(
    profession: Profession,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = profession.name ?: "Профессия",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            profession.description?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Обновлено: ${profession.updatedAt?.take(10) ?: "—"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Открыть →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    task: Task,
    userTask: UserTask?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = task.title ?: "Задание",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = task.type ?: "Навык",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
                StatusBadge(userTask)
            }

            task.description?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            userTask?.answer?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = "Ваш ответ: ${it.take(100)}${if (it.length > 100) "…" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = when (userTask?.status) {
                        null -> "Выполнить"
                        "rejected" -> "Доработать"
                        "approved" -> "Просмотреть"
                        "pending" -> "На проверке"
                        else -> "Открыть"
                    }
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(userTask: UserTask?) {
    val (label, color) = when (userTask?.status) {
        "pending" -> "На проверке" to MaterialTheme.colorScheme.tertiary
        "approved" -> "Готово" to MaterialTheme.colorScheme.primary
        "rejected" -> "Доделать" to MaterialTheme.colorScheme.error
        else -> "Не сделано" to MaterialTheme.colorScheme.outline
    }

    AssistChip(
        onClick = {},
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = color.copy(alpha = 0.15f),
            labelColor = color
        )
    )
}

@Composable
private fun TaskDetailSheet(
    task: Task,
    userTask: UserTask?,
    answer: String,
    onAnswerChange: (String) -> Unit,
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    val isEditable = userTask == null || userTask.status == "rejected"
    val displayedAnswer = if (isEditable) answer else userTask?.answer.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = task.title ?: "Задание",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = task.instruction ?: task.description.orEmpty(),
            style = MaterialTheme.typography.bodyMedium
        )

        userTask?.let {
            StatusBadge(it)
            Text(
                text = when (it.status) {
                    "pending" -> "Ответ отправлен и ожидает проверки."
                    "approved" -> "Задание принято, баллы начислены."
                    "rejected" -> "Нужно доработать и отправить снова."
                    else -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = displayedAnswer,
            onValueChange = { if (isEditable) onAnswerChange(it) },
            label = { Text(if (isEditable) "Твой ответ" else "Отправленный ответ") },
            minLines = 4,
            readOnly = !isEditable,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSubmit,
            enabled = isEditable && displayedAnswer.isNotBlank() && !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSubmitting) "Отправляем..." else "Отправить на проверку")
        }

        TextButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Закрыть")
        }
    }
}

private fun filterTasksForProfession(
    tasks: List<Task>,
    profession: Profession?
): List<Task> {
    val prof = profession ?: return emptyList()
    val target = listOfNotNull(prof.id, prof.name).map { it.lowercase() }
    
    val filtered = tasks.filter { task ->
        val type = task.type?.lowercase().orEmpty()
        // Если type пустой, показываем задание для всех профессий
        if (type.isBlank()) return@filter true
        // Проверяем совпадение с id или name профессии
        target.any { key -> type == key || type.contains(key) || key.contains(type) }
    }
    
    // Если ничего не нашли, возвращаем все задания (fallback)
    return filtered.ifEmpty { tasks }
}

private data class TaskStatusCounts(
    val pending: Int,
    val redo: Int,
    val todo: Int
)

private fun calculateStatusCounts(
    tasks: List<Task>,
    userTasks: List<UserTask>
): TaskStatusCounts {
    val pending = tasks.count { task ->
        userTasks.any { it.taskId == task.id && it.status == "pending" }
    }
    val redo = tasks.count { task ->
        userTasks.any { it.taskId == task.id && it.status == "rejected" }
    }
    val todo = tasks.count { task ->
        userTasks.none { it.taskId == task.id }
    }
    return TaskStatusCounts(pending = pending, redo = redo, todo = todo)
}

