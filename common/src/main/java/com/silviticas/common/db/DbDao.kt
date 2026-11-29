package com.silviticas.common.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.silviticas.common.data.AccountModel
import kotlinx.coroutines.flow.Flow

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 30-01-2021 21:43
*/

@Dao
interface DbDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAccount(vararg accountModel: AccountModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAccount(accountModel: List<AccountModel>)

    @Query("SELECT * FROM account ORDER BY title ASC")
    fun getAllAccounts(): LiveData<List<AccountModel>>

    @Query("SELECT * FROM account ORDER BY title ASC")
    suspend fun getAllAccountsList(): List<AccountModel>

    /** 已关联第三方平台的账户，供「互联」页分组展示 */
    @Query("SELECT * FROM account WHERE provider IS NOT NULL AND provider <> '' ORDER BY title ASC")
    fun getLinkedAccounts(): LiveData<List<AccountModel>>

    /** 同上的挂起版本：编辑页「链接」栏要一次拿到互联里的全部账户 */
    @Query("SELECT * FROM account WHERE provider IS NOT NULL AND provider <> '' ORDER BY title ASC")
    suspend fun getAllLinkedAccountsList(): List<AccountModel>

    /** 某个平台下的全部账户（双向链接：平台 → 账户 / 账户 → 平台） */
    @Query("SELECT * FROM account WHERE provider = :provider ORDER BY title ASC")
    suspend fun getAccountsByProvider(provider: String): List<AccountModel>

    @Query("SELECT * FROM account WHERE site = :packageName ORDER BY title ASC")
    suspend fun getAllAccountsListByPackageName(packageName: String): List<AccountModel>


    @Query("SELECT * FROM account where username = :username")
    suspend fun getAccountDetail(username: String): AccountModel?

    @Query(
        "SELECT * FROM account " +
            "WHERE " +
            // 主页只放普通账户，第三方平台的账户统一归「互联」页管理
            "(provider IS NULL OR provider = '') " +
            "AND CASE WHEN :tag IS NOT NULL " +
            "THEN (tags LIKE '%'||:tag||'%' ) " +
            "ELSE 1 END " +
            "AND ((username LIKE '%'||:query||'%' ) " +
            "OR (title LIKE '%'||:query||'%' ) " +
            "OR (notes LIKE '%'||:query||'%' )) " +
            "ORDER BY" +
            " CASE" +
            "    WHEN :sortingField = 'username' THEN username" +
            "    WHEN :sortingField = 'title' THEN title" +
            "    WHEN :sortingField = 'notes' THEN notes" +
            "  END ASC"
    )
    fun getAllAccountsAscending(
        query: String?,
        tag: String?,
        sortingField: String?
    ): List<AccountModel>

    @Query(
        "SELECT * FROM account " +
            "WHERE " +
            "(provider IS NULL OR provider = '') " +
            "AND CASE WHEN :tag IS NOT NULL " +
            "THEN (tags LIKE '%'||:tag||'%' ) " +
            "ELSE 1 END " +
            "AND ((username LIKE '%'||:query||'%' ) " +
            "OR (title LIKE '%'||:query||'%' ) " +
            "OR (notes LIKE '%'||:query||'%' )) " +
            "ORDER BY" +
            " CASE" +
            "    WHEN :sortingField = 'username' THEN username" +
            "    WHEN :sortingField = 'title' THEN title" +
            "    WHEN :sortingField = 'notes' THEN notes" +
            "  END DESC"
    )
    fun getAllAccountsDescending(
        query: String?,
        tag: String?,
        sortingField: String?
    ): List<AccountModel>

    @Query("SELECT * FROM account WHERE id = :id")
    suspend fun getAccount(id: Long?): AccountModel?

    @Query(
        "SELECT DISTINCT tags FROM account " +
            "WHERE tags IS NOT NULL AND tags <> '' " +
            "AND (provider IS NULL OR provider = '')"
    )
    fun getTags(): Flow<List<String>>

    @Query("DELETE from account WHERE id = :id")
    suspend fun deleteAccount(id: Long?)

    @Query("DELETE from account WHERE unique_id = :uniqueId")
    suspend fun deleteAccount(uniqueId: String?)

    @Delete
    suspend fun deleteAccount(accountModel: AccountModel)
}
