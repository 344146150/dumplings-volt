package com.silviticas.dumplings.ui.backup.components

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.utils.backupAccounts
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.CopyToClipboard
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.settings.MySettingsViewModel
import org.reduxkotlin.compose.rememberTypedDispatcher

@Composable
fun ShowKeyPhraseDialog(
    selectedDirectory: Uri?,
    mySettingsViewModel: MySettingsViewModel = hiltViewModel(),
    onYesClicked: () -> Unit,
    saveKeyphrase: () -> Unit
) {
    if (selectedDirectory == null) {
        return
    }

    val dispatchAction = rememberTypedDispatcher<Action>()

    val context = LocalContext.current
    val (backupInfo, setBackupInfo) = remember {
        mutableStateOf<Pair<Boolean, String>?>(null)
    }

    // 导出必须只做一次。
    // remember 跟随这个对话框的生命周期：对话框关掉再打开才会重新导出；
    // 同一次打开期间，无论重组多少次都不会再写第二份文件。
    val (exported, setExported) = remember(selectedDirectory) {
        mutableStateOf(false)
    }

    LaunchedEffect(key1 = selectedDirectory, block = {
        if (exported) {
            return@LaunchedEffect
        }
        setExported(true)

        val localBackupInfo = context.backupAccounts(
            mySettingsViewModel.appDb,
            selectedDirectory
        )
        if (localBackupInfo == null) {
            // 目录里建不出文件（权限被收回、Provider 拒绝等）时以前是静默"成功"，这里如实报错
            dispatchAction(ToastAction(R.string.backup_failed))
            onYesClicked()
            return@LaunchedEffect
        }
        setBackupInfo(localBackupInfo)
        saveKeyphrase()
    })

    val info = backupInfo
    if (info != null) {
        val newKeyCreated = info.first
        if (newKeyCreated) {
            AlertDialog(onDismissRequest = {}, title = {
                Text(text = stringResource(id = R.string.alert))
            }, confirmButton = {
                    TextButton(onClick = {
                        onYesClicked()
                    }) {
                        Text(stringResource(id = R.string.yes))
                    }
                }, text = {
                    Column {
                        Text(text = stringResource(id = R.string.copy_keypharse_msg))
                        TextButton(onClick = {
                            dispatchAction(CopyToClipboard(info.second))
                        }) {
                            Text(text = info.second)
                        }
                    }
                })
        } else {
            // 提示必须放在 effect 里：写在 composition 里的话，页面上任何一次状态变化都会重放一遍 toast；
            // 同时要顺手关掉对话框，否则 dialog 一直是 ShowKeyphrase，下次点"创建备份"状态不变、什么都不会发生。
            LaunchedEffect(info) {
                dispatchAction(ToastAction(R.string.backup_completed))
                onYesClicked()
            }
        }
    }
}
