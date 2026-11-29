package com.silviticas.dumplings.ui.style

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Soft Glassmorphism 设计令牌。
 *
 * 低饱和、无实线边框、无硬黑阴影：所有层次靠"半透明白 + 极淡软阴影 + 大留白"拉开。
 */

/**
 * 底层柔光景深：低饱和径向光斑叠在浅色渐变上，作为磨砂面板的"背后"。
 */
@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Palette.BackdropTop, Palette.BackdropBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val blueCenter = Offset(w * 0.12f, h * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Palette.GlowBlue, Color.Transparent),
                    center = blueCenter,
                    radius = w * 0.95f
                ),
                radius = w * 0.95f,
                center = blueCenter
            )

            val peachCenter = Offset(w * 0.92f, h * 0.30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Palette.GlowPeach, Color.Transparent),
                    center = peachCenter,
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = peachCenter
            )

            val mintCenter = Offset(w * 0.35f, h * 0.92f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Palette.GlowMint, Color.Transparent),
                    center = mintCenter,
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = mintCenter
            )
        }
    }
}

/**
 * 居中悬浮磨砂面板：半透奶白 + 顶部柔光渐变 + 大范围极淡软阴影，无实线边框。
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = Shapes.PanelCorner
    Box(
        modifier = modifier
            .softShadow(
                shape = shape,
                blur = 26.dp,
                spread = 2.dp,
                offsetY = 8.dp,
                color = Color(0x1F000000)
            )
            .clip(shape)
            .background(Palette.PanelTint)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Palette.PanelSheenTop, Palette.PanelSheenBottom)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            content = content
        )
    }
}

/**
 * 模块标题 + 模块内容。模块之间靠留白分隔，不使用分割线。
 */
@Composable
fun GlassSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, style = Type.SectionTitle)
        Spacer(modifier = Modifier.height(14.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

/**
 * 小圆胶囊按钮。
 */
@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(Shapes.Capsule)
            .background(Palette.ChipFill)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Palette.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = Type.ChipText, maxLines = 1)
    }
}

/**
 * 通栏深色胶囊 CTA 按钮，曲率与面板统一。
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = Shapes.Capsule
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .softShadow(
                shape = shape,
                blur = 14.dp,
                spread = 1.dp,
                offsetY = 4.dp,
                color = Color(0x26000000)
            )
            .clip(shape)
            .background(Palette.Cta)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = Type.CtaText, maxLines = 1)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .softShadow(
                shape = CircleShape,
                blur = 8.dp,
                spread = 0.dp,
                offsetY = 2.dp,
                color = Color(0x1A000000)
            )
            .clip(CircleShape)
            .background(Palette.ActionFill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(19.dp),
            tint = Palette.TextPrimary
        )
    }
}

/**
 * 玻璃质感的输入行：字段名内嵌进输入框，不再单独占一行小灰标题。
 *
 * 空值时字段名以占位形式显示；一旦输入内容就淡出，清空后淡入。
 *
 * @param testTag 打在 BasicTextField 本体上，保证 UI 测试能输入 / 断言文本。
 */
@Composable
fun GlassTextField(
    label: String,
    value: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val hasValue = !value.isNullOrEmpty()
    val placeholderAlpha by animateFloatAsState(
        targetValue = if (hasValue) 0f else 1f,
        animationSpec = tween(
            durationMillis = if (hasValue) 180 else 220,
            easing = FastOutSlowInEasing
        ),
        label = "fieldPlaceholderAlpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.Field)
            .background(Palette.FieldFill)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        BasicTextField(
            value = value ?: "",
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            textStyle = Type.FieldValue,
            singleLine = singleLine,
            minLines = minLines,
            cursorBrush = SolidColor(Palette.TextPrimary),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            decorationBox = { innerTextField ->
                Box {
                    if (placeholderAlpha > 0.01f) {
                        Text(
                            text = label.ifEmpty { hint ?: "" },
                            style = Type.FieldPlaceholder,
                            maxLines = 1,
                            modifier = Modifier.alpha(placeholderAlpha)
                        )
                    }
                    innerTextField()
                }
            }
        )
        trailing?.invoke()
    }
}

/**
 * 下拉式胶囊：胶囊本身 + 右侧箭头整体可点，展开时箭头转 180°。
 */
@Composable
fun GlassDisclosureChip(
    text: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "disclosureRotation"
    )

    Row(
        modifier = modifier
            .clip(Shapes.Capsule)
            .background(if (expanded) Palette.ChipFillStrong else Palette.ChipFill)
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Palette.TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(text = text, style = Type.ChipText, maxLines = 1)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起" else "展开",
            modifier = Modifier
                .size(16.dp)
                .rotate(rotation),
            tint = Palette.TextSecondary
        )
    }
}
