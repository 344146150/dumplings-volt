package com.silviticas.common.data

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/**
 * 用户自建的「站点」。
 *
 * 一个站点可以绑多个账号：账号表里只有 `provider` 一个字符串字段，
 * 存的就是这里的 [key]，所以"一站点多账号"不需要额外关联表。
 *
 * [key] 生成后永不变化——改名、改网址都只动 [name] / [domain]，
 * 这样已绑定的账号不会脱钩。
 */
@Keep
@Serializable
data class CustomSite(
    val key: String,
    val name: String,
    val domain: String? = null,
    val createdAt: Long = 0L
)
