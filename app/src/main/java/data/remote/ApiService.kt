package data.remote

import model.AuthResponse
import model.LoginRequest
import model.ProfileResponse
import model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import model.CreateLoanRequest
import model.LoanActionRequest
import model.LoanDetailResponse
import model.LoanListResponse
import retrofit2.http.PATCH
import model.CreateReturnRequest
import model.ReturnDetailResponse
import model.ReturnListResponse

interface ApiService {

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

