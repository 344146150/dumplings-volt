package com.silviticas.dumplings.ui.redux.states

import android.content.Context
import com.silviticas.dumplings.ui.home.DashboardViewModel
import com.silviticas.dumplings.ui.redux.BottomSheetRoutes

data class DumplingsState(
    val context: Context? = null,
    val viewModel: DashboardViewModel? = null,
    val currentScreen: ScreenState,
    val bottomSheet: BottomSheetState? = null,
    val dialog: DialogState? = null,
    val systemBackPress: Boolean = false
)

fun generateDefaultState(): DumplingsState {
    val currentPage = AuthState.Login
    val bottomSheet = BottomSheetState(BottomSheetRoutes.HOME_NAV_MENU, isBottomSheetOpen = false)
    return DumplingsState(currentScreen = currentPage, bottomSheet = bottomSheet)
}
