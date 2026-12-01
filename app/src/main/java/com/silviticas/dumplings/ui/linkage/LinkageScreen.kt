package com.silviticas.dumplings.ui.linkage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.dragReorder
import com.silviticas.dumplings.ui.style.rememberDragReorderState
import com.silviticas.dumplings.ui.style.softShadow

/* ───────────── 尺寸 ───────────── */

private val CardShape = RoundedCornerShape(26.dp)
private val ChipShape = RoundedCornerShape(999.dp)
private val RailWidth = 86.dp
private val DiscSize = 60.dp
private val RailGap = 14.dp
private val ColumnGap = 14.dp
private val RowHeight = 54.dp
private val SubRowHeight = 44.dp

/** 全部圆钮的中性色：不借任何分类的颜色 */
private val AllAccent = Palette.TextPrimary

/** 卡片出场的缓动：cubic-bezier(.16,.9,.22,1) */
private val CardEnterEasing = CubicBezierEasing(0.16f, 0.9f, 0.22f, 1f)

/**
 * 「互联」页：左边一竖排分类圆钮（全部 / WiFi / 支付 / API），右边一张白卡片。
 *
 * 选中「全部」时卡片是总览——每个分类一段，列出该分类下的账户，段头可以点进去；
 * 选中某个分类时卡片是明细——按 tag 分组，账户行可以展开它挂着的下游账户，
 * 卡片底部固定一个「添加『X』账户」的入口。
 *
 * 这里的分类（category）和主页的平台（provider）是两套互不相干的口径，
 * 没有归类的账户不会出现在这个页面。
 */
@Composable
fun LinkageScreen(
    onOpenAccount: (Long) -> Unit,
    onAddAccount: (AccountCategory) -> Unit,
    viewModel: LinkageViewModel = hiltViewModel()
) {
    val all by viewModel.allAccounts.observeAsState()
    val accounts = all.orEmpty()

    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = AccountCategory.byKey(selectedKey)

    val categorized = remember(accounts) {
        accounts.filter { !it.isPrivate && AccountCategory.isValid(it.category) }
    }
    val byCategory = remember(categorized) { categorized.groupBy { it.category.orEmpty() } }
    val counts = remember(categorized) {
        AccountCategory.entries.associateWith { byCategory[it.key]?.size ?: 0 }
    }
    // 孩子索引不限分类：父账户要能展开任何挂在它下面的账户，哪怕孩子自己没分类
    val childrenOf = remember(accounts) {
        accounts.filter { !it.isPrivate && it.parentId != null }.groupBy { it.parentId!! }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.PageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                // 给底部 Dock 留位置
                .padding(bottom = 96.dp)
        ) {
            Text(
                text = "互联",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Palette.TextPrimary,
                modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 22.dp, end = 18.dp)
            ) {
                CategoryRail(
                    selected = selected,
                    counts = counts,
                    onSelect = { key -> selectedKey = if (selectedKey == key) null else key }
                )
                Spacer(modifier = Modifier.width(ColumnGap))

                AnimatedCard(
                    cardKey = selected?.key ?: "all",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (categorized.isEmpty()) {
                        EmptyPanel(onAddAccount = onAddAccount)
                    } else if (selected == null) {
                        AllView(
                            counts = counts,
                            byCategory = byCategory,
                            childrenOf = childrenOf,
                            onSelect = { selectedKey = it },
                            onOpenAccount = onOpenAccount,
                            onReorder = { ordered -> viewModel.applySortOrder(ordered) }
                        )
                    } else {
                        CategoryView(
                            category = selected,
                            accounts = byCategory[selected.key].orEmpty(),
                            childrenOf = childrenOf,
                            onOpenAccount = onOpenAccount,
                            onAddAccount = { onAddAccount(selected) },
                            onReorder = { ordered -> viewModel.applySortOrder(ordered) }
                        )
                    }
                }
            }
        }
    }
}

/* ───────────── 左侧把手 ───────────── */

@Composable
private fun CategoryRail(
    selected: AccountCategory?,
    counts: Map<AccountCategory, Int>,
    onSelect: (String?) -> Unit
) {
    Column(
        modifier = Modifier
            .width(RailWidth)
            .clip(ChipShape)
            .background(Color.White)
            .border(1.dp, Palette.Divider.copy(alpha = 0.6f), ChipShape)
            .softShadow(
                shape = ChipShape,
                blur = 18.dp,
                spread = 0.dp,
                offsetY = 8.dp,
                color = Color(0x14101828)
            )
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(RailGap)
    ) {
        RailDisc(
            accent = AllAccent,
            iconRes = R.drawable.ic_cat_all,
            label = "全部",
            selected = selected == null,
            dimmed = counts.values.sum() == 0,
            onClick = { onSelect(null) }
        )
        AccountCategory.entries.forEach { category ->
            RailDisc(
                accent = category.accent,
                iconRes = category.icon,
                label = category.short,
                selected = selected == category,
                // 空分类也要能点进去：进去就是那个分类的添加入口。
                // 以前这里按「有没有账户」置灰禁点，结果只加了 API 账户的人，
                // WiFi 和支付两个钮永远点不动，也就永远没法往里面加第一条。
                dimmed = (counts[category] ?: 0) == 0,
                onClick = { onSelect(category.key) }
            )
        }
    }
}

@Composable
private fun RailDisc(
    accent: Color,
    iconRes: Int,
    label: String,
    selected: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit
) {
    // dimmed 只是视觉上的弱化，不代表不能点：空分类点进去是添加入口
    val tone = accent.copy(alpha = if (dimmed) 0.45f else 1f)
    Box(
        modifier = Modifier
            .size(DiscSize)
            .clip(CircleShape)
            .background(if (selected) tone else tone.copy(alpha = 0.07f))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Color.White else tone.copy(alpha = 0.18f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("rail_$label"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = if (selected) Color.White else tone,
            modifier = Modifier.size(26.dp)
        )
    }
}

/* ───────────── 卡片外壳 ───────────── */

/**
 * 卡片换页时的出场：从左边 14dp 外、94% 大小推到位置。
 *
 * [cardKey] 变化即重放，所以点不同的圆钮会重新"长"出来一次；
 * 同一个圆钮点两次不会重放（选中态没有变）。
 */
@Composable
private fun AnimatedCard(
    cardKey: Any?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val progress = remember(cardKey) { Animatable(0f) }
    LaunchedEffect(cardKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 380, easing = CardEnterEasing))
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                alpha = progress.value
                translationX = -14.dp.toPx() * (1f - progress.value)
                val s = 0.94f + 0.06f * progress.value
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0f, 0.22f)
            }
            .softShadow(
                shape = CardShape,
                blur = 22.dp,
                spread = 0.dp,
                offsetY = 10.dp,
                color = Color(0x14101828)
            )
            .clip(CardShape)
            .background(Color.White)
            .verticalScroll(rememberScrollState()),
        content = content
    )
}

/* ───────────── 全部视图 ───────────── */

@Composable
private fun ColumnScope.AllView(
    counts: Map<AccountCategory, Int>,
    byCategory: Map<String, List<AccountModel>>,
    childrenOf: Map<Long, List<AccountModel>>,
    onSelect: (String) -> Unit,
    onOpenAccount: (Long) -> Unit,
    onReorder: (List<AccountModel>) -> Unit
) {
    val total = counts.values.sum()
    CardHead(
        accent = AllAccent,
        iconRes = R.drawable.ic_cat_all,
        title = "全部账户",
        count = total
    )
    DistributionBar(counts)

    AccountCategory.entries.filter { (counts[it] ?: 0) > 0 }.forEach { category ->
        val list = byCategory[category.key].orEmpty()
        val idsInList = list.mapNotNull { it.id }.toSet()
        // 只列顶层：挂在上游下面的账户在「全部」里会重复出现，展开留给分类页
        val rows = list
            .filter { acc ->
                val parent = acc.parentId
                parent == null || parent !in idsInList
            }
            .sortedWith(compareBy({ it.sortOrder }, { it.displayName() }))

        val dragState = rememberDragReorderState { from, to ->
            val next = rows.toMutableList()
            if (from in next.indices && to in next.indices) {
                next.add(to, next.removeAt(from))
                onReorder(next)
            }
        }
        dragState.presetSlot(with(LocalDensity.current) { RowHeight.toPx() })

        SectionHeader(
            category = category,
            count = (counts[category] ?: 0),
            onClick = { onSelect(category.key) }
        )
        rows.forEachIndexed { index, account ->
            val kids = account.id?.let { childrenOf[it] }.orEmpty()
            Box(
                modifier = Modifier.dragReorder(
                    state = dragState,
                    index = index,
                    count = rows.size,
                    shape = RoundedCornerShape(14.dp)
                )
            ) {
                AccountRow(
                    account = account,
                    accent = category.accent,
                    childCount = kids.size,
                    children = kids,
                    showChildren = false,
                    onOpenAccount = onOpenAccount
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
}

/* ───────────── 分类视图 ───────────── */

@Composable
private fun ColumnScope.CategoryView(
    category: AccountCategory,
    accounts: List<AccountModel>,
    childrenOf: Map<Long, List<AccountModel>>,
    onOpenAccount: (Long) -> Unit,
    onAddAccount: () -> Unit,
    onReorder: (List<AccountModel>) -> Unit
) {
    CardHead(
        accent = category.accent,
        iconRes = category.icon,
        title = category.label,
        count = accounts.size
    )

    val idsInList = accounts.mapNotNull { it.id }.toSet()
    val topLevel = accounts
        .filter { acc ->
            val parent = acc.parentId
            parent == null || parent !in idsInList
        }
        .sortedWith(compareBy({ it.sortOrder }, { it.displayName() }))

    val byGroup = topLevel.groupBy { groupOf(it.tags) }
    sortGroups(category, byGroup.keys).forEach { group ->
        val rows = byGroup[group].orEmpty()
        // 分组之间不互相拖：位次只在同一组内交换，组本身由标签决定
        val dragState = rememberDragReorderState { from, to ->
            val list = rows.toMutableList()
            if (from in list.indices && to in list.indices) {
                list.add(to, list.removeAt(from))
                onReorder(list)
            }
        }
        dragState.presetSlot(with(LocalDensity.current) { RowHeight.toPx() })

        GroupHeader(
            accent = category.accent,
            title = group,
            count = rows.size
        )
        rows.forEachIndexed { index, account ->
            val kids = account.id?.let { childrenOf[it] }.orEmpty()
            Box(
                modifier = Modifier.dragReorder(
                    state = dragState,
                    index = index,
                    count = rows.size,
                    shape = RoundedCornerShape(14.dp)
                )
            ) {
                AccountRow(
                    account = account,
                    accent = category.accent,
                    childCount = kids.size,
                    children = kids,
                    showChildren = true,
                    onOpenAccount = onOpenAccount
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    // 空分类也要有反馈：从「全部」点进来一个还没账户的分类时，不能只剩一个按钮
    if (accounts.isEmpty()) {
        Text(
            text = "这个分类还没有账户",
            fontSize = 12.5.sp,
            color = Palette.TextTertiary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }

    // 底部入口：三个分类各有自己的添加页，点进去分类就定了
    Box(
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(category.accent.copy(alpha = 0.08f))
            .clickable(onClick = onAddAccount)
            .testTag("add_${category.key}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "添加「${category.short}」账户",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = category.accent.mixWith(Palette.TextPrimary, 0.22f)
        )
    }
}

/* ───────────── 卡片内的零件 ───────────── */

@Composable
private fun CardHead(
    accent: Color,
    iconRes: Int,
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accent.copy(alpha = 0.09f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = accent.mixWith(Palette.TextPrimary, 0.2f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Palette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "$count 个",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextTertiary
        )
    }
}

/** 全部视图顶部那条按分类占比排的彩色条 */
@Composable
private fun DistributionBar(counts: Map<AccountCategory, Int>) {
    val visible = AccountCategory.entries.filter { (counts[it] ?: 0) > 0 }
    if (visible.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        visible.forEach { category ->
            Box(
                modifier = Modifier
                    .weight((counts[category] ?: 1).toFloat())
                    .fillMaxHeight()
                    .clip(ChipShape)
                    .background(category.accent.copy(alpha = 0.42f))
            )
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun SectionHeader(
    category: AccountCategory,
    count: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = category.icon),
            contentDescription = null,
            tint = category.accent.mixWith(Palette.TextPrimary, 0.18f),
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = category.label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Palette.TextPrimary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$count",
            fontSize = 10.5.sp,
            color = Palette.TextTertiary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "›",
            fontSize = 15.sp,
            color = Palette.TextTertiary
        )
    }
}

@Composable
private fun GroupHeader(
    accent: Color,
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.55f))
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "$count",
            fontSize = 10.5.sp,
            color = Palette.TextTertiary
        )
    }
}

/**
 * 账户行。圆钮选中的分类页里，行可以展开挂在它下面的下游账户；
 * 「全部」视图里不展开（同一批下游账户在后面单独出现会重复）。
 */
@Composable
private fun AccountRow(
    account: AccountModel,
    accent: Color,
    childCount: Int,
    children: List<AccountModel>,
    showChildren: Boolean,
    onOpenAccount: (Long) -> Unit
) {
    var expanded by remember(account.id) { mutableStateOf(false) }
    val hasChildren = showChildren && childCount > 0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(RowHeight)
                .clickable(enabled = account.id != null) { onOpenAccount(account.id!!) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = account.displayName().take(1).ifBlank { "·" },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent.mixWith(Palette.TextSecondary, 0.4f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = account.displayName(),
                fontSize = 15.sp,
                color = Palette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (account.parentId != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Palette.IconGreen.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "绑",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.IconGreen
                    )
                }
            }
            if (hasChildren) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = Palette.TextTertiary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (expanded) 180f else 0f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { expanded = !expanded }
                )
            }
        }

        AnimatedVisibility(
            visible = expanded && hasChildren,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 46.dp, end = 16.dp, bottom = 6.dp)
            ) {
                children.forEach { child ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(SubRowHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = child.id != null) {
                                onOpenAccount(child.id!!)
                            }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = child.displayName(),
                            fontSize = 14.sp,
                            color = Palette.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPanel(onAddAccount: (AccountCategory) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "还没有分类账户",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "选一个分类开始，账户进来后会自动按第一标签分组",
            fontSize = 12.5.sp,
            color = Palette.TextTertiary,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(22.dp))

        // 空页也要有入口：三个分类各一个按钮，否则第一次打开无路可走
        AccountCategory.entries.forEach { category ->
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(category.accent.copy(alpha = 0.08f))
                    .clickable { onAddAccount(category) },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = category.icon),
                        contentDescription = null,
                        tint = category.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "添加「${category.short}」账户",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = category.accent.mixWith(Palette.TextPrimary, 0.22f)
                    )
                }
            }
        }
    }
}

/* ───────────── 小工具 ───────────── */

private fun AccountModel.displayName(): String =
    title?.takeIf { it.isNotBlank() } ?: username.orEmpty().ifBlank { "未命名" }

/**
 * 按比例把一个强调色往目标色上混。
 *
 * 用来压住品牌色/分类色的饱和度——直接拿纯色写小字会太跳，
 * 混 20% 的正文色之后既保留色相又能读。
 */
private fun Color.mixWith(target: Color, ratio: Float): Color {
    val r = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1 - r) + target.red * r,
        green = green * (1 - r) + target.green * r,
        blue = blue * (1 - r) + target.blue * r,
        alpha = alpha * (1 - r) + target.alpha * r
    )
}
