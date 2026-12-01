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
import com.silviticas.common.utils.updateLastKeyPhraseEnterTime
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.showToast
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import kotlinx.coroutines.launch

@Composable
fun ValidateKeyPhraseDialog(
    onForgot: () -> Unit,
    onDismiss: () -> Unit
) {
    val (keyphrase, setKeyPhrase) = remember {
        mutableStateOf("")
    }

    val userSettings = LocalUserSettings.current
    val context = LocalContext.current

    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        title = {
            Text(text = stringResource(id = R.string.validate_keyphrase))
        },
        confirmButton = {
            TextButton(onClick = {
                if (keyphrase.isEmpty()) {
                    context.showToast(R.string.alert_blank_keyphrase)
                    return@TextButton
                }

                if (userSettings.backupKey != keyphrase) {
                    context.showToast(R.string.mismatch_keyphrase)
                    return@TextButton
                }

                coroutineScope.launch {
                    context.updateLastKeyPhraseEnterTime(System.currentTimeMillis())
                    context.showToast(R.string.valid_keyphrase)
                    onDismiss()
                }
            }) {
                Text(text = stringResource(id = R.string.validate))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(1f)) {
                Text(text = stringResource(id = R.string.keyphrase_validate_info))
                Spacer(modifier = Modifier.size(8.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(1f),
                    value = keyphrase,
                    onValueChange = setKeyPhrase,
                    placeholder = {
                        Text(text = stringResource(id = R.string.enter_keyphrase))
                    }
                )

                Spacer(modifier = Modifier.size(8.dp))

                TextButton(onClick = onForgot) {
                    Text(text = stringResource(id = R.string.forgot_keyphrase_question))
                }

                Spacer(modifier = Modifier.size(8.dp))
            }
        }
    )
}
