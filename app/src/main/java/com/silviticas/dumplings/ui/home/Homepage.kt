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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.silviticas.common.utils.getUserSettings
import com.silviticas.common.utils.markUpdatePrompted
import com.silviticas.dumplings.ui.settings.UPDATE_PROMPT_INTERVAL_MS
import com.silviticas.dumplings.ui.home.components.PendingUpdate
import com.silviticas.dumplings.ui.home.components.GroupedAccountList
import com.silviticas.dumplings.ui.home.components.SearchBar
import com.silviticas.dumplings.ui.home.components.UpdateDialog
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.redux.DumplingsRedux
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.states.AccountDetailState
import com.silviticas.dumplings.ui.redux.states.PrivacyState
import com.silviticas.dumplings.ui.redux.actions.StateUpdateAction
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.actions.UpdateViewModalAction
import com.silviticas.dumplings.ui.redux.states.HomeState
import com.silviticas.dumplings.ui.redux.states.ValidateKeyPhrase
import androidx.compose.ui.graphics.Color
import com.silviticas.dumplings.ui.style.GlassChip
import org.reduxkotlin.compose.rememberTypedDispatcher
import java.util.concurrent.TimeUnit
import com.silviticas.dumplings.ui.style.Palette

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 09:25
*/

@Composable()
fun Homepage(
    mViewModel: DashboardViewModel = viewModel(),
    homeState: HomeState
) {
    val tag = homeState.tag
    val keyword = homeState.keyword
    val sortField = homeState.sortField
    val sortAscendingOrder = homeState.sortAscending

    val userSettings = LocalUserSettings.current
    val context = androidx.compose.ui.platform.LocalContext.current

    // 待提示的新版本：只读设置里已缓存的结果，不在这里发网络请求。
    // 首页只在 PIN 通过后才会被组合，所以"进入首页"本身就等于"已通过验证"。
    var pendingUpdate by remember { mutableStateOf<PendingUpdate?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val settings = context.getUserSettings()
        val code = settings.pendingUpdateCode ?: return@LaunchedEffect
        // 已经被更新过的旧 pending 不要弹
        if (code <= com.silviticas.dumplings.BuildConfig.VERSION_CODE) return@LaunchedEffect
        // 忽略之后 24 小时内不再打扰；24 小时后后台若又查到新版本，会再弹一次
        val lastPrompt = settings.lastUpdatePromptTime ?: 0L
        if (System.currentTimeMillis() - lastPrompt < UPDATE_PROMPT_INTERVAL_MS) {
            return@LaunchedEffect
        }
        context.markUpdatePrompted()
        pendingUpdate = PendingUpdate(
            versionCode = code,
            versionName = settings.pendingUpdateVersion.orEmpty(),
            downloadUrl = settings.pendingUpdateUrl
        )
    }

    val listOfAccountsLiveData by mViewModel.mediator.observeAsState()

    val dispatchAction = rememberTypedDispatcher<Action>()

    LaunchedEffect(tag, keyword, sortField, sortAscendingOrder, block = {
        mViewModel.queryUpdated(keyword, tag, sortField, sortAscendingOrder)
    })

    LaunchedEffect(DumplingsRedux, mViewModel) {
        dispatchAction(UpdateViewModalAction(mViewModel))
    }

    // 密钥短语检查已按需求下线：不再周期性弹出校验弹窗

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
            updateKeyword = { dispatchAction(StateUpdateAction(homeState.copy(keyword = it))) },
            updateSorting = { field, order ->
                dispatchAction(
                    StateUpdateAction(
                        homeState.copy(
                            sortField = field.value,
                            sortAscending = order == SortingOrder.Ascending
                        )
                    )
                )
            },
            pendingUpdate = pendingUpdate,
            onUpdateClick = { showUpdateDialog = true },
            onPrivacyClick = { dispatchAction(NavigationAction(PrivacyState)) }
        )

        pendingUpdate?.let { pending ->
            if (showUpdateDialog) {
                UpdateDialog(pending = pending) {
                    // 关掉弹窗后胶囊原路收回，搜索框恢复原宽
                    showUpdateDialog = false
                    pendingUpdate = null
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
                            onClick = {
                                dispatchAction(NavigationAction(HomeState(), true))
                            }
                        )
                    }
                }
            )
        }

        GroupedAccountList(
            accounts = listOfAccountsLiveData.orEmpty(),
            onClick = {
                dispatchAction(NavigationAction(AccountDetailState(accountId = it.id)))
            }
        )
    }
    }
}
