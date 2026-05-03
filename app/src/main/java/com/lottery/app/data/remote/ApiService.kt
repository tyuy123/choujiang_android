package com.lottery.app.data.remote

import com.lottery.app.data.model.BatchLotteryRequest
import com.lottery.app.data.model.BatchLotteryResult
import com.lottery.app.data.model.CheckinConfigResponse
import com.lottery.app.data.model.CheckinResponse
import com.lottery.app.data.model.CheckinStatusResponse
import com.lottery.app.data.model.InviterResponse
import com.lottery.app.data.model.LoginRequest
import com.lottery.app.data.model.LotteryRecord
import com.lottery.app.data.model.LotteryResult
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.PaginatedResponse
import com.lottery.app.data.model.Prize
import com.lottery.app.data.model.RegisterRequest
import com.lottery.app.data.model.TokenResponse
import com.lottery.app.data.model.User
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    
    @GET("auth/captcha")
    suspend fun getCaptcha(): Response<ResponseBody>
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<User>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>
    
    @GET("auth/me")
    suspend fun getCurrentUser(): Response<User>
    
    @GET("lottery-types/all")
    suspend fun getAllLotteryTypes(): Response<List<LotteryType>>
    
    @GET("checkin/config")
    suspend fun getCheckinConfig(): Response<CheckinConfigResponse>
    
    @GET("checkin/status")
    suspend fun getCheckinStatus(): Response<CheckinStatusResponse>
    
    @POST("checkin")
    suspend fun doCheckin(): Response<CheckinResponse>
    
    @GET("users/profile")
    suspend fun getUserProfile(): Response<User>
    
    @GET("lottery/history")
    suspend fun getLotteryHistory(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PaginatedResponse<LotteryRecord>>
    
    @GET("invite/inviter")
    suspend fun getInviter(): Response<InviterResponse>
    
    @GET("prizes/")
    suspend fun getPrizes(): Response<List<Prize>>
    
    @POST("lottery/spin")
    suspend fun spinLottery(
        @Query("lottery_type_id") lotteryTypeId: Int? = null
    ): Response<LotteryResult>
    
    @POST("lottery/batch-spin")
    suspend fun batchSpinLottery(
        @Body request: BatchLotteryRequest,
        @Query("lottery_type_id") lotteryTypeId: Int? = null
    ): Response<BatchLotteryResult>
}
