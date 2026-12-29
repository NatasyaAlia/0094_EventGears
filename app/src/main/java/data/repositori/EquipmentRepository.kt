package data.repositori

import data.lokal.SessionManager
import data.remote.ApiService
import model.Equipment
import model.EquipmentRequest
import org.json.JSONObject

class EquipmentRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private fun getBearerToken(): String {
        val token = sessionManager.getToken() ?: ""
        return "Bearer $token"
    }

    suspend fun getAllEquipments(
        search: String? = null,
        category: String? = null
    ): Result<List<Equipment>> {
        return try {
            val response = apiService.getAllEquipments(
                bearerToken = getBearerToken(),
                search = search?.takeIf { it.isNotBlank() },
                category = category?.takeIf { it.isNotBlank() && it != "Semua" }
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal memuat daftar alat.")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun getEquipmentById(id: String): Result<Equipment> {
        return try {
            val response = apiService.getEquipmentById(getBearerToken(), id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Alat tidak ditemukan.")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createEquipment(request: EquipmentRequest): Result<Equipment> {
        return try {
            val response = apiService.createEquipment(getBearerToken(), request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal menambahkan alat.")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateEquipment(id: String, request: EquipmentRequest): Result<Equipment> {
        return try {
            val response = apiService.updateEquipment(getBearerToken(), id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui alat.")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteEquipment(id: String): Result<String> {
        return try {
            val response = apiService.deleteEquipment(getBearerToken(), id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()?.message ?: "Alat berhasil dihapus.")
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus alat.")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(errorBody).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }
}