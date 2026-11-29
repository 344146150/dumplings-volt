package com.silviticas.dumplings.ui.passwordHint

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.silviticas.common.utils.setPasswordHint
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.DefaultBottomAppBar
import com.silviticas.dumplings.ui.commonComponents.DefaultTopAppBar
import com.silviticas.dumplings.ui.commonComponents.DumplingsInputField
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.BatchActions
import com.silviticas.dumplings.ui.redux.actions.GoBackAction
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import kotlinx.coroutines.launch
import org.reduxkotlin.compose.rememberTypedDispatcher

@Composable
fun PasswordHintScreen() {
    val dispatchAction = rememberTypedDispatcher<Action>()

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current
    val (passwordHint, setPasswordHint) = rememberSaveable { mutableStateOf(userSettings.passwordHint ?: "") }
    var showRemoveDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            DefaultTopAppBar(title = R.string.app_password_hint, subtitle = R.string.app_password_hint_desc)
        }
    ) { contentPadding ->
        Surface(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Input Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Help icon and text
                        TextButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = "帮助",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "什么样的提示语更安全？",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                        
                        // Input field
                        DumplingsInputField(
                            placeholder = R.string.enter_password_hint,
                            value = passwordHint,
                            setValue = setPasswordHint,
                        )
                        
                        // Current status
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (userSettings.passwordHint != null) 
                                    MaterialTheme.colorScheme.tertiaryContainer 
                                else 
                                    MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Text(
                                text = if (userSettings.passwordHint != null) 
                                    "你已设置了密码提示语" 
                                else 
                                    "你还没有设置密码提示语",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                                color = if (userSettings.passwordHint != null) 
                                    MaterialTheme.colorScheme.onTertiaryContainer 
                                else 
                                    MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                // Buttons
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        coroutineScope.launch {
                            context.setPasswordHint(passwordHint)
                            dispatchAction(BatchActions(GoBackAction, ToastAction(R.string.hint_change_success)))
                        }
                    },
                    enabled = passwordHint.isNotBlank()
                ) {
                    Text(
                        text = if (userSettings.passwordHint != null) 
                            stringResource(id = R.string.change_app_hint) 
                        else 
                            stringResource(id = R.string.set_app_password_hint),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                if (userSettings.passwordHint != null) {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showRemoveDialog = true }
                    ) {
                        Text(
                            text = stringResource(id = R.string.remove_app_hint),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
        
        // Remove hint confirmation dialog
        if (showRemoveDialog) {
            AlertDialog(
                onDismissRequest = { showRemoveDialog = false },
                title = { Text("移除密码提示语") },
                text = { 
                    Text(
                        "确定要移除密码提示语吗？" +
                        "移除后，如果忘记密码，将没有提示语帮你回忆。"
                    ) 
                },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                context.setPasswordHint(null)
                                dispatchAction(BatchActions(GoBackAction, ToastAction(R.string.hint_removed_success)))
                            }
                        }
                    ) {
                        Text("移除")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRemoveDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
        
        // Info dialog about hints
        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                title = { Text("密码提示语建议") },
                text = { 
                    Column {
                        Text(
                            "A good password hint should:",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Text("• Be meaningful only to you")
                        Text("• Not reveal your actual password")
                        Text("• Remind you of your password pattern")
                        Text("• Avoid personal information others might know")
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            "Examples:",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Text("• “第一只宠物 + 年份”")
                        Text("• “最喜欢的电影角色”")
                        Text("• “常借的那本书名”")
                    }
                },
                confirmButton = {
                    Button(onClick = { showInfoDialog = false }) {
                        Text("知道了")
                    }
                }
            )
        }
    }
}

@Preview
@Composable
fun PPasswordHintScreen() {
    PasswordHintScreen()
}
