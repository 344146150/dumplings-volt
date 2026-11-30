package com.silviticas.common.utils

import android.content.Context
import android.net.Uri
import android.text.TextUtils
import androidx.documentfile.provider.DocumentFile
import com.silviticas.common.AppDatabase
import com.silviticas.common.dbhelper.createBackup
import java.security.SecureRandom

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 20-02-2021 22:10
*/

fun getRandomString(sizeOfRandomString: Int): String {
    val ALLOWED_CHARACTERS =
        "0123456789qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM!@#$%&*_+"
    val random = SecureRandom()
    val sb = StringBuilder(sizeOfRandomString)
    for (i in 0 until sizeOfRandomString) sb.append(
        ALLOWED_CHARACTERS[
            random.nextInt(
                ALLOWED_CHARACTERS.length
            )
        ]
    )
    return sb.toString()
}

suspend fun Context?.canUserAccessBackupDirectory(): Boolean {
    if (this != null) {
        val backupDirectoryUri = getUri(getUserSettings().backupDirectory)
        if (backupDirectoryUri != null) {
            val backupDirectory = DocumentFile.fromTreeUri(this, backupDirectoryUri)
            val listOfConditions = arrayListOf<Boolean?>()
            listOfConditions.add(backupDirectory != null)
            listOfConditions.add(backupDirectory?.exists())
            listOfConditions.add(backupDirectory?.canRead())
            listOfConditions.add(backupDirectory?.canWrite())
            return listOfConditions.all { it == true }
        }
    }
    return false
}

/**
 * 备份文件主名。手动导出固定用这个名字，重复备份覆盖同一个文件，
 * 不会像以前那样每点一次就在目录里堆一份 key_pass_backup_<时间戳>。
 * 自动备份想要留历史时，由调用方传入带时间戳的名字。
 */
const val BACKUP_FILE_BASE_NAME = "dumplings"

const val BACKUP_FILE_EXTENSION = ".keypass"

/**
 * @return Pair (Boolean to check if backup is for first time, is backup is for first time show user alert to save encryption key)
 * Second Value contains the encryption key
 */
suspend fun Context?.backupAccounts(
    appDb: AppDatabase,
    selectedDirectory: Uri,
    customFileName: String? = null
): Pair<Boolean, String>? {
    this ?: return null

    val keyPair = getOrCreateBackupKey()

    val fileName = (customFileName ?: BACKUP_FILE_BASE_NAME) + BACKUP_FILE_EXTENSION

    val directory = DocumentFile.fromTreeUri(this, selectedDirectory)

    // findFile / createFile 会走 ContentProvider，部分 Provider 会直接抛异常（不是返回 null），
    // 这里兜住，失败统一走"返回 null -> 上层提示备份失败"，不要让异常冒到 UI 线程把应用崩掉
    val docFile = runCatching {
        directory?.findFile(fileName) ?: directory?.createFile("*/*", fileName)
    }.getOrNull()

    // 建文件失败时不能再假装成功：否则用户以为"备份完成"，目录里其实什么都没有
    if (docFile == null) {
        return null
    }

    // 写盘阶段同样可能抛 CryptoException（IO 失败、流被 Provider 断开），一律按失败处理
    val written = runCatching {
        appDb.createBackup(
            keyPair.second,
            contentResolver,
            docFile.uri
        )
    }.getOrDefault(false)
    if (written.not()) {
        return null
    }

    setBackupTime(System.currentTimeMillis())

    return keyPair
}

private fun getUri(string: String?): Uri? {
    val uri = string
    return if (TextUtils.isEmpty(uri)) {
        null
    } else {
        Uri.parse(uri)
    }
}
