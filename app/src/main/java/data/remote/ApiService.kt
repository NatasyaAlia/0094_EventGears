package data.remote

import model.AuthResponse
import model.CreateLoanRequest
import model.CreateReturnRequest
import model.EquipmentDetailResponse
import model.EquipmentListResponse
import model.EquipmentRequest
import model.LoanActionRequest
import model.LoanDetailResponse
import model.LoanListResponse
import model.LoginRequest
import model.ProfileResponse
import model.RegisterRequest
import model.ReturnDetailResponse
import model.ReturnListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- AUTH ---
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @GET("api/auth/me")
    suspend fun getProfile(
        @Header("Authorization") bearerToken: String
    ): Response<ProfileResponse>

    // --- EQUIPMENTS ---
    @GET("api/equipments")
    suspend fun getAllEquipments(
        @Header("Authorization") bearerToken: String,
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): Response<EquipmentListResponse>

    @GET("api/equipments/{id}")
    suspend fun getEquipmentById(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<EquipmentDetailResponse>

    @POST("api/equipments")
    suspend fun createEquipment(
        @Header("Authorization") bearerToken: String,
        @Body request: EquipmentRequest
    ): Response<EquipmentDetailResponse>

    @PUT("api/equipments/{id}")
    suspend fun updateEquipment(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body request: EquipmentRequest
    ): Response<EquipmentDetailResponse>

    @DELETE("api/equipments/{id}")
    suspend fun deleteEquipment(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<EquipmentDetailResponse>

    // --- LOANS ---
    @POST("api/loans")
    suspend fun createLoan(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateLoanRequest
    ): Response<LoanDetailResponse>

    @GET("api/loans")
    suspend fun getAllLoans(
        @Header("Authorization") bearerToken: String,
        @Query("status") status: String? = null
    ): Response<LoanListResponse>

    @GET("api/loans/{id}")
    suspend fun getLoanById(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<LoanDetailResponse>

    @PATCH("api/loans/{id}/approve")
    suspend fun approveLoan(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body request: LoanActionRequest = LoanActionRequest()
    ): Response<LoanDetailResponse>

    @PATCH("api/loans/{id}/reject")
    suspend fun rejectLoan(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body request: LoanActionRequest
    ): Response<LoanDetailResponse>

    @PATCH("api/loans/{id}/cancel")
    suspend fun cancelLoan(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<LoanDetailResponse>

    // --- RETURNS ---
    @POST("api/returns")
    suspend fun verifyReturn(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateReturnRequest
    ): Response<ReturnDetailResponse>

    @GET("api/returns")
    suspend fun getAllReturns(
        @Header("Authorization") bearerToken: String
    ): Response<ReturnListResponse>
}