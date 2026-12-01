package com.silviticas.dumplings.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.silviticas.dumplings.R

/**
 * 忘记密钥短语提示弹窗。
 * 原实现里关闭与确认都会切回「校验密钥短语」弹窗，这里保持一致。
 */
@Composable
fun ForgotKeyPhraseDialog(onBackToValidate: () -> Unit) {
    AlertDialog(
        onDismissRequest = {
            onBackToValidate()
        },
        title = {
            Text(text = stringResource(id = R.string.forgot_keyphrase))
        },
        confirmButton = {
            TextButton(onClick = {
                onBackToValidate()
            }) {
                Text(text = stringResource(id = R.string.got_it))
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(1f)) {
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = stringResource(id = R.string.forgot_keyphrase_info))
                Spacer(modifier = Modifier.size(8.dp))
            }
        }
    )
}
