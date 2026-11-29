package com.silviticas.dumplings.ui.redux.states

/**
 * 生成密码页面。
 *
 * @param showDock 作为底部三个 Tab 之一打开时为 true（保留底部 Dock），
 * 从账户编辑页二级跳转过来时为 false（隐藏 Dock，返回上一层）。
 */
data class PasswordGeneratorState(val showDock: Boolean = true) : ScreenState(showDock)
