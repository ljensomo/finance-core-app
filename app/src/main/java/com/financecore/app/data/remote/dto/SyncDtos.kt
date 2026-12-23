package com.financecore.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class PingResponseDto(
    val status: String,
    val app: String? = null,
    @SerialName("server_time")
    val serverTime: String,
)

@Serializable
data class LoginRequestDto(
    val email: String? = null,
    @SerialName("user_id")
    val userId: Long? = null,
    val password: String? = null,
    val pin: String? = null,
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("device_name")
    val deviceName: String? = null,
)

@Serializable
data class SyncUserDto(
    val id: Long,
    val name: String,
    val email: String,
    val initials: String? = null,
    @SerialName("profile_photo_url")
    val profilePhotoUrl: String? = null,
    @SerialName("has_pin")
    val hasPin: Boolean = false,
)

@Serializable
data class LoginResponseDto(
    val token: String,
    @SerialName("server_time")
    val serverTime: String,
    val user: SyncUserDto,
)

@Serializable
data class PushRequestDto(
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("idempotency_key")
    val idempotencyKey: String,
    val changes: List<PushChangeDto>,
)

@Serializable
data class PushChangeDto(
    val entity: String,
    val op: String,
    val uuid: String,
    @SerialName("base_version")
    val baseVersion: Long,
    @SerialName("client_updated_at")
    val clientUpdatedAt: String? = null,
    val payload: JsonObject? = null,
)

@Serializable
data class PushAppliedDto(
    val entity: String,
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
)

@Serializable
data class PushConflictDto(
    val entity: String,
    val uuid: String,
    val reason: String,
    @SerialName("server_record")
    val serverRecord: JsonObject,
)

@Serializable
data class PushErrorDto(
    val entity: String,
    val uuid: String,
    val message: String,
)

@Serializable
data class PushResponseDto(
    @SerialName("server_time")
    val serverTime: String,
    val applied: List<PushAppliedDto> = emptyList(),
    val conflicts: List<PushConflictDto> = emptyList(),
    val errors: List<PushErrorDto> = emptyList(),
)

@Serializable
data class PullResponseDto(
    @SerialName("server_time")
    val serverTime: String,
    @SerialName("has_more")
    val hasMore: Boolean = false,
    @SerialName("next_cursor")
    val nextCursor: String? = null,
    val user: SyncUserDto? = null,
    @SerialName("wishlist_categories")
    val wishlistCategories: List<WishlistCategoryWireDto> = emptyList(),
    val changes: PullChangesDto = PullChangesDto(),
)

@Serializable
data class PullChangesDto(
    val categories: List<CategoryWireDto> = emptyList(),
    @SerialName("sub_categories")
    val subCategories: List<SubCategoryWireDto> = emptyList(),
    val budgets: List<BudgetWireDto> = emptyList(),
    @SerialName("budget_items")
    val budgetItems: List<BudgetItemWireDto> = emptyList(),
    @SerialName("wishlist_groups")
    val wishlistGroups: List<WishlistGroupWireDto> = emptyList(),
    val transactions: List<TransactionWireDto> = emptyList(),
    val wishlists: List<WishlistWireDto> = emptyList(),
    @SerialName("wishlist_savings")
    val wishlistSavings: List<WishlistSavingWireDto> = emptyList(),
)

@Serializable
data class WishlistCategoryWireDto(
    val id: Int,
    val name: String,
    val type: Int,
    val icon: String? = null,
    val status: Int = 1,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
)

@Serializable
data class CategoryWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    val type: Int,
    val name: String,
    val color: String? = null,
    val icon: String? = null,
    val description: String? = null,
)

@Serializable
data class SubCategoryWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    @SerialName("category_uuid")
    val categoryUuid: String,
    val name: String,
    val description: String? = null,
)

@Serializable
data class BudgetWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    @SerialName("budget_name")
    val budgetName: String,
    @SerialName("start_date")
    val startDate: String,
    @SerialName("end_date")
    val endDate: String,
    val status: Int = 1,
)

@Serializable
data class BudgetItemWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    @SerialName("budget_uuid")
    val budgetUuid: String,
    @SerialName("category_uuid")
    val categoryUuid: String,
    @SerialName("sub_category_uuid")
    val subCategoryUuid: String? = null,
    @SerialName("item_name")
    val itemName: String,
    val amount: String,
    val description: String? = null,
    val tag: String? = null,
)

@Serializable
data class WishlistGroupWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    val name: String,
    val type: Int? = null,
    @SerialName("target_date")
    val targetDate: String? = null,
    val notes: String? = null,
    @SerialName("is_active")
    val isActive: Boolean = true,
    @SerialName("budget_uuid")
    val budgetUuid: String? = null,
    @SerialName("category_uuid")
    val categoryUuid: String? = null,
    @SerialName("budget_item_uuid")
    val budgetItemUuid: String? = null,
)

@Serializable
data class TransactionWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    val type: Int,
    val amount: String,
    val date: String,
    val description: String? = null,
    @SerialName("category_uuid")
    val categoryUuid: String? = null,
    @SerialName("budget_uuid")
    val budgetUuid: String? = null,
    @SerialName("budget_item_uuid")
    val budgetItemUuid: String? = null,
)

@Serializable
data class WishlistWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    val type: Int,
    val item: String,
    val category: Int,
    @SerialName("wishlist_category_id")
    val wishlistCategoryId: Int? = null,
    val priority: Int,
    val status: Int,
    @SerialName("estimated_cost")
    val estimatedCost: String,
    @SerialName("saved_amount")
    val savedAmount: String = "0.00",
    @SerialName("actual_cost")
    val actualCost: String? = null,
    @SerialName("target_date")
    val targetDate: String? = null,
    @SerialName("end_date")
    val endDate: String? = null,
    @SerialName("completed_at")
    val completedAt: String? = null,
    val notes: String? = null,
    @SerialName("wishlist_group_uuid")
    val wishlistGroupUuid: String? = null,
    @SerialName("expense_uuid")
    val expenseUuid: String? = null,
)

@Serializable
data class WishlistSavingWireDto(
    val uuid: String,
    val version: Long,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("deleted_at")
    val deletedAt: String? = null,
    @SerialName("wishlist_uuid")
    val wishlistUuid: String,
    val amount: String,
    val remarks: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
)
