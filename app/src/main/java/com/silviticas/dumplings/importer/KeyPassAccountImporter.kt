package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.nav.AppDialog

class KeyPassAccountImporter : AccountsImporter {
    override fun getImporterTitle(): Int {
        return R.string.keypass_backup
    }

    override fun getImporterDesc(): Int? = null

    override fun allowedMimeType(): String {
        return "*/*"
    }

    override fun readFileGetDialog(file: Uri): AppDialog {
        return AppDialog.RestoreKeyPass(file)
    }
}
