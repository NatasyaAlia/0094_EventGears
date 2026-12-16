package model

import com.google.gson.annotations.SerializedName

data class User(
    val id: String,
    val email: String,
    @SerializedName("full_name")
    val fullName: String,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name")
    val fullName: String,
    val role: String = "USER",
    @SerializedName("admin_code")
    val adminCode: String? = null
)

data class AuthResponse(
    val status: String,
    val message: String,
    val data: AuthData? = null
)

data class AuthData(
    val user: User,
    val accessToken: String,
    val refreshToken: String
)

data class ProfileResponse(
    val status: String,
    val data: User? = null
)