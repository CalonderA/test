package com.project.my_way_pro_kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.project.my_way_pro_kotlin.ui.components.GlassBottomNavBar
import com.project.my_way_pro_kotlin.ui.components.NavTab
import com.project.my_way_pro_kotlin.ui.components.SwipeableScreen
import com.project.my_way_pro_kotlin.ui.viewmodel.HabitsViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToTasks: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToEvents: () -> Unit = {},
    onNavigateToDiary: () -> Unit = {},
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.loadHabits()
    }
    
    SwipeableScreen(
        currentTab = NavTab.Habits,
        onSwipeLeft = onNavigateToHome,
        onSwipeRight = onNavigateToTasks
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
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅 Мои привычки",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Content
            if (uiState.isLoading && uiState.habits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (uiState.habits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "📅",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "У вас пока нет привычек",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Нажмите + чтобы добавить новую привычку",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.habits) { habit ->
                        HabitCard(
                            habit = habit,
                            onToggleCompletion = { date, isChecked ->
                                viewModel.toggleCompletion(habit.id ?: "", date, isChecked)
                            },
                            onDelete = {
                                viewModel.showDeleteConfirmation(habit.id ?: "", habit.name)
                            }
                        )
                    }
                }
            }
        }
        
        // FAB
        FloatingActionButton(
            onClick = { viewModel.showAddDialog() },
            containerColor = NavTab.Habits.color,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 110.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White)
        }
        
        // Bottom Navigation
        GlassBottomNavBar(
            selectedTab = NavTab.Habits,
            onNavigateToTasks = onNavigateToTasks,
            onNavigateToHabits = { /* Уже здесь */ },
            onNavigateToHome = onNavigateToHome,
            onNavigateToEvents = onNavigateToEvents,
            onNavigateToDiary = onNavigateToDiary,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
    }
    
    // Диалоги
    if (uiState.showAddDialog) {
        AddHabitDialog(
            onDismiss = { viewModel.hideAddDialog() },
            onConfirm = { name -> viewModel.addHabit(name) }
        )
    }
    
    uiState.deleteConfirmation?.let { (habitId, habitName) ->
        DeleteHabitDialog(
            habitName = habitName,
            onDismiss = { viewModel.hideDeleteConfirmation() },
            onConfirm = { viewModel.confirmDeleteHabit(habitId) }
        )
    }
}

@Composable
fun HabitCard(
    habit: com.project.my_way_pro_kotlin.data.api.models.Habit,
    onToggleCompletion: (String, Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    val isCompletedToday = habit.completionDates.contains(today)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompletedToday,
                onCheckedChange = { checked -> onToggleCompletion(today, checked) },
                colors = CheckboxDefaults.colors(
                    checkedColor = NavTab.Habits.color,
                    uncheckedColor = Color.White.copy(alpha = 0.5f),
                    checkmarkColor = Color.White
                )
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Выполнено: ${habit.completionDates.size} раз",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = Color(0xFFEF4444)
                )
            }
        }
    }
}

@Composable
fun AddHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var habitName by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить привычку") },
        text = {
            OutlinedTextField(
                value = habitName,
                onValueChange = { habitName = it },
                label = { Text("Название привычки") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (habitName.isNotBlank()) {
                        onConfirm(habitName.trim())
                        habitName = ""
                    }
                },
                enabled = habitName.isNotBlank()
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
fun DeleteHabitDialog(
    habitName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить привычку") },
        text = { Text("Вы уверены, что хотите удалить привычку \"$habitName\"?") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF4444))
            ) {
                Text("Удалить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
