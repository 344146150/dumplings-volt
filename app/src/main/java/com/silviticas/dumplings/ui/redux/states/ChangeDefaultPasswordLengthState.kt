package com.silviticas.dumplings.ui.redux.states

import com.silviticas.dumplings.ui.generate.ui.components.DEFAULT_PASSWORD_LENGTH

data class ChangeDefaultPasswordLengthState(
    val length: Float = DEFAULT_PASSWORD_LENGTH
) : ScreenState(false)
