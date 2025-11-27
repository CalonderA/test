package com.project.my_way_pro_kotlin.data.api.models

import com.google.gson.annotations.SerializedName

data class SignInRequest(
    val email: String,
    val password: String
)

data class SignUpRequest(
    val email: String,
    val password: String
)

data class OtpRequest(
    val email: String,
    val type: String = "email",
    @SerializedName("data")
    val data: OtpData? = null
) {
    data class OtpData(
        val password: String? = null
    )
}

data class VerifyOtpRequest(
    val email: String,
    val token: String,
    val type: String = "email"
)

data class AuthResponse(
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("access_token")
    val accessToken: String? = null,
    
    @SerializedName("token_type")
    val tokenType: String? = null,
    
    @SerializedName("expires_in")
    val expiresIn: Long? = null,
    
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    
    val user: User? = null,
    val message: String? = null,
    
    @SerializedName("error_description")
    val errorDescription: String? = null
) {
    data class User(
        val id: String? = null,
        val email: String? = null
    )
}

data class ErrorResponse(
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("error_description")
    val errorDescription: String? = null,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("msg")
    val msg: String? = null
) {
    fun getErrorMessage(): String {
        return errorDescription ?: message ?: msg ?: error ?: "Неизвестная ошибка"
    }
}

