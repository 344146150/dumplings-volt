package com.silviticas.dumplings.importer

import android.net.Uri
import com.silviticas.dumplings.ui.redux.actions.Action

interface AccountsImporter {
    fun getImporterTitle(): Int

    fun getImporterDesc(): Int?

    fun allowedMimeType(): String

    fun readFileGetAction(file: Uri): Action
}
