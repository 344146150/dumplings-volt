package com.silviticas.dumplings.ui.backup.components

import androidx.compose.runtime.Composable
import com.silviticas.dumplings.ui.backup.BackupUiState
import com.silviticas.dumplings.ui.backup.CustomKeyphrase
import com.silviticas.dumplings.ui.backup.SelectKeyphraseType
import com.silviticas.dumplings.ui.backup.ShowKeyphrase

@Composable
fun BackupDialogs(state: BackupUiState, updateState: (BackupUiState) -> Unit) {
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
