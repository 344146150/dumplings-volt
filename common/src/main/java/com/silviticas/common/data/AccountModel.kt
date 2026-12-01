package com.silviticas.common.data

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.silviticas.common.constants.AccountType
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
    var password: String? = null,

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
     * 互联页的分类（wifi / pay / api）。
     *
     * 与 [provider] 是**两套互相独立**的口径：主页按平台（provider）归档，
     * 互联按分类（category）归档，一个账户可以两样都有、也可以两样都没有。
     *
     * null 表示没归入任何分类——这类账户不进互联页，只在「账号」页里出现。
     */
    @ColumnInfo(name = "category")
    @SerializedName("category")
    var category: String? = null,

    /**
     * 手动排序位：同一个分组内按它升序，相同再按名称。
     *
     * 全部为 0（默认）时等于"纯按名称排"，所以老数据不需要回填；
     * 用户拖过一次，才把该组的 0..n-1 写进去。
     *
     * 这一列给**互联页**（按标签分组）和主页的下游账户用。
     */
    @ColumnInfo(name = "sort_order")
    @SerializedName("sort_order")
    var sortOrder: Int = 0,

    /**
     * 「账号」页的手动排序位，与 [sortOrder] 分开存。
     *
     * 两页的分组依据不同（字母 vs 标签），同一个账户在两边的邻居不一样。
     * 共用一个位次的话，在互联里拖一次会把账号页的顺序也搅乱，
     * 所以各记各的，互不影响。
     */
    @ColumnInfo(name = "list_order")
    @SerializedName("list_order")
    var listOrder: Int = 0,

    /**
     * 隐私账户（银行卡）：标题或备注里出现「储蓄卡 / 信用卡」时自动置位，
     * 只出现在「隐私」页，不进普通列表。
     */
    @ColumnInfo(name = "is_private")
    @SerializedName("is_private")
    var isPrivate: Boolean = false,

    /**
     * 是否为绑定账号（父账户）。只有被显式开启的账户才会进入「衍生账号」的父候选列表，
     * 一个父账户可以绑定多个子账户（一对多）。
     * 与 [parentId] 互斥（排他归属）：父账户不允许被设置为其他账户的子账户，禁止循环嵌套。
     */
    @ColumnInfo(name = "is_anchor")
    @SerializedName("is_anchor")
    var isAnchor: Boolean = false,

    /**
     * 父账户 id：把这个账户绑定为某个父账户的子账户，一个子账户仅允许归属一个父账户。
     *
     * 绑定后该账户从全部全局列表与父候选列表中移除，仅能在所属父账户的详情页内
     * 查看、编辑、解绑；解绑（置回 null）即恢复为普通独立账户。
     * 与 [isAnchor] 互斥：子账户不能同时是父账户。
     * 父账号被删除时由 [com.silviticas.common.db.DbDao.clearChildrenOf] 置空。
     */
    @ColumnInfo(name = "parent_id")
    @SerializedName("parent_id")
    var parentId: Long? = null
) {

    fun getInitials() = (
        title?.firstOrNull() ?: username?.firstOrNull() ?: site?.firstOrNull()
            ?: notes?.firstOrNull() ?: 'K'
        ).toString()
}
