package model

import com.google.gson.annotations.SerializedName

enum class RentalStatus {
    PENDING,
    APPROVED,
    REJECTED,
    RETURNED,
    CANCELLED
}

data class RentalRequest(
    val id: String,
    @SerializedName("user_id")
    val userId: String? = null,
    @SerializedName("user_name")
    val userName: String? = null,
    @SerializedName("equipment_id")
    val equipmentId: String,
    @SerializedName("equipment_name")
    val equipmentName: String? = null,
    val quantity: Int,
    @SerializedName("borrow_date")
    val borrowDate: String,
    @SerializedName("return_date")
    val returnDate: String,
    val purpose: String? = null,
    @SerializedName("permit_file_path")
    val permitFilePath: String? = null,
    val status: String = "PENDING",
    @SerializedName("admin_note")
    val adminNote: String? = null,
    @SerializedName("return_notes")
    val returnNotes: String? = null,
    @SerializedName("return_condition")
    val returnCondition: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class LoanListResponse(
    val status: String,
    val total: Int = 0,
    val data: List<RentalRequest> = emptyList()
)

data class LoanDetailResponse(
    val status: String,
    val message: String? = null,
    val data: RentalRequest? = null
)

data class CreateLoanRequest(
    @SerializedName("equipment_id")
    val equipmentId: String,
    val quantity: Int,
    @SerializedName("borrow_date")
    val borrowDate: String,
    @SerializedName("return_date")
    val returnDate: String,
    val purpose: String,
    @SerializedName("permit_file_path")
    val permitFilePath: String? = null
)

data class LoanActionRequest(
    @SerializedName("admin_note")
    val adminNote: String? = null
)