package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.models.Habit
import com.project.my_way_pro_kotlin.data.local.prefs.AuthPreferences
import com.project.my_way_pro_kotlin.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val showAddDialog: Boolean = false,
    val deleteConfirmation: Pair<String, String>? = null // habitId, habitName
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val authPreferences: AuthPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()
    
    private var isDataLoaded = false
    
    init {
        // Загружаем данные при создании ViewModel
        loadHabits()
    }
    
    fun loadHabits(forceRefresh: Boolean = false) {
        // Если данные уже загружены и не форсируем обновление, не загружаем повторно
        if (!forceRefresh && isDataLoaded && _uiState.value.habits.isNotEmpty()) {
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val userId = authPreferences.getUserId()
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Пользователь не найден"
                    )
                    return@launch
                }
                
                // Сначала загружаем из локальной БД (быстро)
                val localHabits = habitRepository.getHabits(userId)
                _uiState.value = _uiState.value.copy(
                    habits = localHabits,
                    isLoading = false
                )
                isDataLoaded = true
                
                // Затем синхронизируем с Supabase в фоне
                launch {
                    try {
                        habitRepository.syncHabitsFromSupabase(userId)
                        
                        // Обновляем данные после синхронизации
                        val updatedHabits = habitRepository.getHabits(userId)
                        _uiState.value = _uiState.value.copy(habits = updatedHabits)
                    } catch (e: Exception) {
                        // Игнорируем ошибки фоновой синхронизации
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка загрузки: ${e.message}"
                )
            }
        }
    }
    
    fun addHabit(name: String) {
        viewModelScope.launch {
            try {
                val userId = authPreferences.getUserId() ?: return@launch
                
                _uiState.value = _uiState.value.copy(showAddDialog = false)
                
                // Создаем в Supabase
                val habit = Habit(
                    id = null,
                    userId = userId,
                    name = name
                )
                
                try {
                    val response = habitRepository.createHabitInSupabase(habit)
                    if (response.isSuccessful && response.body() != null && response.body()!!.isNotEmpty()) {
                        // Синхронизируем с локальной БД
                        loadHabits()
                        return@launch
                    }
                } catch (e: Exception) {
                    // Если не удалось создать в Supabase, создаем локально
                }
                
                // Создаем в локальной БД если не удалось в Supabase
                val habitId = habitRepository.insertHabit(userId, name)
                loadHabits()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Ошибка добавления: ${e.message}"
                )
            }
        }
    }
    
    fun toggleCompletion(habitId: String, date: String, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                val userId = authPreferences.getUserId() ?: return@launch
                val id = habitId.toLongOrNull() ?: return@launch
                
                // Проверяем текущее состояние
                val habits = habitRepository.getHabits(userId)
                val habit = habits.find { it.id == habitId }
                val currentlyCompleted = habit?.completionDates?.contains(date) ?: false
                
                // Если состояние не изменилось, ничего не делаем
                if (currentlyCompleted == isCompleted) {
                    return@launch
                }
                
                // Сначала синхронизируем с Supabase
                try {
                    if (isCompleted) {
                        val result = habitRepository.createHabitCompletionInSupabase(habitId, date)
                        if (!result.isSuccessful) {
                            // Если не удалось создать в Supabase, не обновляем локально
                            return@launch
                        }
                    } else {
                        val result = habitRepository.deleteHabitCompletionFromSupabase(habitId, date)
                        if (!result.isSuccessful) {
                            // Если не удалось удалить из Supabase, не обновляем локально
                            return@launch
                        }
                    }
                } catch (e: Exception) {
                    // Игнорируем ошибку синхронизации
                }
                
                // Обновляем в локальной БД только после успешной синхронизации
                habitRepository.toggleCompletion(id, date, isCompleted)
                
                loadHabits()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Ошибка сохранения: ${e.message}"
                )
            }
        }
    }
    
    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            try {
                // Сначала удаляем из Supabase
                if (habitId.isNotBlank()) {
                    try {
                        val response = habitRepository.deleteHabitFromSupabase(habitId)
                        // Продолжаем даже если удаление из Supabase не удалось
                    } catch (e: Exception) {
                        // Игнорируем ошибку удаления из Supabase
                    }
                }
                
                // Затем удаляем из локальной БД
                val id = habitId.toLongOrNull() ?: return@launch
                habitRepository.deleteHabit(id)
                
                loadHabits()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Ошибка удаления: ${e.message}"
                )
            }
        }
    }
    
    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true)
    }
    
    fun hideAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false)
    }
    
    fun showDeleteConfirmation(habitId: String, habitName: String) {
        _uiState.value = _uiState.value.copy(deleteConfirmation = Pair(habitId, habitName))
    }
    
    fun hideDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(deleteConfirmation = null)
    }
    
    fun confirmDeleteHabit(habitId: String) {
        hideDeleteConfirmation()
        deleteHabit(habitId)
    }
}

