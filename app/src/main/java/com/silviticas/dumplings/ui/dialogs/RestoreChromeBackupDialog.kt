package com.silviticas.dumplings.ui.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.opencsv.CSVReader
import com.opencsv.exceptions.CsvMalformedLineException
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.LoadingDialog
import com.silviticas.dumplings.ui.commonComponents.showToast
import com.silviticas.dumplings.ui.home.DashboardViewModel
import java.io.FileNotFoundException

private fun canonicalKey(raw: String): String =
    com.silviticas.dumplings.importer.CsvAutoMapper.canonicalKey(raw).orEmpty()

/**
 * Chrome/通用 CSV 备份恢复弹窗。
 *
 * 解析完成后直接经 [DashboardViewModel] 写库（原 RestoreAccountsAction 中转的等价路径），
 * 然后通过 [onDismiss] 关闭并提示结果。
 */
@Composable
fun RestoreChromeBackupDialog(
    fileUri: android.net.Uri,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: DashboardViewModel = hiltViewModel()

    LaunchedEffect(key1 = fileUri, block = {
        try {
            val inputStream = context.contentResolver.openInputStream(fileUri)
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
            viewModel.restoreBackup(listOfAccounts)
            context.showToast(R.string.backup_restored)
            onDismiss()
        } catch (e: CsvMalformedLineException) {
            context.showToast(R.string.invalid_csv_file)
            onDismiss()
        } catch (e: FileNotFoundException) {
            context.showToast(R.string.file_not_found)
            onDismiss()
        }
    })

    LoadingDialog(R.string.restore)
}
