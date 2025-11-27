package com.project.my_way_pro_kotlin.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.my_way_pro_kotlin.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoginMode: Boolean = true
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        viewModelScope.launch {
            val isLoggedIn = authRepository.isLoggedIn()
            _uiState.value = _uiState.value.copy(isLoggedIn = isLoggedIn)
        }
    }
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email, errorMessage = null)
    }
    
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }
    
    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, errorMessage = null)
    }
    
    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            isLoginMode = !_uiState.value.isLoginMode,
            errorMessage = null,
            password = "",
            confirmPassword = ""
        )
    }
    
    fun signIn(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Заполните все поля")
            return
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()) {
            _uiState.value = state.copy(errorMessage = "Неверный формат email")
            return
        }
        
        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            try {
                val result = authRepository.signIn(state.email.trim(), state.password)
                
                result.onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                    onSuccess()
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Ошибка входа"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка соединения: ${e.message}"
                )
            }
        }
    }
    
    fun signUp(onOtpNeeded: (String, String) -> Unit) {
        val state = _uiState.value
        if (state.email.isBlank() || state.password.isBlank() || state.confirmPassword.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Заполните все поля")
            return
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches()) {
            _uiState.value = state.copy(errorMessage = "Неверный формат email")
            return
        }
        
        if (state.password != state.confirmPassword) {
            _uiState.value = state.copy(errorMessage = "Пароли не совпадают")
            return
        }
        
        if (state.password.length < 6) {
            _uiState.value = state.copy(errorMessage = "Пароль должен содержать минимум 6 символов")
            return
        }
        
        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            try {
                // Сначала пытаемся зарегистрироваться
                val signUpResult = authRepository.signUp(state.email.trim(), state.password)
                
                signUpResult.onSuccess {
                    // Если успешно, отправляем OTP
                    val otpResult = authRepository.sendOtp(state.email.trim(), state.password)
                    
                    otpResult.onSuccess {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        onOtpNeeded(state.email.trim(), state.password)
                    }.onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Ошибка отправки кода"
                        )
                    }
                }.onFailure { exception ->
                    val errorMsg = exception.message ?: ""
                    // Проверяем, не существует ли уже пользователь
                    if (errorMsg.contains("already registered") || 
                        errorMsg.contains("already exists") ||
                        errorMsg.contains("already been registered") ||
                        errorMsg.contains("User already registered")) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Пользователь с таким email уже зарегистрирован"
                        )
                    } else {
                        // Если другая ошибка, пытаемся отправить OTP (может пользователь уже создан)
                        val otpResult = authRepository.sendOtp(state.email.trim(), state.password)
                        
                        otpResult.onSuccess {
                            _uiState.value = _uiState.value.copy(isLoading = false)
                            onOtpNeeded(state.email.trim(), state.password)
                        }.onFailure { otpException ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = errorMsg.ifEmpty { otpException.message ?: "Ошибка регистрации" }
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка соединения: ${e.message}"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

