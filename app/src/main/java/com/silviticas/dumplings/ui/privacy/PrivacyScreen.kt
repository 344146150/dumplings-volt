package com.silviticas.dumplings.ui.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.states.AccountDetailState
import com.silviticas.dumplings.ui.style.Palette
import org.reduxkotlin.compose.rememberDispatcher

/**
 * 「隐私」页：只显示被判定为银行卡的账户。
 *
 * 判定发生在编辑账户时（标题/备注含「储蓄卡」「信用卡」），这里只负责展示，
 * 不做二次过滤——数据标记是唯一真相。
 */
@Composable
fun PrivacyScreen(viewModel: PrivacyViewModel = hiltViewModel()) {
    val accounts by viewModel.accounts.observeAsState()
    val dispatch = rememberDispatcher()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.PageBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Text(
            text = "隐私",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Palette.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 18.dp, bottom = 6.dp),
            textAlign = TextAlign.Start
        )
        Text(
            text = "只有银行卡类账户会出现在这里",
            fontSize = 12.sp,
            color = Palette.TextSecondary,
            modifier = Modifier.padding(start = 20.dp, bottom = 12.dp)
        )

        val list = accounts.orEmpty()
        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "还没有银行卡账户\n在标题或备注里写「储蓄卡」或「信用卡」即可自动归入",
                    fontSize = 13.sp,
                    color = Palette.TextTertiary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id ?: 0L }) { account ->
                    PrivacyRow(account) {
                        dispatch(NavigationAction(AccountDetailState(accountId = account.id)))
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyRow(account: AccountModel, onClick: () -> Unit) {
    val title = account.title?.takeIf { it.isNotBlank() } ?: account.username.orEmpty()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.CardContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(text = title, fontSize = 15.sp, color = Palette.TextPrimary)
        val secondary = account.username?.takeIf { it.isNotBlank() && it != title }
        if (secondary != null) {
            Text(text = secondary, fontSize = 12.sp, color = Palette.TextSecondary)
        }
    }
}
