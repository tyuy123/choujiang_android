package com.lottery.app.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.gson.Gson
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.ErrorResponse
import com.lottery.app.data.model.LoginRequest
import com.lottery.app.data.model.RegisterRequest
import com.lottery.app.data.model.TokenResponse
import com.lottery.app.data.model.User
import com.lottery.app.data.remote.ApiService
import okhttp3.ResponseBody
import javax.inject.Inject
import javax.inject.Singleton

data class CaptchaResult(
    val captchaId: String,
    val bitmap: Bitmap
)

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val userPreferences: UserPreferences
) {
    
    suspend fun getCaptcha(): Result<CaptchaResult> {
        return try {
            val response = apiService.getCaptcha()
            if (response.isSuccessful) {
                val captchaId = response.headers()["X-Captcha-Id"] ?: ""
                val body = response.body()
                if (body != null) {
                    val bitmap = BitmapFactory.decodeStream(body.byteStream())
                    if (bitmap != null) {
                        Result.Success(CaptchaResult(captchaId, bitmap))
                    } else {
                        Result.Error("验证码加载失败")
                    }
                } else {
                    Result.Error("验证码加载失败")
                }
            } else {
                Result.Error("获取验证码失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun register(request: RegisterRequest): Result<User> {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful) {
                val user = response.body()
                if (user != null) {
                    Result.Success(user)
                } else {
                    Result.Error("注册失败，响应为空")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "注册失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun login(request: LoginRequest): Result<TokenResponse> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful) {
                val tokenResponse = response.body()
                if (tokenResponse != null) {
                    userPreferences.saveToken(tokenResponse.accessToken)
                    userPreferences.saveUser(tokenResponse.user)
                    Result.Success(tokenResponse)
                } else {
                    Result.Error("登录失败，响应为空")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "登录失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getCurrentUser(): Result<User> {
        return try {
            val response = apiService.getCurrentUser()
            if (response.isSuccessful) {
                val user = response.body()
                if (user != null) {
                    userPreferences.saveUser(user)
                    Result.Success(user)
                } else {
                    Result.Error("获取用户信息失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取用户信息失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun logout() {
        userPreferences.clear()
    }
    
    private fun parseError(errorBody: ResponseBody?): String? {
        return try {
            val json = errorBody?.string()
            val errorResponse = Gson().fromJson(json, ErrorResponse::class.java)
            errorResponse.detail
        } catch (e: Exception) {
            null
        }
    }
}
