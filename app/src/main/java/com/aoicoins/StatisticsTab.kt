// ============================================================
// 文件 8: StatisticsTab.kt  ——  统计三卡片
// 路径: app/src/main/java/com/aoicoins/StatisticsTab.kt
// ============================================================
package com.aoicoins

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

@Composable
fun StatisticsTab(vm: AppViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StatsChartCard(vm)
        StatsRatioCard(vm, chartId = 2)
        StatsRatioCard(vm, chartId = 3)
    }
}

// ---------------- 收支走势图 ----------------
@Composable
private fun StatsChartCard(vm: AppViewModel) {
    AoiCard {
        ModeSwitcher(vm, 1)
        PeriodRow(
            text = if (vm.statsMode1 == "month") "${vm.stats1Year}年" else "${vm.stats1Year - 4}-${vm.stats1Year}",
            sub = if (vm.statsMode1 == "month") "收支走势" else "近5年收支",
            onPrev = { vm.changeStats1Period(-1) },
            onNext = { vm.changeStats1Period(1) }
        )

        val isMonthly = vm.statsMode1 == "month"
        val labels = if (isMonthly) (1..12).map { "${it}月" }
        else (4 downTo 0).map { "${vm.stats1Year - it}年" }
        val income = DoubleArray(labels.size)
        val expense = DoubleArray(labels.size)

        // 直接计算（数据量很小），避免 remember 返回缓存时复用旧数组导致图表空白
        vm.transactions.forEach { t ->
            val p = parseDateParts(t.date) ?: return@forEach
            val idx = if (isMonthly) {
                if (p.first == vm.stats1Year) p.second else -1
            } else {
                val idxYear = p.first - (vm.stats1Year - 4)
                if (idxYear in labels.indices) idxYear else -1
            }
            if (idx in labels.indices) {
                when (t.type) {
                    "income" -> income[idx] += t.amount
                    "expense" -> expense[idx] += t.amount
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(AoiColors.Green, "收入")
            Spacer(Modifier.width(18.dp))
            LegendDot(AoiColors.Orange, "支出")
        }
        Spacer(Modifier.height(8.dp))
        StatsBarChart(
            labels = labels,
            income = income.toList(),
            expense = expense.toList(),
            onBarClick = { i ->
                if (isMonthly) vm.openStatsPeriodTransactions("month", vm.stats1Year, i)
                else vm.openStatsPeriodTransactions("year", vm.stats1Year - 4 + i, null)
            }
        )
        if (isMonthly) {
            Text(
                "一屏显示 6 个月 · 左右滑动查看全年",
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = TextAlign.Center,
                fontSize = 10.sp,
                color = AoiColors.Hint
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 12.sp, color = AoiColors.TextSub)
    }
}

@Composable
private fun StatsBarChart(
    labels: List<String>,
    income: List<Double>,
    expense: List<Double>,
    onBarClick: (Int) -> Unit
) {
    val maxVal = maxOf(income.maxOrNull() ?: 0.0, expense.maxOrNull() ?: 0.0, 100.0)
    val maxVisibleColumns = 6

    // 一屏最多显示 6 列；12 个月时内容宽度为 2 屏，可左右滑动查看
    BoxWithConstraints(Modifier.fillMaxWidth().height(196.dp)) {
        val visibleCount = minOf(labels.size, maxVisibleColumns)
        val columnWidth = maxWidth / visibleCount
        val compact = labels.size > maxVisibleColumns
        val scrollState = rememberScrollState()

        // 默认定位到最近的 6 个月（如当前年份的 7-12 月），向左滑动可看更早月份
        LaunchedEffect(labels, scrollState.maxValue) {
            if (scrollState.maxValue > 0) scrollState.scrollTo(scrollState.maxValue)
        }

        Row(
            Modifier
                .height(196.dp)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.Bottom
        ) {
            labels.forEachIndexed { i, label ->
                Column(
                    Modifier.width(columnWidth).fillMaxHeight().clickable { onBarClick(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Row(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val slotWidth = (columnWidth - 2.dp) / 2f
                        val barWidth = if (compact) 10.dp else 14.dp
                        BarCol(income[i], maxVal, AoiColors.Green, slotWidth, barWidth)
                        Spacer(Modifier.width(2.dp))
                        BarCol(expense[i], maxVal, AoiColors.Orange, slotWidth, barWidth)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        label,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = AoiColors.TextSub,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BarCol(value: Double, max: Double, color: Color, slotWidth: Dp, barWidth: Dp) {
    val frac = if (max > 0) (value / max).toFloat().coerceIn(0f, 1f) else 0f
    Column(
        Modifier.width(slotWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        if (value > 0) {
            /**
             * 柱顶金额：slotWidth 约为半列宽，text 允许略超出槽宽（overflow = Visible）以保证
             * "3.7k" 这类短文本完整显示。
             */
            Text(
                text = formatShort(value),
                fontSize = 8.sp,
                color = AoiColors.TextSub,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
                lineHeight = 10.sp
            )
            Spacer(Modifier.height(2.dp))
            Box(
                Modifier
                    .width(barWidth)
                    .height(106.dp * frac.coerceAtLeast(0.02f))
                    .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
    }
}

// ---------------- 分类 / 标签占比 ----------------
@Composable
private fun StatsRatioCard(vm: AppViewModel, chartId: Int) {
    val mode = if (chartId == 2) vm.statsMode2 else vm.statsMode3
    val year = if (chartId == 2) vm.stats2Year else vm.stats3Year
    val month = if (chartId == 2) vm.stats2Month else vm.stats3Month
    val periodText = if (mode == "month") "${year}年${month + 1}月" else "${year}年"

    AoiCard {
        ModeSwitcher(vm, chartId)
        PeriodRow(
            text = periodText,
            sub = if (chartId == 2) "分类占比" else "标签占比",
            onPrev = { vm.changeStatsPeriod(chartId, -1) },
            onNext = { vm.changeStatsPeriod(chartId, 1) }
        )

        val result = if (chartId == 2) {
            vm.aggregatePeriod(mode, year, month) { it.category }
        } else {
            vm.aggregatePeriod(mode, year, month) {
                if (it.tag.isNotBlank() && it.tag != "无") it.tag else "未分类"
            }
        }

        val items = result.items
            .filter { it.expense > 0 || it.income > 0 }
            .sortedByDescending { maxOf(it.expense, it.income) }

        if (items.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                Text("暂无数据", color = AoiColors.TextSub, fontSize = 13.sp)
            }
        } else {
            Spacer(Modifier.height(15.dp))
            val maxExp = items.maxOf { it.expense }
            val maxInc = items.maxOf { it.income }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items.forEach { item ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            vm.openStatsRatioTransactions(
                                if (chartId == 2) "category" else "tag",
                                item.name, year,
                                if (mode == "month") month else null, mode
                            )
                        },
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            item.name,
                            Modifier.width(60.dp),
                            textAlign = TextAlign.End,
                            fontSize = 13.sp,
                            color = AoiColors.TextMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            if (item.expense > 0)
                                RatioBar("支出", item.expense, result.totalExpense, maxExp, AoiColors.Orange)
                            if (item.income > 0)
                                RatioBar("收入", item.income, result.totalIncome, maxInc, AoiColors.Green)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RatioBar(kind: String, amount: Double, total: Double, max: Double, color: Color) {
    val pct = if (total > 0) amount / total * 100 else 0.0
    val frac = if (max > 0) (amount / max).toFloat() else 0f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(kind, fontSize = 10.sp, color = color, fontWeight = FontWeight.SemiBold)
            Text(
                "${formatMoney(amount)} · ${if (pct > 0 && pct < 0.1) "<0.1%" else "%.1f%%".format(pct)}",
                fontSize = 11.sp, color = AoiColors.TextSub
            )
        }
        Box(
            Modifier.fillMaxWidth().height(9.dp).background(AoiColors.Bg, RoundedCornerShape(5.dp))
        ) {
            Box(
                Modifier.fillMaxWidth(frac).height(9.dp).background(color, RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun ModeSwitcher(vm: AppViewModel, chartId: Int) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier
                .background(AoiColors.GrayInput, RoundedCornerShape(20.dp))
                .padding(3.dp)
        ) {
            listOf("month" to "按月", "year" to "按年").forEach { (mode, label) ->
                val current = when (chartId) {
                    1 -> vm.statsMode1; 2 -> vm.statsMode2; else -> vm.statsMode3
                }
                val active = current == mode
                Box(
                    Modifier
                        .background(
                            if (active) AoiColors.Card else Color.Transparent,
                            RoundedCornerShape(17.dp)
                        )
                        .clickable {
                            when (chartId) {
                                1 -> vm.statsMode1 = mode
                                2 -> vm.statsMode2 = mode
                                else -> vm.statsMode3 = mode
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        label,
                        fontSize = 13.sp,
                        color = if (active) AoiColors.Green else AoiColors.TextSub,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodRow(text: String, sub: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SmallIconBtn(onPrev) { Icon(Icons.Default.ChevronLeft, null, tint = AoiColors.TextMain) }
        Row(
            Modifier.weight(1f).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .background(AoiColors.GreenLight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text, color = AoiColors.Green, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(sub, color = AoiColors.TextSub, fontSize = 12.sp)
                }
            }
        }
        SmallIconBtn(onNext) { Icon(Icons.Default.ChevronRight, null, tint = AoiColors.TextMain) }
    }
}