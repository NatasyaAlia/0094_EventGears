package data.repositori

import data.lokal.SessionManager
import data.remote.ApiService
import model.CreateReturnRequest
import model.ReturnVerification
import org.json.JSONObject

class ReturnRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private fun getBearerToken(): String {
        val token = sessionManager.getToken() ?: ""
        return "Bearer $token"
    }

    suspend fun getAllReturns(): Result<List<ReturnVerification>> {
        return try {
            val response = apiService.getAllReturns(getBearerToken())
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat riwayat pengembalian.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun verifyReturn(request: CreateReturnRequest): Result<ReturnVerification> {
        return try {
            val response = apiService.verifyReturn(getBearerToken(), request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memverifikasi pengembalian.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    private fun parseError(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(errorBody).optString("message", fallback)
        } catch (e: Exception) {
            fallback
        }
    }
}