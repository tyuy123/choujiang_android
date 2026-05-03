package com.lottery.app.data.remote

import com.lottery.app.data.model.LoginRequest
import com.lottery.app.data.model.RegisterRequest
import com.lottery.app.data.model.TokenResponse
import com.lottery.app.data.model.User
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    
    @GET("auth/captcha")
    suspend fun getCaptcha(): Response<ResponseBody>
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<User>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>
    
    @GET("auth/me")
    suspend fun getCurrentUser(): Response<User>
}
