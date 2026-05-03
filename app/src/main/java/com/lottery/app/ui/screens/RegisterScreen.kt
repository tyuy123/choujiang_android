package com.lottery.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lottery.app.ui.components.AuthButton
import com.lottery.app.ui.components.AuthInputField
import com.lottery.app.ui.components.CaptchaInput
import com.lottery.app.ui.theme.ErrorRed
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleDarker
import com.lottery.app.ui.theme.SuccessGreen
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary
import com.lottery.app.ui.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var captchaCode by remember { mutableStateOf("") }
    
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.clearSuccess()
            onRegisterSuccess()
        }
    }
    
    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            captchaCode = ""
        }
    }
    
    LaunchedEffect(phone) {
        phoneError = viewModel.validatePhone(phone)
    }
    
    LaunchedEffect(password, confirmPassword) {
        passwordError = viewModel.validatePassword(password, confirmPassword)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PurpleDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🎉 注册账户 🎉",
                color = Gold,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "创建账户，立送10000积分！",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Surface(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = PurpleDarker.copy(alpha = 0.95f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuthInputField(
                        label = "用户名",
                        value = username,
                        onValueChange = { username = it },
                        placeholder = "请输入用户名（至少2个字符）"
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "手机号",
                        value = phone,
                        onValueChange = { 
                            if (it.length <= 11 && it.all { char -> char.isDigit() }) {
                                phone = it 
                            }
                        },
                        placeholder = "请输入11位手机号",
                        errorMessage = phoneError,
                        required = true
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "密码",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "请输入密码（至少6位）",
                        isPassword = true
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "确认密码",
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "请再次输入密码",
                        errorMessage = passwordError,
                        isPassword = true
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "邀请码",
                        value = inviteCode,
                        onValueChange = { inviteCode = it },
                        placeholder = "如有邀请码请输入（选填）"
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    CaptchaInput(
                        captchaBitmap = uiState.captchaBitmap,
                        captchaCode = captchaCode,
                        onCaptchaCodeChange = { captchaCode = it },
                        onRefresh = { viewModel.refreshCaptcha() }
                    )
                    
                    if (uiState.error != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.error!!,
                            color = ErrorRed,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ErrorRed.copy(alpha = 0.1f))
                                .padding(12.dp)
                        )
                    }
                    
                    if (uiState.successMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = uiState.successMessage!!,
                            color = SuccessGreen,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SuccessGreen.copy(alpha = 0.1f))
                                .padding(12.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    AuthButton(
                        text = "注 册",
                        onClick = {
                            viewModel.register(
                                username = username,
                                phone = phone,
                                password = password,
                                confirmPassword = confirmPassword,
                                inviteCode = inviteCode,
                                captchaCode = captchaCode
                            )
                        },
                        isLoading = uiState.isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "已有账户？",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        TextButton(onClick = onNavigateToLogin) {
                            Text(
                                text = "立即登录",
                                color = Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Gold.copy(alpha = 0.1f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🎁",
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "注册成功即送 ",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "10000积分",
                            color = Gold,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "！",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
