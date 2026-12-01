package com.silviticas.dumplings.ui.linkage

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.silviticas.dumplings.R

/**
 * 互联页的三种分类。
 *
 * 与主页的「平台」（provider）是两套互相独立的口径：主页按 QQ / 微信 / 自建站点归档，
 * 互联按这里的 WiFi / 支付 / API 归档，一个账户可以两样都有、也可以两样都没有。
 *
 * [presets] 是该分类下的「分组」预设。分组不入库，直接用账户的第一个 tag 表示——
 * 这样分组可以随标签自由生长，也不用再加一层字段。
 */
enum class AccountCategory(
    val key: String,
    /** 卡片标题，取 HTML 里的完整叫法 */
    val label: String,
    /** 圆钮与行内短标签 */
    val short: String,
    val accent: Color,
    @DrawableRes val icon: Int,
    val presets: List<String>
) {
    WIFI(
        key = "wifi",
        label = "WiFi · 路由",
        short = "WiFi",
        accent = Color(0xFF3B7DD8),
        icon = R.drawable.ic_cat_wifi,
        presets = listOf("家庭网络", "外部热点")
    ),
    PAY(
        key = "pay",
        label = "支付 · 证券",
        short = "支付",
        accent = Color(0xFFC0820F),
        icon = R.drawable.ic_cat_pay,
        presets = listOf("支付", "证券")
    ),
    API(
        key = "api",
        label = "API · 密钥",
        short = "API",
        accent = Color(0xFF6A5AD8),
        icon = R.drawable.ic_cat_api,
        presets = listOf("模型服务", "云与账单", "代码与边缘")
    );

    companion object {
        fun byKey(key: String?): AccountCategory? = entries.firstOrNull { it.key == key }

        /** 数据库里的分类值是否合法（导入备份时用来挡住脏数据） */
        fun isValid(key: String?): Boolean = byKey(key) != null
    }
}

/** 没打任何 tag 的账户归到这一组，排在所有预设分组之后。 */
const val NO_GROUP = "未分组"

/** 取账户的分组键：第一个 tag；没有 tag 就是 [NO_GROUP]。 */
fun groupOf(accountTag: String?): String =
    accountTag?.split(',')
        ?.map { it.trim() }
        ?.firstOrNull { it.isNotEmpty() }
        ?: NO_GROUP

/** 组内排序：预设组按预设顺序在前，自定义组按名称，未分组永远最后。 */
fun sortGroups(category: AccountCategory, groups: Collection<String>): List<String> {
    val presetOrder = category.presets.withIndex().associate { it.value to it.index }
    return groups.sortedWith(
        compareBy(
            { if (it == NO_GROUP) 1 else 0 },
            { presetOrder[it] ?: Int.MAX_VALUE },
            { it }
        )
    )
}
