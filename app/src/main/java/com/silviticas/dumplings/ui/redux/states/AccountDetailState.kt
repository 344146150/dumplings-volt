package com.silviticas.dumplings.ui.redux.states

/**
 * 账户新建 / 编辑页。
 *
 * @param provider 非空表示从「互联」某个平台进入的 compact 模式：只渲染账号与密码两组。
 */
data class AccountDetailState(
    val accountId: Long? = null,
    val provider: String? = null
) : ScreenState()
