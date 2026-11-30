package com.silviticas.dumplings.importer

/**
 * CSV 表头与取值的归一化规则。
 *
 * 抽出来是为了能单测：这里的映射错了，导进来的账户会集体串字段，
 * 而且症状是"看起来导成功了"，很难回头查。
 */
object CsvAutoMapper {

    /** 表头 → 内部键；认不出返回 null，绝不猜 */
    fun canonicalKey(raw: String): String? {
        val k = raw.trim().lowercase()
            .removePrefix("\uFEFF")
            .replace(" ", "").replace("_", "").replace("-", "")
        return when {
            k in setOf("name", "title", "account", "accountname", "账户", "账号名", "昵称", "名称", "标题") -> "name"
            k in setOf("username", "user", "login", "loginname", "email", "mail", "用户名", "账号", "邮箱", "手机号") -> "username"
            k in setOf("password", "pass", "pwd", "密码") -> "password"
            k in setOf("url", "site", "website", "loginurl", "uri", "loginuri", "地址", "网址", "站点") -> "url"
            k in setOf("note", "notes", "comment", "memo", "备注", "说明") -> "note"
            k in setOf("platform", "category", "type", "平台", "类别", "分类", "应用") -> "platform"
            else -> null
        }
    }

    /** 平台列的取值 → provider key；认不出就当作普通账户，不硬塞 */
    fun providerKey(raw: String?): String? {
        val v = raw?.trim()?.lowercase().orEmpty()
        if (v.isEmpty()) return null
        val aliases = mapOf(
            "qq" to listOf("qq", "腾讯qq"),
            "wechat" to listOf("微信", "wechat", "weixin"),
            "baidu" to listOf("百度", "baidu"),
            "douyin" to listOf("抖音", "douyin", "tiktok"),
            "xiaomi" to listOf("小米", "xiaomi", "mi"),
            "huawei" to listOf("华为", "huawei"),
            "dingtalk" to listOf("钉钉", "dingtalk"),
            "feishu" to listOf("飞书", "feishu", "lark"),
            "netease" to listOf("网易", "netease", "163", "126"),
            "jd" to listOf("京东", "jd"),
            "weibo" to listOf("微博", "weibo"),
            "google" to listOf("谷歌", "google", "gmail"),
            "apple" to listOf("苹果", "apple", "icloud"),
            "microsoft" to listOf("微软", "microsoft", "outlook"),
            "meta" to listOf("meta", "facebook", "instagram"),
            "x" to listOf("twitter", "x"),
            "github" to listOf("github"),
            "protonmail" to listOf("protonmail", "proton", "质子")
        )
        return aliases.entries.firstOrNull { (key, words) ->
            v == key || words.any { v.contains(it) }
        }?.key
    }
}
