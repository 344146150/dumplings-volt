package com.silviticas.dumplings.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.dragReorder
import com.silviticas.dumplings.ui.style.rememberDragReorderState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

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
private val IndexLetters: List<String> = ('A'..'Z').map { it.toString() } + "#"

/** 左滑删除时露出的底色 */
private val SwipeDeleteRed = Color(0xFFE5484D)

/** 撤销条停留时长 */
private const val UndoWindowMillis = 5000L

private data class Section(val letter: String, val accounts: List<AccountModel>)

private fun buildSections(accounts: List<AccountModel>): List<Section> {
    val grouped = accounts.groupBy { sectionOf(it) }
    return grouped.keys
        .sortedWith(compareBy({ if (it == "#") 1 else 0 }, { it }))
        .map { letter ->
            Section(
                letter,
                // 手动位次优先，同位次按名称——没拖过时等价于原来的纯名称排序。
                // 用的是 list_order（账号页专用），互联页那列 sort_order 不影响这里
                grouped.getValue(letter).sortedWith(
                    compareBy(
                        { it.listOrder },
                        { AccountSorting.displayNameOf(it.title, it.username) }
                    )
                )
            )
        }
}

/**
 * 分组依据：账户名称（标题优先、其次账号）的首字母。
 *
 * 以前是按**站点域名**的首字母分组，于是「同一个站点」和「同一个首字母」两套逻辑打架，
 * 用户找账户只能靠站点猜。现在只认账户名称：中文按拼音首字母归位（Z/A…），
 * 英文按字母，其余落进「#」。
 */
private fun sectionOf(account: AccountModel): String =
    AccountSorting.sectionOf(AccountSorting.displayNameOf(account.title, account.username))

/**
 * 「全部」页的账号列表：按账户名称首字母分组（中文按拼音），右侧一列字母胶囊做定位。
 *
 * 一张卡片上挂了三种手势：
 * - 单击进详情
 * - 长按后上下拖：组内改顺序。拖不出本组——字母是由名称决定的，跨组移动没有意义
 * - 左右滑：露出红色删除区，滑过一半宽度松手就删，没滑够弹回去
 *
 * 删除时先播 220ms 的收起动画再真删，下面几张卡是"补上来"而不是"跳上来"；
 * 删完底部浮出 5 秒撤销条，撤销会把账户连同它名下的下游账户放回原位次。
 */
@Composable
fun GroupedAccountList(
    accounts: List<AccountModel>,
    modifier: Modifier = Modifier,
    onClick: (AccountModel) -> Unit,
    onDelete: (AccountModel) -> Unit = {},
    onUndoDelete: () -> Unit = {},
    onReorder: (List<AccountModel>) -> Unit = { }
) {
    val sections = remember(accounts) { buildSections(accounts) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    // 字母 → 分组标题在内容里的纵向位置（px），用于右侧索引跳转
    val sectionOffsets = remember { mutableStateMapOf<String, Float>() }

    // 正在播退场动画的那一条：先视觉上收掉，动画结束再真删
    var exitingId by remember { mutableStateOf<Long?>(null) }
    var pendingUndo by remember { mutableStateOf<AccountModel?>(null) }

    LaunchedEffect(pendingUndo) {
        if (pendingUndo != null) {
            delay(UndoWindowMillis)
            pendingUndo = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // 右边留出 26dp 给字母条，整体往左让一点，视觉上才不歪
                .padding(start = 14.dp, end = 26.dp)
                .verticalScroll(scrollState)
                .padding(top = 10.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { section ->
                Text(
                    text = section.letter,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.TextTertiary,
                    modifier = Modifier
                        .padding(start = 6.dp, top = 6.dp)
                        .testTag("section_${section.letter}")
                        .onGloballyPositioned { coords ->
                            sectionOffsets[section.letter] = coords.positionInParent().y
                        }
                )

                // 每个分组一个拖拽状态：位次只在组内交换
                val dragState = rememberDragReorderState { from, to ->
                    val list = section.accounts.toMutableList()
                    if (from in list.indices && to in list.indices) {
                        list.add(to, list.removeAt(from))
                        onReorder(list)
                    }
                }

                section.accounts.forEachIndexed { index, account ->
                    val exiting = exitingId != null && exitingId == account.id

                    // 退场动画播完才真删，否则下面几张卡会瞬间弹上去
                    if (exiting) {
                        LaunchedEffect(account.id) {
                            delay(240)
                            onDelete(account)
                            pendingUndo = account
                            exitingId = null
                        }
                    }

                    AnimatedVisibility(
                        visible = !exiting,
                        // 不做入场动画：几百张卡同时各跑一个 fadeIn，进页面那一下就被这些动画吃掉帧了
                        exit = shrinkVertically(
                            animationSpec = tween(durationMillis = 220),
                            shrinkTowards = Alignment.Top
                        ) + fadeOut(tween(160))
                    ) {
                        Box(
                            modifier = Modifier.dragReorder(
                                state = dragState,
                                index = index,
                                count = section.accounts.size,
                                shape = RoundedCornerShape(16.dp)
                            )
                        ) {
                            SwipeToDeleteCard(
                                onSwipedOut = { if (exitingId == null) exitingId = account.id }
                            ) {
                                AccountCard(account = account, onOpenAccount = onClick)
                            }
                        }
                    }
                }
            }

            // 底部计数：只算「全部」里的普通账户，平台账户和隐私账户不在其中
            Text(
                text = "共 ${accounts.size} 个账户",
                fontSize = 11.5.sp,
                color = Palette.TextTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 4.dp),
                textAlign = TextAlign.Center
            )
        }

        LetterRail(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp),
            letters = IndexLetters,
            available = sections.map { it.letter }.toSet(),
            onPick = { letter ->
                sectionOffsets[letter]?.let { y ->
                    scope.launch { scrollState.animateScrollTo(y.roundToInt()) }
                }
            }
        )

        AnimatedVisibility(
            visible = pendingUndo != null,
            // 底部要让开 Dock（70dp 胶囊 + 26dp 外边距），否则撤销条会被压在 Dock 底下
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 104.dp),
            enter = fadeIn(tween(160)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically { it / 2 }
        ) {
            UndoBar(
                title = pendingUndo?.let { displayNameOf(it) }.orEmpty(),
                onUndo = {
                    pendingUndo = null
                    onUndoDelete()
                }
            )
        }
    }
}

private fun displayNameOf(account: AccountModel): String =
    account.title?.takeIf { it.isNotBlank() }
        ?: account.username.orEmpty().ifBlank { "该账户" }

/* ───────────── 左滑删除 ───────────── */

/**
 * 左滑露出删除区。
 *
 * 只在横向位移真正发生时才接管手势，所以不影响纵向滚动；滑过一半宽度松手即删，
 * 没过半就弹回原位。卡片本体跟着手指走，底下的红块随之显形。
 */
@Composable
private fun SwipeToDeleteCard(
    onSwipedOut: () -> Unit,
    content: @Composable () -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(0f) }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val threshold = 0.5f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width.toFloat() }
    ) {
        // 底下的删除区：红底 + 右侧一个垃圾桶，随滑动进度淡入
        val progress = if (widthPx > 0f) (abs(offsetX.value) / widthPx).coerceIn(0f, 1f) else 0f
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(SwipeDeleteRed.copy(alpha = 0.12f + 0.88f * progress)),
            contentAlignment = Alignment.CenterEnd
        ) {
            Row(
                modifier = Modifier.padding(end = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "删除",
                    tint = Color.White.copy(alpha = progress),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "删除",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = progress)
                )
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(
                                    (offsetX.value + dragAmount)
                                        .coerceIn(-widthPx, 0f)
                                )
                            }
                        },
                        onDragEnd = {
                            if (widthPx > 0f && abs(offsetX.value) > widthPx * threshold) {
                                scope.launch {
                                    // 滑出去之后保持在外侧：这一条马上会被移出组合，
                                    // 撤销回来是新的实例，offset 自然从 0 开始
                                    offsetX.animateTo(-widthPx, tween(180))
                                    onSwipedOut()
                                }
                            } else {
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.62f,
                                            stiffness = 460f
                                        )
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, tween(160)) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

/* ───────────── 撤销条 ───────────── */

@Composable
private fun UndoBar(title: String, onUndo: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xF217191F))
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "已删除「$title」",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onUndo)
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("undo_delete"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "撤销",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7FB2FF)
            )
        }
    }
}

/* ───────────── 右侧字母条 ───────────── */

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

/* ───────────── 账号卡 ───────────── */

/**
 * 一张账号卡：标题 / 账号 / 标签，右侧一个「绑」标识。
 *
 * 标识只给**下游账户**（parent_id 非空）——它自己挂在别人下面。
 * 上游账户（isAnchor）不挂标识：上游本来就是列表里的普通账户。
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
                        tags.take(3).forEach { tag -> TagChip(tag) }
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

/** 「绑」徽标：下游账户专用，绿色圆形。 */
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
private fun TagChip(tag: String) {
    Box(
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
