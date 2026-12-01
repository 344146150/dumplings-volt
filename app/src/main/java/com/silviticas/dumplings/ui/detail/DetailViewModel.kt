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

    /**
     * 可选的上游账号：所有把「绑定账号」开关打开账户，排除当前账户自己。
     * 数据源是 is_anchor 字段，与 provider 无关——互联里的平台账户和主页里的普通账户都能当上游。
     */
    private val _anchorAccounts by lazy { MutableStateFlow<List<AccountModel>>(emptyList()) }
    val anchorAccounts: StateFlow<List<AccountModel>> = _anchorAccounts

    fun loadAnchorAccounts(currentAccountId: Long?) {
        viewModelScope.launch(Dispatchers.IO) {
            _anchorAccounts.value = appDb.getDao()
                .getAnchorAccounts()
                .filter { it.id != currentAccountId }
        }
    }

    /**
     * 当前账户（父账户）名下的子账户列表。
     *
     * 排他归属：子账户不出现在任何全局列表里，只能在父账户详情页查看、编辑、解绑。
     */
    private val _childAccounts by lazy { MutableStateFlow<List<AccountModel>>(emptyList()) }
    val childAccounts: StateFlow<List<AccountModel>> = _childAccounts

    fun loadChildren(parentId: Long?) {
        viewModelScope.launch(Dispatchers.IO) {
            _childAccounts.value = parentId
                ?.let { appDb.getDao().getChildrenOf(it) }
                .orEmpty()
        }
    }

    /** 操作C：子账户解绑 → 恢复为普通独立账户，重新回到全局列表 */
    fun unbindChild(child: AccountModel) {
        val parentId = child.parentId
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                appDb.getDao().insertOrUpdateAccount(child.copy(parentId = null))
            }
            child.id?.let { drafts.remove(it) }
            loadChildren(parentId)
            autoBackup()
        }
    }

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
            // 隐私账户不参与绑定关系：自己既不当上游也不挂上游，
            // 原来挂在它下面的下游也要断开，否则那些账户在「全部」页无处可显示。
            // 排他归属：父账户（isAnchor）与子账户（parentId）互斥，
            // 绑定了父账户就自动撤销父身份，杜绝"父账户又挂在别人下"的循环嵌套。
            val model = when {
                accountModel.isPrivate -> accountModel.copy(isAnchor = false, parentId = null)
                accountModel.parentId != null -> accountModel.copy(isAnchor = false)
                else -> accountModel
            }
            withContext(Dispatchers.IO) {
                val dao = appDb.getDao()
                dao.insertOrUpdateAccount(model)
                if (!model.isAnchor) {
                    // 转为隐私、或撤销「绑定账号」身份：名下子账户自动解绑恢复独立，
                    // 否则它们会被全局列表隐藏、却没有父详情页可以进入
                    model.id?.let { id -> dao.clearChildrenOf(id) }
                }
                autoBackup()
            }
            model.id?.let { id -> drafts.remove(id) }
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
