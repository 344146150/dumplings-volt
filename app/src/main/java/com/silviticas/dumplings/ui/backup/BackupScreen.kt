package com.silviticas.dumplings.ui.backup

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.silviticas.common.utils.canUserAccessBackupDirectory
import com.silviticas.common.utils.clearBackupKey
import com.silviticas.common.utils.setAutoBackupEnabled
import com.silviticas.common.utils.setBackupDirectory
import com.silviticas.common.utils.setOverrideAutoBackup
import com.silviticas.common.utils.updateLastKeyPhraseEnterTime
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.backup.components.BackSettingOptions
import com.silviticas.dumplings.ui.backup.components.BackupDialogs
import com.silviticas.dumplings.ui.commonComponents.DefaultTopAppBar
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import kotlinx.coroutines.launch

@Composable
fun BackupScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current
    val coroutineScope = rememberCoroutineScope()

    // 本页状态自持（原 redux ScreenState 改为页面本地状态），整份替换
    var state by remember { mutableStateOf(BackupUiState()) }

    val launcher = rememberLauncherForActivityResult(DumplingsBackupDirectoryPick()) {
        if (it == null) {
            return@rememberLauncherForActivityResult
        }

        context.contentResolver.takePersistableUriPermission(
            it,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )

        coroutineScope.launch {
            val dialog = if (userSettings.isKeyPresent()) {
                ShowKeyphrase
            } else {
                SelectKeyphraseType
            }
            state = state.copy(
                backupDirectory = it,
                dialog = dialog
            )
        }
    }

    LaunchedEffect(state) {
        state.backupDirectory?.let {
            context.setBackupDirectory(it.toString())
        }
        state.isAutoBackupEnabled?.let {
            context.setAutoBackupEnabled(it)
        }
        state.overrideAutoBackup?.let {
            context.setOverrideAutoBackup(it)
        }
    }

    LaunchedEffect(state.isBackupEnabled) {
        state.isBackupEnabled?.let {
            if (it.not()) {
                context.clearBackupKey()
            }
            context.updateLastKeyPhraseEnterTime(System.currentTimeMillis())
        }
    }

    LaunchedEffect(Unit) {
        val isBackupEnabled = (
            context.canUserAccessBackupDirectory() && (userSettings.isKeyPresent())
            )

        val isAutoBackupEnabled = userSettings.autoBackupEnable
        val overrideAutoBackup = userSettings.overrideAutoBackup

        val lastBackupTime = userSettings.backupTime
        val backupDirectory =
            if (userSettings.backupDirectory != null) Uri.parse(userSettings.backupDirectory) else null

        state = state.copy(
            isBackupEnabled = isBackupEnabled,
            isAutoBackupEnabled = isAutoBackupEnabled,
            overrideAutoBackup = overrideAutoBackup,
            lastBackupTime = lastBackupTime,
            backupDirectory = backupDirectory
        )
    }

    Scaffold(topBar = {
        DefaultTopAppBar(
            showBackButton = true,
            title = R.string.credentials_backups,
            subtitle = R.string.backup_screen_desc,
            onBack = onBack
        )
    }) { contentPadding ->
        Surface(modifier = Modifier.padding(contentPadding).fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {

                // Backup Settings Options
                BackSettingOptions(state, updatedState = {
                    state = it
                }) {
                    launcher.launch(arrayOf())
                }
            }
        }
    }

    BackupDialogs(state = state) {
        state = it
    }
}
