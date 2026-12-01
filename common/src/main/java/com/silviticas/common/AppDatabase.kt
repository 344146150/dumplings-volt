package com.silviticas.common

import androidx.room.Database
import androidx.room.RoomDatabase
import com.silviticas.common.data.AccountModel
import com.silviticas.common.db.DbDao

/*
* @author Yogesh Paliyal
* yogeshpaliyal.foss@gmail.com
* https://techpaliyal.com
* created on 30-01-2021 20:37
*/

const val DB_VERSION_3 = 3
const val DB_VERSION_4 = 4
const val DB_VERSION_5 = 5
const val DB_VERSION_6 = 6
const val DB_VERSION_7 = 7
const val DB_VERSION_8 = 8
const val DB_VERSION_9 = 9
const val DB_VERSION_10 = 10
const val DB_VERSION_11 = 11
const val DB_VERSION_12 = 12
const val DB_VERSION_13 = 13
const val DB_VERSION_14 = 14
const val DB_VERSION_15 = 15
const val DB_VERSION_16 = 16

@Database(
    entities = [AccountModel::class],
    version = DB_VERSION_16,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // define DAO start
    abstract fun getDao(): DbDao
    // define DAO end
}
