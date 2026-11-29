package com.silviticas.dumplings.ui.style

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 可自定义模糊半径 / 扩散 / 纵向偏移的软阴影。
 *
 * 为什么不用 Modifier.shadow：Compose 的 elevation 阴影只暴露"高度"，
 * 模糊半径和扩散是系统按 elevation 推算的，既对不上 Figma 的 drop shadow，
 * 也无法表达"大范围、极淡"的悬浮感。
 *
 * 实现：以 shape 的真实外轮廓为基准，向外层叠 [rings] 圈**只描边、不填充**的圆角矩形，
 * 越靠外 alpha 越低。
 *
 * 描边是关键：早期版本用的是实心填充的圈，每圈都从本体向外整块填满，16 圈叠在一起时
 * 内侧累计 alpha 恰好收敛到 color.alpha，画出来是一块边缘发虚的灰色实心板
 * （rail / dock 上那圈"灰色长方体"就是它）。改成描边后，离本体越远的像素只被越少的环覆盖，
 * alpha 单调衰减，才是真正的投影。
 *
 * 约束：只支持矩形、圆角矩形、圆形轮廓（RoundedCornerShape / CircleShape / RectangleShape）。
 * 传入 Path 型 Shape 时退化为按边界矩形绘制，圆角为 0。
 */
fun Modifier.softShadow(
    shape: Shape,
    blur: Dp = 24.dp,
    spread: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    color: Color = Color(0x1F000000),
    rings: Int = 16
): Modifier = drawBehind {
    if (color.alpha <= 0f || rings <= 0) return@drawBehind

    val outline = shape.createOutline(size, layoutDirection, this)
    val rect = outline.bounds
    // 注意取的是 Outline.Rounded（graphics.Outline 的圆角子类），
    // 早期这里写成 geometry.RoundRect，那个分支永远不成立、半径恒为 0，
    // 阴影就按直角矩形画出来——这正是 rail / dock 上那圈"灰色长方体"的由来之一。
    val radius = when (outline) {
        is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
        else -> 0f
    }

    val blurPx = blur.toPx()
    val spreadPx = spread.toPx()
    val offsetPx = offsetY.toPx()
    val total = blurPx + spreadPx
    if (total <= 0f) return@drawBehind

    // 胶囊形状的 radius 会给出一个超大的值（如 999dp），先收到短边一半；
    // 之后每一环再按 grow 同步外扩，胶囊才不会被画成圆角矩形
    val maxRadius = size.minDimension / 2f
    val baseRadius = radius.coerceIn(0f, maxRadius)

    // 每一环的厚度：1.6 倍重叠，避免斜边处出现一圈圈可见缝隙
    val step = total / rings
    val strokeWidth = step * 1.6f

    for (i in 0 until rings) {
        // t 从近到远：越近的环离本体越近、alpha 越高
        val t = (i + 1f) / rings
        val grow = total * t
        // 二次衰减近似高斯尾部；乘 3/rings 让整叠的累计 alpha 收敛到 color.alpha
        val ringAlpha = color.alpha * (1f - t) * (1f - t) * 3f / rings
        if (ringAlpha <= 0f) continue

        drawRoundRect(
            color = color.copy(alpha = ringAlpha),
            topLeft = Offset(rect.left - grow, rect.top - grow + offsetPx),
            size = Size(rect.width + grow * 2f, rect.height + grow * 2f),
            cornerRadius = CornerRadius(baseRadius + grow, baseRadius + grow),
            style = Stroke(width = strokeWidth)
        )
    }
}
