package com.silviticas.dumplings.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.dbhelper.restoreBackup
import com.silviticas.common.utils.BACKUP_KEY_LENGTH
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.showToast
import com.silviticas.dumplings.ui.home.DashboardViewModel
import kotlinx.coroutines.launch

@Composable
fun RestoreKeyPassBackupDialog(
    fileUri: android.net.Uri,
    onDismiss: () -> Unit
) {
    val (keyphrase, setKeyPhrase) = remember {
        mutableStateOf("")
    }

    val context = LocalContext.current
    val viewModel: DashboardViewModel = hiltViewModel()

    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(id = R.string.restore))
        },
        confirmButton = {
            TextButton(onClick = {
                if (keyphrase.isEmpty()) {
                    context.showToast(R.string.alert_blank_keyphrase)
                    return@TextButton
                }

                if (keyphrase.length != BACKUP_KEY_LENGTH) {
                    context.showToast(R.string.alert_invalid_keyphrase)
                    return@TextButton
                }
                coroutineScope.launch {
                    val result =
                        restoreBackup(keyphrase, context.contentResolver, fileUri)

                    if (result != null) {
                        viewModel.restoreBackup(result)
                        context.showToast(R.string.backup_restored)
                        onDismiss()
                    } else {
                        context.showToast(R.string.invalid_keyphrase)
                    }
                }
            }) {
                Text(text = stringResource(id = R.string.restore))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(1f)) {
                Text(text = stringResource(id = R.string.keyphrase_restore_info))
                Spacer(modifier = Modifier.size(8.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(1f),
                    value = keyphrase,
                    onValueChange = setKeyPhrase,
                    placeholder = {
                        Text(text = stringResource(id = R.string.enter_keyphrase))
                    }
                )
            }
        }
    )
}
