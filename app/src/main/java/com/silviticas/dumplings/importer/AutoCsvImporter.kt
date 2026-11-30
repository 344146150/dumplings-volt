package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.states.RestoreChromeBackupState

/**
 * 自动识别：不预设列名，由解析层按表头猜字段。
 *
 * 实际解析在 `RestoreChromeBackupDialog` 里——两种入口共用同一套「宽松列名映射」，
 * 所以 Chrome 导出的严格表头和 KeePass/国内浏览器的各种叫法都能进得来。
 */
class AutoCsvImporter : AccountsImporter {
    override fun getImporterTitle(): Int = R.string.auto_detect_import
    override fun getImporterDesc(): Int? = R.string.auto_detect_import_desc

    override fun allowedMimeType(): String = "*/*"

    override fun readFileGetAction(file: Uri): Action =
        UpdateDialogAction(RestoreChromeBackupState(file))
}
