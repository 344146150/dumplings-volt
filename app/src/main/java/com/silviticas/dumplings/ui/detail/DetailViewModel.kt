package com.silviticas.dumplings.ui.detail

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.silviticas.common.data.AccountModel
import com.silviticas.common.worker.executeAutoBackup
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 11:52
*/
@HiltViewModel
class DetailViewModel @Inject constructor(
    val app: Application,
    val appDb: com.silviticas.common.AppDatabase
) : AndroidViewModel(app) {

    private val _accountModel by lazy { MutableStateFlow<AccountModel>(AccountModel()) }
    val accountModel: StateFlow<AccountModel> = _accountModel

    /**
     * 未保存的编辑草稿，按账户 id 存。
     *
     * 只放内存，不落盘：草稿里有明文密码，写进 DataStore 等于给密码多留一份未加密副本。
     * 因此返回列表再点回同一个账户内容还在，杀进程后失效——这是有意为之。
     */
    private val drafts = mutableMapOf<Long, AccountModel>()

    /** 「互联」里添加的全部账户，供编辑页「链接」栏跨站点对照 */
    private val _linkedAccounts by lazy { MutableStateFlow<List<AccountModel>>(emptyList()) }
    val linkedAccounts: StateFlow<List<AccountModel>> = _linkedAccounts

    fun loadAccount(id: Long?, provider: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            if (id == null) {
                _accountModel.value = AccountModel(provider = provider)
            } else {
                // 有未保存草稿就用草稿，否则读库
                _accountModel.value = drafts[id]
                    ?: (appDb.getDao().getAccount(id) ?: AccountModel())
            }
        }
    }

    /**
     * 编辑页「链接」栏的数据源。
     *
     * 以前只查同一 provider 下的兄弟账户，用户看到的是"平台上还有谁"；
     * 现在按需求改成「互联」里添加过的全部账户，跨站点也能互相跳转。
     * 仍然排除当前账户自己。
     */
    fun loadLinkedAccounts(currentAccountId: Long?) {
        viewModelScope.launch(Dispatchers.IO) {
            _linkedAccounts.value = appDb.getDao()
                .getAllLinkedAccountsList()
                .filter { it.id != currentAccountId }
        }
    }

    /** 刚被打上隐私标记的一次性信号，UI 收到后弹 1.5s 的提示 */
    private val _privacyJustMarked by lazy { MutableStateFlow(false) }
    val privacyJustMarked: StateFlow<Boolean> = _privacyJustMarked

    fun consumePrivacyMarked() {
        _privacyJustMarked.value = false
    }

    fun setAccountModel(accountModel: AccountModel) {
        // 标题或备注里出现「储蓄卡/信用卡」就自动归到隐私，只判定一次
        val shouldMark = !accountModel.isPrivate && looksLikeBankCard(accountModel)
        val next = if (shouldMark) accountModel.copy(isPrivate = true) else accountModel
        if (shouldMark) _privacyJustMarked.value = true

        _accountModel.value = next
        next.id?.let { drafts[it] = next }
    }

    /**
     * 只改 provider 一个字段（绑定 / 解绑）。
     *
     * 绑定是"把当前账户归到某个平台或站点"，不复制账户、不新建账户，
     * 所以这里既不读也不写密码；已落库的账户立刻写库，
     * 「互联」那边的 LiveData 会随即多一行 / 少一行，不需要手动刷新。
     */
    fun setProvider(accountId: Long?, provider: String?) {
        val id = accountId ?: return
        viewModelScope.launch {
            val dao = appDb.getDao()
            val current = withContext(Dispatchers.IO) { dao.getAccount(id) } ?: return@launch
            withContext(Dispatchers.IO) {
                dao.insertOrUpdateAccount(current.copy(provider = provider))
            }
            autoBackup()
        }
    }

    fun deleteAccount(accountModel: AccountModel, onExecCompleted: () -> Unit) {
        viewModelScope.launch {
            accountModel.let {
                withContext(Dispatchers.IO) {
                    // 先解开子账号，否则它们会挂在一个不再存在的 parent_id 上
                    it.id?.let { id -> appDb.getDao().clearChildrenOf(id) }
                    appDb.getDao().deleteAccount(it)
                }
                it.id?.let { id -> drafts.remove(id) }
                autoBackup()
                onExecCompleted()
            }
        }
    }
    fun insertOrUpdate(accountModel: AccountModel, onExecCompleted: () -> Unit) {
        viewModelScope.launch {
            accountModel.let {
                withContext(Dispatchers.IO) {
                    appDb.getDao().insertOrUpdateAccount(it)
                    autoBackup()
                }
                it.id?.let { id -> drafts.remove(id) }
            }
            onExecCompleted()
        }
    }
    private fun looksLikeBankCard(model: AccountModel): Boolean {
        val text = listOfNotNull(model.title, model.notes).joinToString(" ")
        return text.contains("储蓄卡") || text.contains("信用卡")
    }

    private fun autoBackup() {
        viewModelScope.launch {
            app.executeAutoBackup()
        }
    }
    fun generateQrCode(accountModel: AccountModel): Bitmap? {
        val accountJson = Gson().toJson(accountModel)

        val hints = Hashtable<EncodeHintType, String>()
        hints[EncodeHintType.CHARACTER_SET] = "UTF-8"

        val multiFormatWriter = MultiFormatWriter()
        try {
            val bitMatrix: BitMatrix = multiFormatWriter.encode(accountJson, BarcodeFormat.QR_CODE, 200, 200, hints)
            val barcodeEncoder = com.journeyapps.barcodescanner.BarcodeEncoder()
            return barcodeEncoder.createBitmap(bitMatrix)
        } catch (e: WriterException) {
            e.printStackTrace()
        }
        return null
    }
}
