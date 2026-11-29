package com.silviticas.dumplings.ui.style

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 锁密码位数，全项目唯一来源 */
const val PIN_LENGTH = 6

/** 错误态颜色 */
private val ErrorRed = Color(0xFFC2453D)

/* 键位尺寸：64dp 直径 + 16dp 间距 = 224dp 键区宽，三列圆心等距。 */
private val KeySize = 64.dp
private val KeyGap = 16.dp
private val KeyRowGap = 16.dp

/**
 * 液体玻璃圆点条。
 *
 * - 已输入的位填充为深色实心，未输入是极淡的灰色空心圈
 * - [shakeTrigger] 每次自增会触发一次整排左右抖动
 * - [error] 为 true 时整排变红，配合抖动给出"输错了"的信号
 */
@Composable
fun PinDots(
    filled: Int,
    modifier: Modifier = Modifier,
    length: Int = PIN_LENGTH,
    shakeTrigger: Int = 0,
    error: Boolean = false
) {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger == 0) return@LaunchedEffect
        // 6 段等比衰减，收尾更稳
        listOf(10f, -10f, 7f, -7f, 4f, 0f).forEach { target ->
            offsetX.animateTo(target, tween(durationMillis = 45))
        }
    }

    val filledColor by animateColorAsState(
        targetValue = if (error) ErrorRed else Palette.TextPrimary,
        animationSpec = tween(durationMillis = 200),
        label = "pinDotColor"
    )
    val emptyColor by animateColorAsState(
        targetValue = if (error) ErrorRed.copy(alpha = 0.45f) else Color(0x336B7280),
        animationSpec = tween(durationMillis = 200),
        label = "pinDotEmptyColor"
    )
    // 错误时点略微胀大，让"错"这个信号更硬
    val dotScale = if (error) 1.04f else 1f

    Row(
        modifier = modifier.graphicsLayer { translationX = offsetX.value },
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length) { index ->
            val isFilled = index < filled
            Box(
                modifier = Modifier
                    .size((if (isFilled) 14.dp else 13.dp) * dotScale)
                    .clip(CircleShape)
                    .background(if (isFilled) filledColor else emptyColor)
            )
        }
    }
}

/**
 * PIN 数字键盘。
 *
 * 3×4 固定网格：前三行 1-9，第四行只有 0（左右留空，保持三列节奏）。
 * 右侧删除键已按需求移除。
 *
 * 视觉是圆形液体玻璃：半透灰白底 + 顶部受光渐变 + 左上柔光点，无边框。
 * 按下先下压到 0.92，松手弹到 1.03 再回落 1.0——压下去再弹回来，不是单纯缩小。
 */
@Composable
fun PinKeypad(
    onDigit: (Char) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                row.forEach { digit ->
                    PinKey(
                        enabled = enabled,
                        onClick = { onDigit(digit) }
                    ) {
                        PinKeyLabel(digit.toString())
                    }
                }
            }
            Spacer(modifier = Modifier.height(KeyRowGap))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
            // 左下留空，与上面两列同宽，保证 0 居中
            Box(modifier = Modifier.size(KeySize))
            PinKey(enabled = enabled, onClick = { onDigit('0') }) {
                PinKeyLabel("0")
            }
            // 右下留空：原删除键的位置，现在按需求取消
            Box(modifier = Modifier.size(KeySize))
        }
    }
}

@Composable
private fun PinKeyLabel(text: String) {
    Text(
        text = text,
        fontFamily = FontFamily.SansSerif,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        color = Palette.TextPrimary
    )
}

@Composable
private fun PinKey(
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(pressed) {
        // 首帧不弹，否则整块键盘一进来就抖一下
        if (!initialized) {
            initialized = true
            if (!pressed) return@LaunchedEffect
        }
        if (pressed) {
            scale.animateTo(0.92f, tween(durationMillis = 110))
        } else {
            scale.animateTo(1.03f, tween(durationMillis = 90))
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .size(KeySize)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(CircleShape)
            // 底层半透灰白，和胶囊同一套 token
            .background(Palette.ChipFillStrong)
            // 顶部受光的竖向渐变，模拟玻璃厚度
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x59FFFFFF),
                        Color(0x1AFFFFFF),
                        Color(0x00FFFFFF)
                    )
                )
            )
            // 左上角柔光点，液体玻璃的高光来源
            .drawBehind {
                val center = Offset(size.width * 0.32f, size.height * 0.24f)
                val radius = size.width * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3DFFFFFF), Color(0x00FFFFFF)),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
