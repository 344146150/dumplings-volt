package com.silviticas.dumplings.ui.nav.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.silviticas.dumplings.ui.nav.BottomNavViewModel
import com.silviticas.dumplings.ui.nav.NavigationModelItem

/**
 * 底部导航弹层（原 redux bottomSheet 槽位改为本页参数控制）。
 *
 * 由 Dashboard 根组合按 showNavSheet 决定是否显示；标签点击通过
 * [onTagSelected] 交回根组合路由到带 tag 的首页，弹层关闭由 [onDismiss] 完成。
 * 与原状一致：目前没有打开这个弹层的入口，组件与接线保留。
 */
@Composable
fun DashboardBottomSheet(
    viewModel: BottomNavViewModel,
    onTagSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val navigationItems by viewModel.navigationList.observeAsState()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(16.dp)
        ) {
            items(navigationItems.orEmpty()) { item ->
                when (item) {
                    is NavigationModelItem.NavDivider -> {
                        NavItemSection(item)
                    }

                    is NavigationModelItem.NavTagItem -> {
                        NavMenuFolder(folder = item) {
                            onTagSelected(item.tag)
                            onDismiss()
                        }
                    }
                }
            }
        }
    }
}
