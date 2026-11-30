package com.silviticas.dumplings.ui.nav

import com.silviticas.dumplings.ui.nav.NavigationModelItem.NavMenuItem

object NavigationModel {

    /**
     * 底部导航菜单项。
     *
     * 历史上这里挂过「主页」「生成密码」两个入口：主页与设置已经改走 Dock，
     * 「生成密码」独立页整体下线（连同 Activity、快捷方式、Intent 中间件）。
     * 现在列表保持为空，Dock 的内容由 BottomNavViewModel 用标签项拼出来。
     */
    var navigationMenuItems = mutableListOf<NavMenuItem>()
}
