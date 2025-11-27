package com.project.my_way_pro_kotlin.data.repository

import com.project.my_way_pro_kotlin.data.api.SupabaseApi
import com.project.my_way_pro_kotlin.data.api.models.*
import com.project.my_way_pro_kotlin.data.local.prefs.AuthPreferences
import com.project.my_way_pro_kotlin.di.NetworkModule
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: SupabaseApi,
    private val authPreferences: AuthPreferences
) {
    
    suspend fun signIn(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.signIn(
                request = SignInRequest(email, password)
            )
            
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                
                if (authResponse.error != null) {
                    Result.failure(Exception(authResponse.errorDescription ?: authResponse.error))
                } else if (authResponse.accessToken != null && authResponse.accessToken.isNotEmpty()) {
                    authResponse.accessToken.let { token ->
                        authResponse.refreshToken?.let { refresh ->
                            authPreferences.saveTokens(token, refresh)
                        } ?: run {
                            authPreferences.saveTokens(token, "")
                        }
                    }
                    authResponse.user?.id?.let { userId ->
                        authPreferences.saveUserId(userId)
                    }
                    Result.success(authResponse)
                } else {
                    Result.failure(Exception("Неверный email или пароль"))
                }
            } else {
                val errorMessage = parseError(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка соединения: ${e.message}"))
        }
    }
    
    private fun parseError(response: retrofit2.Response<*>): String {
        return try {
            val errorBody = response.errorBody()
            if (errorBody != null) {
                val errorString = errorBody.string()
                if (errorString.isNotEmpty()) {
                    try {
                        val gson = com.google.gson.Gson()
                        val errorResponse = gson.fromJson(errorString, ErrorResponse::class.java)
                        errorResponse.getErrorMessage()
                    } catch (e: Exception) {
                        errorString
                    }
                } else {
                    getDefaultErrorMessage(response.code())
                }
            } else {
                getDefaultErrorMessage(response.code())
            }
        } catch (e: Exception) {
            getDefaultErrorMessage(response.code())
        }
    }
    
    private fun getDefaultErrorMessage(code: Int): String {
        return when (code) {
            400 -> "Неверные данные"
            401 -> "Неверный email или пароль"
            404 -> "Пользователь не найден"
            409 -> "Пользователь уже существует"
            422 -> "Ошибка валидации данных"
            429 -> "Слишком много запросов. Подождите немного."
            500 -> "Ошибка сервера"
            else -> "Ошибка (код: $code)"
        }
    }
    
    suspend fun signUp(email: String, password: String): Result<AuthResponse> {
        return try {
            val response = api.signUp(
                request = SignUpRequest(email, password)
            )
            
            if (response.isSuccessful || response.code() == 200 || response.code() == 201) {
                val authResponse = response.body()
                
                if (authResponse?.error != null) {
                    Result.failure(Exception(authResponse.errorDescription ?: authResponse.error))
                } else {
                    Result.success(authResponse ?: AuthResponse())
                }
            } else {
                val errorMessage = parseError(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun sendOtp(email: String, password: String? = null): Result<Unit> {
        return try {
            val otpRequest = if (password != null) {
                OtpRequest(email, "email", OtpRequest.OtpData(password))
            } else {
                OtpRequest(email, "email")
            }
            
                    val response = api.sendOtp(
                        request = otpRequest
                    )
            
            if (response.isSuccessful || response.code() == 200) {
                Result.success(Unit)
            } else {
                val errorMessage = parseError(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun verifyOtp(email: String, token: String): Result<AuthResponse> {
        return try {
                    val response = api.verifyOtp(
                        request = VerifyOtpRequest(email, token)
                    )
            
            if (response.isSuccessful && response.body() != null) {
                val authResponse = response.body()!!
                
                if (authResponse.accessToken != null) {
                    authResponse.accessToken?.let { token ->
                        authResponse.refreshToken?.let { refresh ->
                            authPreferences.saveTokens(token, refresh)
                        }
                    }
                    authResponse.user?.id?.let { userId ->
                        authPreferences.saveUserId(userId)
                    }
                    Result.success(authResponse)
                } else {
                    Result.failure(Exception("Неверный код"))
                }
            } else {
                val errorMessage = parseError(response)
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return authPreferences.isLoggedIn()
    }
    
    suspend fun getAccessToken(): String? {
        return authPreferences.getAccessToken()
    }
    
    suspend fun getUserId(): String? {
        return authPreferences.getUserId()
    }
    
    suspend fun logout() {
        authPreferences.clearTokens()
    }
    
    suspend fun getUserProfile(userId: String): retrofit2.Response<List<com.project.my_way_pro_kotlin.data.api.models.UserProfile>> {
        return api.getUserProfile(
            eqFilter = "eq.$userId",
            select = "*"
        )
    }
}

