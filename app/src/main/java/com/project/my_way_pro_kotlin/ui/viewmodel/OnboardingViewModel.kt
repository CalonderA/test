package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.repository.OnboardingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository
) : ViewModel() {
    
    private val _showOnboarding = MutableStateFlow(false)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()
    
    init {
        viewModelScope.launch {
            onboardingRepository.hasSeenOnboarding.collect { hasSeen ->
                _showOnboarding.value = !hasSeen
            }
        }
    }
    
    fun completeOnboarding() {
        viewModelScope.launch {
            onboardingRepository.setOnboardingSeen(true)
            _showOnboarding.value = false
        }
    }
}

