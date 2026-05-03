package com.lottery.app.ui.screens

import androidx.compose.animation.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.lottery.app.ui.viewmodel.GridLotteryUiState
import com.lottery.app.ui.viewmodel.GridLotteryViewModel
import com.lottery.app.ui.viewmodel.GridSpinResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridLotteryScreen(
    lotteryType: LotteryType? = null,
    onNavigateBack: () -> Unit,
    viewModel: GridLotteryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spinResult by viewModel.spinResult.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val isSpinning by viewModel.isSpinning.collectAsStateWithLifecycle()
    val activeCellIndex by viewModel.activeCellIndex.collectAsStateWithLifecycle()
    val lastWonIndex by viewModel.lastWonIndex.collectAsStateWithLifecycle()
    val activeLights by viewModel.activeLights.collectAsStateWithLifecycle()
    
    var showSingleResult by remember { mutableStateOf(false) }
    var showBatchResult by remember { mutableStateOf(false) }
    var singleResultPrize by remember { mutableStateOf<Prize?>(null) }
    var singleResultData by remember { mutableStateOf<com.lottery.app.data.model.LotteryResult?>(null) }
    var batchResultData by remember { mutableStateOf<com.lottery.app.data.model.BatchLotteryResult?>(null) }
    
    LaunchedEffect(lotteryType) {
        viewModel.setLotteryType(lotteryType)
        viewModel.loadData()
    }
    
    LaunchedEffect(spinResult) {
        when (val result = spinResult) {
            is GridSpinResult.SingleSpin -> {
                val successState = uiState as? GridLotteryUiState.Success
                val prizes = successState?.prizes ?: emptyList()
                val prizeIndex = viewModel.getPrizeIndexByCell(result.cellIndex)
                singleResultPrize = if (prizeIndex >= 0 && prizeIndex < prizes.size) {
                    prizes[prizeIndex]
                } else {
                    null
                }
                singleResultData = result.result
                showSingleResult = true
                viewModel.resetSpinResult()
            }
            is GridSpinResult.BatchSpin -> {
                batchResultData = result.result
                showBatchResult = true
                viewModel.resetSpinResult()
            }
            is GridSpinResult.Error -> {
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
                        text = lotteryType?.name ?: "九宫格抽奖",
                        color = Gold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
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
                            if ((user?.lotteryCount ?: 0) > 0) {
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
                                            fontWeight = FontWeight.Medium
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
                                        fontWeight = FontWeight.Medium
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
                is GridLotteryUiState.Loading -> {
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
                
                is GridLotteryUiState.Success -> {
                    GridContent(
                        prizes = state.prizes,
                        lotteryType = state.lotteryType,
                        isSpinning = isSpinning,
                        activeCellIndex = activeCellIndex,
                        lastWonIndex = lastWonIndex,
                        activeLights = activeLights,
                        userDiamonds = user?.diamonds ?: 0,
                        userLotteryCount = user?.lotteryCount ?: 0,
                        onSpin = { count -> viewModel.startSpin(count) },
                        viewModel = viewModel
                    )
                }
                
                is GridLotteryUiState.Error -> {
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
fun GridContent(
    prizes: List<Prize>,
    lotteryType: LotteryType?,
    isSpinning: Boolean,
    activeCellIndex: Int,
    lastWonIndex: Int,
    activeLights: List<Boolean>,
    userDiamonds: Int,
    userLotteryCount: Int,
    onSpin: (Int) -> Unit,
    viewModel: GridLotteryViewModel
) {
    val spinCost = lotteryType?.costPerSpin ?: 1000
    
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
        
        LotteryGrid(
            prizes = prizes,
            activeCellIndex = activeCellIndex,
            lastWonIndex = lastWonIndex,
            activeLights = activeLights,
            isSpinning = isSpinning,
            viewModel = viewModel,
            onSpin = { onSpin(1) }
        )
        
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
                fontWeight = FontWeight.Bold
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
                    PrizeItemGrid(prize = prize, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun LotteryGrid(
    prizes: List<Prize>,
    activeCellIndex: Int,
    lastWonIndex: Int,
    activeLights: List<Boolean>,
    isSpinning: Boolean,
    viewModel: GridLotteryViewModel,
    onSpin: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = PurpleDarker
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Gold, GoldDark, Gold)
                        )
                    )
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val padding = 15.dp.toPx()
                    val innerRect = Rect(
                        padding, padding,
                        size.width - padding, size.height - padding
                    )
                    
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(PurpleDark, PurpleDarker),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        ),
                        cornerRadius = CornerRadius(15.dp.toPx()),
                        topLeft = innerRect.topLeft,
                        size = innerRect.size
                    )
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(25.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 0,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 1,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 2,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                        }
                        
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 3,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                            CenterCell(
                                modifier = Modifier.weight(1f),
                                isSpinning = isSpinning,
                                onClick = onSpin
                            )
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 4,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                        }
                        
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 5,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 6,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                            GridCell(
                                modifier = Modifier.weight(1f),
                                cellIndex = 7,
                                prizes = prizes,
                                activeCellIndex = activeCellIndex,
                                lastWonIndex = lastWonIndex,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GridCell(
    modifier: Modifier = Modifier,
    cellIndex: Int,
    prizes: List<Prize>,
    activeCellIndex: Int,
    lastWonIndex: Int,
    viewModel: GridLotteryViewModel
) {
    val prizeIndex = viewModel.getPrizeIndexByCell(cellIndex)
    val prize = if (prizeIndex >= 0 && prizeIndex < prizes.size) {
        prizes[prizeIndex]
    } else {
        null
    }
    
    val isActive = cellIndex == activeCellIndex
    val isHighlight = cellIndex == lastWonIndex
    val isJackpot = prize?.let { viewModel.isJackpotPrize(it.name) } ?: false
    
    val backgroundColor = when {
        isActive -> Gold.copy(alpha = 0.3f)
        isHighlight -> ErrorRed.copy(alpha = 0.2f)
        isJackpot -> ErrorRed.copy(alpha = 0.15f)
        else -> PurpleLight.copy(alpha = 0.5f)
    }
    
    val borderColor = when {
        isActive -> Gold
        isHighlight -> ErrorRed
        isJackpot -> ErrorRed.copy(alpha = 0.5f)
        else -> Color.White.copy(alpha = 0.1f)
    }
    
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 2.dp,
            color = borderColor
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (prize != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = prize.emoji,
                        fontSize = 24.sp
                    )
                    Text(
                        text = prize.name,
                        color = if (isJackpot) ErrorRed else TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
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
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "🎁",
                    fontSize = 24.sp
                )
            }
        }
    }
}

@Composable
fun CenterCell(
    modifier: Modifier = Modifier,
    isSpinning: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = PurpleDarker
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    enabled = !isSpinning,
                    onClick = onClick
                )
                .background(
                    Brush.linearGradient(
                        colors = listOf(Gold, GoldDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isSpinning) "🎲" else "开始",
                    color = PurpleDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "抽奖",
                    color = PurpleDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PrizeItemGrid(
    prize: Prize,
    viewModel: GridLotteryViewModel
) {
    val isJackpot = viewModel.isJackpotPrize(prize.name)
    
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
                        fontWeight = FontWeight.Bold,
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
                    fontWeight = FontWeight.Bold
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
                    fontWeight = FontWeight.Bold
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
                            fontWeight = FontWeight.Bold,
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
                                fontWeight = FontWeight.Bold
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
                        fontWeight = FontWeight.Bold,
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
                    fontWeight = FontWeight.Bold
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
                        BatchPrizeItemGrid(prize = prize)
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
                                fontWeight = FontWeight.Bold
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
                        fontWeight = FontWeight.Medium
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
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BatchPrizeItemGrid(
    prize: com.lottery.app.data.model.BatchLotteryPrize
) {
    val isJackpot = prize.prizeName in listOf("苹果手机", "华为手机", "苹果笔记本电脑", "1000元现金")
    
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
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}
