package com.silviticas.dumplings.ui.redux.states

/**
 * 「互联」页：第三方平台账户聚合。
 */
data class InterconnectState(
    val expandedProvider: String? = null
) : ScreenState(showMainBottomAppBar = true)
