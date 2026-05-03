package com.lottery.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.model.RegisterRequest
import com.lottery.app.data.repository.AuthRepository
import com.lottery.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isSuccess: Boolean = false,
    val captchaBitmap: Bitmap? = null,
    val captchaId: String = ""
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()
    
    init {
        refreshCaptcha()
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
    
    fun validatePhone(phone: String): String? {
        if (phone.isEmpty()) {
            return null
        }
        if (!Regex("^1[3-9]\\d{9}\$").matches(phone)) {
            return "请输入有效的手机号"
        }
        return null
    }
    
    fun validatePassword(password: String, confirmPassword: String): String? {
        if (password.isNotEmpty() && confirmPassword.isNotEmpty()) {
            if (password != confirmPassword) {
                return "两次输入的密码不一致"
            }
            if (password.length < 6) {
                return "密码至少需要6位"
            }
        }
        return null
    }
    
    fun register(
        username: String,
        phone: String,
        password: String,
        confirmPassword: String,
        inviteCode: String,
        captchaCode: String
    ) {
        if (_uiState.value.isLoading) return
        
        val captchaId = _uiState.value.captchaId
        if (captchaId.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请先获取验证码")
            return
        }
        
        if (username.length < 2) {
            _uiState.value = _uiState.value.copy(error = "用户名至少需要2个字符")
            return
        }
        
        if (!Regex("^1[3-9]\\d{9}\$").matches(phone)) {
            _uiState.value = _uiState.value.copy(error = "请输入有效的手机号")
            return
        }
        
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(error = "密码至少需要6位")
            return
        }
        
        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(error = "两次输入的密码不一致")
            return
        }
        
        if (captchaCode.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "请输入验证码")
            return
        }
        
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            successMessage = null,
            isSuccess = false
        )
        
        viewModelScope.launch {
            val request = RegisterRequest(
                username = username,
                phone = phone,
                password = password,
                captchaId = captchaId,
                captchaCode = captchaCode,
                inviteCode = if (inviteCode.isNotEmpty()) inviteCode else null
            )
            
            val result = authRepository.register(request)
            when (result) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "注册成功！正在跳转到登录页面...",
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
    
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(
            successMessage = null,
            isSuccess = false
        )
    }
}
