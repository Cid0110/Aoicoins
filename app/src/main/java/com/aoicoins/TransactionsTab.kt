// ============================================================
// 文件 7: TransactionsTab.kt  ——  交易列表
// 路径: app/src/main/java/com/aoicoins/TransactionsTab.kt
// ============================================================
package com.aoicoins

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TransactionsTab(vm: AppViewModel) {
    val list = vm.sortedFilteredTransactions()
    val filter = vm.transactionListFilter
    val canSort = filter?.kind == "category" || filter?.kind == "tag"

    Column(Modifier.fillMaxSize()) {
        // 筛选提示条
        if (filter != null) {
            val periodText = if (filter.mode == "month")
                "${filter.year}年${(filter.month ?: 0) + 1}月" else "${filter.year}年"
            val label = when (filter.kind) {
                "period" -> "$periodText · 收支记录"
                "category" -> "$periodText · 分类：${filter.value}"
                "tag" -> "$periodText · 标签：${filter.value}"
                else -> "统计筛选结果"
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .background(AoiColors.GreenLight, RoundedCornerShape(12.dp))
                    .padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, color = AoiColors.Green, fontSize = 13.sp, modifier = Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color.White)
                        .clickable { vm.clearTransactionFilter() }
                        .padding(horizontal = 11.dp, vertical = 7.dp)
                ) { Text("显示全部", color = AoiColors.Green, fontSize = 12.sp) }
            }
        }

        // 排序条
        if (canSort) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text("排序", fontSize = 12.sp, color = AoiColors.TextSub, modifier = Modifier.weight(1f))
                SortChip("日期 ↓", vm.transactionSortMode == "date") { vm.transactionSortMode = "date" }
                Spacer(Modifier.width(8.dp))
                SortChip("金额 ↓", vm.transactionSortMode == "amount") { vm.transactionSortMode = "amount" }
            }
        }

        if (list.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(bottom = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(64.dp).background(AoiColors.GreenLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ReceiptLong, null, tint = AoiColors.Green, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("暂无交易记录", color = AoiColors.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (filter != null) "当前筛选条件下没有记录" else "点击右下角按钮开始记账",
                    color = AoiColors.TextSub,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            return@Column
        }

        // 按日期分组
        val grouped = list.groupBy { it.date }
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 2.dp, bottom = 100.dp)
        ) {
            grouped.forEach { (date, items) ->
                item(key = "header_$date") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(date, fontSize = 13.sp, color = AoiColors.TextSub)
                    }
                }
                items(items, key = { it.id }) { item ->
                    TransactionCard(vm, item)
                }
            }
        }
    }
}

@Composable
private fun SortChip(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (active) AoiColors.GreenLight else Color.White)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text,
            fontSize = 12.sp,
            color = if (active) AoiColors.Green else AoiColors.TextSub,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun TransactionCard(vm: AppViewModel, item: Transaction) {
    val selected = item.id in vm.selectedTxIds
    // 图标统一使用与首页一致的绿色系（收支方向由右侧金额颜色区分）
    val iconClass = AoiColors.GreenLight
    val iconTint = AoiColors.Green
    val amountColor = when (item.type) {
        "expense" -> AoiColors.Orange
        "income" -> AoiColors.Green
        else -> AoiColors.Blue
    }
    val sign = when (item.type) {
        "expense" -> "-"
        "income" -> "+"
        else -> "⇄"
    }
    val catIcon = vm.categoryIconOf(item.category)

    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(shape)
            .background(if (selected) AoiColors.Selected else Color.White)
            .border(1.dp, if (selected) AoiColors.Green.copy(alpha = 0.4f) else AoiColors.Border, shape)
            .combinedClickable(
                onClick = {
                    if (vm.multiSelect) {
                        val s = vm.selectedTxIds.toMutableSet()
                        if (!s.add(item.id)) s.remove(item.id)
                        vm.selectedTxIds = s
                        if (s.isEmpty()) vm.multiSelect = false
                    } else {
                        vm.openAddPage(item.id)
                    }
                },
                onLongClick = {
                    if (!vm.multiSelect) {
                        vm.multiSelect = true
                        vm.selectedTxIds = setOf(item.id)
                    }
                }
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (vm.multiSelect) {
            Box(
                Modifier
                    .size(22.dp)
                    .background(
                        if (selected) AoiColors.Green else Color.Transparent,
                        CircleShape
                    )
                    .border(1.5.dp, if (selected) AoiColors.Green else Color(0xFFCCCCCC), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selected) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(10.dp))
        }

        Box(
            Modifier.size(42.dp).background(iconClass, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(iconFor(catIcon), null, tint = iconTint, modifier = Modifier.size(22.dp)) }

        Column(Modifier.weight(1f).padding(start = 15.dp)) {
            Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = AoiColors.TextMain)
            val tagStr = if (item.tag.isNotBlank() && item.tag != "无") " #${item.tag}" else ""
            Text(
                "${item.category}$tagStr · ${item.accountName}",
                fontSize = 12.sp, color = AoiColors.TextSub, fontWeight = FontWeight.Medium
            )
            if (item.note.isNotBlank()) {
                Text(item.note, fontSize = 11.sp, color = Color(0xFFAAAAAA), modifier = Modifier.padding(top = 5.dp))
            }
        }

        Text("$sign${formatMoney(item.amount)}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = amountColor)
    }
}