package com.lottery.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lottery.app.R
import com.lottery.app.ui.theme.InputBg
import com.lottery.app.ui.theme.InputBorder
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary

@Composable
fun CaptchaInput(
    captchaBitmap: Bitmap?,
    captchaCode: String,
    onCaptchaCodeChange: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "验证码",
            color = TextPrimary,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = captchaCode,
                onValueChange = onCaptchaCodeChange,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(InputBg)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = TextPrimary,
                    fontSize = 16.sp
                ),
                decorationBox = { innerTextField ->
                    if (captchaCode.isEmpty()) {
                        Text(
                            text = "请输入验证码",
                            color = TextSecondary.copy(alpha = 0.6f),
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            CaptchaImage(
                bitmap = captchaBitmap,
                onRefresh = onRefresh,
                modifier = Modifier
                    .height(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onRefresh() }
            )
        }
    }
}

@Composable
fun CaptchaImage(
    bitmap: Bitmap?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.captcha_refresh_hint),
            modifier = modifier.clickable { onRefresh() }
        )
    } else {
        Row(
            modifier = modifier
                .background(InputBg)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.captcha_refresh_hint),
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}
