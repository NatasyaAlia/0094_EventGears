package data.repositori

import data.lokal.SessionManager
import data.remote.ApiService
import model.CreateLoanRequest
import model.LoanActionRequest
import model.RentalRequest
import org.json.JSONObject

class LoanRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private fun getBearerToken(): String {
        val token = sessionManager.getToken() ?: ""
        return "Bearer $token"
    }

    suspend fun getAllLoans(status: String? = null): Result<List<RentalRequest>> {
        return try {
            val response = apiService.getAllLoans(
                bearerToken = getBearerToken(),
                status = status?.takeIf { it.isNotBlank() && it != "Semua" }
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat peminjaman.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun getLoanById(id: String): Result<RentalRequest> {
        return try {
            val response = apiService.getLoanById(getBearerToken(), id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Data peminjaman tidak ditemukan.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createLoan(request: CreateLoanRequest): Result<RentalRequest> {
        return try {
            val response = apiService.createLoan(getBearerToken(), request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mengajukan peminjaman.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun approveLoan(id: String, note: String? = null): Result<RentalRequest> {
        return try {
            val response = apiService.approveLoan(getBearerToken(), id, LoanActionRequest(note))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menyetujui peminjaman.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun rejectLoan(id: String, note: String): Result<RentalRequest> {
        return try {
            val response = apiService.rejectLoan(getBearerToken(), id, LoanActionRequest(note))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menolak peminjaman.")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun cancelLoan(id: String): Result<RentalRequest> {
        return try {
            val response = apiService.cancelLoan(getBearerToken(), id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal membatalkan peminjaman.")))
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