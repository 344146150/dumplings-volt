package com.silviticas.dumplings.ui.linkage

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.silviticas.common.AppDatabase
import com.silviticas.common.data.AccountModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 「互联」页的数据源。
 *
 * 取的是**全部**账户而不是只取已分类的：下游账户可能自己没分类，
 * 但它得跟着上游出现在同一张卡片里，所以父子的关系要在内存里配对。
 */
@HiltViewModel
class LinkageViewModel @Inject constructor(
    app: Application,
    private val appDb: AppDatabase
) : AndroidViewModel(app) {

    val allAccounts: LiveData<List<AccountModel>> = appDb.getDao().getAllAccountsLive()

    /** 拖拽排序：把一组账户的新位次写回 sort_order，其余字段不动 */
    fun applySortOrder(items: List<AccountModel>) {
        viewModelScope.launch {
            val dao = appDb.getDao()
            items.forEachIndexed { index, account ->
                account.id?.let { dao.updateSortOrder(it, index) }
            }
        }
    }
}
