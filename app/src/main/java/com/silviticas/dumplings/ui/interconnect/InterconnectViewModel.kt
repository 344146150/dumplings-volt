package com.silviticas.dumplings.ui.interconnect

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.silviticas.common.AppDatabase
import com.silviticas.common.data.AccountModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InterconnectViewModel @Inject constructor(
    app: Application,
    private val appDb: AppDatabase
) : AndroidViewModel(app) {

    /**
     * 「平台」页的数据源：现在取全部账户，平台归属在 UI 侧按 `provider` 或站点域名推导，
     * 不再要求账号先被手写绑定过某个平台。
     */
    val linkedAccounts: LiveData<List<AccountModel>> = appDb.getDao().getAllAccountsLive()

    /**
     * 删除站点时**只解绑**，不碰账号本身。
     *
     * 账号表的 provider 就是站点的 key，所以"一个站点几个账号"直接按 provider 查。
     * 把这些账号的 provider 置空即可：密码、TOTP、标签全部原样保留，
     * 它们会回到主页的普通账户列表，不会随站点一起消失。
     */
    fun unbindAccountsOfProvider(provider: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val dao = appDb.getDao()
            val bound = dao.getAccountsByProvider(provider)
            if (bound.isNotEmpty()) {
                dao.insertOrUpdateAccount(bound.map { it.copy(provider = null) })
            }
            onDone()
        }
    }

    /**
     * 拖拽排序后把一组账户的新位次写回库里。
     *
     * 只写 sort_order，其余字段不动；[items] 的顺序就是新的显示顺序。
     */
    fun applySortOrder(items: List<AccountModel>) {
        viewModelScope.launch {
            val dao = appDb.getDao()
            items.forEachIndexed { index, account ->
                account.id?.let { dao.updateSortOrder(it, index) }
            }
        }
    }

    /**
     * 把选中的已有账户挂到某个站点下。
     *
     * 只改 provider 一个字段，账号、密码、TOTP、标签全部原样保留——
     * 这也是"站点不接受新建账户"的实现基础：绑定的动作是搬移，不是录入。
     *
     * 已经属于别的站点的账户会被搬过来（等于换绑），原站点下的数量会相应减少。
     */
    fun bindAccountsToSite(accountIds: Set<Long>, siteKey: String, onDone: () -> Unit = {}) {
        if (accountIds.isEmpty()) return
        viewModelScope.launch {
            val dao = appDb.getDao()
            val targets = dao.getAllLinkedAccountsList().filter { it.id in accountIds }
            if (targets.isNotEmpty()) {
                dao.insertOrUpdateAccount(targets.map { it.copy(provider = siteKey) })
            }
            onDone()
        }
    }
}
