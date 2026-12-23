// ============================================================
// 文件 2: Theme.kt  ——  颜色常量 + 主题 + 图标映射
// 路径: app/src/main/java/com/aoicoins/Theme.kt
// ============================================================
package com.aoicoins

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

object AoiColors {
    val Bg = Color(0xFFF5F6F1)
    val Card = Color(0xFFFFFFFF)
    val TextMain = Color(0xFF2F332B)
    val TextSub = Color(0xFF8D9486)
    val Green = Color(0xFF7B8F65)
    val GreenDark = Color(0xFF5F7550)
    val GreenLight = Color(0xFFEDF2E7)
    val Orange = Color(0xFFD67E5E)
    val OrangeLight = Color(0xFFFDF3EF)
    val Blue = Color(0xFF7A93B0)
    val BlueLight = Color(0xFFEBF0F5)
    val Border = Color(0xFFECEEE7)
    val GrayInput = Color(0xFFF1F3EC)
    val Selected = Color(0xFFE4EBDD)
    val Hint = Color(0xFFB9BFB3)
}

private val AoiLightColors = lightColorScheme(
    primary = AoiColors.Green,
    onPrimary = Color.White,
    primaryContainer = AoiColors.GreenLight,
    onPrimaryContainer = AoiColors.GreenDark,
    secondary = AoiColors.Blue,
    onSecondary = Color.White,
    secondaryContainer = AoiColors.BlueLight,
    onSecondaryContainer = AoiColors.TextMain,
    tertiary = AoiColors.Orange,
    onTertiary = Color.White,
    background = AoiColors.Bg,
    onBackground = AoiColors.TextMain,
    surface = AoiColors.Card,
    onSurface = AoiColors.TextMain,
    surfaceVariant = AoiColors.GrayInput,
    onSurfaceVariant = AoiColors.TextSub,
    outline = AoiColors.Border,
    outlineVariant = AoiColors.Border,
    error = AoiColors.Orange,
    onError = Color.White
)

private val AoiShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/** 应用统一主题，保证输入框、光标、按钮等默认配色与界面一致 */
@Composable
fun AoiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AoiLightColors,
        shapes = AoiShapes,
        content = content
    )
}

val ICON_LIST = listOf(
    "wallet", "card", "phone", "stock", "house",
    "folder", "water", "shopping", "transport", "toy",
    "entertainment", "star", "burger", "city", "pill", "tissue"
)

fun iconFor(name: String): ImageVector = when (name) {
    "wallet" -> Icons.Default.AccountBalanceWallet
    "card" -> Icons.Default.CreditCard
    "phone" -> Icons.Default.PhoneAndroid
    "stock" -> Icons.Default.ShowChart
    "house" -> Icons.Default.Home
    "water" -> Icons.Default.LocalDrink
    "shopping" -> Icons.Default.ShoppingCart
    "transport" -> Icons.Default.DirectionsCar
    "toy" -> Icons.Default.Toys
    "entertainment" -> Icons.Default.Movie
    "star" -> Icons.Default.Star
    "burger" -> Icons.Default.Fastfood
    "city" -> Icons.Default.LocationCity
    "pill" -> Icons.Default.Medication
    "tissue" -> Icons.Default.Inventory2
    else -> Icons.Default.Folder
}
