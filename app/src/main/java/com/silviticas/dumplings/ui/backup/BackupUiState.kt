package com.silviticas.dumplings.ui.backup

import android.net.Uri
import java.net.URLDecoder

/**
 * 备份页本页状态（原 ui/redux/states/BackupScreenState 去 ScreenState 化的搬运）。
 *
 * 状态只属于备份页自己，由 BackupScreen 用 remember 持有并整份替换；
 * 导出后的时间戳、目录变更不再经过全局 state。
 */
data class BackupUiState(
    val isBackupEnabled: Boolean? = null,
    val isAutoBackupEnabled: Boolean? = null,
    val overrideAutoBackup: Boolean? = null,
    val lastBackupTime: Long? = null,
    val backupDirectory: Uri? = null,
    val dialog: BackupDialog? = null
) {
    fun getFormattedBackupDirectory(): String {
        if (backupDirectory == null) {
            return ""
        }
        val splittedPath = URLDecoder.decode(backupDirectory.toString(), "utf-8").split("/")
        return splittedPath.get(splittedPath.lastIndex)
    }
}

sealed interface BackupDialog

object SelectKeyphraseType : BackupDialog

object CustomKeyphrase : BackupDialog

object ShowKeyphrase : BackupDialog
