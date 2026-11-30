package com.silviticas.dumplings.ui.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.opencsv.CSVReader
import com.opencsv.exceptions.CsvMalformedLineException
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.LoadingDialog
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.RestoreAccountsAction
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.states.RestoreChromeBackupState
import org.reduxkotlin.compose.rememberTypedDispatcher
import java.io.FileNotFoundException

private fun canonicalKey(raw: String): String =
    com.silviticas.dumplings.importer.CsvAutoMapper.canonicalKey(raw).orEmpty()


@Composable
fun RestoreChromeBackupDialog(
    state: RestoreChromeBackupState
) {
    val (selectedFile) = state

    val dispatchAction = rememberTypedDispatcher<Action>()

    val context = LocalContext.current

    val onCompleteOrCancel: (ToastAction) -> Unit = {
        dispatchAction(UpdateDialogAction(null))
        dispatchAction(it)
    }

    LaunchedEffect(key1 = selectedFile, block = {
        try {
            val inputStream = context.contentResolver.openInputStream(selectedFile)
            val reader = CSVReader(inputStream?.reader())
            val myEntries: List<Array<String>> = reader.readAll()
            val headers = myEntries[0]
            val result = myEntries.drop(1).map { data ->
                headers.zip(data).toMap()
            }
            val listOfAccounts = ArrayList<AccountModel>()
            result.forEach { row ->
                // 表头可能是 name/name2、Title、账户、用户名……统一归一到 5 个键
                val normalized = row.entries.associate { (k, v) -> canonicalKey(k) to v }
                val password = normalized["password"].orEmpty()
                val username = normalized["username"].orEmpty()
                // 密码和账号都空的行当作空行/表尾，跳过
                if (password.isBlank() && username.isBlank()) return@forEach
                listOfAccounts.add(
                    AccountModel(
                        title = normalized["name"]?.takeIf { it.isNotBlank() }
                            ?: normalized["url"]?.takeIf { it.isNotBlank() }
                            ?: "导入账户",
                        notes = normalized["note"],
                        password = password.ifBlank { null },
                        username = username.ifBlank { null },
                        site = normalized["url"],
                        // 表里带「平台/类别」列时直接落到对应平台，省得再一个个绑
                        provider = com.silviticas.dumplings.importer.CsvAutoMapper
                            .providerKey(normalized["platform"])
                    )
                )
            }
            dispatchAction(RestoreAccountsAction(listOfAccounts))
            onCompleteOrCancel(ToastAction(R.string.backup_restored))
        } catch (e: CsvMalformedLineException) {
            onCompleteOrCancel(ToastAction(R.string.invalid_csv_file))
        } catch (e: FileNotFoundException) {
            onCompleteOrCancel(ToastAction(R.string.file_not_found))
        }
    })

    LoadingDialog(R.string.restore)
}
