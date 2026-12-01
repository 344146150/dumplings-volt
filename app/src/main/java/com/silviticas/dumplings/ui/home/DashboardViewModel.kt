package com.silviticas.dumplings.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.silviticas.common.data.AccountModel
import com.silviticas.common.dbhelper.saveToDb
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 30-01-2021 23:02
*/
@HiltViewModel
class DashboardViewModel @Inject constructor(
    application: Application,
    val appDb: com.silviticas.common.AppDatabase
) :
    AndroidViewModel(application) {

    private val appDao = appDb.getDao()

    val mediator = MediatorLiveData<List<AccountModel>>()

    // 上一次的查询条件：删/撤销/排序之后要按同样的条件重查一遍，
    // 否则列表是"改完库但界面不动"，看起来像操作没生效
    private var lastKeyword: String? = null
    private var lastTag: String? = null
    private var lastSortField: String? = null
    private var lastAscending: Boolean = true

    fun queryUpdated(
        keyword: String?,
        tag: String?,
        sortField: String?,
        sortAscending: Boolean = true
    ) {
        lastKeyword = keyword
        lastTag = tag
        lastSortField = sortField
        lastAscending = sortAscending
        viewModelScope.launch(Dispatchers.IO) {
            if (sortAscending) {
                mediator.postValue(appDao.getAllAccountsAscending(keyword ?: "", tag, sortField))
            } else {
                mediator.postValue(appDao.getAllAccountsDescending(keyword ?: "", tag, sortField))
            }
        }
    }

    private fun refresh() {
        queryUpdated(lastKeyword, lastTag, lastSortField, lastAscending)
    }

    fun restoreBackup(
        list: List<AccountModel>
    ) {
        viewModelScope.launch {
            appDb.saveToDb(list)
        }
    }

    /**
     * 删除一份快照：左滑删掉之后要能原样放回去。
     *
     * 子账户必须一起记下来——删除时它们的 parent_id 被清空了，
     * 只恢复父账户的话，下游会变成一堆没有归属的独立账户。
     */
    private data class DeletedSnapshot(
        val account: AccountModel,
        val children: List<AccountModel>
    )

    private var lastDeleted: DeletedSnapshot? = null

    /** 左滑删除：先记快照再删，删完通知调用方弹撤销条 */
    fun deleteAccount(account: AccountModel, onDone: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = appDb.getDao()
            val id = account.id
            val children = if (id != null) dao.getChildrenOf(id) else emptyList()
            if (id != null) dao.clearChildrenOf(id)
            dao.deleteAccount(account)
            lastDeleted = DeletedSnapshot(account, children)
            withContext(Dispatchers.Main) {
                refresh()
                onDone()
            }
        }
    }

    /** 撤销上一次左滑删除：账户连同下游一起回到原位次 */
    fun undoDelete(onDone: () -> Unit = {}) {
        val snapshot = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch(Dispatchers.IO) {
            val dao = appDb.getDao()
            dao.insertOrUpdateAccount(snapshot.account)
            val parentId = snapshot.account.id
            if (parentId != null && snapshot.children.isNotEmpty()) {
                dao.insertOrUpdateAccount(snapshot.children.map { it.copy(parentId = parentId) })
            }
            withContext(Dispatchers.Main) {
                refresh()
                onDone()
            }
        }
    }

    /**
     * 「账号」页拖拽排序：写的是 list_order，不是互联页那列 sort_order。
     * 两页分组依据不同（字母 vs 标签），共用一列会互相搅乱。
     */
    fun applyListOrder(items: List<AccountModel>) {
        viewModelScope.launch(Dispatchers.IO) {
            val dao = appDb.getDao()
            items.forEachIndexed { index, account ->
                account.id?.let { dao.updateListOrder(it, index) }
            }
            withContext(Dispatchers.Main) { refresh() }
        }
    }
}
