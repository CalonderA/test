package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.repository.DiaryEntry
import com.project.my_way_pro_kotlin.data.repository.DiaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class DiaryUiState(
    val entries: List<DiaryEntry> = emptyList(),
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val entryToEdit: DiaryEntry? = null,
    val entryToDelete: DiaryEntry? = null
)

@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val diaryRepository: DiaryRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DiaryUiState())
    val uiState: StateFlow<DiaryUiState> = _uiState.asStateFlow()
    
    init {
        loadEntries()
    }
    
    private fun loadEntries() {
        viewModelScope.launch {
            diaryRepository.entries.collect { entries ->
                _uiState.value = _uiState.value.copy(
                    entries = entries.sortedByDescending { it.date }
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
    
    fun addEntry(content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            val entry = DiaryEntry(
                date = getCurrentDate(),
                content = content.trim()
            )
            diaryRepository.addEntry(entry)
            hideAddDialog()
        }
    }
    
    fun showDeleteConfirmation(entry: DiaryEntry) {
        _uiState.value = _uiState.value.copy(entryToDelete = entry)
    }
    
    fun hideDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(entryToDelete = null)
    }
    
    fun deleteEntry(entry: DiaryEntry) {
        viewModelScope.launch {
            diaryRepository.deleteEntry(entry)
            hideDeleteConfirmation()
        }
    }
    
    fun showEditDialog(entry: DiaryEntry) {
        _uiState.value = _uiState.value.copy(
            showEditDialog = true,
            entryToEdit = entry
        )
    }
    
    fun hideEditDialog() {
        _uiState.value = _uiState.value.copy(
            showEditDialog = false,
            entryToEdit = null
        )
    }
    
    fun updateEntry(oldEntry: DiaryEntry, newContent: String) {
        if (newContent.isBlank()) return
        
        viewModelScope.launch {
            val updatedEntry = oldEntry.copy(content = newContent.trim())
            diaryRepository.updateEntry(oldEntry, updatedEntry)
            hideEditDialog()
        }
    }
    
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}

