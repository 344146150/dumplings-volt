package com.silviticas.dumplings.ui.redux.middlewares

import android.content.Intent
import com.silviticas.dumplings.BuildConfig
import com.silviticas.dumplings.MyApplication
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.generate.GeneratePasswordActivity
import com.silviticas.dumplings.ui.redux.actions.BatchActions
import com.silviticas.dumplings.ui.redux.actions.IntentNavigation
import com.silviticas.dumplings.ui.redux.states.DumplingsState
import org.reduxkotlin.Store
import org.reduxkotlin.middleware

/**
 * Middleware to handle intent navigation
 */
val intentNavigationMiddleware = middleware<DumplingsState> { store, next, action ->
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
    when (action) {
        is IntentNavigation.GeneratePassword -> {
            (state.context?.applicationContext as? MyApplication)?.knownActivityLaunchTriggered()
            val intent = Intent(state.context, GeneratePasswordActivity::class.java)
            state.context?.startActivity(intent)
        }

    }
}
