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
    val color: Color,
    /** 品牌彩色图标；自建站点没有，退回 [initial] 首字 */
    val iconRes: Int,
    /** 描边色，null 表示跟 [color] 走。抖音这种黑底图标要用纯黑描边才立得住 */
    val outlineColor: Color? = null
)

object Providers {

    val domestic = listOf(
        Provider("qq", R.string.provider_qq, "Q", ProviderGroup.DOMESTIC, Color(0xFF12B7F5), R.drawable.ic_provider_qq),
        Provider("wechat", R.string.provider_wechat, "微", ProviderGroup.DOMESTIC, Color(0xFF07C160), R.drawable.ic_provider_wechat),
        Provider("baidu", R.string.provider_baidu, "百", ProviderGroup.DOMESTIC, Color(0xFF2932E1), R.drawable.ic_provider_baidu),
        Provider("douyin", R.string.provider_douyin, "抖", ProviderGroup.DOMESTIC, Color(0xFFFE2C55), R.drawable.ic_provider_douyin, outlineColor = Color(0xFF000000)),
        Provider("xiaomi", R.string.provider_xiaomi, "米", ProviderGroup.DOMESTIC, Color(0xFFFF6900), R.drawable.ic_provider_xiaomi),
        Provider("huawei", R.string.provider_huawei, "华", ProviderGroup.DOMESTIC, Color(0xFFE60012), R.drawable.ic_provider_huawei),
        Provider("dingtalk", R.string.provider_dingtalk, "钉", ProviderGroup.DOMESTIC, Color(0xFF0089FF), R.drawable.ic_provider_dingtalk),
        Provider("feishu", R.string.provider_feishu, "飞", ProviderGroup.DOMESTIC, Color(0xFF3370FF), R.drawable.ic_provider_feishu),
        Provider("netease", R.string.provider_netease, "网", ProviderGroup.DOMESTIC, Color(0xFFD43C33), R.drawable.ic_provider_netease),
        Provider("jd", R.string.provider_jd, "京", ProviderGroup.DOMESTIC, Color(0xFFE1251B), R.drawable.ic_provider_jd),
        Provider("weibo", R.string.provider_weibo, "博", ProviderGroup.DOMESTIC, Color(0xFFE6162D), R.drawable.ic_provider_weibo)
    )

    val overseas = listOf(
        Provider("google", R.string.provider_google, "谷", ProviderGroup.OVERSEAS, Color(0xFF4285F4), R.drawable.ic_provider_google),
        Provider("apple", R.string.provider_apple, "苹", ProviderGroup.OVERSEAS, Color(0xFF1C1C1E), R.drawable.ic_provider_apple),
        Provider("microsoft", R.string.provider_microsoft, "软", ProviderGroup.OVERSEAS, Color(0xFF0078D4), R.drawable.ic_provider_microsoft),
        Provider("meta", R.string.provider_meta, "M", ProviderGroup.OVERSEAS, Color(0xFF0866FF), R.drawable.ic_provider_meta),
        Provider("x", R.string.provider_x, "X", ProviderGroup.OVERSEAS, Color(0xFF14161A), R.drawable.ic_provider_x),
        Provider("github", R.string.provider_github, "G", ProviderGroup.OVERSEAS, Color(0xFF24292F), R.drawable.ic_provider_github),
        Provider("protonmail", R.string.provider_protonmail, "P", ProviderGroup.OVERSEAS, Color(0xFF6D4AFF), R.drawable.ic_provider_protonmail)
    )

    val all = domestic + overseas

    fun byKey(key: String?): Provider? = all.firstOrNull { it.key == key }

    /**
     * 站点域名 → 平台 key。
     *
     * 删掉手写「链接」之后，平台归属全靠这张表从 `site` 推出来：
     * 用户填 qq.com 就进 QQ，填 163.com 就进网易，匹配不上就留在「全部」里不当平台。
     *
     * 按域名长度倒序匹配，否则 `weixin.qq.com` 会先命中 `qq.com` 被错分到 QQ。
     */
    private val siteDomains: List<Pair<String, String>> = listOf(
        "qq" to "qq.com",
        "wechat" to "weixin.qq.com",
        "wechat" to "weixin.com",
        "wechat" to "wechat.com",
        "baidu" to "baidu.com",
        "douyin" to "douyin.com",
        "douyin" to "iesdouyin.com",
        "xiaomi" to "xiaomi.com",
        "xiaomi" to "mi.com",
        "huawei" to "huawei.com",
        "huawei" to "hicloud.com",
        "dingtalk" to "dingtalk.com",
        "feishu" to "feishu.cn",
        "feishu" to "feishu.net",
        "feishu" to "larksuite.com",
        "netease" to "163.com",
        "netease" to "126.com",
        "netease" to "yeah.net",
        "netease" to "netease.com",
        "jd" to "jd.com",
        "jd" to "360buy.com",
        "weibo" to "weibo.com",
        "weibo" to "weibo.cn",
        "google" to "google.com",
        "google" to "gmail.com",
        "google" to "youtube.com",
        "apple" to "apple.com",
        "apple" to "icloud.com",
        "microsoft" to "microsoft.com",
        "microsoft" to "live.com",
        "microsoft" to "outlook.com",
        "microsoft" to "office.com",
        "meta" to "facebook.com",
        "meta" to "instagram.com",
        "meta" to "meta.com",
        "meta" to "fb.com",
        "x" to "x.com",
        "x" to "twitter.com",
        "github" to "github.com",
        "protonmail" to "proton.me",
        "protonmail" to "protonmail.com",
        "protonmail" to "pm.me"
    ).sortedByDescending { it.second.length }

    /** 站点字段既可能是完整 URL，也可能只写了域名，这里统一取出 host 再比对 */
    fun providerKeyForSite(site: String?): String? {
        val host = hostOf(site) ?: return null
        return siteDomains.firstOrNull { host == it.second || host.endsWith("." + it.second) }?.first
    }

    private fun hostOf(site: String?): String? {
        if (site.isNullOrBlank()) return null
        val raw = site.trim()
        val withScheme = if (raw.contains("://")) raw else "https://$raw"
        return runCatching { android.net.Uri.parse(withScheme).host?.lowercase() }.getOrNull()
    }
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
    val isCustom: Boolean = false,
    val outlineColor: Color? = null,
    /** 品牌彩色图标；0 表示没有（自建站点），渲染时退回首字 */
    val iconRes: Int = 0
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
    color = color,
    iconRes = iconRes,
    outlineColor = outlineColor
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
