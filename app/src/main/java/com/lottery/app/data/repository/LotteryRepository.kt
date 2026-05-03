package com.lottery.app.data.repository

import com.google.gson.Gson
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.ApiSimpleResponse
import com.lottery.app.data.model.BatchLotteryRequest
import com.lottery.app.data.model.BatchLotteryResult
import com.lottery.app.data.model.CheckinConfigResponse
import com.lottery.app.data.model.CheckinResponse
import com.lottery.app.data.model.CheckinStatusResponse
import com.lottery.app.data.model.ErrorResponse
import com.lottery.app.data.model.InviterInfo
import com.lottery.app.data.model.InviterResponse
import com.lottery.app.data.model.LotteryRecord
import com.lottery.app.data.model.LotteryResult
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.PaginatedResponse
import com.lottery.app.data.model.Prize
import com.lottery.app.data.model.User
import com.lottery.app.data.remote.ApiService
import okhttp3.ResponseBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LotteryRepository @Inject constructor(
    private val apiService: ApiService,
    private val userPreferences: UserPreferences
) {
    
    suspend fun getAllLotteryTypes(): Result<List<LotteryType>> {
        return try {
            val response = apiService.getAllLotteryTypes()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.Success(data)
                } else {
                    Result.Error("获取抽奖类型失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取抽奖类型失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getCheckinConfig(): Result<CheckinConfigResponse> {
        return try {
            val response = apiService.getCheckinConfig()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.Success(data)
                } else {
                    Result.Error("获取签到配置失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取签到配置失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getCheckinStatus(): Result<CheckinStatusResponse> {
        return try {
            val response = apiService.getCheckinStatus()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.Success(data)
                } else {
                    Result.Error("获取签到状态失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取签到状态失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun doCheckin(): Result<CheckinResponse> {
        return try {
            val response = apiService.doCheckin()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    data.data?.let { checkinData ->
                        val currentUser = userPreferences.getUser()
                        if (currentUser != null) {
                            val updatedUser = currentUser.copy(
                                diamonds = checkinData.newDiamondsBalance,
                                lotteryCount = checkinData.newLotteryCount
                            )
                            userPreferences.saveUser(updatedUser)
                        }
                    }
                    Result.Success(data)
                } else {
                    Result.Error("签到失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "签到失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getUserProfile(): Result<User> {
        return try {
            val response = apiService.getUserProfile()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    userPreferences.saveUser(data)
                    Result.Success(data)
                } else {
                    Result.Error("获取用户资料失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取用户资料失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getLotteryHistory(page: Int = 1, pageSize: Int = 20): Result<PaginatedResponse<LotteryRecord>> {
        return try {
            val response = apiService.getLotteryHistory(page, pageSize)
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.Success(data)
                } else {
                    Result.Error("获取抽奖记录失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取抽奖记录失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun getInviter(): Result<InviterInfo?> {
        return try {
            val response = apiService.getInviter()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null && data.success) {
                    Result.Success(data.data)
                } else {
                    Result.Success(null)
                }
            } else {
                Result.Success(null)
            }
        } catch (e: Exception) {
            Result.Success(null)
        }
    }
    
    suspend fun refreshUserInfo(): Result<User> {
        return getUserProfile()
    }
    
    suspend fun getPrizes(): Result<List<Prize>> {
        return try {
            val response = apiService.getPrizes()
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    Result.Success(data)
                } else {
                    Result.Error("获取奖品列表失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "获取奖品列表失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun spinLottery(lotteryTypeId: Int? = null): Result<LotteryResult> {
        return try {
            val response = apiService.spinLottery(lotteryTypeId)
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    val currentUser = userPreferences.getUser()
                    if (currentUser != null) {
                        val updatedUser = currentUser.copy(
                            diamonds = data.remainingDiamonds,
                            lotteryCount = data.remainingLotteryCount
                        )
                        userPreferences.saveUser(updatedUser)
                    }
                    Result.Success(data)
                } else {
                    Result.Error("抽奖失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "抽奖失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
    }
    
    suspend fun batchSpinLottery(count: Int, lotteryTypeId: Int? = null): Result<BatchLotteryResult> {
        return try {
            val request = BatchLotteryRequest(count)
            val response = apiService.batchSpinLottery(request, lotteryTypeId)
            if (response.isSuccessful) {
                val data = response.body()
                if (data != null) {
                    val currentUser = userPreferences.getUser()
                    if (currentUser != null) {
                        val updatedUser = currentUser.copy(
                            diamonds = data.remainingDiamonds,
                            lotteryCount = data.remainingLotteryCount
                        )
                        userPreferences.saveUser(updatedUser)
                    }
                    Result.Success(data)
                } else {
                    Result.Error("批量抽奖失败")
                }
            } else {
                val errorMessage = parseError(response.errorBody())
                Result.Error(errorMessage ?: "批量抽奖失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Result.Error("网络错误: ${e.message}")
        }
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
