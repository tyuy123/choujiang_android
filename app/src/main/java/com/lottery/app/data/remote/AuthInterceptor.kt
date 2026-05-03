package com.lottery.app.data.remote

import com.lottery.app.data.local.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val userPreferences: UserPreferences
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
        
        val token = runBlocking { 
            userPreferences.tokenFlow.first()
        }
        
        token?.let {
            request.addHeader("Authorization", "Bearer $it")
        }
        
        request.addHeader("Content-Type", "application/json")
        
        return chain.proceed(request.build())
    }
}
