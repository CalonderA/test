package com.project.my_way_pro_kotlin.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.api.models.Story
import com.project.my_way_pro_kotlin.data.repository.StoriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StoriesUiState(
    val isLoading: Boolean = false,
    val stories: List<Story> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val repository: StoriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoriesUiState(isLoading = true))
    val uiState: StateFlow<StoriesUiState> = _uiState

    private var isDataLoaded = false
    private val tag = "StoriesViewModel"

    fun loadStories(forceRefresh: Boolean = false) {
        if (isDataLoaded && !forceRefresh) {
            Log.d(tag, "Stories already loaded, skip reload (forceRefresh=false)")
            return
        }

        viewModelScope.launch {
            Log.d(tag, "Loading stories (forceRefresh=$forceRefresh)...")
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.getStories()
            if (result.isSuccess) {
                val apiStories = result.getOrNull().orEmpty()
                Log.d(tag, "Stories loaded in ViewModel, count=${apiStories.size}")

                // Если Supabase вернул 0 сторис, всё равно показываем красивые демо-сторисы,
                // чтобы в приложении всегда что-то было видно.
                val finalStories = if (apiStories.isNotEmpty()) {
                    apiStories
                } else {
                    Log.w(tag, "Supabase returned 0 stories, using demoStories() fallback")
                    demoStories()
                }

                _uiState.value = StoriesUiState(
                    isLoading = false,
                    stories = finalStories
                )
                isDataLoaded = true
            } else {
                val error = result.exceptionOrNull()

                // Отмену корутины (JobCancellationException) не считаем ошибкой для пользователя
                if (error is CancellationException) {
                    Log.d(tag, "Stories loading was cancelled (likely screen/navigation change)")
                    return@launch
                }

                Log.e(tag, "Failed to load stories in ViewModel", error)
                _uiState.value = StoriesUiState(
                    isLoading = false,
                    stories = demoStories(),
                    errorMessage = error?.message ?: "Unknown error"
                )
                isDataLoaded = true
            }
        }
    }

    /**
     * Локальные демо-сторисы, если Supabase вернул пустой список или ошибка.
     */
    private fun demoStories(): List<Story> = listOf(
        Story(
            id = "local-1",
            title = "Первый шаг",
            text = "Каждый большой путь начинается с одного маленького действия.",
            thumbnailUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg",
            imageUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg"
        ),
        Story(
            id = "local-2",
            title = "Фокус на себе",
            text = "Сегодня сделай что-то, что приблизит тебя к цели.",
            thumbnailUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg",
            imageUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg"
        ),
        Story(
            id = "local-3",
            title = "Сила привычек",
            text = "Маленькие привычки каждый день создают большие результаты.",
            thumbnailUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg",
            imageUrl = "https://zokgevchulkwukefxtdv.supabase.co/storage/v1/object/public/app-updates/5276475251829182203_121.jpg"
        )
    )
}