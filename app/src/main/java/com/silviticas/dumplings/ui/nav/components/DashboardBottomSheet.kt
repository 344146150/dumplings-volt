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
import com.silviticas.dumplings.ui.redux.actions.BottomSheetAction
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.selectState
import com.silviticas.dumplings.ui.redux.states.BottomSheetState
import com.silviticas.dumplings.ui.redux.states.HomeState
import com.silviticas.dumplings.ui.redux.states.DumplingsState
import org.reduxkotlin.compose.rememberDispatcher

@Composable
fun DashboardBottomSheet(viewModel: BottomNavViewModel) {
    val bottomSheetState by selectState<DumplingsState, BottomSheetState?> { this.bottomSheet }
    val dispatchAction = rememberDispatcher()

    if (bottomSheetState?.isBottomSheetOpen != true) {
        return
    }

    // 账户编辑已经改成全屏独立页面（见 AccountDetailState），这里只保留标签导航菜单
    OptionBottomBar(viewModel)
}

@Composable
fun OptionBottomBar(
    viewModel: BottomNavViewModel
) {
    val dispatchAction = rememberDispatcher()

    val navigationItems by viewModel.navigationList.observeAsState()
    ModalBottomSheet(onDismissRequest = {
        dispatchAction(BottomSheetAction.HomeNavigationMenu(false))
    }) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(1f)
                .padding(16.dp)
        ) {
            if (navigationItems != null) {
                items(navigationItems!!) {
                    when (it) {
                        is NavigationModelItem.NavDivider -> {
                            NavItemSection(it)
                        }

                        is NavigationModelItem.NavTagItem -> {
                            NavMenuFolder(folder = it) {
                                dispatchAction(NavigationAction(HomeState(tag = it.tag), false))
                                dispatchAction(BottomSheetAction.HomeNavigationMenu(false))
                            }
                        }

                        is NavigationModelItem.NavMenuItem -> {
                            NavItem(it) {
                                dispatchAction(it.action)
                                dispatchAction(BottomSheetAction.HomeNavigationMenu(false))
                            }
                        }
                    }
                }
            }
        }
    }
}
