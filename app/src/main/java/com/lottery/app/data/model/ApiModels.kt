package com.lottery.app.data.model

import com.google.gson.annotations.SerializedName
import java.util.Date

data class User(
    val id: Int,
    val username: String,
    val phone: String,
    val diamonds: Int,
    @SerializedName("lottery_count")
    val lotteryCount: Int = 0,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("is_admin")
    val isAdmin: Boolean,
    @SerializedName("is_super_admin")
    val isSuperAdmin: Boolean = false,
    val avatar: String?,
    val nickname: String?,
    val age: Int?,
    val gender: String?,
    val province: String?,
    val city: String?,
    val district: String?,
    val address: String?,
    val bio: String?,
    @SerializedName("invite_code")
    val inviteCode: String?,
    @SerializedName("inviter_id")
    val inviterId: Int?,
    @SerializedName("inviter_modified")
    val inviterModified: Boolean,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class TokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    val user: User
)

data class LoginRequest(
    val username: String? = null,
    val phone: String? = null,
    val password: String,
    @SerializedName("captcha_id")
    val captchaId: String,
    @SerializedName("captcha_code")
    val captchaCode: String
)

data class RegisterRequest(
    val username: String,
    val phone: String,
    val password: String,
    @SerializedName("captcha_id")
    val captchaId: String,
    @SerializedName("captcha_code")
    val captchaCode: String,
    @SerializedName("invite_code")
    val inviteCode: String? = null
)

data class ErrorResponse(
    val detail: String? = null
)

data class LotteryType(
    val id: Int,
    val name: String,
    @SerializedName("type_code")
    val typeCode: String,
    val description: String?,
    @SerializedName("cover_image")
    val coverImage: String?,
    @SerializedName("cost_per_spin")
    val costPerSpin: Int,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("sort_order")
    val sortOrder: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class CheckinStatusData(
    @SerializedName("has_checked_in_today")
    val hasCheckedInToday: Boolean,
    @SerializedName("checkin_date")
    val checkinDate: String,
    @SerializedName("diamonds_reward")
    val diamondsReward: Int,
    @SerializedName("lottery_count_reward")
    val lotteryCountReward: Int,
    @SerializedName("current_lottery_count")
    val currentLotteryCount: Int
)

data class CheckinStatusResponse(
    val success: Boolean,
    val data: CheckinStatusData?
)

data class CheckinData(
    @SerializedName("checkin_id")
    val checkinId: Int,
    @SerializedName("checkin_date")
    val checkinDate: String,
    @SerializedName("diamonds_reward")
    val diamondsReward: Int,
    @SerializedName("lottery_count_reward")
    val lotteryCountReward: Int,
    @SerializedName("new_diamonds_balance")
    val newDiamondsBalance: Int,
    @SerializedName("new_lottery_count")
    val newLotteryCount: Int
)

data class CheckinResponse(
    val success: Boolean,
    val message: String,
    val data: CheckinData?
)

data class CheckinConfigData(
    @SerializedName("diamonds_reward")
    val diamondsReward: Int,
    @SerializedName("lottery_count_reward")
    val lotteryCountReward: Int
)

data class CheckinConfigResponse(
    val success: Boolean,
    val data: CheckinConfigData?
)

data class LotteryRecord(
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("lottery_type_id")
    val lotteryTypeId: Int?,
    @SerializedName("lottery_type_name")
    val lotteryTypeName: String?,
    @SerializedName("prize_id")
    val prizeId: Int?,
    @SerializedName("prize_name")
    val prizeName: String,
    @SerializedName("prize_emoji")
    val prizeEmoji: String?,
    @SerializedName("diamonds_spent")
    val diamondsSpent: Int,
    @SerializedName("diamonds_earned")
    val diamondsEarned: Int,
    @SerializedName("created_at")
    val createdAt: String
)

data class PaginatedResponse<T>(
    val total: Int,
    val page: Int,
    @SerializedName("page_size")
    val pageSize: Int,
    val data: List<T>
)

data class InviterInfo(
    val id: Int,
    val username: String
)

data class InviterResponse(
    val success: Boolean,
    val data: InviterInfo?
)

data class ApiSimpleResponse(
    val success: Boolean,
    val message: String? = null
)

data class Prize(
    val id: Int,
    val name: String,
    val emoji: String,
    val description: String?,
    val probability: Int,
    val quantity: Int,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("sort_order")
    val sortOrder: Int,
    val value: Int,
    @SerializedName("prize_type")
    val prizeType: String,
    @SerializedName("original_quantity")
    val originalQuantity: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class LotteryResult(
    val success: Boolean,
    val message: String,
    @SerializedName("prize_name")
    val prizeName: String?,
    @SerializedName("prize_emoji")
    val prizeEmoji: String?,
    @SerializedName("prize_id")
    val prizeId: Int?,
    @SerializedName("diamonds_spent")
    val diamondsSpent: Int,
    @SerializedName("diamonds_earned")
    val diamondsEarned: Int,
    @SerializedName("remaining_diamonds")
    val remainingDiamonds: Int,
    @SerializedName("remaining_lottery_count")
    val remainingLotteryCount: Int,
    @SerializedName("used_lottery_count")
    val usedLotteryCount: Boolean,
    @SerializedName("is_jackpot")
    val isJackpot: Boolean
)

data class BatchLotteryPrize(
    val index: Int,
    @SerializedName("prize_name")
    val prizeName: String,
    @SerializedName("prize_emoji")
    val prizeEmoji: String,
    @SerializedName("prize_id")
    val prizeId: Int,
    @SerializedName("diamonds_earned")
    val diamondsEarned: Int,
    @SerializedName("is_jackpot")
    val isJackpot: Boolean
)

data class BatchLotteryResult(
    val success: Boolean,
    val message: String,
    val count: Int,
    @SerializedName("total_diamonds_spent")
    val totalDiamondsSpent: Int,
    @SerializedName("total_diamonds_earned")
    val totalDiamondsEarned: Int,
    @SerializedName("remaining_diamonds")
    val remainingDiamonds: Int,
    @SerializedName("remaining_lottery_count")
    val remainingLotteryCount: Int,
    @SerializedName("used_lottery_count")
    val usedLotteryCount: Int,
    val prizes: List<BatchLotteryPrize>,
    @SerializedName("jackpot_prizes")
    val jackpotPrizes: List<BatchLotteryPrize>
)

data class BatchLotteryRequest(
    val count: Int
)
