package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.models.UserBadge
import com.project.my_way_pro_kotlin.data.api.models.UserProfile
import com.project.my_way_pro_kotlin.data.local.prefs.AuthPreferences
import com.project.my_way_pro_kotlin.data.repository.AuthRepository
import com.project.my_way_pro_kotlin.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile? = null,
    val email: String? = null,
    val totalPoints: Int = 0,
    val currentLevel: Int = 1,
    val progress: Int = 0,
    val pointsNeeded: Int = 0,
    val badges: List<UserBadge> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val authPreferences: AuthPreferences,
    private val profileRepository: ProfileRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    init {
        // Мгновенно загружаем базовые данные при создании
        loadProfile()
    }
    
    fun loadProfile() {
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

                val profileResult = authRepository.getUserProfile(userId)
                val profile = if (profileResult.isSuccessful && !profileResult.body().isNullOrEmpty()) {
                    profileResult.body()!![0]
                } else {
                    null
                }

                val userTasksResult = profileRepository.getUserTasks(userId)
                val totalPoints = if (userTasksResult.isSuccess) {
                    profileRepository.calculateTotalPoints(userTasksResult.getOrNull() ?: emptyList())
                } else {
                    profile?.points ?: 0
                }

                val levelsResult = profileRepository.getLevels()
                val levelProgress = if (levelsResult.isSuccess) {
                    profileRepository.calculateLevelProgress(totalPoints, levelsResult.getOrNull() ?: emptyList())
                } else {
                    profileRepository.calculateLevelProgress(totalPoints, emptyList())
                }

                val badgesResult = profileRepository.getUserBadges(userId)
                val badges = badgesResult.getOrElse { emptyList() }

                _uiState.value = _uiState.value.copy(
                    profile = profile,
                    email = profile?.email ?: userId,
                    totalPoints = totalPoints,
                    currentLevel = levelProgress.currentLevel?.levelNumber ?: 1,
                    progress = levelProgress.progress,
                    pointsNeeded = levelProgress.pointsNeeded,
                    badges = badges,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка загрузки: ${e.message}"
                )
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

