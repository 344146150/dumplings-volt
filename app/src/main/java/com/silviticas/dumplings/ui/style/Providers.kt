package com.silviticas.dumplings.ui.style

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.silviticas.common.data.CustomSite
import com.silviticas.dumplings.R

/**
 * 「互联」支持的第三方平台。
 *
 * 目前图标用名称首字占位，后续接真实图标时只需把 [initial] 换成 drawable 资源即可，
 * 数据结构与数据库里的 provider key 都不用动。
 *
 * [color] 只用于描边和首字着色，不填充背景——保持线框观感。
 */
enum class ProviderGroup { DOMESTIC, OVERSEAS }

data class Provider(
    val key: String,
    @StringRes val labelRes: Int,
    val initial: String,
    val group: ProviderGroup,
    val color: Color
)

object Providers {

    val domestic = listOf(
        Provider("qq", R.string.provider_qq, "Q", ProviderGroup.DOMESTIC, Color(0xFF12B7F5)),
        Provider("wechat", R.string.provider_wechat, "微", ProviderGroup.DOMESTIC, Color(0xFF07C160)),
        Provider("baidu", R.string.provider_baidu, "百", ProviderGroup.DOMESTIC, Color(0xFF2932E1)),
        Provider("douyin", R.string.provider_douyin, "抖", ProviderGroup.DOMESTIC, Color(0xFFFE2C55)),
        Provider("xiaomi", R.string.provider_xiaomi, "米", ProviderGroup.DOMESTIC, Color(0xFFFF6900)),
        Provider("huawei", R.string.provider_huawei, "华", ProviderGroup.DOMESTIC, Color(0xFFE60012)),
        Provider("dingtalk", R.string.provider_dingtalk, "钉", ProviderGroup.DOMESTIC, Color(0xFF0089FF)),
        Provider("feishu", R.string.provider_feishu, "飞", ProviderGroup.DOMESTIC, Color(0xFF3370FF)),
        Provider("jd", R.string.provider_jd, "京", ProviderGroup.DOMESTIC, Color(0xFFE1251B)),
        Provider("weibo", R.string.provider_weibo, "博", ProviderGroup.DOMESTIC, Color(0xFFE6162D))
    )

    val overseas = listOf(
        Provider("google", R.string.provider_google, "谷", ProviderGroup.OVERSEAS, Color(0xFF4285F4)),
        Provider("apple", R.string.provider_apple, "苹", ProviderGroup.OVERSEAS, Color(0xFF1C1C1E)),
        Provider("microsoft", R.string.provider_microsoft, "软", ProviderGroup.OVERSEAS, Color(0xFF0078D4)),
        Provider("meta", R.string.provider_meta, "M", ProviderGroup.OVERSEAS, Color(0xFF0866FF)),
        Provider("x", R.string.provider_x, "X", ProviderGroup.OVERSEAS, Color(0xFF14161A)),
        Provider("github", R.string.provider_github, "G", ProviderGroup.OVERSEAS, Color(0xFF24292F))
    )

    val all = domestic + overseas

    fun byKey(key: String?): Provider? = all.firstOrNull { it.key == key }
}

/**
 * 内置平台与自建站点统一后的展示模型。
 *
 * 内置平台的名字还是走资源 id（要跟随系统语言），自建站点只有用户填的字符串。
 * 这里把两者压成一个类型，rail / 卡片头 / 徽标 / 选择器就都不用分情况处理了。
 */
data class ProviderDisplay(
    val key: String,
    @StringRes val labelRes: Int? = null,
    val customName: String? = null,
    val initial: String,
    val color: Color,
    val domain: String? = null,
    val isCustom: Boolean = false
)

@Composable
fun ProviderDisplay.label(): String = labelRes?.let { stringResource(it) } ?: customName ?: key

/** 自建站点色板：按 key 哈希固定取一个，同一站点永远同色，改名也不变色。 */
private val CustomSiteColors = listOf(
    Color(0xFF5B7CFA),
    Color(0xFF12A594),
    Color(0xFFE8683F),
    Color(0xFF8A5CF6),
    Color(0xFF2F9E44),
    Color(0xFFD6455D),
    Color(0xFF3C82C9),
    Color(0xFF9A6A2F)
)

fun Provider.toDisplay(): ProviderDisplay = ProviderDisplay(
    key = key,
    labelRes = labelRes,
    initial = initial,
    color = color
)

fun CustomSite.toDisplay(): ProviderDisplay {
    val tone = CustomSiteColors[(key.hashCode() and 0x7FFFFFFF) % CustomSiteColors.size]
    val letter = name.trim().firstOrNull()?.toString() ?: "站"
    return ProviderDisplay(
        key = key,
        customName = name,
        initial = letter,
        color = tone,
        domain = domain,
        isCustom = true
    )
}

/** provider key → 展示模型：先查内置平台，再查自建站点。 */
fun resolveProvider(key: String?, sites: List<CustomSite>): ProviderDisplay? {
    if (key.isNullOrBlank()) return null
    Providers.byKey(key)?.let { return it.toDisplay() }
    return sites.firstOrNull { it.key == key }?.toDisplay()
}

/** 新站点的 key。加前缀确保不会撞上内置平台，且与名字解耦（改名不动 key）。 */
fun newSiteKey(): String {
    val alphabet = "0123456789abcdef"
    return "site_" + (1..8).map { alphabet.random() }.joinToString("")
}

/** 平台显示名；未知 key 原样返回，null 返回空串。 */
@Composable
fun providerLabel(key: String?, sites: List<CustomSite> = emptyList()): String {
    resolveProvider(key, sites)?.let { return it.label() }
    return key?.takeIf { it.isNotBlank() } ?: ""
}
