package com.lottery.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.lottery.app.ui.components.AuthButton
import com.lottery.app.ui.components.AuthInputField
import com.lottery.app.ui.theme.ErrorRed
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleDarker
import com.lottery.app.ui.theme.SuccessGreen
import com.lottery.app.ui.theme.TextSecondary

@Composable
fun ForgotPasswordScreen(
    onNavigateBack: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    
    var isSmsSent by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(0) }
    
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
                text = "🔑 重置密码 🔑",
                color = Gold,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "输入手机号重置您的密码",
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
                        label = "手机号",
                        value = phone,
                        onValueChange = { 
                            if (it.length <= 11 && it.all { char -> char.isDigit() }) {
                                phone = it 
                            }
                        },
                        placeholder = "请输入注册手机号",
                        required = true
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        com.lottery.app.ui.components.AuthInputField(
                            label = "短信验证码",
                            value = smsCode,
                            onValueChange = { 
                                if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                                    smsCode = it 
                                }
                            },
                            placeholder = "请输入6位验证码"
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        AuthButton(
                            text = if (countdown > 0) "$countdown 秒后重试" else "发送验证码",
                            onClick = {
                                if (phone.length == 11) {
                                    isSmsSent = true
                                    countdown = 60
                                }
                            },
                            isLoading = false,
                            modifier = Modifier.height(48.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "新密码",
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        placeholder = "请输入新密码（至少6位）",
                        isPassword = true
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    AuthInputField(
                        label = "确认密码",
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "请再次输入新密码",
                        isPassword = true
                    )
                    
                    if (error != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = error!!,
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
                    
                    if (successMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = successMessage!!,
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
                        text = "重置密码",
                        onClick = {
                            successMessage = "密码重置成功！请使用新密码登录"
                        },
                        isLoading = isLoading
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    TextButton(onClick = onNavigateBack) {
                        Text(
                            text = "← 返回登录",
                            color = Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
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
                            text = "测试提示：",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "万能验证码：111111",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
