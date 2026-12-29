package model

import com.google.gson.annotations.SerializedName

data class ReturnVerification(
    val id: String,
    @SerializedName("loan_id", alternate = ["loan_request_id"])
    val loanId: String,
    @SerializedName("equipment_name")
    val equipmentName: String? = null,
    @SerializedName("borrower_name")
    val borrowerName: String? = null,
    @SerializedName("verified_by")
    val verifiedBy: String? = null,
    @SerializedName("return_condition")
    val returnCondition: String,
    @SerializedName("notes", alternate = ["damage_notes"])
    val damageNotes: String? = null,
    @SerializedName("proof_photo_path")
    val proofPhotoPath: String? = null,
    @SerializedName("verified_at")
    val verifiedAt: String? = null
)

data class ReturnListResponse(
    val status: String,
    val total: Int = 0,
    val data: List<ReturnVerification> = emptyList()
)

data class ReturnDetailResponse(
    val status: String,
    val message: String? = null,
    val data: ReturnVerification? = null
)

data class CreateReturnRequest(
    @SerializedName("loan_request_id")
    val loanRequestId: String,
    @SerializedName("actual_return_date")
    val actualReturnDate: String,
    @SerializedName("return_condition")
    val returnCondition: String,
    val notes: String? = null,
    @SerializedName("proof_photo_path")
    val proofPhotoPath: String? = null
)