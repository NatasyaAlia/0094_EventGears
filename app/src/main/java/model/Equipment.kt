package model

import com.google.gson.annotations.SerializedName

data class Equipment(
    val id: String,
    val name: String,
    val category: String,
    val description: String? = null,
    @SerializedName("total_stock")
    val totalStock: Int,
    @SerializedName("available_stock")
    val availableStock: Int,
    val condition: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class EquipmentListResponse(
    val status: String,
    val total: Int = 0,
    val data: List<Equipment> = emptyList()
)

data class EquipmentDetailResponse(
    val status: String,
    val message: String? = null,
    val data: Equipment? = null
)

data class EquipmentRequest(
    val name: String,
    val category: String,
    val description: String? = null,
    @SerializedName("total_stock")
    val totalStock: Int,
    @SerializedName("available_stock")
    val availableStock: Int? = null,
    val condition: String
)

data class BasicMessageResponse(
    val status: String,
    val message: String
)