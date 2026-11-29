package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction

class KeyPassAccountImporter : AccountsImporter {
    override fun getImporterTitle(): Int {
        return R.string.keypass_backup
    }

    override fun getImporterDesc(): Int? = null

    override fun allowedMimeType(): String {
        return "*/*"
    }

    override fun readFileGetAction(
        file: Uri
    ): Action {
        return UpdateDialogAction(com.silviticas.dumplings.ui.redux.states.RestoreKeyPassBackupState(file))
    }
}
