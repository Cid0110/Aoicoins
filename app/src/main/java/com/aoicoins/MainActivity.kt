// ============================================================
// 文件 5: MainActivity.kt  ——  入口 + 顶部导航 + 根布局
// 路径: app/src/main/java/com/aoicoins/MainActivity.kt
// ============================================================
package com.aoicoins

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 全面屏（edge-to-edge）显示，同时强制使用深色状态栏图标（浅色背景）
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT
            )
        )
        setContent {
            AoiTheme {
                AppRoot(vm)
            }
        }
    }
}

@Composable
fun AppRoot(vm: AppViewModel) {
    Box(Modifier.fillMaxSize().background(AoiColors.Bg)) {
        // 根布局避开状态栏，顶部导航整体下移，不会被状态栏遮挡
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (vm.multiSelect) MultiSelectNav(vm) else TopNav(vm)

            Box(Modifier.weight(1f)) {
                // dataRevision 变化（如导入数据）时重建页面，重置滚动位置等局部状态
                key(vm.dataRevision) {
                    when (vm.currentTab) {
                        "home" -> HomeTab(vm)
                        "transactions" -> TransactionsTab(vm)
                        "statistics" -> StatisticsTab(vm)
                    }
                }
            }
        }

        // 悬浮新增按钮
        if (!vm.multiSelect && !vm.addPageOpen) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 28.dp)
                    .size(56.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = Color(0x33000000),
                        spotColor = Color(0x33000000)
                    )
                    .clip(CircleShape)
                    .background(AoiColors.Green)
                    .clickable { vm.openAddPage(null) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增", tint = Color.White)
            }
        }

        // 全屏新增页（内部自带状态栏 / 导航栏 / 输入法避让）
        AnimatedVisibility(
            visible = vm.addPageOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            AddPage(vm)
        }

        // Toast 提示
        val msg = vm.toastMessage
        if (msg != null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 110.dp)
                    .padding(horizontal = 32.dp)
                    .background(Color(0xF02F332B), RoundedCornerShape(22.dp))
                    .padding(horizontal = 22.dp, vertical = 11.dp)
            ) {
                Text(msg, color = Color.White, fontSize = 14.sp)
            }
            LaunchedEffect(msg) {
                delay(2200)
                if (vm.toastMessage == msg) vm.toastMessage = null
            }
        }
    }
}

private data class TabItem(val id: String, val label: String, val icon: ImageVector)

@Composable
private fun TopNav(vm: AppViewModel) {
    val tabs = listOf(
        TabItem("home", "主要", Icons.Default.Home),
        TabItem("transactions", "交易", Icons.Default.ReceiptLong),
        TabItem("statistics", "统计", Icons.Default.PieChart)
    )
    Column(
        Modifier
            .fillMaxWidth()
            .background(AoiColors.Bg)
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Aoicoins",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = AoiColors.TextMain,
                    letterSpacing = 0.4.sp
                )
                Text(
                    "轻松记录每一笔",
                    fontSize = 12.sp,
                    color = AoiColors.TextSub,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
            Box(
                Modifier
                    .size(40.dp)
                    .background(AoiColors.GreenLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    iconFor("wallet"),
                    contentDescription = null,
                    tint = AoiColors.Green,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // 分段式导航
        Row(
            Modifier
                .fillMaxWidth()
                .background(AoiColors.GrayInput, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            tabs.forEach { tab ->
                val active = vm.currentTab == tab.id
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) AoiColors.Card else Color.Transparent)
                        .clickable {
                            vm.multiSelect = false
                            vm.selectedTxIds = emptySet()
                            vm.currentTab = tab.id
                        }
                        .padding(vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        tab.icon,
                        contentDescription = null,
                        tint = if (active) AoiColors.Green else AoiColors.TextSub,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        tab.label,
                        fontSize = 14.sp,
                        color = if (active) AoiColors.Green else AoiColors.TextSub,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiSelectNav(vm: AppViewModel) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(AoiColors.GreenLight)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "取消",
            color = AoiColors.TextSub,
            fontSize = 15.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    vm.multiSelect = false
                    vm.selectedTxIds = emptySet()
                }
                .padding(horizontal = 4.dp, vertical = 4.dp)
        )
        Text(
            "已选中 ${vm.selectedTxIds.size} 项",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AoiColors.TextMain
        )
        Box(
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(AoiColors.Orange)
                .clickable {
                    vm.deleteTransactions(vm.selectedTxIds)
                    vm.multiSelect = false
                    vm.selectedTxIds = emptySet()
                    vm.toast("删除成功")
                }
                .padding(horizontal = 16.dp, vertical = 7.dp)
        ) {
            Text("删除", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
