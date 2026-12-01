package com.silviticas.dumplings.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.utils.getUserSettings
import com.silviticas.dumplings.ui.home.components.PendingUpdate
import com.silviticas.dumplings.ui.home.components.GroupedAccountList
import com.silviticas.dumplings.ui.home.components.SearchBar
import com.silviticas.dumplings.ui.home.components.UpdateDialog
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.style.GlassChip
import com.silviticas.dumplings.ui.style.Palette

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 09:25
*/

@Composable()
fun Homepage(
    // 必须用 hiltViewModel：Homepage 在 NavHost 内组合，ViewModel 所有者是
    // NavBackStackEntry，默认 factory 不会注入 Hilt 依赖（会抛
    // "Cannot create an instance of class DashboardViewModel"）
    mViewModel: DashboardViewModel = hiltViewModel(),
    tag: String?,
    onOpenPrivacy: () -> Unit,
    onOpenAccountDetail: (Long?) -> Unit,
    onClearTag: () -> Unit
) {
    // 关键词与排序是本页自己的输入状态（原 HomeState 的对应字段去全局化），
    // rememberSaveable 保证转屏 / 进程回收后输入不丢
    var keyword by rememberSaveable { mutableStateOf("") }
    var sortField by rememberSaveable { mutableStateOf<String?>(null) }
    var sortAscending by rememberSaveable { mutableStateOf(true) }

    val userSettings = LocalUserSettings.current
    val context = androidx.compose.ui.platform.LocalContext.current

    // 待提示的新版本：只读设置里已缓存的结果，不在这里发网络请求。
    // 胶囊挂在「账号」页（路由 default）的搜索框右侧——搜索框在哪，它就在哪。
    // 用设置流作为 key 而不是只读一次：后台刚查到新版本时，如果人正停在这一页，
    // 胶囊要自己冒出来，不能等退出重进。
    var pendingUpdate by remember { mutableStateOf<PendingUpdate?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(
        userSettings.pendingUpdateCode,
        userSettings.pendingUpdateVersion,
        userSettings.pendingUpdateUrl
    ) {
        val code = userSettings.pendingUpdateCode ?: return@LaunchedEffect
        // 已经装上新版的老 pending 不该再提示
        if (code <= com.silviticas.dumplings.BuildConfig.VERSION_CODE) return@LaunchedEffect
        pendingUpdate = PendingUpdate(
            versionCode = code,
            versionName = userSettings.pendingUpdateVersion.orEmpty(),
            downloadUrl = userSettings.pendingUpdateUrl
        )
    }

    val listOfAccountsLiveData by mViewModel.mediator.observeAsState()

    LaunchedEffect(tag, keyword, sortField, sortAscending, block = {
        mViewModel.queryUpdated(keyword, tag, sortField, sortAscending)
    })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.PageBackground)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        SearchBar(
            keyword = keyword,
            updateKeyword = { keyword = it },
            updateSorting = { field, order ->
                sortField = field.value
                sortAscending = order == SortingOrder.Ascending
            },
            pendingUpdate = pendingUpdate,
            onUpdateClick = { showUpdateDialog = true },
            onPrivacyClick = onOpenPrivacy
        )

        pendingUpdate?.let { pending ->
            if (showUpdateDialog) {
                UpdateDialog(pending = pending) {
                    // 只关弹窗，胶囊留着：「有新版本」这个事实不会因为点了「稍后」而消失，
                    // 想再看得见它、再点一次就行
                    showUpdateDialog = false
                }
            }
        }

        AnimatedVisibility(tag != null) {
            LazyRow(
                modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                content = {
                    item {
                        // 与编辑页同一套灰调胶囊
                        GlassChip(
                            text = tag ?: "",
                            icon = Icons.Rounded.Close,
                            onClick = onClearTag
                        )
                    }
                }
            )
        }

        GroupedAccountList(
            accounts = listOfAccountsLiveData.orEmpty(),
            onClick = {
                onOpenAccountDetail(it.id)
            },
            onDelete = { account -> mViewModel.deleteAccount(account) },
            onUndoDelete = { mViewModel.undoDelete() },
            onReorder = { ordered -> mViewModel.applyListOrder(ordered) }
        )
    }
    }
}
