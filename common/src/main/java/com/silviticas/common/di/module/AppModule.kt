package com.silviticas.common.di.module

import android.content.Context
import android.content.pm.ApplicationInfo
import android.database.sqlite.SQLiteException
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.silviticas.common.AppDatabase
import com.silviticas.common.DB_VERSION_3
import com.silviticas.common.DB_VERSION_4
import com.silviticas.common.DB_VERSION_5
import com.silviticas.common.DB_VERSION_6
import com.silviticas.common.DB_VERSION_7
import com.silviticas.common.DB_VERSION_8
import com.silviticas.common.DB_VERSION_9
import com.silviticas.common.DB_VERSION_10
import com.silviticas.common.DB_VERSION_11
import com.silviticas.common.DB_VERSION_12
import com.silviticas.common.DB_VERSION_13
import com.silviticas.common.DB_VERSION_14
import com.silviticas.common.DB_VERSION_15
import com.silviticas.common.DB_VERSION_16
import com.silviticas.common.R
import com.silviticas.common.utils.getRandomString
import com.silviticas.common.utils.getUserSettingsOrNull
import com.silviticas.common.utils.setDatabasePassword
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.nio.charset.Charset
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun getDb(@ApplicationContext context: Context): AppDatabase {
        // 库名必须与显示名解耦：app_name 已改为中文「饺子馅儿」，若继续用它做文件名，
        // 一是路径含中文，二是以后每次改显示名都会指向一个全新空库，用户数据看起来凭空消失。
        val dbName = context.resolveDbName()
        context.migrateLegacyDbFiles(dbName)
        val dbNameEncrypted = "$dbName.encrypted"

        val builder = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            dbNameEncrypted
        )

        var userEnteredPassphrase: String
        var isMigratedFromNonEncryption = false

        runBlocking {
            val userSettings = context.getUserSettingsOrNull()
            if (userSettings?.dbPassword == null) {
                userEnteredPassphrase = getRandomString()
                isMigratedFromNonEncryption = true
                context.setDatabasePassword(userEnteredPassphrase)
            } else {
                userEnteredPassphrase = userSettings.dbPassword
            }
        }

        System.loadLibrary("sqlcipher");

        if (isMigratedFromNonEncryption) {
            context.migrateNonEncryptedToEncryptedDb(dbName, dbNameEncrypted, userEnteredPassphrase)
        }

        val passphrase: ByteArray? = getBytes(userEnteredPassphrase)
        val factory = SupportOpenHelperFactory(passphrase)
        builder.openHelperFactory(factory)
        builder.addMigrations(object : Migration(DB_VERSION_3, DB_VERSION_4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `account` ADD COLUMN `unique_id` TEXT")
                database.query("select id,unique_id from `account` where unique_id IS NULL")
                    .use {
                        while (it.moveToNext()) {
                            val id = it.getInt(0)
                            val query =
                                "update `account` set `unique_id` = '${getRandomString()}' where `id` = '$id'"
                            database.execSQL(query)
                        }
                    }
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_4, DB_VERSION_5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `account` ADD COLUMN `type` INT DEFAULT 0")
            }
        })

        builder.addMigrations(object : Migration(DB_VERSION_6, DB_VERSION_7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Move type = 2, to Default 0, move password to secret
                database.execSQL("ALTER TABLE `account` ADD COLUMN `secret` TEXT DEFAULT NULL")
                database.execSQL("UPDATE `account` SET secret = password, password = null, type = 1 WHERE type = 2")
                database.execSQL("UPDATE `account` SET `unique_id` = '${getRandomString()}' WHERE `unique_id` IS NULL")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_7, DB_VERSION_8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.query("select id from `account` where unique_id IN (SELECT unique_id FROM `account` GROUP BY unique_id HAVING COUNT(unique_id) > 1)")
                    .use {
                        while (it.moveToNext()) {
                            val id = it.getInt(0)
                            val query =
                                "update `account` set `unique_id` = '${getRandomString()}' where `id` = '$id'"
                            database.execSQL(query)
                        }
                    }
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_8, DB_VERSION_9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 互联模块：标记账户所属的第三方平台，NULL 表示普通账户
                database.execSQL("ALTER TABLE `account` ADD COLUMN `provider` TEXT DEFAULT NULL")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_9, DB_VERSION_10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 父子账号：NULL 表示自己是父账号
                database.execSQL("ALTER TABLE `account` ADD COLUMN `parent_id` INTEGER DEFAULT NULL")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_10, DB_VERSION_11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 隐私账户（银行卡）：默认 0，老数据全是普通账户
                database.execSQL("ALTER TABLE `account` ADD COLUMN `is_private` INTEGER NOT NULL DEFAULT 0")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_11, DB_VERSION_12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 绑定账号标记：老数据一律 0，候选列表初始为空
                database.execSQL("ALTER TABLE `account` ADD COLUMN `is_anchor` INTEGER NOT NULL DEFAULT 0")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_12, DB_VERSION_13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // TOTP 功能下线：删掉 secret 列。minSdk 23 不支持 DROP COLUMN，按重建表方式迁移。
                // 新表结构与 AccountModel（Room 期望的 schema）逐列一致，is_private/is_anchor 老数据全为 0。
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `_new_account` (`id` INTEGER PRIMARY KEY AUTOINCREMENT, `title` TEXT, " +
                        "`unique_id` TEXT, `username` TEXT, `password` TEXT, `site` TEXT, `notes` TEXT, `tags` TEXT, " +
                        "`type` INTEGER, `provider` TEXT, `is_private` INTEGER NOT NULL, `is_anchor` INTEGER NOT NULL, `parent_id` INTEGER)"
                )
                database.execSQL(
                    "INSERT INTO `_new_account` (`id`,`title`,`unique_id`,`username`,`password`,`site`,`notes`,`tags`," +
                        "`type`,`provider`,`is_private`,`is_anchor`,`parent_id`) " +
                        "SELECT `id`,`title`,`unique_id`,`username`,`password`,`site`,`notes`,`tags`," +
                        "`type`,`provider`,`is_private`,`is_anchor`,`parent_id` FROM `account`"
                )
                database.execSQL("DROP TABLE `account`")
                database.execSQL("ALTER TABLE `_new_account` RENAME TO `account`")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_13, DB_VERSION_14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 互联页的分类（wifi / pay / api）。默认 NULL：存量账户一律「未分类」，
                // 它们不进互联页，只在「账号」页里出现。
                database.execSQL("ALTER TABLE `account` ADD COLUMN `category` TEXT DEFAULT NULL")
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_14, DB_VERSION_15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 手动排序位。全 0 表示"没排过"——此时仍按名称排，所以老数据不用回填
                database.execSQL(
                    "ALTER TABLE `account` ADD COLUMN `sort_order` INTEGER NOT NULL DEFAULT 0"
                )
            }
        })
        builder.addMigrations(object : Migration(DB_VERSION_15, DB_VERSION_16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 「账号」页自己的排序位：与互联页的 sort_order 分开，
                // 两页分组依据不同，共用一列会互相搅乱
                database.execSQL(
                    "ALTER TABLE `account` ADD COLUMN `list_order` INTEGER NOT NULL DEFAULT 0"
                )
            }
        })
        return builder.build()
    }

    /** 库名固定为英文，按构建变体区分，避免 debug 与 release 共用同一个库 */
    private fun Context.resolveDbName(): String {
        val isDebuggable =
            (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return when {
            packageName.endsWith(".pro") -> "dumplings_pro"
            isDebuggable -> "dumplings_debug"
            else -> "dumplings"
        }
    }

    /**
     * 旧版本把 app_name 当库名，release 是 KeyPass、debug 是 Staging KeyPass。
     * 改名后必须把旧文件搬到新名字下，否则等于换了一个空库。
     * 加密库有 -wal / -shm / -journal 附属文件，必须一起搬，不然库会损坏。
     */
    private fun Context.migrateLegacyDbFiles(targetName: String) {
        // 旧版本用 app_name 当库名：release 是 KeyPass、debug 是 Staging KeyPass、pro 是 KeyPass Pro。
        // 优先搬当前变体对应的那个；找不到再按其他名字兜底 ——
        // 否则重新签个变体安装就会读到空库，看起来像账户全丢了。
        val preferred = when (targetName) {
            "dumplings_debug" -> "Staging KeyPass"
            "dumplings_pro" -> "KeyPass Pro"
            else -> "KeyPass"
        }
        val candidates = listOf(preferred) +
            listOf("Staging KeyPass", "KeyPass", "KeyPass Pro").filter { it != preferred }

        val suffixes = listOf("", "-wal", "-shm", "-journal")

        // 加密库（旧名.encrypted）和迁移前的明文库（旧名）都要处理
        val pairs = candidates.flatMap { legacyBase ->
            listOf(
                "$legacyBase.encrypted" to "$targetName.encrypted",
                legacyBase to targetName
            )
        }

        pairs.forEach { (fromBase, toBase) ->
            suffixes.forEach { suffix ->
                val from = getDatabasePath("$fromBase$suffix")
                val to = getDatabasePath("$toBase$suffix")
                if (from.exists() && !to.exists()) {
                    to.parentFile?.mkdirs()
                    from.renameTo(to)
                }
            }
        }
    }

    private fun Context.migrateNonEncryptedToEncryptedDb(nonEncryptedDbName: String, encryptedDbName: String, userEnteredPassphrase: String) {
        try {
            val oldDb = getDatabasePath(nonEncryptedDbName)
            val database = SQLiteDatabase.openOrCreateDatabase(oldDb, "", null,null)
            val encryptedDbPath = getDatabasePath(encryptedDbName).path
            database.rawExecSQL(
                "ATTACH DATABASE '$encryptedDbPath' AS encrypted KEY '$userEnteredPassphrase'"
            )
            database.rawExecSQL("select sqlcipher_export('encrypted')")
            database.rawExecSQL("DETACH DATABASE encrypted")
            database.close()
            oldDb.delete()
        } catch (e: SQLiteException) {
            e.printStackTrace()
        }
    }

    private fun getBytes(data: String?): ByteArray? {
        return if (data != null && data.length != 0) data.toByteArray(Charset.forName("UTF-8")) else ByteArray(
            0
        )
    }
}
