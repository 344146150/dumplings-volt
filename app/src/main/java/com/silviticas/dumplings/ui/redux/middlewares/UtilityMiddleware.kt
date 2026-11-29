package com.silviticas.dumplings.ui.redux.middlewares

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.silviticas.dumplings.ui.redux.actions.BatchActions
import com.silviticas.dumplings.ui.redux.actions.CopyToClipboard
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.redux.actions.ToastActionStr
import com.silviticas.dumplings.ui.redux.actions.UtilityAction
import com.silviticas.dumplings.ui.redux.states.DumplingsState
import org.reduxkotlin.Store
import org.reduxkotlin.middleware

/**
 * Middle ware to handle utility functions like copy to clipboard and toast
 */
val utilityMiddleware = middleware<DumplingsState> { store, next, action ->
    val state = store.state
    if (action is BatchActions) {
        action.actions.forEach {
            store.handleAction(it, state)
        }
    } else {
        store.handleAction(action, state)
    }
    next(action)
}

private fun Store<DumplingsState>.handleAction(action: Any, state: DumplingsState) {
    if (action is UtilityAction) {
        when (action) {
            is ToastActionStr -> {
                state.context?.let {
                    Toast.makeText(it, action.text, Toast.LENGTH_SHORT).show()
                }
            }

            is ToastAction -> {
                state.context?.let {
                    Toast.makeText(it, action.text, Toast.LENGTH_SHORT).show()
                }
            }

            is CopyToClipboard -> {
                state.context?.let {
                    val clipboard = ContextCompat.getSystemService(
                        it,
                        ClipboardManager::class.java
                    )
                    val clip = ClipData.newPlainText("Dumplings", action.password)
                    clipboard?.setPrimaryClip(clip)
                    dispatch(ToastAction(action.successMessage))
                }
            }
        }
    }
}
