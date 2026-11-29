package com.silviticas.dumplings.ui.redux.states

import com.silviticas.dumplings.importer.AccountsImporter

data class BackupImporterState(
    val selectedImported: AccountsImporter? = null
) : ScreenState()
