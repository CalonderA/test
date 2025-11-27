package com.project.my_way_pro_kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.project.my_way_pro_kotlin.data.api.models.Task
import com.project.my_way_pro_kotlin.data.api.models.UserTask
import com.project.my_way_pro_kotlin.ui.viewmodel.ProfessionTasksViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionTasksScreen(
    professionId: String,
    professionName: String,
    onNavigateBack: () -> Unit,
    viewModel: ProfessionTasksViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var answerText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(professionId) {
        viewModel.loadTasksForProfession(professionId, professionName)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задания: $professionName") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> {
                TasksSkeletonList()
            }

            uiState.tasks.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Для этой профессии ещё нет заданий",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        StatusSummaryCard(
                            pending = uiState.tasks.count { task ->
                                uiState.userTasks.any { it.taskId == task.id && it.status == "pending" }
                            },
                            redo = uiState.tasks.count { task ->
                                uiState.userTasks.any { it.taskId == task.id && it.status == "rejected" }
                            },
                            done = uiState.tasks.count { task ->
                                uiState.userTasks.any { it.taskId == task.id && it.status == "approved" }
                            }
                        )
                    }

                    items(uiState.tasks) { task ->
                        val userTask = uiState.userTasks.firstOrNull { it.taskId == task.id }
                        TaskCard(
                            task = task,
                            userTask = userTask,
                            onClick = { viewModel.selectTask(task) }
                        )
                    }

                    item {
                        uiState.errorMessage?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (uiState.selectedTask != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val userTask = uiState.userTasks.firstOrNull { it.taskId == uiState.selectedTask?.id }
        
        ModalBottomSheet(
            onDismissRequest = { viewModel.selectTask(null) },
            sheetState = sheetState
        ) {
            TaskDetailSheet(
                task = uiState.selectedTask,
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
private fun TasksSkeletonList() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }

        repeat(3) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(18.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(14.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(10.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusSummaryCard(
    pending: Int,
    redo: Int,
    done: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatusItem(label = "На проверке", count = pending)
            StatusItem(label = "Доделать", count = redo)
            StatusItem(label = "Готово", count = done)
        }
    }
}

@Composable
private fun StatusItem(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title ?: "Задание",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "+${task.points} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StatusBadge(userTask)
            }

            if (!task.description.isNullOrEmpty()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            userTask?.answer?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = "Ваш ответ: ${it.take(60)}${if (it.length > 60) "…" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = when (userTask?.status) {
                        null -> "Выполнить"
                        "rejected" -> "Доработать"
                        "approved" -> "Просмотр"
                        else -> "Посмотреть"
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
        "approved" -> "Готово ✓" to MaterialTheme.colorScheme.primary
        "rejected" -> "Доделать" to MaterialTheme.colorScheme.error
        else -> return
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
    task: Task?,
    userTask: UserTask?,
    answer: String,
    onAnswerChange: (String) -> Unit,
    isSubmitting: Boolean,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    if (task == null) return

    val isEditable = userTask == null || userTask.status == "rejected"
    val displayedAnswer = if (isEditable) answer else userTask?.answer.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .imePadding(),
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
                    "pending" -> "Ожидает проверки администратором."
                    "approved" -> "Задание принято! Баллы начислены."
                    "rejected" -> it.adminComment?.let { comment -> "Комментарий: $comment" }
                        ?: "Администратор попросил доработать."
                    else -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        task.tip?.takeIf { it.isNotBlank() }?.let {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "💡 Подсказка",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        task.example?.takeIf { it.isNotBlank() }?.let {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Пример ответа",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = it, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        OutlinedTextField(
            value = displayedAnswer,
            onValueChange = { if (isEditable) onAnswerChange(it) },
            label = { Text(if (isEditable) "Твой ответ" else "Отправленный ответ") },
            minLines = 4,
            enabled = isEditable,
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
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

