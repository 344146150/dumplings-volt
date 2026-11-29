package com.silviticas.dumplings.ui.backup.components

import androidx.compose.runtime.Composable
import com.silviticas.dumplings.ui.redux.states.BackupScreenState
import com.silviticas.dumplings.ui.redux.states.CustomKeyphrase
import com.silviticas.dumplings.ui.redux.states.SelectKeyphraseType
import com.silviticas.dumplings.ui.redux.states.ShowKeyphrase

@Composable
fun BackupDialogs(state: BackupScreenState, updateState: (BackupScreenState) -> Unit) {
    when (state.dialog) {
        is SelectKeyphraseType -> {
            SelectKeyphraseType(customKeyphrase = {
                updateState(state.copy(dialog = CustomKeyphrase))
            }, generateKeyphrase = {
                    updateState(state.copy(dialog = ShowKeyphrase))
                }) {
                updateState(state.copy(dialog = null))
            }
        }

        is CustomKeyphrase -> {
            CreateCustomKeyphrase(saveKeyphrase = {
                updateState(state.copy(dialog = ShowKeyphrase))
            }) {
                updateState(state.copy(dialog = null))
            }
        }

        is ShowKeyphrase -> {
            ShowKeyPhraseDialog(selectedDirectory = state.backupDirectory, onYesClicked = {
                updateState(state.copy(dialog = null, isBackupEnabled = true))
            }) {
                updateState(
                    state.copy(
                        isBackupEnabled = true,
                        lastBackupTime = System.currentTimeMillis()
                    )
                )
            }
        }

        null -> {
            // Do Noting Do not show dialog
        }
    }
}
