// ============================================================
// 文件 6: HomeTab.kt  ——  首页（账户 / 日历 / 明细 / 分类 / 标签 / 数据）
// 路径: app/src/main/java/com/aoicoins/HomeTab.kt
// ============================================================
package com.aoicoins

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.ByteArrayOutputStream
import java.util.Calendar

@Composable
fun HomeTab(vm: AppViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AccountCard(vm)
        CalendarCard(vm)
        DailyListCard(vm)
        CategoryManageCard(vm)
        TagManageCard(vm)
        DataManageCard(vm)
    }
}

// ---------------- 账户卡片 ----------------
@Composable
private fun AccountCard(vm: AppViewModel) {
    var showAdd by remember { mutableStateOf(false) }
    var editAccountId by remember { mutableStateOf<String?>(null) }

    AoiCard {
        Row(
            Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("账户总资产 (CNY)", fontSize = 13.sp, color = AoiColors.TextSub)
                Spacer(Modifier.height(4.dp))
                Text(
                    formatMoney(vm.totalBalance()),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AoiColors.TextMain
                )
            }
            Box(
                Modifier.size(44.dp).background(AoiColors.GreenLight, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(iconFor("wallet"), null, tint = AoiColors.Green, modifier = Modifier.size(22.dp)) }
        }
        AoiDivider()

        if (vm.accounts.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                Text("暂未添加账户", color = AoiColors.TextSub, fontSize = 14.sp)
            }
        }

        vm.accounts.forEachIndexed { idx, acc ->
            val type = vm.accountTypeOf(acc.typeId)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).background(AoiColors.GreenLight, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) { Icon(iconFor(type.icon), null, tint = AoiColors.Green, modifier = Modifier.size(20.dp)) }

                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(acc.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = AoiColors.TextMain)
                    Text(type.name, fontSize = 12.sp, color = AoiColors.TextSub, modifier = Modifier.padding(top = 1.dp))
                }
                Text(formatMoney(acc.balance), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AoiColors.TextMain)
                Box(
                    Modifier
                        .padding(start = 8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { editAccountId = acc.id },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Edit, null, tint = AoiColors.Hint, modifier = Modifier.size(16.dp)) }
            }
            if (idx != vm.accounts.lastIndex) AoiDivider()
        }

        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AoiColors.GreenLight)
                .clickable { showAdd = true },
            contentAlignment = Alignment.Center
        ) {
            Text("+ 添加账户", color = AoiColors.Green, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }

    if (showAdd) AddAccountSheet(vm) { showAdd = false }
    editAccountId?.let { id -> EditAccountSheet(vm, id) { editAccountId = null } }
}

// ---------------- 日历卡片 ----------------
@Composable
private fun CalendarCard(vm: AppViewModel) {
    AoiCard {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SmallIconBtn({ vm.changeMonth(-1) }) {
                Icon(Icons.Default.ChevronLeft, null, tint = AoiColors.TextMain)
            }
            Box(
                Modifier
                    .background(AoiColors.GreenLight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    "${vm.calYear}年 ${vm.calMonth + 1}月",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AoiColors.Green
                )
            }
            SmallIconBtn({ vm.changeMonth(1) }) {
                Icon(Icons.Default.ChevronRight, null, tint = AoiColors.TextMain)
            }
        }
        Spacer(Modifier.height(14.dp))

        // 星期表头
        Row(Modifier.fillMaxWidth()) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 13.sp, color = AoiColors.TextSub)
            }
        }
        Spacer(Modifier.height(10.dp))

        // 日期格
        val firstDay = remember(vm.calYear, vm.calMonth) {
            Calendar.getInstance().apply {
                set(vm.calYear, vm.calMonth, 1)
            }.get(Calendar.DAY_OF_WEEK) - 1
        }
        val daysInMonth = remember(vm.calYear, vm.calMonth) {
            Calendar.getInstance().apply {
                set(vm.calYear, vm.calMonth, 1)
            }.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        val daysInPrev = remember(vm.calYear, vm.calMonth) {
            Calendar.getInstance().apply {
                set(vm.calYear, vm.calMonth, 1)
                add(Calendar.DAY_OF_MONTH, -1)
            }.get(Calendar.DAY_OF_MONTH)
        }

        val cells = mutableListOf<Triple<Int, String, Boolean>>()
        for (i in firstDay - 1 downTo 0) cells.add(Triple(daysInPrev - i, "", true))
        for (i in 1..daysInMonth) cells.add(Triple(i, fmtDate(vm.calYear, vm.calMonth, i), false))
        while (cells.size % 7 != 0) cells.add(Triple(0, "", true))

        cells.chunked(7).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { (day, dateStr, otherMonth) ->
                    val isSelected = dateStr.isNotEmpty() && dateStr == vm.selectedDateStr
                    val isToday = dateStr.isNotEmpty() && dateStr == todayStr()
                    val dayTx = if (dateStr.isNotEmpty()) vm.transactionsOnDate(dateStr) else emptyList()
                    val hasIncome = dayTx.any { it.type == "income" }
                    val hasExpense = dayTx.any { it.type == "expense" }

                    Box(
                        Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clickable(enabled = dateStr.isNotEmpty()) { vm.selectDate(dateStr) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .background(if (isSelected) AoiColors.Green else Color.Transparent, CircleShape)
                                .then(
                                    if (isToday && !isSelected)
                                        Modifier.border(1.dp, AoiColors.Green.copy(alpha = 0.45f), CircleShape)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!otherMonth && day > 0) {
                                Text(
                                    "$day",
                                    fontSize = 14.sp,
                                    color = if (isSelected) Color.White else AoiColors.TextMain,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            } else if (otherMonth && day > 0) {
                                Text("$day", fontSize = 14.sp, color = Color(0xFFCCCCCC))
                            }
                        }
                        // 收支标记点
                        Row(
                            Modifier.align(Alignment.BottomCenter).offset(y = (-2).dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (hasIncome) Box(Modifier.size(4.dp).background(AoiColors.Green, CircleShape))
                            if (hasExpense) Box(Modifier.size(4.dp).background(AoiColors.Orange, CircleShape))
                        }
                    }
                }
            }
        }
    }
}

// ---------------- 当日明细卡片 ----------------
@Composable
private fun DailyListCard(vm: AppViewModel) {
    val parts = parseDateParts(vm.selectedDateStr)
    val title = if (parts != null) "${parts.second + 1}月${parts.third}日 明细" else "明细"
    AoiCard {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AoiColors.TextMain)
        Spacer(Modifier.height(10.dp))

        val list = vm.transactionsOnDate(vm.selectedDateStr)
        if (list.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                Text("暂无记录", color = AoiColors.TextSub, fontSize = 14.sp)
            }
        } else {
            list.forEachIndexed { idx, item ->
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
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = AoiColors.TextMain)
                        val tagStr = if (item.tag.isNotBlank() && item.tag != "无") " · #${item.tag}" else ""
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
                if (idx != list.lastIndex) AoiDivider()
            }
        }
    }
}

// ---------------- 分类管理 ----------------
@Composable
private fun CategoryManageCard(vm: AppViewModel) {
    var input by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("folder") }
    var showIconPicker by remember { mutableStateOf(false) }

    AoiCard {
        Text("分类管理", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AoiColors.TextMain)
        Spacer(Modifier.height(15.dp))

        // 标签云
        FlowRowModifier(vm.categoryTree) { cat ->
            Row(
                Modifier
                    .background(AoiColors.GrayInput, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(iconFor(cat.icon), null, tint = AoiColors.Green, modifier = Modifier.size(14.dp))
                Text(cat.name, fontSize = 13.sp, color = AoiColors.TextMain, modifier = Modifier.padding(start = 6.dp))
                if (cat.name != "未分类") {
                    Box(
                        Modifier.padding(start = 6.dp).size(16.dp).clickable { vm.removeCategory(cat.id) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.Close, null, tint = AoiColors.Hint, modifier = Modifier.size(12.dp)) }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .background(AoiColors.GreenLight, RoundedCornerShape(12.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(12.dp))
                    .clickable { showIconPicker = true },
                contentAlignment = Alignment.Center
            ) { Icon(iconFor(icon), null, tint = AoiColors.Green, modifier = Modifier.size(20.dp)) }

            Spacer(Modifier.width(8.dp))
            AoiInput(
                value = input,
                onValueChange = { input = it },
                placeholder = "新增分类...",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            AoiButton("添加", Modifier.width(68.dp)) {
                vm.addCategory(input.trim(), icon)
                input = ""
            }
        }
    }

    if (showIconPicker) IconPickerSheet(icon) { selected ->
        icon = selected
        showIconPicker = false
    }
}

// ---------------- 标签管理 ----------------
@Composable
private fun TagManageCard(vm: AppViewModel) {
    AoiCard {
        Text("标签管理", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AoiColors.TextMain)
        Spacer(Modifier.height(15.dp))

        vm.categoryTree.forEach { cat ->
            var expanded by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(AoiColors.Bg, RoundedCornerShape(12.dp))
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 15.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(iconFor(cat.icon), null, tint = AoiColors.Green, modifier = Modifier.size(18.dp))
                        Text(
                            "${cat.name} (${cat.tags.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = AoiColors.TextMain,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
                        contentDescription = if (expanded) "收起" else "展开",
                        tint = AoiColors.TextSub,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (expanded) {
                    var newTag by remember { mutableStateOf("") }
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(0.dp, 0.dp, 12.dp, 12.dp))
                            .padding(15.dp)
                    ) {
                        FlowRowModifier(cat.tags) { tag ->
                            Row(
                                Modifier
                                    .background(AoiColors.Bg, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(iconFor(tag.icon), null, tint = AoiColors.Green, modifier = Modifier.size(14.dp))
                                Text(tag.name, fontSize = 13.sp, color = AoiColors.TextMain, modifier = Modifier.padding(start = 6.dp))
                                Box(
                                    Modifier.padding(start = 6.dp).size(14.dp)
                                        .clickable { vm.removeTag(cat.id, tag.name) },
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Default.Close, null, tint = Color(0xFFBBBBBB), modifier = Modifier.size(12.dp)) }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            AoiInput(
                                value = newTag,
                                onValueChange = { newTag = it },
                                placeholder = "新标签名称...",
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            AoiButton("添加", Modifier.width(68.dp)) {
                                vm.addTag(cat.id, newTag.trim(), "folder")
                                newTag = ""
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- 数据管理 ----------------
@Composable
private fun DataManageCard(vm: AppViewModel) {
    val context = LocalContext.current

    // 导出：调用系统文件选择器创建 JSON 文件
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val result = runCatching {
            val json = vm.exportJson()
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("无法打开目标文件")
        }
        vm.toast(
            if (result.isSuccess) "导出成功：${vm.transactions.size} 条交易"
            else "导出失败：${result.exceptionOrNull()?.message ?: "未知错误"}"
        )
    }

    // 导入：从系统文件选择器读取 JSON 文本
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val readResult = runCatching { readTextFile(context.contentResolver, uri) }
        val text = readResult.getOrNull()
        if (text == null) {
            vm.toast("导入失败：${readResult.exceptionOrNull()?.message ?: "无法读取文件"}")
        } else {
            vm.toast(vm.importJson(text).message)
        }
    }

    AoiCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("数据管理", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AoiColors.TextMain)
                Text(
                    "JSON 备份 · 换机迁移",
                    fontSize = 12.sp,
                    color = AoiColors.TextSub,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                Modifier.size(40.dp).background(AoiColors.GreenLight, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Storage, null, tint = AoiColors.Green, modifier = Modifier.size(20.dp)) }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AoiButton(
                "导出数据",
                Modifier.weight(1f),
                leadingIcon = Icons.Default.UploadFile
            ) { exportLauncher.launch(vm.exportFileName()) }

            AoiButton(
                "导入数据",
                Modifier.weight(1f),
                background = AoiColors.GreenLight,
                textColor = AoiColors.Green,
                leadingIcon = Icons.Default.Download
            ) { importLauncher.launch(arrayOf("*/*")) }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "导出会生成 JSON 备份文件；导入会以文件内容覆盖当前全部数据。",
            fontSize = 12.sp,
            color = AoiColors.TextSub,
            lineHeight = 17.sp
        )
    }
}

private const val MAX_IMPORT_BYTES = 10 * 1024 * 1024

/** 读取用户选择的文本文件，并限制大小，防止误选超大文件导致内存问题 */
private fun readTextFile(resolver: ContentResolver, uri: Uri): String {
    val declaredSize = runCatching {
        resolver.openAssetFileDescriptor(uri, "r")?.use { it.length }
    }.getOrNull() ?: -1L
    if (declaredSize > MAX_IMPORT_BYTES) error("文件过大（超过 10MB）")

    val bytes = resolver.openInputStream(uri)?.use { input ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            total += n
            if (total > MAX_IMPORT_BYTES) error("文件过大（超过 10MB）")
            out.write(buffer, 0, n)
        }
        out.toByteArray()
    } ?: error("无法打开所选文件")
    return String(bytes, Charsets.UTF_8)
}

// 简单 FlowRow（避免使用实验 API）
@Composable
private fun <T> FlowRowModifier(
    items: List<T>,
    itemContent: @Composable (T) -> Unit
) {
    // 用固定 3 列近似换行
    items.chunked(3).forEach { row ->
        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.forEach { item ->
                Box(Modifier.weight(1f)) { itemContent(item) }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}