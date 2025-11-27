package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.Task
import com.project.my_way_pro_kotlin.data.api.models.UserTask
import com.project.my_way_pro_kotlin.data.api.models.UserTaskSubmission
import com.project.my_way_pro_kotlin.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfessionTasksUiState(
    val tasks: List<Task> = emptyList(),
    val userTasks: List<UserTask> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submissionMessage: String? = null,
    val selectedTask: Task? = null
)

@HiltViewModel
class ProfessionTasksViewModel @Inject constructor(
    private val api: SupabaseApi,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfessionTasksUiState())
    val uiState: StateFlow<ProfessionTasksUiState> = _uiState.asStateFlow()
    private var currentUserId: String? = null
    private var currentProfessionId: String? = null
    private var currentProfessionName: String? = null
    
    fun loadTasksForProfession(professionId: String, professionName: String) {
        // Сбрасываем состояние при смене профессии
        if (currentProfessionId != professionId) {
            _uiState.value = ProfessionTasksUiState()
        }
        
        currentProfessionId = professionId
        currentProfessionName = professionName
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                submissionMessage = null
            )

            try {
                val userId = authRepository.getUserId()
                currentUserId = userId

                val tasksDeferred = async {
                    runCatching {
                        api.getTasks(
                            select = "*",
                            order = "created_at.asc",
                            isActiveFilter = "eq.true"
                        )
                    }
                }

                val userTasksDeferred = if (!userId.isNullOrEmpty()) {
                    async {
                        runCatching {
                            api.getUserTasks(eqFilter = "eq.$userId")
                        }
                    }
                } else null

                val tasksResponse = tasksDeferred.await().getOrThrow()
                val allTasks = if (tasksResponse.isSuccessful) {
                    tasksResponse.body().orEmpty()
                } else {
                    emptyList()
                }

                // Filter tasks for this profession
                val filteredTasks = allTasks.filter { task ->
                    val type = task.type?.lowercase().orEmpty()
                    if (type.isBlank()) return@filter true
                    
                    val profId = professionId.lowercase()
                    val profName = professionName.lowercase()
                    
                    type == profId || type == profName || 
                    type.contains(profId) || type.contains(profName) ||
                    profId.contains(type) || profName.contains(type)
                }

                val userTasks = if (userTasksDeferred != null) {
                    val response = userTasksDeferred.await().getOrThrow()
                    if (response.isSuccessful) response.body().orEmpty() else emptyList()
                } else {
                    emptyList()
                }

                _uiState.value = _uiState.value.copy(
                    tasks = filteredTasks.ifEmpty { allTasks },
                    userTasks = userTasks,
                    isLoading = false,
                    errorMessage = if (!tasksResponse.isSuccessful) {
                        "Ошибка загрузки заданий: ${tasksResponse.code()}"
                    } else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка загрузки: ${e.message}"
                )
            }
        }
    }

    fun selectTask(task: Task?) {
        _uiState.value = _uiState.value.copy(
            selectedTask = task,
            submissionMessage = null,
            errorMessage = null
        )
    }

    fun submitTaskAnswer(answer: String) {
        val selectedTask = _uiState.value.selectedTask ?: return
        val taskId = selectedTask.id ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                submissionMessage = null,
                errorMessage = null
            )

            try {
                val userId = authRepository.getUserId()
                if (userId.isNullOrEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = "Не удалось определить пользователя"
                    )
                    return@launch
                }

                val response = api.submitUserTask(
                    submission = UserTaskSubmission(
                        userId = userId,
                        taskId = taskId,
                        answer = answer,
                        pointsEarned = selectedTask.points
                    )
                )

                if (response.isSuccessful) {
                    refreshUserTasks()
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        submissionMessage = "Задание отправлено на проверку",
                        selectedTask = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = "Не удалось отправить задание: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "Ошибка отправки: ${e.message}"
                )
            }
        }
    }

    private fun refreshUserTasks() {
        viewModelScope.launch {
            val userId = currentUserId ?: return@launch
            try {
                val response = api.getUserTasks(eqFilter = "eq.$userId")
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        userTasks = response.body().orEmpty()
                    )
                }
            } catch (_: Exception) {
            }
        }
    }
}

