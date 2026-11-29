package com.silviticas.common.data

import androidx.annotation.Keep
import com.silviticas.common.utils.PasswordGenerator
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class PasswordConfig(
    val length: Float,
    val includeUppercaseLetters: Boolean,
    val includeLowercaseLetters: Boolean,
    val includeSymbols: Boolean,
    val listOfSymbols: List<Char> = PasswordGenerator.totalSymbol,
    val includeNumbers: Boolean,
    val includeBlankSpaces: Boolean,
    val password: String
) {
    companion object {
        /**
         * 生成密码的默认规则（2.5.0 起）：
         * 12 位，大写 + 小写 + 数字，不含符号与空格。
         *
         * 原来的默认是 10 位且勾了符号和空格，生成出来的密码在手机上很难手动输入；
         * 长度设置项已从设置页下线，默认值成为唯一入口。
         */
        const val DEFAULT_GENERATED_LENGTH = 12

        val Initial = PasswordConfig(
            length = DEFAULT_GENERATED_LENGTH.toFloat(),
            includeUppercaseLetters = true,
            includeLowercaseLetters = true,
            includeSymbols = false,
            listOfSymbols = PasswordGenerator.totalSymbol,
            includeNumbers = true,
            includeBlankSpaces = false,
            password = ""
        )
    }
}
