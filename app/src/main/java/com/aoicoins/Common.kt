// ============================================================
// 文件 4: Common.kt  ——  通用组件
// 路径: app/src/main/java/com/aoicoins/Common.kt
// ============================================================
package com.aoicoins

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** 底部弹窗（遮罩 + 圆角面板），自动避开导航栏与输入法 */
@Composable
fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onDismiss)
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = AoiColors.Bg,
                shadowElevation = 10.dp
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 22.dp)
                        .verticalScroll(rememberScrollState()),
                    content = content
                )
            }
        }
    }
}

/** 弹窗顶部拖动条 */
@Composable
fun ColumnScope.SheetHandle() {
    Box(
        Modifier
            .align(Alignment.CenterHorizontally)
            .padding(bottom = 14.dp)
            .size(width = 36.dp, height = 4.dp)
            .background(AoiColors.Border, RoundedCornerShape(2.dp))
    )
}

/** 弹窗标题 */
@Composable
fun SheetTitle(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = AoiColors.TextMain
    )
}

/** 小圆形图标按钮 */
@Composable
fun SmallIconBtn(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { content() }
}

/** 圆角按钮（可选带图标） */
@Composable
fun AoiButton(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = AoiColors.Green,
    textColor: Color = Color.White,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .height(48.dp)
            .clip(shape)
            .background(background)
            .clickable { onClick() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = textColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

/** 简洁圆角输入框（与按钮等高） */
@Composable
fun AoiInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        textStyle = TextStyle(fontSize = 14.sp, color = AoiColors.TextMain),
        cursorBrush = SolidColor(AoiColors.Green),
        decorationBox = { innerTextField ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, AoiColors.Border, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, fontSize = 14.sp, color = AoiColors.Hint)
                }
                innerTextField()
            }
        }
    )
}

/** 卡片容器 */
@Composable
fun AoiCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = shape,
                clip = false,
                ambientColor = Color(0x14000000),
                spotColor = Color(0x14000000)
            )
            .background(AoiColors.Card, shape)
            .border(1.dp, AoiColors.Border, shape)
            .padding(18.dp),
        content = content
    )
}

/** 分隔线 */
@Composable
fun AoiDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(AoiColors.Border))
}
