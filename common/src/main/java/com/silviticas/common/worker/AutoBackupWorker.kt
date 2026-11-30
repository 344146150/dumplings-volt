package com.silviticas.common.worker

import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.silviticas.common.AppDatabase
import com.silviticas.common.utils.BACKUP_FILE_BASE_NAME
import com.silviticas.common.utils.backupAccounts
import com.silviticas.common.utils.canUserAccessBackupDirectory
import com.silviticas.common.utils.getUserSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class AutoBackupWorker @AssistedInject constructor(
    @Assisted val appContext: Context,
    @Assisted params: WorkerParameters,
    val appDatabase: AppDatabase
) :
    CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            if (appContext.canUserAccessBackupDirectory()) {
                val userSettings = appContext.getUserSettings()
                val selectedDirectory = Uri.parse(userSettings.backupDirectory)
                appContext.backupAccounts(
                    appDatabase,
                    selectedDirectory,
                    // 覆盖模式：写回同一个 dumplings.keypass；
                    // 不覆盖：每次留一份 dumplings_<时间戳>.keypass 的历史副本
                    if (userSettings.overrideAutoBackup) {
                        BACKUP_FILE_BASE_NAME
                    } else {
                        "${BACKUP_FILE_BASE_NAME}_${System.currentTimeMillis()}"
                    }
                )
            }

            Result.success()
        }
    }
}
