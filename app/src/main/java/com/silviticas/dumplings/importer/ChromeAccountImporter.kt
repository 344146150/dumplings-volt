package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.states.RestoreChromeBackupState

class ChromeAccountImporter : AccountsImporter {
    override fun getImporterTitle(): Int = R.string.google_backup
    override fun getImporterDesc(): Int? = null

    override fun allowedMimeType(): String {
        return "text/comma-separated-values"
    }

    override fun readFileGetAction(
        file: Uri
    ): Action {
        return UpdateDialogAction(RestoreChromeBackupState(file))
    }
}
