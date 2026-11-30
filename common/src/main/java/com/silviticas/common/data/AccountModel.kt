package com.silviticas.common.data

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.silviticas.common.constants.AccountType
import com.silviticas.common.utils.TOTPHelper
import com.silviticas.common.utils.getRandomString

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 30-01-2021 20:38
*/
@Keep
@Entity(tableName = "account")
data class AccountModel(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    @SerializedName("id")
    var id: Long? = null,

    @ColumnInfo(name = "title")
    @SerializedName("title")
    var title: String? = null,

    @ColumnInfo(name = "unique_id")
    @SerializedName("unique_id")
    var uniqueId: String? = getRandomString(),

    @ColumnInfo(name = "username")
    @SerializedName("username")
    var username: String? = null,

    @ColumnInfo(name = "password")
    @SerializedName("password")
    var password: String? = null, // TOTP secret when type is TOTP

    @ColumnInfo(name = "secret")
    @SerializedName("secret")
    var secret: String? = null, // TOTP secret when type is TOTP

    @ColumnInfo(name = "site")
    @SerializedName("site")
    var site: String? = null,

    @ColumnInfo(name = "notes")
    @SerializedName("notes")
    var notes: String? = null,

    @ColumnInfo(name = "tags")
    @SerializedName("tags")
    var tags: String? = null,

    @AccountType
    @ColumnInfo(name = "type")
    @SerializedName("type")
    var type: Int? = AccountType.DEFAULT,

    /**
     * 互联平台标识（qq / wechat / apple ...）。
     * null 表示这是一条普通账户，不属于任何第三方平台。
     */
    @ColumnInfo(name = "provider")
    @SerializedName("provider")
    var provider: String? = null,

    /**
     * 父账号 id：把这个账号挂到另一个账号下面（同一个平台内的小号归到大号下）。
     * null 表示自己就是父账号。父账号被删除时由 [com.silviticas.common.db.DbDao.clearChildrenOf] 置空。
     */
    /**
     * 隐私账户（银行卡）：标题或备注里出现「储蓄卡 / 信用卡」时自动置位，
     * 只出现在「隐私」页，不进普通列表。
     */
    @ColumnInfo(name = "is_private")
    @SerializedName("is_private")
    var isPrivate: Boolean = false,

    /**
     * 是否为绑定账号（上游）。只有被显式开启的账户才会出现在「账号」页的衍生账号候选里。
     * 与 [parentId] 独立：一个账户可以既是别人的绑定账号，又挂在另一个绑定账号下。
     */
    @ColumnInfo(name = "is_anchor")
    @SerializedName("is_anchor")
    var isAnchor: Boolean = false,

    @ColumnInfo(name = "parent_id")
    @SerializedName("parent_id")
    var parentId: Long? = null
) {

    fun getInitials() = (
        title?.firstOrNull() ?: username?.firstOrNull() ?: site?.firstOrNull()
            ?: notes?.firstOrNull() ?: 'K'
        ).toString()

    fun getOtp(): String = TOTPHelper.generate(secret)

    fun getTOtpProgress() = TOTPHelper.progress.toInt()
}
