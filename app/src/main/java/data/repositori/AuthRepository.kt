package data.repositori

import data.lokal.SessionManager
import data.remote.ApiService
import model.AuthData
import model.LoginRequest
import model.RegisterRequest
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): Result<AuthData> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                sessionManager.saveSession(
                    token = authData.accessToken,
                    userId = authData.user.id,
                    name = authData.user.fullName,
                    email = authData.user.email,
                    role = authData.user.role
                )
                Result.success(authData)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Login gagal.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
        role: String,
        adminCode: String?
    ): Result<AuthData> {
        return try {
            val request = RegisterRequest(
                email = email.trim(),
                password = password,
                fullName = fullName.trim(),
                role = role,
                adminCode = if (role == "ADMIN") adminCode?.trim() else null
            )
            val response = apiService.register(request)
            if (response.isSuccessful && response.body()?.data != null) {
                val authData = response.body()!!.data!!
                sessionManager.saveSession(
                    token = authData.accessToken,
                    userId = authData.user.id,
                    name = authData.user.fullName,
                    email = authData.user.email,
                    role = authData.user.role
                )
                Result.success(authData)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal.")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun getUserName(): String = sessionManager.getUserName() ?: "Pengguna"

    fun getUserRole(): String = sessionManager.getUserRole() ?: "USER"

    fun logout() {
        sessionManager.clearSession()
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(errorBody).optString("message", fallback)
        } catch (e: Exception) {
            fallback
        }
    }
}