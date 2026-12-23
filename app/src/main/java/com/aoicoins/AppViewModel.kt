// ============================================================
// 文件 3: AppViewModel.kt  ——  全部业务逻辑与状态
// 路径: app/src/main/java/com/aoicoins/AppViewModel.kt
// ============================================================
package com.aoicoins

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import kotlin.math.abs

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val dataFile = File(app.filesDir, "aoi_coins.json")

    // ---------------- 数据 ----------------
    var transactions by mutableStateOf(listOf<Transaction>()); private set
    var accounts by mutableStateOf(listOf<Account>()); private set
    var accountTypes by mutableStateOf(listOf<AccountType>()); private set
    var categoryTree by mutableStateOf(listOf<Category>()); private set

    // ---------------- 首页日历 ----------------
    var calYear by mutableIntStateOf(0)
    var calMonth by mutableIntStateOf(0)
    var selectedDateStr by mutableStateOf("")

    // ---------------- 统计 ----------------
    var statsMode1 by mutableStateOf("month")
    var statsMode2 by mutableStateOf("month")
    var statsMode3 by mutableStateOf("month")
    var stats1Year by mutableIntStateOf(0)
    var stats2Year by mutableIntStateOf(0)
    var stats2Month by mutableIntStateOf(0)
    var stats3Year by mutableIntStateOf(0)
    var stats3Month by mutableIntStateOf(0)

    // ---------------- 交易页 ----------------
    var transactionListFilter by mutableStateOf<TxFilter?>(null)
    var transactionSortMode by mutableStateOf("date")
    var multiSelect by mutableStateOf(false)
    var selectedTxIds by mutableStateOf(setOf<Long>())

    // ---------------- 新增页 ----------------
    var addPageOpen by mutableStateOf(false)
    var editingTxId by mutableStateOf<Long?>(null)

    // ---------------- 其它 ----------------
    var currentTab by mutableStateOf("home")
    var dataRevision by mutableIntStateOf(0); private set
    var lastUsedCategory by mutableStateOf(TagItem("未分类", "folder"))
    var lastUsedTag by mutableStateOf(TagItem("无", "folder"))
    var toastMessage by mutableStateOf<String?>(null)

    init { load() }

    // ============================================================
    // 持久化
    // ============================================================
    private fun load() {
        val root = runCatching {
            if (dataFile.exists()) JSONObject(dataFile.readText(Charsets.UTF_8)) else null
        }.getOrNull()

        if (root != null && root.has("transactions")) {
            transactions = root.optJSONArray("transactions")?.let { arr ->
                (0 until arr.length()).map { Transaction.fromJson(arr.getJSONObject(it)) }
            } ?: emptyList()

            accounts = root.optJSONArray("accounts")?.let { arr ->
                (0 until arr.length()).map { Account.fromJson(arr.getJSONObject(it)) }
            } ?: DEFAULT_ACCOUNTS

            accountTypes = root.optJSONArray("accountTypes")?.let { arr ->
                (0 until arr.length()).map { AccountType.fromJson(arr.getJSONObject(it)) }
            }?.takeIf { it.isNotEmpty() } ?: DEFAULT_ACCOUNT_TYPES

            categoryTree = root.optJSONArray("categoryTree")?.let { arr ->
                (0 until arr.length()).map { Category.fromJson(arr.getJSONObject(it)) }
            } ?: DEFAULT_CATEGORY_TREE
        } else {
            transactions = defaultTransactions()
            accounts = DEFAULT_ACCOUNTS
            accountTypes = DEFAULT_ACCOUNT_TYPES
            categoryTree = DEFAULT_CATEGORY_TREE
            save()
        }

        // 用当前日期初始化日历 / 统计的时间窗口
        val now = Calendar.getInstance()
        calYear = now.get(Calendar.YEAR)
        calMonth = now.get(Calendar.MONTH)
        selectedDateStr = todayStr()
        stats1Year = calYear
        stats2Year = calYear; stats2Month = calMonth
        stats3Year = calYear; stats3Month = calMonth
    }

    private fun buildRootJson(): JSONObject {
        val root = JSONObject()
        root.put("app", "aoicoins")
        root.put("version", DATA_VERSION)
        root.put("transactions", JSONArray(transactions.map { it.toJson() }))
        root.put("accounts", JSONArray(accounts.map { it.toJson() }))
        root.put("accountTypes", JSONArray(accountTypes.map { it.toJson() }))
        root.put("categoryTree", JSONArray(categoryTree.map { it.toJson() }))
        return root
    }

    /** 返回是否写入成功，先写临时文件再替换，避免写入中途损坏原数据 */
    fun save(): Boolean = runCatching {
        val text = buildRootJson().toString()
        val tmp = File(dataFile.parentFile, "${dataFile.name}.tmp")
        tmp.writeText(text, Charsets.UTF_8)
        if (!tmp.renameTo(dataFile)) {
            dataFile.writeText(text, Charsets.UTF_8)
            tmp.delete()
        }
        true
    }.getOrDefault(false)

    fun toast(msg: String) { toastMessage = msg }

    // ============================================================
    // 数据导出 / 导入（JSON）
    // ============================================================
    fun exportFileName(): String {
        val now = Calendar.getInstance()
        return String.format(
            java.util.Locale.US,
            "aoicoins_%04d%02d%02d_%02d%02d%02d.json",
            now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
            now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND)
        )
    }

    fun exportJson(): String {
        val root = buildRootJson()
        val now = Calendar.getInstance()
        root.put(
            "exportedAt",
            String.format(
                java.util.Locale.US, "%04d-%02d-%02d %02d:%02d:%02d",
                now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND)
            )
        )
        return root.toString(2)
    }

    /**
     * 导入 JSON 文本。校验全部通过后才替换内存数据并落盘，避免只导入一部分。
     * 兼容旧版仅含 transactions 的备份（其余字段回退为默认值）。
     */
    fun importJson(rawText: String): ImportResult {
        val text = rawText.trim().removePrefix("\uFEFF").trim()
        if (text.isEmpty()) return ImportResult(false, "导入失败：文件内容为空")

        val root = runCatching { JSONObject(text) }.getOrNull()
            ?: return ImportResult(false, "导入失败：不是有效的 JSON 文件")

        val txArr = root.optJSONArray("transactions")
            ?: return ImportResult(false, "导入失败：缺少 transactions 字段，不是本应用导出的备份")

        return runCatching {
            // 交易 id 用于列表 key，必须唯一；缺失或重复时自动分配新 id
            val usedIds = HashSet<Long>()
            var nextAutoId = System.currentTimeMillis()
            val newTransactions = txArr.toObjectList("transactions").mapIndexed { i, o ->
                val tx = Transaction.fromJson(o)
                if (parseDateParts(tx.date) == null) {
                    throw IllegalArgumentException("第 ${i + 1} 条交易的日期格式不正确：${tx.date}")
                }
                if (!tx.amount.isFinite() || tx.amount < 0) {
                    throw IllegalArgumentException("第 ${i + 1} 条交易的金额不合法")
                }
                if (tx.type !in setOf("expense", "income", "transfer")) {
                    throw IllegalArgumentException("第 ${i + 1} 条交易的类型不合法：${tx.type}")
                }
                val id = if (tx.id > 0 && usedIds.add(tx.id)) {
                    tx.id
                } else {
                    while (!usedIds.add(nextAutoId)) nextAutoId++
                    nextAutoId++
                }
                tx.copy(id = id)
            }

            val parsedAccounts = root.optJSONArray("accounts")?.toObjectList("accounts")
                ?.takeIf { it.isNotEmpty() }
                ?.map { Account.fromJson(it) }
                ?.takeIf { list -> list.any { it.name.isNotBlank() } }
            val parsedTypes = root.optJSONArray("accountTypes")?.toObjectList("accountTypes")
                ?.takeIf { it.isNotEmpty() }
                ?.map { AccountType.fromJson(it) }
            val parsedCategories = root.optJSONArray("categoryTree")?.toObjectList("categoryTree")
                ?.takeIf { it.isNotEmpty() }
                ?.map { Category.fromJson(it) }

            val newAccounts = parsedAccounts ?: DEFAULT_ACCOUNTS
            val newTypes = parsedTypes ?: DEFAULT_ACCOUNT_TYPES
            val newCategories = parsedCategories ?: DEFAULT_CATEGORY_TREE

            // 全部校验通过，提交
            transactions = newTransactions
            accounts = newAccounts
            accountTypes = newTypes
            categoryTree = newCategories

            // 重置依赖旧数据的界面状态
            transactionListFilter = null
            transactionSortMode = "date"
            multiSelect = false
            selectedTxIds = emptySet()
            addPageOpen = false
            editingTxId = null
            lastUsedCategory = TagItem("未分类", "folder")
            lastUsedTag = TagItem("无", "folder")

            val now = Calendar.getInstance()
            calYear = now.get(Calendar.YEAR)
            calMonth = now.get(Calendar.MONTH)
            selectedDateStr = todayStr()
            stats1Year = calYear
            stats2Year = calYear; stats2Month = calMonth
            stats3Year = calYear; stats3Month = calMonth
            dataRevision++

            if (!save()) {
                ImportResult(false, "导入失败：数据已载入但写入本地失败，请检查存储空间")
            } else {
                ImportResult(
                    true,
                    "导入成功：${newTransactions.size} 条交易、${newAccounts.size} 个账户"
                )
            }
        }.getOrElse { e ->
            ImportResult(false, "导入失败：${e.message ?: "数据格式不正确"}")
        }
    }

    private fun JSONArray.toObjectList(field: String): List<JSONObject> {
        val result = ArrayList<JSONObject>(length())
        for (i in 0 until length()) {
            val o = optJSONObject(i)
                ?: throw IllegalArgumentException("$field 第 ${i + 1} 项不是对象")
            result.add(o)
        }
        return result
    }

    companion object {
        private const val DATA_VERSION = 1
    }

    // ============================================================
    // 账户 / 类型
    // ============================================================
    fun totalBalance(): Double = accounts.sumOf { it.balance }

    fun accountTypeOf(typeId: String): AccountType =
        accountTypes.firstOrNull { it.id == typeId } ?: AccountType("", "未知", "wallet")

    fun addAccount(name: String, typeId: String, balance: Double) {
        if (name.isBlank()) { toast("请输入账户名称"); return }
        accounts = accounts + Account("a_${System.currentTimeMillis()}", name, typeId, balance)
        save()
    }

    fun updateAccountBalance(id: String, newBalance: Double) {
        val acc = accounts.firstOrNull { it.id == id } ?: return
        val diff = newBalance - acc.balance
        if (diff == 0.0) return
        val tx = Transaction(
            id = System.currentTimeMillis(),
            date = todayStr(),
            name = "余额校准",
            type = "transfer",
            category = "未分类",
            amount = abs(diff),
            note = "原¥${"%.2f".format(acc.balance)} 调为 ¥${"%.2f".format(newBalance)}",
            accountName = acc.name,
            tag = "无"
        )
        transactions = listOf(tx) + transactions
        accounts = accounts.map { if (it.id == id) it.copy(balance = newBalance) else it }
        save()
    }

    fun deleteAccount(id: String) {
        accounts = accounts.filter { it.id != id }
        save()
    }

    fun addAccountType(name: String, icon: String) {
        if (name.isBlank()) { toast("请输入类型名称"); return }
        if (accountTypes.any { it.name == name }) { toast("类型已存在"); return }
        accountTypes = accountTypes + AccountType("t_${System.currentTimeMillis()}", name, icon)
        save()
    }

    fun deleteAccountType(id: String) {
        if (accounts.any { it.typeId == id }) { toast("无法删除：仍有账户在使用"); return }
        accountTypes = accountTypes.filter { it.id != id }
        save()
    }

    // ============================================================
    // 分类 / 标签
    // ============================================================
    fun addCategory(name: String, icon: String) {
        if (name.isBlank()) { toast("请输入分类名称"); return }
        if (categoryTree.any { it.name == name }) { toast("分类已存在"); return }
        categoryTree = categoryTree + Category(
            "c_${System.currentTimeMillis()}", name, icon, emptyList()
        )
        save()
    }

    fun removeCategory(id: String) {
        val cat = categoryTree.firstOrNull { it.id == id } ?: return
        if (cat.name == "未分类") return
        categoryTree = categoryTree.filter { it.id != id }
        save()
    }

    fun addTag(catId: String, tagName: String, icon: String = "folder") {
        if (tagName.isBlank()) { toast("请输入标签名称"); return }
        categoryTree = categoryTree.map { cat ->
            if (cat.id != catId) cat
            else if (cat.tags.any { it.name == tagName }) cat
            else cat.copy(tags = cat.tags + TagItem(tagName, icon))
        }
        save()
    }

    fun removeTag(catId: String, tagName: String) {
        categoryTree = categoryTree.map { cat ->
            if (cat.id != catId) cat
            else cat.copy(tags = cat.tags.filter { it.name != tagName })
        }
        save()
    }

    fun categoryIconOf(name: String): String =
        categoryTree.firstOrNull { it.name == name }?.icon ?: "folder"

    // ============================================================
    // 交易
    // ============================================================
    private fun applyToBalance(accountName: String, type: String, amount: Double) {
        val delta = when (type) {
            "expense" -> -amount
            "income" -> amount
            else -> 0.0
        }
        accounts = accounts.map {
            if (it.name == accountName) it.copy(balance = it.balance + delta) else it
        }
    }

    fun saveTransaction(tx: Transaction) {
        val editing = editingTxId
        if (editing != null) {
            val old = transactions.firstOrNull { it.id == editing }
            if (old != null) applyToBalance(old.accountName, old.type, -old.amount)
            transactions = transactions.map {
                if (it.id == editing) tx.copy(id = editing) else it
            }
        } else {
            transactions = listOf(tx) + transactions
        }
        applyToBalance(tx.accountName, tx.type, tx.amount)
        lastUsedCategory = TagItem(tx.category, categoryIconOf(tx.category))
        lastUsedTag = TagItem(tx.tag, "folder")
        save()
        closeAddPage()
    }

    fun deleteTransactions(ids: Set<Long>) {
        ids.forEach { id ->
            val tx = transactions.firstOrNull { it.id == id } ?: return@forEach
            applyToBalance(tx.accountName, tx.type, -tx.amount)
        }
        transactions = transactions.filter { it.id !in ids }
        save()
    }

    fun openAddPage(txId: Long?) {
        editingTxId = txId
        addPageOpen = true
    }

    fun closeAddPage() {
        addPageOpen = false
        editingTxId = null
    }

    fun transactionsOnDate(dateStr: String): List<Transaction> =
        transactions.filter { it.date == dateStr }

    /**
     * 名称历史：名称包含输入内容的交易，同名只保留最近一条，按日期 / id 倒序取最近若干条。
     * 用于新增交易时自动补全账户、分类、标签和金额。
     */
    fun nameSuggestions(query: String, limit: Int = 6): List<Transaction> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val sorted = transactions
            .filter { it.name.isNotBlank() && it.name.contains(q, ignoreCase = true) }
            .sortedWith(
                compareByDescending<Transaction> { it.date }
                    .thenByDescending { it.id }
            )
        val seenNames = HashSet<String>()
        val result = ArrayList<Transaction>(limit)
        for (tx in sorted) {
            if (seenNames.add(tx.name.trim())) {
                result.add(tx)
                if (result.size >= limit) break
            }
        }
        return result
    }

    // ============================================================
    // 交易列表筛选 / 排序
    // ============================================================
    fun filteredTransactions(): List<Transaction> {
        val f = transactionListFilter ?: return transactions
        return transactions.filter { t ->
            if (t.type == "transfer") return@filter false
            val parts = parseDateParts(t.date) ?: return@filter false
            val (y, m) = parts.first to parts.second
            if (y != f.year) return@filter false
            if (f.mode == "month" && m != f.month) return@filter false
            when (f.kind) {
                "period" -> true
                "category" -> t.category.ifBlank { "未分类" } == f.value
                "tag" -> (if (t.tag.isNotBlank() && t.tag != "无") t.tag else "未分类") == f.value
                else -> true
            }
        }
    }

    fun sortedFilteredTransactions(): List<Transaction> {
        val list = filteredTransactions().toMutableList()
        val canSort = transactionListFilter?.kind == "category" ||
                transactionListFilter?.kind == "tag"
        if (canSort && transactionSortMode == "amount") {
            list.sortWith(
                compareByDescending<Transaction> { it.amount }
                    .thenByDescending { it.date }
                    .thenByDescending { it.id }
            )
        } else {
            list.sortWith(
                compareByDescending<Transaction> { it.date }
                    .thenByDescending { it.id }
            )
        }
        return list
    }

    fun openStatsPeriodTransactions(mode: String, year: Int, month: Int?) {
        transactionListFilter = TxFilter("period", mode, year, if (mode == "month") month else null)
        transactionSortMode = "date"
        currentTab = "transactions"
    }

    fun openStatsRatioTransactions(kind: String, value: String, year: Int, month: Int?, mode: String) {
        transactionListFilter = TxFilter(kind, mode, year, if (mode == "month") month else null, value)
        transactionSortMode = "date"
        currentTab = "transactions"
    }

    fun clearTransactionFilter() {
        transactionListFilter = null
        transactionSortMode = "date"
    }

    // ============================================================
    // 日历 / 统计导航
    // ============================================================
    fun changeMonth(offset: Int) {
        var m = calMonth + offset
        var y = calYear
        if (m < 0) { m = 11; y-- } else if (m > 11) { m = 0; y++ }
        calMonth = m; calYear = y
        selectedDateStr = fmtDate(y, m, 1)
    }

    fun selectDate(dateStr: String) { selectedDateStr = dateStr }

    fun changeStats1Period(delta: Int) {
        val maxYear = Calendar.getInstance().get(Calendar.YEAR)
        val ny = stats1Year + delta
        if (ny > maxYear) return
        stats1Year = ny
    }

    fun changeStatsPeriod(chartId: Int, delta: Int) {
        val maxYear = Calendar.getInstance().get(Calendar.YEAR)
        if (chartId == 2) {
            if (statsMode2 == "month") {
                var y = stats2Year; var m = stats2Month + delta
                if (m < 0) { m = 11; y-- } else if (m > 11) { m = 0; y++ }
                if (y > maxYear) return
                stats2Year = y; stats2Month = m
            } else {
                if (stats2Year + delta > maxYear) return
                stats2Year += delta
            }
        } else if (chartId == 3) {
            if (statsMode3 == "month") {
                var y = stats3Year; var m = stats3Month + delta
                if (m < 0) { m = 11; y-- } else if (m > 11) { m = 0; y++ }
                if (y > maxYear) return
                stats3Year = y; stats3Month = m
            } else {
                if (stats3Year + delta > maxYear) return
                stats3Year += delta
            }
        }
    }

    // ============================================================
    // 统计聚合
    // ============================================================
    fun aggregatePeriod(
        mode: String, year: Int, month: Int,
        getKey: (Transaction) -> String
    ): AggResult {
        val map = LinkedHashMap<String, DoubleArray>()
        var totalExpense = 0.0
        var totalIncome = 0.0
        transactions.forEach { t ->
            val parts = parseDateParts(t.date) ?: return@forEach
            val y = parts.first; val m = parts.second
            if (y != year) return@forEach
            if (mode == "month" && m != month) return@forEach
            if (t.type != "expense" && t.type != "income") return@forEach
            val key = getKey(t).ifBlank { "未分类" }
            val arr = map.getOrPut(key) { doubleArrayOf(0.0, 0.0) }
            if (t.type == "expense") { arr[0] += t.amount; totalExpense += t.amount }
            else { arr[1] += t.amount; totalIncome += t.amount }
        }
        val items = map.map { AggItem(it.key, it.value[0], it.value[1]) }
        return AggResult(items, totalExpense, totalIncome)
    }
}