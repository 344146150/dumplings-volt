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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.silviticas.dumplings.ui.home.components.AccountsList
import com.silviticas.dumplings.ui.home.components.SearchBar
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.redux.DumplingsRedux
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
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
        SearchBar(keyword, {
            dispatchAction(StateUpdateAction(homeState.copy(keyword = it)))
        }) { field, order ->
            dispatchAction(
                StateUpdateAction(
                    homeState.copy(
                        sortField = field.value,
                        sortAscending = order == SortingOrder.Ascending
                    )
                )
            )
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

        AccountsList(listOfAccountsLiveData)
    }
    }
}
