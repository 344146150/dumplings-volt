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

    /**
     * 所有被标记为绑定账号（父账户）的账户。
     *
     * 不筛 provider：主页里的普通账户也能当上游，只要在编辑页把开关打开。
     * 隐私账户一律排除——银行卡不参与任何绑定关系。
     * 排他归属：已挂在别人下的账户（parent_id 非空）不进父候选，
     * 父账户不允许再被设置为其他账户的子账户（禁止循环嵌套）。
     */
    @Query("SELECT * FROM account WHERE is_anchor = 1 AND is_private = 0 AND parent_id IS NULL ORDER BY title ASC")
    suspend fun getAnchorAccounts(): List<AccountModel>

    /** 某个父账户名下的全部子账户：子账户排他归属，只在父账户详情页里展示 */
    @Query("SELECT * FROM account WHERE parent_id = :parentId AND is_private = 0 ORDER BY title ASC")
    suspend fun getChildrenOf(parentId: Long): List<AccountModel>

    /** 某个平台下的全部账户（双向链接：平台 → 账户 / 账户 → 平台） */
    @Query("SELECT * FROM account WHERE provider = :provider ORDER BY title ASC")
    suspend fun getAccountsByProvider(provider: String): List<AccountModel>

    @Query("SELECT * FROM account WHERE site = :packageName ORDER BY title ASC")
    suspend fun getAllAccountsListByPackageName(packageName: String): List<AccountModel>

    @Query(
        "SELECT * FROM account " +
            "WHERE " +
            // 排他归属：子账户不进全局列表——搜索也不例外，
            // 它只能在所属父账户的详情页里查看、编辑、解绑。
            // 顶层只放"自己没有上游"的账户：普通账户，或下面挂着人的平台账户。
            "((parent_id IS NULL " +
            // 上游没了（被删、被改成隐私、或是导入进来的脏 id）就自己回到顶层，
            // 否则它会既不在列表里、也没有父卡片可展开，等于账号消失
            "OR NOT EXISTS (SELECT 1 FROM account AS p WHERE p.id = account.parent_id AND p.is_private = 0)) " +
            "AND (provider IS NULL OR provider = '' " +
            "OR EXISTS (SELECT 1 FROM account AS child WHERE child.parent_id = account.id))) " +
            // 银行卡单独归「隐私」页，不进「全部」，也不参与绑定关系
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
            // 排他归属：子账户不进全局列表（搜索也不例外），只能在父账户详情页里查看、编辑、解绑
            "((parent_id IS NULL " +
            // 上游没了（被删、被改成隐私、或是导入进来的脏 id）就自己回到顶层，
            // 否则它会既不在列表里、也没有父卡片可展开，等于账号消失
            "OR NOT EXISTS (SELECT 1 FROM account AS p WHERE p.id = account.parent_id AND p.is_private = 0)) " +
            "AND (provider IS NULL OR provider = '' " +
            "OR EXISTS (SELECT 1 FROM account AS child WHERE child.parent_id = account.id))) " +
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
