package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.repository.UpdatesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UpdateUiState(
    val isChecking: Boolean = false,
    val isAvailable: Boolean = false,
    val isMandatory: Boolean = false,
    val versionName: String? = null,
    val releaseNotes: String? = null,
    val downloadUrl: String? = null
)

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val updatesRepository: UpdatesRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    init {
        checkForUpdate()
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isChecking = true)
            val latest = updatesRepository.fetchLatest()
            // Если с сервера пришёл versionCode > 0, считаем, что обновление доступно
            val isAvailable = (latest?.versionCode ?: 0) > 0
            _uiState.value = UpdateUiState(
                isChecking = false,
                isAvailable = isAvailable,
                isMandatory = latest?.isMandatory == true,
                versionName = latest?.versionName,
                releaseNotes = latest?.releaseNotes,
                downloadUrl = latest?.downloadUrl
            )
        }
    }
}
