package com.silviticas.dumplings.ui.home.components

import net.sourceforge.pinyin4j.PinyinHelper
import java.text.Collator
import java.util.Locale

/**
 * 账户列表的排序与分组依据。
 *
 * 分组字母：取账户名称（标题优先、其次账号）的首字母 —— 中文按拼音首字母（Z/A…）归位，
 * 英文按字母大写，其余落进「#」。
 * 排序：用 Collator 做拼音序（中文按拼音、英文按字母），中英文混排也能排出人习惯的顺序。
 */
object AccountSorting {

    private val collator: Collator = Collator.getInstance(Locale.CHINA)

    /** 账户在列表里的名字：标题优先，没标题才用账号 */
    fun displayNameOf(title: String?, username: String?): String =
        title?.takeIf { it.isNotBlank() } ?: username.orEmpty()

    /**
     * 名称的首字母（大写）。
     * 中文取拼音首字母，英文取首字母，其余返回「#」。
     */
    fun initialOf(name: String): String {
        val first = name.trim().firstOrNull() ?: return "#"
        if (first in 'A'..'Z') return first.toString()
        if (first in 'a'..'z') return first.uppercaseChar().toString()
        if (!isChinese(first)) return "#"
        // pinyin4j 的查询是静态方法：返回该字的无声调拼音
        val pinyinArr = PinyinHelper.toHanyuPinyinStringArray(first)
        val letter = pinyinArr.firstOrNull()?.firstOrNull()?.uppercaseChar()
        return if (letter != null && letter in 'A'..'Z') letter.toString() else "#"
    }

    /** 名称的首字母分组键，name 为空时落「#」 */
    fun sectionOf(name: String): String = initialOf(name)

    /** 按拼音序比较两个账户名 */
    fun compareByName(a: String, b: String): Int = collator.compare(a, b)

    private fun isChinese(c: Char): Boolean =
        c.code in 0x4E00..0x9FFF || c.code in 0x3400..0x4DBF
}
