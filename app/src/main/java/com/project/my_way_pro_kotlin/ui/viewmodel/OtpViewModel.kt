package com.project.my_way_pro_kotlin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OtpUiState(
    val otpCode: String = "",
    val isLoading: Boolean = false,
    val isVerified: Boolean = false,
    val errorMessage: String? = null,
    val email: String = "",
    val password: String = "",
    val canResend: Boolean = true,
    val resendCountdown: Int = 0
)

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OtpUiState())
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()
    
    fun setEmailAndPassword(email: String, password: String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            password = password
        )
    }
    
    fun updateOtpCode(code: String) {
        _uiState.value = _uiState.value.copy(
            otpCode = code,
            errorMessage = null
        )
    }
    
    fun verifyOtp(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.otpCode.length != 6) {
            _uiState.value = state.copy(errorMessage = "Введите 6-значный код")
            return
        }
        
        if (state.email.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Email не найден")
            return
        }
        
        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            try {
                val result = authRepository.verifyOtp(state.email, state.otpCode)
                
                result.onSuccess {
                    _uiState.value = state.copy(isLoading = false, isVerified = true)
                    onSuccess()
                }.onFailure { exception ->
                    _uiState.value = state.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Неверный код подтверждения"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isLoading = false,
                    errorMessage = "Ошибка соединения: ${e.message}"
                )
            }
        }
    }
    
    fun resendOtp() {
        val state = _uiState.value
        if (state.email.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Email не найден")
            return
        }
        
        _uiState.value = state.copy(isLoading = true, errorMessage = null, canResend = false)
        
        viewModelScope.launch {
            try {
                val result = authRepository.sendOtp(state.email, state.password)
                
                result.onSuccess {
                    _uiState.value = state.copy(isLoading = false)
                    startResendCountdown()
                }.onFailure { exception ->
                    _uiState.value = state.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Ошибка отправки кода",
                        canResend = true
                    )
                }
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isLoading = false,
                    errorMessage = "Ошибка соединения: ${e.message}",
                    canResend = true
                )
            }
        }
    }
    
    private fun startResendCountdown() {
        viewModelScope.launch {
            var countdown = 60
            while (countdown > 0) {
                _uiState.value = _uiState.value.copy(resendCountdown = countdown)
                delay(1000)
                countdown--
            }
            _uiState.value = _uiState.value.copy(
                resendCountdown = 0,
                canResend = true
            )
        }
    }
}

