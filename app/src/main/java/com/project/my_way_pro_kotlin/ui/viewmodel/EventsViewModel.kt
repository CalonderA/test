package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.models.Event
import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class EventsUiState(
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val api: SupabaseApi
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()
    
    private var isDataLoaded = false
    
    init {
        // Загружаем данные при создании ViewModel
        loadEvents()
    }
    
    fun loadEvents() {
        // Если данные уже загружены, не загружаем повторно
        if (isDataLoaded && _uiState.value.events.isNotEmpty()) {
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                // Добавляем таймаут 10 секунд
                val response = withTimeout(10000) {
                    api.getEvents(
                        select = "*",
                        order = "created_at.desc"
                    )
                }
                
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = _uiState.value.copy(
                        events = response.body()!!,
                        isLoading = false
                    )
                    isDataLoaded = true
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Не удалось загрузить мероприятия"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = if (e is kotlinx.coroutines.TimeoutCancellationException) {
                        "Превышено время ожидания. Проверьте подключение к интернету"
                    } else {
                        "Ошибка загрузки мероприятий"
                    }
                )
            }
        }
    }
}
