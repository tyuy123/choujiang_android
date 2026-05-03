package com.lottery.app.ui.screens

import android.graphics.Path
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lottery.app.data.model.BatchLotteryPrize
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.Prize
import com.lottery.app.ui.theme.ErrorRed
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.GoldDark
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleDarker
import com.lottery.app.ui.theme.PurpleLight
import com.lottery.app.ui.theme.SuccessGreen
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary
import com.lottery.app.ui.viewmodel.LotteryWheelUiState
import com.lottery.app.ui.viewmodel.LotteryWheelViewModel
import com.lottery.app.ui.viewmodel.SpinResult
import kotlin.math.cos
import kotlin.math.sin

val WheelColors = listOf(
    Color(0xFFFF6B6B),
    Color(0xFFFFD700),
    Color(0xFF4ECDC4),
    Color(0xFFA855F7),
    Color(0xFF22C55E),
    Color(0xFFF97316),
    Color(0xFFEC4899),
    Color(0xFF06B6D4),
    Color(0xFFFF6B6B),
    Color(0xFFFFD700),
    Color(0xFF4ECDC4),
    Color(0xFFA855F7)
)

val JACKPOT_PRIZES = listOf("苹果手机", "华为手机", "苹果笔记本电脑", "1000元现金")

fun isJackpotPrize(prizeName: String?): Boolean {
    return prizeName in JACKPOT_PRIZES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LotteryWheelScreen(
    lotteryType: LotteryType? = null,
    onNavigateBack: () -> Unit,
    viewModel: LotteryWheelViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spinResult by viewModel.spinResult.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val isSpinning by viewModel.isSpinning.collectAsStateWithLifecycle()
    val rotation by viewModel.rotation.collectAsStateWithLifecycle()
    
    var showSingleResult by remember { mutableStateOf(false) }
    var showBatchResult by remember { mutableStateOf(false) }
    var singleResultPrize by remember { mutableStateOf<Prize?>(null) }
    var singleResultData by remember { mutableStateOf<com.lottery.app.data.model.LotteryResult?>(null) }
    var batchResultData by remember { mutableStateOf<com.lottery.app.data.model.BatchLotteryResult?>(null) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    LaunchedEffect(lotteryType) {
        viewModel.setLotteryType(lotteryType)
        viewModel.loadData()
    }
    
    LaunchedEffect(spinResult) {
        when (val result = spinResult) {
            is SpinResult.SingleSpin -> {
                val successState = uiState as? LotteryWheelUiState.Success
                val prizes = successState?.prizes ?: emptyList()
                singleResultPrize = prizes.getOrNull(result.prizeIndex)
                singleResultData = result.result
                showSingleResult = true
                viewModel.resetSpinResult()
            }
            is SpinResult.BatchSpin -> {
                batchResultData = result.result
                showBatchResult = true
                viewModel.resetSpinResult()
            }
            is SpinResult.Error -> {
                errorMessage = result.message
                showError = true
                viewModel.resetSpinResult()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = lotteryType?.name ?: "幸运大转盘",
                        color = Gold,
                        fontSize = 18.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = Gold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PurpleDark
                ),
                actions = {
                    if (user != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            if (user?.lotteryCount ?: 0 > 0) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SuccessGreen.copy(alpha = 0.3f),
                                    contentColor = SuccessGreen
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🎁",
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${user?.lotteryCount ?: 0} 免费",
                                            fontSize = 11.sp,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF667EEA).copy(alpha = 0.3f),
                                contentColor = Gold
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = (user?.diamonds ?: 0).toString(),
                                        fontSize = 11.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },
        containerColor = PurpleDark
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PurpleDark)
        ) {
            when (val state = uiState) {
                is LotteryWheelUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Gold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "加载中...", color = TextSecondary)
                        }
                    }
                }
                
                is LotteryWheelUiState.Success -> {
                    WheelContent(
                        prizes = state.prizes,
                        lotteryType = state.lotteryType,
                        isSpinning = isSpinning,
                        rotation = rotation,
                        userDiamonds = user?.diamonds ?: 0,
                        userLotteryCount = user?.lotteryCount ?: 0,
                        onSpin = { count -> viewModel.startSpin(count) }
                    )
                }
                
                is LotteryWheelUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "加载失败",
                                color = TextSecondary,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadData() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold,
                                    contentColor = PurpleDark
                                )
                            ) {
                                Text("重试")
                            }
                        }
                    }
                }
            }
        }
    }
    
    if (showSingleResult && singleResultPrize != null && singleResultData != null) {
        SingleResultModal(
            prize = singleResultPrize!!,
            diamondsEarned = singleResultData!!.diamondsEarned,
            isJackpot = singleResultData!!.isJackpot,
            onDismiss = {
                showSingleResult = false
                singleResultPrize = null
                singleResultData = null
                viewModel.refreshUserInfo()
            }
        )
    }
    
    if (showBatchResult && batchResultData != null) {
        BatchResultModal(
            result = batchResultData!!,
            onDismiss = {
                showBatchResult = false
                batchResultData = null
                viewModel.refreshUserInfo()
            }
        )
    }
}

@Composable
fun WheelContent(
    prizes: List<Prize>,
    lotteryType: LotteryType?,
    isSpinning: Boolean,
    rotation: Float,
    userDiamonds: Int,
    userLotteryCount: Int,
    onSpin: (Int) -> Unit
) {
    val spinCost = lotteryType?.costPerSpin ?: 1000
    var activeLightIndex by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(200)
            activeLightIndex = (activeLightIndex + 1) % 24
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "点击抽奖，赢取豪华大礼！每次消耗 ${spinCost} 钻石",
            color = TextPrimary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        
        if (!lotteryType?.description.isNullOrEmpty()) {
            Text(
                text = lotteryType?.description ?: "",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Box(
            modifier = Modifier.size(300.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .offset(y = (-5).dp)
                    .zIndex(2f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(40.dp, 50.dp)) {
                    val path = android.graphics.Path().apply {
                        moveTo(size.width / 2, size.height)
                        lineTo(size.width, size.height * 0.6f)
                        quadTo(size.width, size.height * 0.3f, size.width * 0.8f, size.height * 0.15f)
                        lineTo(size.width / 2, 0f)
                        lineTo(size.width * 0.2f, size.height * 0.15f)
                        quadTo(0f, size.height * 0.3f, 0f, size.height * 0.6f)
                        close()
                    }
                    
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            shader = android.graphics.LinearGradient(
                                0f, 0f, size.width, size.height,
                                intArrayOf(Gold.toArgb(), GoldDark.toArgb()),
                                null,
                                android.graphics.Shader.TileMode.CLAMP
                            )
                        }
                        canvas.nativeCanvas.drawPath(path, paint)
                        
                        paint.apply {
                            shader = null
                            color = android.graphics.Color.WHITE
                            alpha = 80
                        }
                        canvas.nativeCanvas.drawCircle(size.width / 2, size.height * 0.55f, 10f, paint)
                    }
                }
            }
            
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Gold, GoldDark, Gold)
                            )
                        )
                )
                
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .clip(CircleShape)
                        .background(PurpleDarker)
                ) {
                    val wheelSize = 260.dp
                    val wheelSizePx = wheelSize.toPx()
                    val centerX = wheelSizePx / 2
                    val centerY = wheelSizePx / 2
                    val radius = wheelSizePx / 2 - 10f
                    val innerRadius = 50f
                    
                    val animatedRotation by animateFloatAsState(
                        targetValue = rotation,
                        animationSpec = if (isSpinning) {
                            tween(durationMillis = 4200, easing = LinearEasing)
                        } else {
                            tween(durationMillis = 0)
                        },
                        label = "wheelRotation"
                    )
                    
                    Canvas(
                        modifier = Modifier
                            .size(wheelSize)
                            .rotate(animatedRotation)
                    ) {
                        val segmentAngle = 360f / prizes.size
                        
                        prizes.forEachIndexed { index, prize ->
                            val startAngle = index * segmentAngle - 90f
                            val color = WheelColors[index % WheelColors.size]
                            
                            val path = android.graphics.Path().apply {
                                moveTo(centerX, centerY)
                                
                                val startRad = Math.toRadians(startAngle.toDouble())
                                val endRad = Math.toRadians((startAngle + segmentAngle).toDouble())
                                
                                val x1 = centerX + innerRadius * cos(startRad).toFloat()
                                val y1 = centerY + innerRadius * sin(startRad).toFloat()
                                val x2 = centerX + radius * cos(startRad).toFloat()
                                val y2 = centerY + radius * sin(startRad).toFloat()
                                val x3 = centerX + radius * cos(endRad).toFloat()
                                val y3 = centerY + radius * sin(endRad).toFloat()
                                val x4 = centerX + innerRadius * cos(endRad).toFloat()
                                val y4 = centerY + innerRadius * sin(endRad).toFloat()
                                
                                moveTo(x1, y1)
                                lineTo(x2, y2)
                                arcTo(
                                    android.graphics.RectF(
                                        centerX - radius,
                                        centerY - radius,
                                        centerX + radius,
                                        centerY + radius
                                    ),
                                    startAngle,
                                    segmentAngle,
                                    false
                                )
                                lineTo(x4, y4)
                                arcTo(
                                    android.graphics.RectF(
                                        centerX - innerRadius,
                                        centerY - innerRadius,
                                        centerX + innerRadius,
                                        centerY + innerRadius
                                    ),
                                    startAngle + segmentAngle,
                                    -segmentAngle,
                                    false
                                )
                                close()
                            }
                            
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    isAntiAlias = true
                                    color = color.toArgb()
                                }
                                canvas.nativeCanvas.drawPath(path, paint)
                                
                                paint.apply {
                                    color = android.graphics.Color.WHITE
                                    style = android.graphics.Paint.Style.STROKE
                                    strokeWidth = 1f
                                }
                                canvas.nativeCanvas.drawPath(path, paint)
                            }
                            
                            val textAngle = startAngle + segmentAngle / 2
                            val textRad = Math.toRadians(textAngle.toDouble())
                            val textRadius = (innerRadius + radius) / 2
                            
                            val textX = centerX + textRadius * cos(textRad).toFloat()
                            val textY = centerY + textRadius * sin(textRad).toFloat()
                            
                            drawIntoCanvas { canvas ->
                                canvas.nativeCanvas.save()
                                canvas.nativeCanvas.rotate(textAngle + 90, textX, textY)
                                
                                val textPaint = android.graphics.Paint().apply {
                                    isAntiAlias = true
                                    color = android.graphics.Color.WHITE
                                    textSize = 24f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                }
                                
                                canvas.nativeCanvas.drawText(prize.emoji, textX, textY - 10f, textPaint)
                                
                                textPaint.apply {
                                    textSize = 18f
                                }
                                val name = if (prize.name.length > 5) {
                                    prize.name.substring(0, 5) + ".."
                                } else prize.name
                                canvas.nativeCanvas.drawText(name, textX, textY + 15f, textPaint)
                                
                                canvas.nativeCanvas.restore()
                            }
                        }
                        
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Gold, GoldDark)
                            ),
                            radius = 45f,
                            center = Offset(centerX, centerY)
                        )
                        
                        drawCircle(
                            color = ErrorRed,
                            radius = 38f,
                            center = Offset(centerX, centerY)
                        )
                        
                        drawCircle(
                            color = PurpleDarker,
                            radius = 30f,
                            center = Offset(centerX, centerY)
                        )
                        
                        drawIntoCanvas { canvas ->
                            val textPaint = android.graphics.Paint().apply {
                                isAntiAlias = true
                                color = Gold.toArgb()
                                textSize = 28f
                                textAlign = android.graphics.Paint.Align.CENTER
                                typeface = android.graphics.Typeface.DEFAULT_BOLD
                            }
                            canvas.nativeCanvas.drawText("抽奖", centerX, centerY + 10f, textPaint)
                        }
                    }
                }
                
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Gold, GoldDark)
                            )
                        )
                        .clickable(
                            enabled = !isSpinning,
                            onClick = { onSpin(1) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSpinning) "🎲" else "GO",
                        color = PurpleDark,
                        fontSize = 18.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val canSpin1 = (userDiamonds >= spinCost) || (userLotteryCount > 0)
            val canSpin3 = (userDiamonds >= spinCost * 3) || (userLotteryCount >= 3)
            val canSpin10 = (userDiamonds >= spinCost * 10) || (userLotteryCount >= 10)
            
            SpinButton(
                text = "一连抽",
                cost = spinCost,
                enabled = canSpin1 && !isSpinning,
                onClick = { onSpin(1) }
            )
            
            SpinButton(
                text = "三连抽",
                cost = spinCost * 3,
                enabled = canSpin3 && !isSpinning,
                onClick = { onSpin(3) }
            )
            
            SpinButton(
                text = "十连抽",
                cost = spinCost * 10,
                enabled = canSpin10 && !isSpinning,
                isPopular = true,
                onClick = { onSpin(10) }
            )
        }
        
        if (prizes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "🎁 奖品一览",
                color = Gold,
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Adaptive(120.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(prizes) { prize ->
                    PrizeItem(prize = prize)
                }
            }
        }
    }
}

@Composable
fun SpinButton(
    text: String,
    cost: Int,
    enabled: Boolean,
    isPopular: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPopular) ErrorRed else Gold,
            contentColor = PurpleDark,
            disabledContainerColor = if (isPopular) ErrorRed.copy(alpha = 0.5f) else Gold.copy(alpha = 0.5f),
            disabledContentColor = PurpleDark.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Text(
                text = "$cost 💎",
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun PrizeItem(
    prize: Prize
) {
    val isJackpot = isJackpotPrize(prize.name)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isJackpot) {
                ErrorRed.copy(alpha = 0.2f)
            } else {
                PurpleLight.copy(alpha = 0.5f)
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = prize.emoji,
                fontSize = 28.sp
            )
            Text(
                text = prize.name,
                color = TextPrimary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            if (isJackpot) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = ErrorRed,
                    contentColor = Color.White,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "大奖",
                        fontSize = 9.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SingleResultModal(
    prize: Prize,
    diamondsEarned: Int,
    isJackpot: Boolean,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PurpleDark
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎉 恭喜获得 🎉",
                    color = Gold,
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = prize.emoji,
                    fontSize = 64.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                
                Text(
                    text = prize.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                
                if (isJackpot) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ErrorRed.copy(alpha = 0.3f),
                        contentColor = ErrorRed
                    ) {
                        Text(
                            text = "✨ 大奖 ✨",
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
                
                if (diamondsEarned > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SuccessGreen.copy(alpha = 0.1f),
                        contentColor = SuccessGreen
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "额外获得",
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$diamondsEarned",
                                color = Gold,
                                fontSize = 18.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "钻石！",
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = PurpleDark
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "太棒了！",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BatchResultModal(
    result: com.lottery.app.data.model.BatchLotteryResult,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = PurpleDark
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎰 ${result.count} 连抽结果",
                    color = Gold,
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = result.message,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(result.prizes) { prize ->
                        BatchPrizeItem(prize = prize)
                    }
                }
                
                if (result.jackpotPrizes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ErrorRed.copy(alpha = 0.2f),
                        contentColor = ErrorRed
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "🎉 大奖：",
                                fontSize = 12.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                            Text(
                                text = result.jackpotPrizes.joinToString("、") { it.prizeName },
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "剩余钻石: ${result.remainingDiamonds}",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    )
                }
                
                if (result.usedLotteryCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "使用了 ${result.usedLotteryCount} 次免费抽奖",
                        color = SuccessGreen,
                        fontSize = 11.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = PurpleDark
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "太棒了！",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BatchPrizeItem(
    prize: BatchLotteryPrize
) {
    val isJackpot = isJackpotPrize(prize.prizeName)
    
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isJackpot) {
                ErrorRed.copy(alpha = 0.3f)
            } else {
                PurpleLight.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = prize.prizeEmoji,
                fontSize = 20.sp
            )
            Text(
                text = prize.prizeName,
                color = TextPrimary,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            if (isJackpot) {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = ErrorRed,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "大奖",
                        fontSize = 7.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}
