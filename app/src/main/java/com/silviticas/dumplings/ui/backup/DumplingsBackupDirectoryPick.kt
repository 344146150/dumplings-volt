package com.silviticas.dumplings.ui.backup

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.silviticas.dumplings.MyApplication

class DumplingsBackupDirectoryPick : ActivityResultContracts.OpenDocument() {
    override fun createIntent(context: Context, input: Array<String>): Intent {
        super.createIntent(context, input)
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)

        intent.addFlags(
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        (context.applicationContext as? MyApplication)?.knownActivityLaunchTriggered()
        return intent
    }

}
