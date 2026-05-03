package com.lottery.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lottery.app.data.model.LotteryType
import com.lottery.app.ui.theme.Gold
import com.lottery.app.ui.theme.PurpleDark
import com.lottery.app.ui.theme.PurpleLight
import com.lottery.app.ui.theme.TextPrimary
import com.lottery.app.ui.theme.TextSecondary

sealed class MainScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object LotteryList : MainScreen(
        route = "lottery_list",
        title = "抽奖列表",
        icon = Icons.Outlined.Home
    )
    
    object Profile : MainScreen(
        route = "profile",
        title = "我的",
        icon = Icons.Outlined.Person
    )
}

val mainScreens = listOf(
    MainScreen.LotteryList,
    MainScreen.Profile
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onLotteryTypeClick: (LotteryType) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Scaffold(
        containerColor = PurpleDark,
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    LotteryListScreen(
                        onLotteryTypeClick = onLotteryTypeClick
                    )
                }
                1 -> {
                    ProfileScreen(
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        color = PurpleLight,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = PurpleLight,
            contentColor = TextPrimary
        ) {
            mainScreens.forEachIndexed { index, screen ->
                val isSelected = index == selectedTab
                
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(index) },
                    icon = {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title,
                            modifier = Modifier.size(24.dp),
                            tint = if (isSelected) Gold else TextSecondary
                        )
                    },
                    label = {
                        Text(
                            text = screen.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Gold,
                        selectedTextColor = Gold,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = PurpleDark.copy(alpha = 0.3f)
                    )
                )
            }
        }
    }
}
