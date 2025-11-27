package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.Profession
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
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class ProfessionsUiState(
    val professions: List<Profession> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val userTasks: List<UserTask> = emptyList(),
    val selectedProfession: Profession? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submissionMessage: String? = null,
    val selectedTask: Task? = null
)

@HiltViewModel
class ProfessionsViewModel @Inject constructor(
    private val api: SupabaseApi,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfessionsUiState())
    val uiState: StateFlow<ProfessionsUiState> = _uiState.asStateFlow()
    private var currentUserId: String? = null
    private var isDataLoaded = false
    
    init {
        // Загружаем данные при создании ViewModel
        loadProfessions()
    }
    
    fun loadProfessions(forceRefresh: Boolean = false) {
        // Если данные уже загружены и не форсируем обновление, не загружаем повторно
        if (!forceRefresh && isDataLoaded && _uiState.value.professions.isNotEmpty()) {
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                submissionMessage = null
            )

            try {
                val userId = authRepository.getUserId()
                currentUserId = userId

                // Добавляем таймаут для всех запросов
                withTimeout(15000) {
                    val professionsDeferred = async {
                        runCatching {
                            api.getProfessions(
                                select = "*",
                                order = "created_at.asc",
                                isActiveFilter = "eq.true"
                            )
                        }
                    }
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

                    val professionsResponse = professionsDeferred.await().getOrThrow()
                    val tasksResponse = tasksDeferred.await().getOrThrow()

                    val professions = if (professionsResponse.isSuccessful) {
                        professionsResponse.body().orEmpty()
                    } else {
                        emptyList()
                    }

                    val tasks = if (tasksResponse.isSuccessful) {
                        tasksResponse.body().orEmpty()
                    } else {
                        emptyList()
                    }

                    val userTasks = if (userTasksDeferred != null) {
                        val response = userTasksDeferred.await().getOrThrow()
                        if (response.isSuccessful) response.body().orEmpty() else emptyList()
                    } else {
                        emptyList()
                    }

                    val errorMessage = when {
                        !professionsResponse.isSuccessful -> "Не удалось загрузить профессии"
                        !tasksResponse.isSuccessful -> "Не удалось загрузить задания"
                        else -> null
                    }

                    _uiState.value = _uiState.value.copy(
                        professions = professions,
                        tasks = tasks,
                        userTasks = userTasks,
                        selectedProfession = professions.firstOrNull(),
                        isLoading = false,
                        errorMessage = errorMessage
                    )
                    isDataLoaded = true
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (e is kotlinx.coroutines.TimeoutCancellationException) {
                        "Превышено время ожидания. Проверьте подключение к интернету"
                    } else {
                        "Ошибка загрузки данных"
                    }
                )
            }
        }
    }

    fun selectProfession(profession: Profession) {
        _uiState.value = _uiState.value.copy(
            selectedProfession = profession,
            selectedTask = null
        )
    }

    fun clearProfessionSelection() {
        _uiState.value = _uiState.value.copy(
            selectedProfession = null,
            selectedTask = null
        )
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
            _uiState.value = _uiState.value.copy(isSubmitting = true, submissionMessage = null, errorMessage = null)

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
