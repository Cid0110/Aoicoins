// ============================================================
// 文件 9: AddPage.kt  ——  新增/编辑页 + 各种选择器弹窗
// 路径: app/src/main/java/com/aoicoins/AddPage.kt
// ============================================================
package com.aoicoins

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import java.util.Calendar

@Composable
fun AddPage(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("expense") }
    var dateStr by remember { mutableStateOf(todayStr()) }
    var accountName by remember { mutableStateOf(vm.accounts.firstOrNull()?.name ?: "") }
    var category by remember { mutableStateOf(vm.lastUsedCategory.name) }
    var categoryIcon by remember { mutableStateOf(vm.lastUsedCategory.icon) }
    var tag by remember { mutableStateOf(vm.lastUsedTag.name) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showAccountPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showTagPicker by remember { mutableStateOf(false) }
    var showNameSuggestions by remember { mutableStateOf(false) }
    var nameFieldHeightPx by remember { mutableIntStateOf(0) }

    // 编辑模式回填
    LaunchedEffect(vm.editingTxId) {
        val id = vm.editingTxId
        if (id != null) {
            vm.transactions.firstOrNull { it.id == id }?.let { tx ->
                name = tx.name
                amount = amountInputText(tx.amount)
                note = tx.note
                type = if (tx.type == "income") "income" else "expense"
                dateStr = tx.date
                accountName = tx.accountName
                category = tx.category
                categoryIcon = vm.categoryIconOf(tx.category)
                tag = tx.tag
            }
        }
        showNameSuggestions = false
    }

    // 名称历史匹配结果
    val nameSuggestions = if (showNameSuggestions && name.isNotBlank()) {
        vm.nameSuggestions(name)
    } else {
        emptyList()
    }

    // 历史弹窗显示时，返回键先关闭弹窗
    BackHandler { vm.closeAddPage() }
    BackHandler(enabled = nameSuggestions.isNotEmpty()) { showNameSuggestions = false }

    Column(
        Modifier
            .fillMaxSize()
            .background(AoiColors.Bg)
            .statusBarsPadding()
            .imePadding()
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        // 顶部栏
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(AoiColors.Card)
                    .border(1.dp, AoiColors.Border, CircleShape)
                    .clickable { vm.closeAddPage() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, null, tint = AoiColors.TextMain, modifier = Modifier.size(19.dp))
            }
            Text(
                if (vm.editingTxId != null) "编辑交易" else "新增交易",
                Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = AoiColors.TextMain
            )
            Spacer(Modifier.size(36.dp))
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 名称（输入时弹出历史记录匹配）
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .onSizeChanged { nameFieldHeightPx = it.height }
            ) {
                val popupWidth = maxWidth
                val density = LocalDensity.current
                BasicTextFieldRow(
                    value = name,
                    onValueChange = {
                        name = it
                        showNameSuggestions = it.isNotBlank()
                    },
                    placeholder = "名称",
                    fontSize = 24,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            if (!state.isFocused) showNameSuggestions = false
                        }
                )

                if (nameSuggestions.isNotEmpty()) {
                    Popup(
                        alignment = Alignment.TopStart,
                        offset = IntOffset(0, nameFieldHeightPx + with(density) { 4.dp.roundToPx() }),
                        onDismissRequest = { showNameSuggestions = false },
                        properties = PopupProperties(focusable = false)
                    ) {
                        Column(
                            Modifier
                                .width(popupWidth)
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    clip = false,
                                    ambientColor = Color(0x33000000),
                                    spotColor = Color(0x33000000)
                                )
                                .background(AoiColors.Card, RoundedCornerShape(16.dp))
                                .border(1.dp, AoiColors.Border, RoundedCornerShape(16.dp))
                                .heightIn(max = 260.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                "历史记录",
                                modifier = Modifier.padding(start = 14.dp, top = 9.dp, bottom = 3.dp),
                                fontSize = 11.sp,
                                color = AoiColors.TextSub
                            )
                            nameSuggestions.forEachIndexed { index, tx ->
                                if (index > 0) AoiDivider()
                                NameSuggestionRow(tx) {
                                    // 同名有多条时，nameSuggestions 已按日期/id 倒序取最近一条
                                    name = tx.name
                                    amount = amountInputText(tx.amount)
                                    if (tx.accountName.isNotBlank() && vm.accounts.any { it.name == tx.accountName }) {
                                        accountName = tx.accountName
                                    }
                                    val cat = tx.category.ifBlank { "未分类" }
                                    category = cat
                                    categoryIcon = vm.categoryIconOf(cat)
                                    tag = tx.tag.ifBlank { "无" }
                                    if (tx.type == "income" || tx.type == "expense") {
                                        type = tx.type
                                    }
                                    showNameSuggestions = false
                                }
                            }
                        }
                    }
                }
            }

            // 日期时间
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(16.dp))
                    .clickable {
                        showNameSuggestions = false
                        showDatePicker = true
                    }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier.size(34.dp).background(AoiColors.GreenLight, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.CalendarToday, null, tint = AoiColors.Green, modifier = Modifier.size(17.dp)) }
                Text(dateStr, color = AoiColors.TextMain, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text(
                    String.format("%02d:%02d", Calendar.getInstance().get(Calendar.HOUR_OF_DAY), Calendar.getInstance().get(Calendar.MINUTE)),
                    color = AoiColors.TextSub, fontSize = 14.sp
                )
                Icon(Icons.Default.ChevronRight, null, tint = AoiColors.Hint, modifier = Modifier.size(20.dp))
            }

            // 金额
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .background(if (type == "expense") AoiColors.Orange else AoiColors.Green, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (type == "expense") "−" else "+",
                        color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
                    )
                }
                TextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.weight(1f).padding(start = 15.dp),
                    placeholder = { Text("0.00", fontSize = 28.sp, color = Color(0xFFCCCCCC)) },
                    textStyle = LocalTextStyle.current.copy(fontSize = 28.sp, color = AoiColors.TextMain, fontWeight = FontWeight.Medium),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Text("CNY", color = AoiColors.TextSub, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }

            // 选项列表
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp)
            ) {
                OptionRow(
                    icon = vm.accounts.firstOrNull { it.name == accountName }
                        ?.let { vm.accountTypeOf(it.typeId).icon } ?: "wallet",
                    sub = vm.accounts.firstOrNull { it.name == accountName }
                        ?.let { vm.accountTypeOf(it.typeId).name } ?: "账户",
                    main = accountName.ifBlank { "选择账户" },
                    onClick = {
                        showNameSuggestions = false
                        showAccountPicker = true
                    }
                )
                AoiDivider()
                OptionRow(
                    icon = categoryIcon,
                    sub = "分类",
                    main = category.ifBlank { "未分类" },
                    onClick = {
                        showNameSuggestions = false
                        showCategoryPicker = true
                    }
                )
                AoiDivider()
                OptionRow(
                    icon = "folder",
                    sub = "标签",
                    main = tag.ifBlank { "无" },
                    onClick = {
                        showNameSuggestions = false
                        showTagPicker = true
                    }
                )
            }

            // 备注
            TextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(16.dp)),
                placeholder = { Text("备注", color = AoiColors.Hint) },
                textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, color = AoiColors.TextMain),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }

        // 底部类型切换 + 保存
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .background(AoiColors.GreenLight, RoundedCornerShape(25.dp))
                    .padding(4.dp)
            ) {
                listOf("expense" to "支出", "income" to "收入").forEach { (t, label) ->
                    val active = type == t
                    Box(
                        Modifier
                            .weight(1f)
                            .background(
                                if (active) {
                                    if (t == "expense") AoiColors.Orange else AoiColors.Green
                                } else Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                type = t
                                showNameSuggestions = false
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) Color.White else AoiColors.Green,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Box(
                Modifier
                    .size(56.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        clip = false,
                        ambientColor = Color(0x33000000),
                        spotColor = Color(0x33000000)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(AoiColors.Green)
                    .clickable {
                        showNameSuggestions = false
                        val amt = amount.toDoubleOrNull()
                        if (name.isBlank()) { vm.toast("请输入名称"); return@clickable }
                        if (amt == null || amt <= 0) { vm.toast("请输入有效金额"); return@clickable }
                        if (accountName.isBlank()) { vm.toast("请选择账户"); return@clickable }
                        val tx = Transaction(
                            id = System.currentTimeMillis(),
                            date = dateStr,
                            name = name.trim(),
                            type = type,
                            category = category.ifBlank { "未分类" },
                            amount = amt,
                            note = note.trim(),
                            accountName = accountName,
                            tag = tag.ifBlank { "无" }
                        )
                        vm.saveTransaction(tx)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Save, null, tint = Color.White)
            }
        }
    }

    // ---- 各种弹窗 ----
    if (showDatePicker) {
        DatePickerSheet(
            initial = dateStr,
            onDismiss = { showDatePicker = false },
            onConfirm = { dateStr = it; showDatePicker = false }
        )
    }
    if (showAccountPicker) {
        AccountPickerSheet(vm, onDismiss = { showAccountPicker = false }) { name ->
            accountName = name
            showAccountPicker = false
        }
    }
    if (showCategoryPicker) {
        CategoryPickerSheet(vm, onDismiss = { showCategoryPicker = false }) { name, icon ->
            category = name
            categoryIcon = icon
            showCategoryPicker = false
        }
    }
    if (showTagPicker) {
        TagPickerSheet(vm, category, onDismiss = { showTagPicker = false }) { name ->
            tag = name
            showTagPicker = false
        }
    }
}

// ============================================================
// 常用小组件
// ============================================================
private fun amountInputText(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()

/** 名称历史建议行：名称 + 分类/标签/账户 + 带符号金额 */
@Composable
private fun NameSuggestionRow(tx: Transaction, onClick: () -> Unit) {
    val sign = when (tx.type) {
        "income" -> "+"
        "expense" -> "-"
        else -> "⇄"
    }
    val amountColor = when (tx.type) {
        "income" -> AoiColors.Green
        "expense" -> AoiColors.Orange
        else -> AoiColors.Blue
    }
    val tagPart = if (tx.tag.isNotBlank() && tx.tag != "无") " · #${tx.tag}" else ""
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                tx.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = AoiColors.TextMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${tx.category.ifBlank { "未分类" }}$tagPart · ${tx.accountName}",
                fontSize = 12.sp,
                color = AoiColors.TextSub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "$sign${formatMoney(tx.amount)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = amountColor
        )
    }
}

@Composable
private fun BasicTextFieldRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    fontSize: Int,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, fontSize = fontSize.sp, color = Color(0xFFCCCCCC)) },
        textStyle = LocalTextStyle.current.copy(
            fontSize = fontSize.sp,
            color = AoiColors.TextMain,
            fontWeight = FontWeight.Medium
        ),
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun OptionRow(icon: String, sub: String, main: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).background(AoiColors.GreenLight, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(iconFor(icon), null, tint = AoiColors.Green, modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(sub, fontSize = 12.sp, color = AoiColors.TextSub)
            Text(main, fontSize = 15.sp, color = AoiColors.TextMain, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 1.dp))
        }
        Icon(Icons.Default.ChevronRight, null, tint = AoiColors.Hint, modifier = Modifier.size(20.dp))
    }
}

// ============================================================
// 各选择器弹窗
// ============================================================

/** 日期选择 */
@Composable
private fun DatePickerSheet(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val initialParts = parseDateParts(initial)
    var year by remember { mutableStateOf(initialParts?.first ?: Calendar.getInstance().get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(initialParts?.second ?: Calendar.getInstance().get(Calendar.MONTH)) }
    var selected by remember { mutableStateOf(initial) }

    BottomSheet(onDismiss) {
        SheetHandle()
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SmallIconBtn({
                month -= 1
                if (month < 0) { month = 11; year -= 1 }
            }) { Icon(Icons.Default.ChevronLeft, null, tint = AoiColors.TextMain) }
            Box(
                Modifier
                    .background(AoiColors.GreenLight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    "${year}年 ${month + 1}月",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AoiColors.Green
                )
            }
            SmallIconBtn({
                month += 1
                if (month > 11) { month = 0; year += 1 }
            }) { Icon(Icons.Default.ChevronRight, null, tint = AoiColors.TextMain) }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth()) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 13.sp, color = AoiColors.TextSub)
            }
        }
        Spacer(Modifier.height(8.dp))

        val firstDay = remember(year, month) {
            Calendar.getInstance().apply { set(year, month, 1) }.get(Calendar.DAY_OF_WEEK) - 1
        }
        val daysInMonth = remember(year, month) {
            Calendar.getInstance().apply { set(year, month, 1) }
                .getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        val cells = mutableListOf<Int>()
        repeat(firstDay) { cells.add(0) }
        for (i in 1..daysInMonth) cells.add(i)
        while (cells.size % 7 != 0) cells.add(0)

        cells.chunked(7).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { d ->
                    if (d == 0) {
                        Spacer(Modifier.weight(1f).height(38.dp))
                    } else {
                        val dateStr = fmtDate(year, month, d)
                        val isSel = dateStr == selected
                        Box(
                            Modifier.weight(1f).height(38.dp).clickable { selected = dateStr },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .background(if (isSel) AoiColors.Green else Color.Transparent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "$d",
                                    fontSize = 14.sp,
                                    color = if (isSel) Color.White else AoiColors.TextMain,
                                    fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AoiButton("取消", Modifier.weight(1f), background = Color.White, textColor = AoiColors.TextSub, onClick = onDismiss)
            AoiButton("确定", Modifier.weight(1f)) { onConfirm(selected) }
        }
    }
}

/** 账户选择 */
@Composable
private fun AccountPickerSheet(vm: AppViewModel, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("选择账户")
        if (vm.accounts.isEmpty()) {
            Text(
                "暂无账户，请先在首页添加账户",
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                textAlign = TextAlign.Center,
                color = AoiColors.TextSub,
                fontSize = 14.sp
            )
        }
        vm.accounts.forEach { acc ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .clickable { onPick(acc.name) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(iconFor(vm.accountTypeOf(acc.typeId).icon), null, tint = AoiColors.Green, modifier = Modifier.size(20.dp))
                Text(acc.name, fontSize = 16.sp, color = AoiColors.TextMain, modifier = Modifier.weight(1f).padding(start = 12.dp))
                Text(formatMoney(acc.balance), fontSize = 14.sp, color = AoiColors.TextSub)
            }
        }
    }
}

/** 分类选择（含新增） */
@Composable
private fun CategoryPickerSheet(vm: AppViewModel, onDismiss: () -> Unit, onPick: (String, String) -> Unit) {
    var newName by remember { mutableStateOf("") }
    var newIcon by remember { mutableStateOf("folder") }
    var showIconPicker by remember { mutableStateOf(false) }

    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("选择分类")

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .background(AoiColors.GreenLight, RoundedCornerShape(12.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(12.dp))
                    .clickable { showIconPicker = true },
                contentAlignment = Alignment.Center
            ) { Icon(iconFor(newIcon), null, tint = AoiColors.Green, modifier = Modifier.size(20.dp)) }

            Spacer(Modifier.width(8.dp))
            AoiInput(
                value = newName,
                onValueChange = { newName = it },
                placeholder = "新增分类名称...",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            AoiButton("添加", Modifier.width(68.dp)) {
                vm.addCategory(newName.trim(), newIcon)
                newName = ""
            }
        }
        Spacer(Modifier.height(12.dp))

        vm.categoryTree.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { cat ->
                    Column(
                        Modifier.weight(1f).clickable { onPick(cat.name, cat.icon) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .background(AoiColors.GreenLight, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) { Icon(iconFor(cat.icon), null, tint = AoiColors.Green) }
                        Text(cat.name, fontSize = 12.sp, color = AoiColors.TextMain, modifier = Modifier.padding(top = 6.dp))
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(15.dp))
        }
    }

    if (showIconPicker) IconPickerSheet(newIcon) { newIcon = it; showIconPicker = false }
}

/** 标签选择（当前分类下） */
@Composable
private fun TagPickerSheet(vm: AppViewModel, categoryName: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val cat = vm.categoryTree.firstOrNull { it.name == categoryName }
    var newTag by remember { mutableStateOf("") }

    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("选择标签")

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AoiInput(
                value = newTag,
                onValueChange = { newTag = it },
                placeholder = "为当前分类新增标签...",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            AoiButton("添加", Modifier.width(68.dp)) {
                cat?.let { vm.addTag(it.id, newTag.trim(), "folder") }
                newTag = ""
            }
        }
        Spacer(Modifier.height(12.dp))

        (cat?.tags ?: emptyList()).chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tag ->
                    Column(
                        Modifier.weight(1f).clickable { onPick(tag.name) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(46.dp).background(AoiColors.GreenLight, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) { Icon(iconFor(tag.icon), null, tint = AoiColors.Green) }
                        Text(tag.name, fontSize = 12.sp, color = AoiColors.TextMain, modifier = Modifier.padding(top = 6.dp))
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(15.dp))
        }
    }
}

/** 图标选择 */
@Composable
fun IconPickerSheet(current: String, onDismiss: () -> Unit = {}, onPick: (String) -> Unit) {
    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("选择图标")
        ICON_LIST.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { iconName ->
                    val selected = iconName == current
                    Box(
                        Modifier.weight(1f).clickable { onPick(iconName) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .background(AoiColors.GreenLight, RoundedCornerShape(12.dp))
                                .then(
                                    if (selected) Modifier.border(2.dp, AoiColors.Green, RoundedCornerShape(12.dp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) { Icon(iconFor(iconName), null, tint = AoiColors.Green) }
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(15.dp))
        }
    }
}

/** 添加账户 */
@Composable
fun AddAccountSheet(vm: AppViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("") }
    var typeId by remember { mutableStateOf(vm.accountTypes.firstOrNull()?.id ?: "") }

    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("添加新账户")

        Text("账户名称", fontSize = 14.sp, color = AoiColors.TextSub, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp),
            placeholder = { Text("例如：工商银行") },
            singleLine = true
        )

        Text("账户类型", fontSize = 14.sp, color = AoiColors.TextSub, modifier = Modifier.padding(bottom = 8.dp))
        Column(Modifier.fillMaxWidth().padding(bottom = 15.dp)) {
            vm.accountTypes.forEach { t ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .background(
                            if (t.id == typeId) AoiColors.GreenLight else Color.White,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { typeId = t.id }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(iconFor(t.icon), null, tint = AoiColors.Green, modifier = Modifier.size(18.dp))
                    Text(t.name, fontSize = 15.sp, color = AoiColors.TextMain, modifier = Modifier.padding(start = 10.dp))
                }
            }
        }

        Text("初始余额 (元)", fontSize = 14.sp, color = AoiColors.TextSub, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = balance,
            onValueChange = { balance = it },
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            placeholder = { Text("0.00") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AoiButton("取消", Modifier.weight(1f), background = Color.White, textColor = AoiColors.TextSub, onClick = onDismiss)
            AoiButton("添加", Modifier.weight(1f)) {
                vm.addAccount(name.trim(), typeId, balance.toDoubleOrNull() ?: 0.0)
                onDismiss()
            }
        }
    }
}

/** 编辑账户余额 */
@Composable
fun EditAccountSheet(vm: AppViewModel, accountId: String, onDismiss: () -> Unit) {
    val acc = vm.accounts.firstOrNull { it.id == accountId } ?: return
    var balance by remember { mutableStateOf("%.2f".format(acc.balance)) }

    BottomSheet(onDismiss) {
        SheetHandle()
        SheetTitle("调整账户")
        Text("${acc.name} 当前余额", fontSize = 14.sp, color = AoiColors.TextSub, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = balance,
            onValueChange = { balance = it },
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        Text(
            "注：调整差额将自动生成一条“余额校准”记录。",
            fontSize = 12.sp, color = AoiColors.TextSub, modifier = Modifier.padding(bottom = 20.dp)
        )
        AoiButton("保存余额调整", Modifier.fillMaxWidth()) {
            balance.toDoubleOrNull()?.let { vm.updateAccountBalance(accountId, it) }
            onDismiss()
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AoiButton("取消", Modifier.weight(1f), background = Color.White, textColor = AoiColors.TextSub, onClick = onDismiss)
            AoiButton(
                "删除账户", Modifier.weight(1f),
                background = Color.White, textColor = AoiColors.Orange
            ) {
                vm.deleteAccount(accountId)
                onDismiss()
            }
        }
    }
}