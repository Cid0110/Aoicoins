// ============================================================
// 文件 1: Models.kt  ——  数据模型 + JSON 序列化 + 默认数据
// 路径: app/src/main/java/com/aoicoins/Models.kt
// ============================================================
package com.aoicoins

import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

// ---------- 账户类型 ----------
data class AccountType(val id: String, val name: String, val icon: String) {
    fun toJson() = JSONObject().put("id", id).put("name", name).put("icon", icon)
    companion object {
        fun fromJson(o: JSONObject) = AccountType(
            o.optString("id", "t_${System.currentTimeMillis()}"),
            o.optString("name", "类型"),
            o.optString("icon", "wallet")
        )
    }
}

// ---------- 账户 ----------
data class Account(val id: String, val name: String, val typeId: String, val balance: Double) {
    fun toJson() = JSONObject().put("id", id).put("name", name)
        .put("typeId", typeId).put("balance", balance)
    companion object {
        fun fromJson(o: JSONObject) = Account(
            o.optString("id", "a_${System.currentTimeMillis()}"),
            o.optString("name", "账户"),
            o.optString("typeId", "t1"),
            o.optDouble("balance", 0.0)
        )
    }
}

// ---------- 标签 / 分类通用「名称+图标」 ----------
data class TagItem(val name: String, val icon: String = "folder") {
    fun toJson() = JSONObject().put("name", name).put("icon", icon)
    companion object {
        fun fromJson(o: JSONObject) = TagItem(
            o.optString("name", "标签"),
            o.optString("icon", "folder")
        )
        fun fromString(s: String) = TagItem(s, "folder")
    }
}

// ---------- 分类（含子标签） ----------
data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val tags: List<TagItem>
) {
    fun toJson(): JSONObject {
        val arr = JSONArray()
        tags.forEach { arr.put(it.toJson()) }
        return JSONObject().put("id", id).put("name", name).put("icon", icon).put("tags", arr)
    }
    companion object {
        fun fromJson(o: JSONObject): Category {
            val tags = mutableListOf<TagItem>()
            val arr = o.optJSONArray("tags") ?: JSONArray()
            for (i in 0 until arr.length()) {
                when (val v = arr.opt(i)) {
                    is JSONObject -> tags.add(TagItem.fromJson(v))
                    is String -> tags.add(TagItem.fromString(v))
                }
            }
            return Category(
                o.optString("id", "c_${System.currentTimeMillis()}"),
                o.optString("name", "未命名"),
                o.optString("icon", "folder"),
                tags
            )
        }
    }
}

// ---------- 交易记录 ----------
data class Transaction(
    val id: Long,
    val date: String,
    val name: String,
    val type: String,          // expense / income / transfer
    val category: String,
    val amount: Double,
    val note: String,
    val accountName: String,
    val tag: String
) {
    fun toJson() = JSONObject()
        .put("id", id).put("date", date).put("name", name).put("type", type)
        .put("category", category).put("amount", amount).put("note", note)
        .put("accountName", accountName).put("tag", tag)

    companion object {
        fun fromJson(o: JSONObject) = Transaction(
            o.optLong("id", 0),
            o.optString("date", ""),
            o.optString("name", ""),
            o.optString("type", "expense"),
            o.optString("category", "未分类"),
            o.optDouble("amount", 0.0),
            o.optString("note", ""),
            o.optString("accountName", ""),
            o.optString("tag", "无")
        )
    }
}

// ---------- 导入结果 ----------
data class ImportResult(val success: Boolean, val message: String)

// ---------- 统计筛选条件 ----------
data class TxFilter(
    val kind: String,       // period / category / tag
    val mode: String,       // month / year
    val year: Int,
    val month: Int?,        // null = 按年
    val value: String = ""
)

// ---------- 统计聚合结果 ----------
data class AggItem(val name: String, val expense: Double, val income: Double)
data class AggResult(val items: List<AggItem>, val totalExpense: Double, val totalIncome: Double)

// ============ 工具函数 ============
fun todayStr(): String {
    val c = Calendar.getInstance()
    return String.format(
        Locale.US, "%04d-%02d-%02d",
        c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
    )
}

fun fmtDate(y: Int, m: Int, d: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)

fun parseDateParts(date: String): Triple<Int, Int, Int>? {
    val p = date.split("-")
    if (p.size < 3) return null
    val y = p[0].toIntOrNull() ?: return null
    val m = p[1].toIntOrNull() ?: return null
    val d = p[2].toIntOrNull() ?: return null
    return Triple(y, m - 1, d)
}

fun formatMoney(v: Double): String {
    return "¥" + String.format(Locale.US, "%,.2f", v)
}

fun formatShort(v: Double): String = when {
    v >= 1_000_000 -> String.format(Locale.US, "%.1fm", v / 1_000_000)
    v >= 10_000 -> String.format(Locale.US, "%.0fk", v / 1000)
    v >= 1000 -> String.format(Locale.US, "%.1fk", v / 1000)
    else -> String.format(Locale.US, "%.0f", v)
}

// ============ 默认数据 ============
val DEFAULT_ACCOUNT_TYPES = listOf(
    AccountType("t1", "现金", "wallet"),
    AccountType("t2", "储蓄", "card"),
    AccountType("t3", "电子", "phone"),
    AccountType("t4", "投资", "stock"),
    AccountType("t5", "信用", "card")
)

val DEFAULT_CATEGORY_TREE = listOf(
    Category("c1", "饮食", "burger", listOf(
        TagItem("水"), TagItem("饮料"), TagItem("零食"),
        TagItem("外卖"), TagItem("聚餐")
    )),
    Category("c2", "交通", "transport", listOf(
        TagItem("公交"), TagItem("打车"), TagItem("共享单车")
    )),
    Category("c3", "购物", "shopping", listOf(
        TagItem("大额消费"), TagItem("日常用品")
    )),
    Category("c_uncategorized", "未分类", "folder", listOf(
        TagItem("无"), TagItem("其它")
    ))
)

val DEFAULT_ACCOUNTS = listOf(
    Account("a1", "钱包", "t1", 100.00),
    Account("a2", "招商银行", "t2", 5000.00),
    Account("a3", "支付宝", "t3", 1200.00),
    Account("a4", "微信", "t3", 800.00)
)

fun defaultTransactions(): List<Transaction> {
    val now = Calendar.getInstance()
    fun d(offset: Int): String {
        val c = now.clone() as Calendar
        c.add(Calendar.DAY_OF_MONTH, -offset)
        return fmtDate(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
    }
    return listOf(
        Transaction(1, d(0), "买水", "expense", "饮食", 3.00, "矿泉水", "钱包", "水"),
        Transaction(2, d(1), "外卖", "expense", "饮食", 45.00, "午饭", "支付宝", "外卖"),
        Transaction(3, d(2), "工资", "income", "未分类", 10000.00, "发工资", "招商银行", "无"),
        Transaction(4, d(7), "打车", "expense", "交通", 50.00, "去机场", "微信", "打车"),
        Transaction(5, d(16), "买衣服", "expense", "购物", 500.00, "秋装", "招商银行", "大额消费")
    )
}