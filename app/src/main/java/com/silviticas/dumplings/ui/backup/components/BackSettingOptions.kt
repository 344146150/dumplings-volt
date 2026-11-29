package com.silviticas.dumplings.ui.backup.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.PreferenceItem
import com.silviticas.dumplings.ui.redux.states.BackupScreenState

@Composable
fun BackSettingOptions(
    state: BackupScreenState,
    updatedState: (BackupScreenState) -> Unit,
    launchDirectorySelector: () -> Unit
) {
    Column {
        AnimatedVisibility(visible = state.isBackupEnabled == true) {
            BackupEnableOptions(state, updatedState, launchDirectorySelector)
        }

        AnimatedVisibility(visible = state.isBackupEnabled != true) {
            PreferenceItem(title = R.string.turn_on_backup, onClickItem = launchDirectorySelector)
        }
    }
}
