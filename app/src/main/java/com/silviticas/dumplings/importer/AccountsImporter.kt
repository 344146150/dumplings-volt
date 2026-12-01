package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.ui.nav.AppDialog

interface AccountsImporter {
    fun getImporterTitle(): Int

    fun getImporterDesc(): Int?

    fun allowedMimeType(): String

    /** 文件选定后返回要弹出的恢复弹窗（原 readFileGetAction 去 redux 化） */
    fun readFileGetDialog(file: Uri): AppDialog
}
