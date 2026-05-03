package com.lottery.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.model.LoginRequest
import com.lottery.app.data.repository.AuthRepository
import com.lottery.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val captchaBitmap: Bitmap? = null,
    val captchaId: String = ""
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    
    private val _loginType = MutableStateFlow(LoginType.USERNAME)
    val loginType: StateFlow<LoginType> = _loginType.asStateFlow()
    
    init {
        refreshCaptcha()
    }
    
    fun setLoginType(type: LoginType) {
        _loginType.value = type
    }
    
    fun refreshCaptcha() {
        viewModelScope.launch {
            val result = authRepository.getCaptcha()
            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        captchaBitmap = result.data.bitmap,
                        captchaId = result.data.captchaId
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }
    
    fun login(
        username: String = "",
        phone: String = "",
        password: String,
        captchaCode: String
    ) {
        if (_uiState.value.isLoading) return
        
        val captchaId = _uiState.value.captchaId
        if (captchaId.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请先获取验证码")
            return
        }
        
        if (captchaCode.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请输入验证码")
            return
        }
        
        if (password.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请输入密码")
            return
        }
        
        if (_loginType.value == LoginType.USERNAME && username.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请输入用户名")
            return
        }
        
        if (_loginType.value == LoginType.PHONE && phone.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请输入手机号")
            return
        }
        
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            val request = if (_loginType.value == LoginType.USERNAME) {
                LoginRequest(
                    username = username,
                    password = password,
                    captchaId = captchaId,
                    captchaCode = captchaCode
                )
            } else {
                LoginRequest(
                    phone = phone,
                    password = password,
                    captchaId = captchaId,
                    captchaCode = captchaCode
                )
            }
            
            val result = authRepository.login(request)
            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSuccess = true,
                        error = null
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                        isSuccess = false
                    )
                    refreshCaptcha()
                }
                else -> {}
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }
}

enum class LoginType {
    USERNAME,
    PHONE
}
