package com.silviticas.dumplings.ui.style

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 全项目唯一的颜色令牌。
 *
 * 合并前有两套并行令牌（iCost 页面一套、Glass 页面一套），同一个文件里还会混用，
 * 改一次设计要改两处、两边 hex 也会慢慢漂移。现在只保留这一份：
 * 取值以更新更近的 Glass 令牌为准，iCost 里只有"页面底色 / 卡片白 / 搜索框灰 / 收支色"被吸收进来。
 *
 * 有意统一时产生的细微变化：正文黑 0xFF111111 → 0xFF14161B，
 * 次要文字 0xFF777777 → 0xFF6C7280（两处都是同一语义取更近的一版，肉眼几乎无差）。
 *
 * 仍是普通 object 而不是 CompositionLocal：现有页面都是浅色硬编码，
 * 换成随主题变化的令牌需要同时改造 10 多个页面的取色方式，留到做深色模式时一起做。
 */
object Palette {
    // ── 中性色 ──
    val PageBackground = Color(0xFFF7F7F7)
    val CardContainer = Color(0xFFFFFFFF)
    val SearchFieldBackground = Color(0xFFF1F1F3)

    val TextPrimary = Color(0xFF14161B)
    val TextSecondary = Color(0xFF6C7280)
    val TextTertiary = Color(0xFF9AA0AC)

    val FabIcon = Color(0xFF000000)

    // ── 语义色 ──
    val Income = Color(0xFF34C759)
    val Expense = Color(0xFFEB4D3D)

    val IconBlue = Color(0xFF3478F6)
    val IconGreen = Color(0xFF34C759)
    val IconOrange = Color(0xFFFF9500)
    val IconRed = Color(0xFFEB4D3D)
    val IconPurple = Color(0xFFAF52DE)
    val BadgeOrange = Color(0xFFFF9500)

    // ── 玻璃面板 ──
    /** 面板底色：半透奶白 */
    val PanelTint = Color(0xB3FFFFFF)
    val PanelSheenTop = Color(0x5CFFFFFF)
    val PanelSheenBottom = Color(0x0DFFFFFF)
    /** 输入行底色：与 [ChipFill] 同值，保证"胶囊色"全项目只有一种 */
    val FieldFill = Color(0xFFF1F1F3)

    /**
     * 胶囊 / 字段底色——全项目唯一的一种"浅灰胶囊"。
     *
     * 以前这里是半透明灰（0x4A6B7280），叠在白色卡片上算出来是 #C6C8CC 一档的中灰；
     * 而编辑页的输入框用的是 35% 白、搜索框用的是 #F1F1F3，同一个"胶囊"在三页是三种灰。
     * 现在统一成不透明的 #F1F1F3：白卡上够清晰、灰底上不脏，也不受背后颜色影响。
     */
    val ChipFill = Color(0xFFF1F1F3)
    val ChipFillPressed = Color(0xFFE8E9EC)
    val ChipFillStrong = Color(0xFFE4E6EA)

    /** 分隔线：比胶囊深一档，只用在列表行之间 */
    val Divider = Color(0xFFEDEEF1)
    /** 圆形图标按钮底：不透明白，压在 #F7F7F7 页底上才看得出形状 */
    val ActionFill = Color(0xFFFFFFFF)

    val Cta = Color(0xFF17191F)
    val CtaText = Color(0xFFF7F7FA)

    // ── 锁屏 / 页面底层光斑 ──
    val BackdropTop = Color(0xFFF3F4F8)
    val BackdropBottom = Color(0xFFE6E9F1)
    val GlowBlue = Color(0x4D9CB9FF)
    val GlowPeach = Color(0x40FFD7C2)
    val GlowMint = Color(0x33C3EAD6)
}

/** 全项目唯一的圆角令牌。 */
object Shapes {
    val SearchField = RoundedCornerShape(12.dp)
    val SummaryCard = RoundedCornerShape(16.dp)
    val GroupCard = RoundedCornerShape(16.dp)
    val ListItem = RoundedCornerShape(16.dp)
    val Dock = RoundedCornerShape(50)

    /** 胶囊：999dp 足够在任何尺寸上都是全圆头 */
    val Capsule = RoundedCornerShape(999.dp)

    val Field = RoundedCornerShape(20.dp)

    /**
     * 面板圆角。
     *
     * 需求里写的是 999px，但面板本身就是竖长卡片，999 会被系统按"宽/高一半"裁剪成胶囊形，
     * 顶部圆弧会吃掉标题区。这里取 44dp（约 132px @3x），保持"四角统一超大圆角"的观感又不裁内容。
     */
    val PanelCorner = RoundedCornerShape(44.dp)
}

/** 全项目唯一的字体样式令牌。 */
object Type {
    val PageTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        color = Palette.TextPrimary
    )

    val LargeAmount = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        color = Palette.TextPrimary
    )

    val BillName = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        color = Palette.TextPrimary
    )

    val SecondaryText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextSecondary
    )

    val BottomTabText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = Palette.TextSecondary
    )

    val SearchInput = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextPrimary
    )

    val SearchPlaceholder = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextSecondary
    )

    val PanelTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = Palette.TextPrimary,
        letterSpacing = (-0.3).sp
    )

    val PanelSubtitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = Palette.TextSecondary
    )

    val SectionTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = Palette.TextPrimary
    )

    val FieldLabel = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = Palette.TextSecondary,
        letterSpacing = 0.2.sp
    )

    /** 字段名内嵌进输入框后的占位样式：比正文略淡，但不至于读不出来 */
    val FieldPlaceholder = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextTertiary
    )

    val FieldValue = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextPrimary
    )

    val FieldHint = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Palette.TextTertiary
    )

    val ChipText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = Palette.TextPrimary
    )

    val CtaText = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = Palette.CtaText,
        letterSpacing = 0.2.sp
    )
}
