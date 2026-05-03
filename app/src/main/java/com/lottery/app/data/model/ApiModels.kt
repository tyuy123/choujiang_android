package com.lottery.app.data.model

import com.google.gson.annotations.SerializedName
import java.util.Date

data class User(
    val id: Int,
    val username: String,
    val phone: String,
    val diamonds: Int,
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
