package com.lottery.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lottery.app.data.model.LotteryType
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.GoldDark
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleLight
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary
import com.lottery.app.ui.viewmodel.CheckinUiState
import com.lottery.app.ui.viewmodel.LotteryListUiState
import com.lottery.app.ui.viewmodel.LotteryListViewModel

@Composable
fun LotteryListScreen(
    onLotteryTypeClick: (LotteryType) -> Unit,
    viewModel: LotteryListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val checkinUiState by viewModel.checkinUiState.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    
    LaunchedEffect(checkinUiState) {
        if (checkinUiState is CheckinUiState.Success || checkinUiState is CheckinUiState.Error) {
            viewModel.resetCheckinState()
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
        ) {
            TopBar(
                diamonds = user?.diamonds ?: 0,
                lotteryCount = user?.lotteryCount ?: 0,
                onRefresh = { viewModel.loadData() }
            )
            
            when (val state = uiState) {
                is LotteryListUiState.Loading -> {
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
                
                is LotteryListUiState.Success -> {
                    val successState = uiState as LotteryListUiState.Success
                    
                    CheckinSection(
                        hasCheckedInToday = successState.hasCheckedInToday,
                        diamondsReward = successState.checkinStatus?.diamondsReward ?: 100,
                        lotteryCountReward = successState.checkinStatus?.lotteryCountReward ?: 10,
                        isCheckingIn = checkinUiState is CheckinUiState.Loading,
                        onCheckinClick = { viewModel.doCheckin() }
                    )
                    
                    PageHeader()
                    
                    if (successState.lotteryTypes.isEmpty()) {
                        EmptyState()
                    } else {
                        LotteryGrid(
                            lotteryTypes = successState.lotteryTypes,
                            onItemClick = onLotteryTypeClick
                        )
                    }
                }
                
                is LotteryListUiState.Error -> {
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
}

@Composable
fun TopBar(
    diamonds: Int,
    lotteryCount: Int,
    onRefresh: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PurpleDark.copy(alpha = 0.95f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "🎰 幸运抽奖大厅",
                color = Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (lotteryCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF11998E).copy(alpha = 0.3f),
                        contentColor = Color(0xFF38EF7D)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CardGiftcard,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$lotteryCount 免费",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF667EEA).copy(alpha = 0.3f),
                    contentColor = Gold
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = diamonds.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Gold.copy(alpha = 0.1f))
                        .clickable { onRefresh() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "刷新",
                        modifier = Modifier.size(16.dp),
                        tint = Gold
                    )
                }
            }
        }
    }
}

@Composable
fun CheckinSection(
    hasCheckedInToday: Boolean,
    diamondsReward: Int,
    lotteryCountReward: Int,
    isCheckingIn: Boolean,
    onCheckinClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = PurpleLight.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅",
                    fontSize = 28.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "每日签到",
                        color = Gold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "签到获得 $diamondsReward 钻石和 $lotteryCountReward 次免费抽奖",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            
            Button(
                onClick = onCheckinClick,
                enabled = !hasCheckedInToday && !isCheckingIn,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = PurpleDark,
                    disabledContainerColor = Gold.copy(alpha = 0.3f),
                    disabledContentColor = PurpleDark.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                if (isCheckingIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = PurpleDark,
                        strokeWidth = 2.dp
                    )
                } else if (hasCheckedInToday) {
                    Text("✅ 已签到", fontWeight = FontWeight.Bold)
                } else {
                    Text("立即签到", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PageHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "选择您喜欢的抽奖方式",
            color = Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "点击进入，赢取豪华大礼！",
            color = TextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
fun LotteryGrid(
    lotteryTypes: List<LotteryType>,
    onItemClick: (LotteryType) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(lotteryTypes) { lotteryType ->
            LotteryCard(
                lotteryType = lotteryType,
                onClick = { onItemClick(lotteryType) }
            )
        }
    }
}

@Composable
fun LotteryCard(
    lotteryType: LotteryType,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = PurpleLight
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF667EEA),
                                Color(0xFF764BA2)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getTypeEmoji(lotteryType.typeCode),
                    fontSize = 48.sp
                )
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = lotteryType.name,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (!lotteryType.description.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lotteryType.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Gold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${lotteryType.costPerSpin} 钻石/次",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF22C55E).copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "可参与",
                            color = Color(0xFF22C55E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎲",
                fontSize = 64.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "暂无可用的抽奖方式",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

fun getTypeEmoji(typeCode: String): String {
    val emojis = mapOf(
        "wheel" to "🎡",
        "grid" to "🎯",
        "slot" to "🎰",
        "card" to "🃏",
        "hammer" to "🥚",
        "scratch" to "🎫",
        "box" to "📦"
    )
    return emojis[typeCode] ?: "🎁"
}
