package com.silviticas.dumplings.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.ui.style.Palette
import kotlinx.coroutines.launch

/**
 * 标签色板：莫兰迪（低饱和、灰调），固定 5 个。
 *
 * 同一段标签文本永远映射到同一个颜色（按 hashCode 取模），
 * 不是随机数——否则每次重组都变色，看着像在闪。
 */
private val MorandiTones = listOf(
    Color(0xFF9BAAB8), // 雾蓝
    Color(0xFFB5A48F), // 燕麦
    Color(0xFF96A88F), // 灰绿
    Color(0xFFBFA0A0), // 藕粉
    Color(0xFFA79CB8)  // 灰紫
)

private fun morandiOf(tag: String): Color =
    MorandiTones[(tag.hashCode() and 0x7FFFFFFF) % MorandiTones.size]

/** 右侧索引的字母表：A–Z 加一个收容站 # */
private val IndexLetters: List<String> =
    ('A'..'Z').map { it.toString() } + "#"

private data class Section(val letter: String, val accounts: List<AccountModel>)

private fun buildSections(accounts: List<AccountModel>): List<Section> {
    val grouped = accounts.groupBy { sectionOf(it) }
    return grouped.keys
        .sortedWith(compareBy({ if (it == "#") 1 else 0 }, { it }))
        .map { Section(it, grouped.getValue(it).sortedWith { a, b -> nameCompare(a, b) }) }}

/**
 * 分组依据：账户名称（标题优先、其次账号）的首字母。
 *
 * 以前是按**站点域名**的首字母分组，于是「同一个站点」和「同一个首字母」两套逻辑打架，
 * 用户找账户只能靠站点猜。现在只认账户名称：中文按拼音首字母归位（Z/A…），
 * 英文按字母，其余落进「#」。
 */
private fun sectionOf(account: AccountModel): String =
    AccountSorting.sectionOf(AccountSorting.displayNameOf(account.title, account.username))

/** 组内按名称拼音序排（中文按拼音、英文按字母），与分组依据保持一致 */
private fun nameCompare(a: AccountModel, b: AccountModel): Int =
    AccountSorting.compareByName(
        AccountSorting.displayNameOf(a.title, a.username),
        AccountSorting.displayNameOf(b.title, b.username)
    )

/**
 * 「全部」页的账号列表：按账户名称首字母分组（中文按拼音），右侧一列字母胶囊做定位。
 *
 * 下游账户（parent_id 非空）**也在这个列表里**，只是卡片右侧挂一个绿色「绑」圆点，
 * 表示它挂在别的账户下面就；查询层不再按 parent_id 过滤。
 * [onClick] 由调用方决定跳转，这里不直接依赖导航。
 */
@Composable
fun GroupedAccountList(
    accounts: List<AccountModel>,
    modifier: Modifier = Modifier,
    onClick: (AccountModel) -> Unit
) {
    val sections = remember(accounts) { buildSections(accounts) }
    // 返回必须回到原位：rememberSaveable 持有 firstVisibleItemIndex/offset，
    // 普通 remember 会在页面销毁重建时丢失
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val scope = rememberCoroutineScope()

    // 字母 → LazyColumn 的 item 下标（每个分组一个 header）
    val letterIndex = remember(sections) {
        buildMap {
            var cursor = 0
            sections.forEach { section ->
                put(section.letter, cursor)
                cursor += 1 + section.accounts.size
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                // 右边留出 18dp 给字母条，整体往左让一点，视觉上才不歪
                .padding(start = 14.dp, end = 26.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { section ->
                item(key = "header-${section.letter}") {
                    Text(
                        text = section.letter,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.TextTertiary,
                        modifier = Modifier
                            .padding(start = 6.dp, top = 6.dp)
                            .testTag("section_${section.letter}")
                    )
                }
                items(section.accounts, key = { "acc-${it.id}" }) { account ->
                    AccountCard(
                        account = account,
                        onOpenAccount = onClick
                    )
                }
            }
            // 底部计数：只算「全部」里的普通账户，平台账户和隐私账户不在其中
            item(key = "footer-count") {
                Text(
                    text = "共 ${accounts.size} 个账户",
                    fontSize = 11.5.sp,
                    color = Palette.TextTertiary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        LetterRail(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp),
            letters = IndexLetters,
            available = letterIndex.keys,
            onPick = { letter ->
                letterIndex[letter]?.let { index ->
                    scope.launch { listState.animateScrollToItem(index) }
                }
            }
        )
    }
}

/**
 * 右侧字母条：整列包在一个窄的灰色胶囊里，宽度按文字撑开，不抢视线。
 * 按住上下滑动可以连续定位，点一下也能跳。
 */
@Composable
private fun LetterRail(
    letters: List<String>,
    available: Set<String>,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var railHeight = 0
    val heightProvider = { railHeight }

    fun pickAt(y: Float) {
        val h = heightProvider()
        if (h <= 0) return
        val slot = (y / h * letters.size).toInt().coerceIn(0, letters.lastIndex)
        onPick(letters[slot])
    }

    Column(
        modifier = modifier
            .width(18.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Palette.ChipFill)
            .padding(vertical = 6.dp)
            .pointerInput(letters) {
                railHeight = size.height
                detectTapGestures { offset: Offset -> pickAt(offset.y) }
            }
            .pointerInput(letters) {
                railHeight = size.height
                detectVerticalDragGestures(
                    onDragStart = { offset -> pickAt(offset.y) },
                    onVerticalDrag = { change, _ -> pickAt(change.position.y) }
                )
            }
            .testTag("letter_rail"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        letters.forEach { letter ->
            val enabled = letter in available
            Text(
                text = letter,
                fontSize = 8.5.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Medium,
                color = if (enabled) Palette.TextSecondary else Palette.TextTertiary.copy(alpha = 0.45f)
            )
        }
    }
}

/**
 * 一张账号卡：标题 / 账号 / 标签，右侧一个「绑」标识。
 *
 * 标识只给**下游账户**（parent_id 非空）——它自己挂在别人下面。
 * 上游账户（isAnchor）不挂标识：上游本来就是列表里的普通账户，
 * 「谁能被别人挂靠」这件事在主页的编辑页里看得到，不必挤在卡片上。
 */
@Composable
private fun AccountCard(
    account: AccountModel,
    onOpenAccount: (AccountModel) -> Unit
) {
    val title = account.title?.takeIf { it.isNotBlank() } ?: account.username.orEmpty()
    val secondary = account.username?.takeIf { it.isNotBlank() && it != title }
    val tags = account.tags?.split(',')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAccount(account) }
                .padding(start = 14.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    color = Palette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondary != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = secondary,
                        fontSize = 12.sp,
                        color = Palette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.take(3).forEach { tag ->
                            TagChip(tag)
                        }
                    }
                }
            }

            // 下游标识：绿色圆形 + 「绑」，贴着卡片右边缘，不挤压标题
            if (account.parentId != null) {
                Spacer(modifier = Modifier.width(10.dp))
                BoundBadge()
            }
        }
    }
}

/**
 * 「绑」徽标：下游账户专用，绿色圆形。
 *
 * 做成圆形而不是方块，是因为它落在卡片右侧、旁边没有别的元素，
 * 圆形在这种位置比圆角方块更像一个状态点。
 */
@Composable
private fun BoundBadge() {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Palette.IconGreen.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "绑",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.IconGreen
        )
    }
}

@Composable
private fun TagChip(tag: String) {    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(morandiOf(tag).copy(alpha = 0.22f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = tag,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = morandiOf(tag),
            maxLines = 1
        )
    }
}
