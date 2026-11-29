package com.silviticas.dumplings.ui.redux.states

sealed class ScreenState(val showMainBottomAppBar: Boolean = false, val dialogState: DialogState? = null)
