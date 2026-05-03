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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lottery.app.ui.components.AuthButton
import com.lottery.app.ui.components.AuthInputField
import com.lottery.app.ui.components.AuthTabButton
import com.lottery.app.ui.components.CaptchaInput
import com.lottery.app.ui.theme.ErrorRed
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleDarker
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary
import com.lottery.app.ui.viewmodel.LoginType
import com.lottery.app.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loginType by viewModel.loginType.collectAsStateWithLifecycle()
    
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var captchaCode by remember { mutableStateOf("") }
    
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
            viewModel.resetSuccess()
        }
    }
    
    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            captchaCode = ""
        }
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
                text = "🎰 幸运大转盘 🎰",
                color = Gold,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "欢迎回来！请登录您的账户",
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
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "登录方式",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AuthTabButton(
                                text = "用户名",
                                isSelected = loginType == LoginType.USERNAME,
                                onClick = { viewModel.setLoginType(LoginType.USERNAME) },
                                modifier = Modifier.weight(1f)
                            )
                            
                            AuthTabButton(
                                text = "手机号",
                                isSelected = loginType == LoginType.PHONE,
                                onClick = { viewModel.setLoginType(LoginType.PHONE) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    if (loginType == LoginType.USERNAME) {
                        AuthInputField(
                            label = "用户名",
                            value = username,
                            onValueChange = { username = it },
                            placeholder = "请输入用户名"
                        )
                    } else {
                        AuthInputField(
                            label = "手机号",
                            value = phone,
                            onValueChange = { 
                                if (it.length <= 11 && it.all { char -> char.isDigit() }) {
                                    phone = it 
                                }
                            },
                            placeholder = "请输入手机号",
                            keyboardType = KeyboardType.Phone
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "密码",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "请输入密码",
                        isPassword = true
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
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    AuthButton(
                        text = "登 录",
                        onClick = {
                            viewModel.login(
                                username = username,
                                phone = phone,
                                password = password,
                                captchaCode = captchaCode
                            )
                        },
                        isLoading = uiState.isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "忘记密码？",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                            TextButton(onClick = onNavigateToForgotPassword) {
                                Text(
                                    text = "重置密码",
                                    color = Gold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "还没有账户？",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                            TextButton(onClick = onNavigateToRegister) {
                                Text(
                                    text = "立即注册",
                                    color = Gold,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Gold.copy(alpha = 0.05f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "测试账户：",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "管理员：admin / admin123",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
