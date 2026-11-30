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
    suspend fun getAllAccountsList(): List<AccountModel>

    /** 隐私页：只取被标记为银行卡的账户 */
    @Query("SELECT * FROM account WHERE is_private = 1 ORDER BY title ASC")
    fun getPrivateAccounts(): LiveData<List<AccountModel>>

    /** 全部账户：平台页要按站点域名自动归类，不能只取已手写 provider 的那些 */
    @Query("SELECT * FROM account ORDER BY title ASC")
    fun getAllAccountsLive(): LiveData<List<AccountModel>>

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

    @Query(
        "SELECT * FROM account " +
            "WHERE " +
            // 「全部」页放普通账户 + 所有挂在父账号下的子账号；
            // 纯平台账号（没有父账号）只在「平台」页出现
            "((provider IS NULL OR provider = '') OR parent_id IS NOT NULL) " +
            // 银行卡单独归「隐私」页，不进「全部」
            "AND is_private = 0 " +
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

    /** 父账号被删时，把挂在它下面的子账号还原成独立账号，避免出现指向不存在 id 的孤儿 */
    @Query("UPDATE account SET parent_id = NULL WHERE parent_id = :parentId")
    suspend fun clearChildrenOf(parentId: Long)

    @Query("DELETE from account WHERE id = :id")
    suspend fun deleteAccount(id: Long?)

    @Query("DELETE from account WHERE unique_id = :uniqueId")
    suspend fun deleteAccount(uniqueId: String?)

    @Delete
    suspend fun deleteAccount(accountModel: AccountModel)
}
