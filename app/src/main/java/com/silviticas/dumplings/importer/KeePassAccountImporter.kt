package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.states.RestoreKeePassBackupState

class KeePassAccountImporter : AccountsImporter {
    override fun getImporterTitle(): Int = R.string.keepass_backup
    override fun getImporterDesc(): Int = R.string.keepass_backup_desc

    override fun allowedMimeType(): String {
        return "text/comma-separated-values"
    }

    override fun readFileGetAction(
        file: Uri
    ): Action {
        return UpdateDialogAction(RestoreKeePassBackupState(file))
    }
}
