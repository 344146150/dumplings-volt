package com.silviticas.dumplings.ui.interconnect

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import com.silviticas.dumplings.ui.style.softShadow
import com.silviticas.dumplings.ui.style.dragReorder
import com.silviticas.dumplings.ui.style.rememberDragReorderState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.data.AccountModel
import com.silviticas.common.data.CustomSite
import com.silviticas.common.utils.setCustomSites
import com.silviticas.common.utils.updateUserSettings
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.style.Provider
import com.silviticas.dumplings.ui.style.ProviderDisplay
import com.silviticas.dumplings.ui.style.Providers
import com.silviticas.dumplings.ui.style.label
import com.silviticas.dumplings.ui.style.newSiteKey
import com.silviticas.dumplings.ui.style.resolveProvider
import com.silviticas.dumplings.ui.style.toDisplay
import kotlinx.coroutines.launch
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.providerLabel
import com.silviticas.dumplings.ui.style.Shapes

/* ───────────── 尺寸与形状 ───────────── */

private val CardShape = RoundedCornerShape(28.dp)
private val RailShape = RoundedCornerShape(999.dp)
private val SheetShape = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp)

/** 左栏宽度：固定，不参与自适应。 */
private val RailWidth = 76.dp

/** 左右两栏之间的间隙。 */
private val ColumnGap = 16.dp

/** 左栏图标直径。 */
private val NodeSize = 50.dp

/* ───────────── 配色卡 ─────────────
 *
 * 全部指向全局 Palette：以前这里自带一套 #F6F7FA / #8B93A1 / #EDF0F5，
 * 和主页的 #F7F7F7 / #6C7280 / #F1F1F3 差一点点，并排切页就能看出偏色。
 * 现在只保留"哪个语义用哪个令牌"，不再出现字面 hex。
 */

private val Page = Palette.PageBackground
private val Ink = Palette.TextPrimary
private val InkBody = Palette.TextPrimary
private val Muted = Palette.TextSecondary
private val HintInk = Palette.TextTertiary
private val Line = Palette.Divider
private val AddFill = Palette.CardContainer
private val AddInk = Palette.TextPrimary

/* ───────────── 动效参数 ───────────── */

/** 卡片出场：cubic-bezier(.16,.9,.22,1)。 */
private val CardEnterEasing = CubicBezierEasing(0.16f, 0.9f, 0.22f, 1f)
private const val CardEnterMillis = 500

/** 列表项上浮的基准延迟与步长。 */
private const val RowDelayBaseMillis = 80
private const val RowDelayStepMillis = 40

/**
 * 「互联」页。
 *
 * 左侧一根固定 86dp 的竖向白色胶囊，装已添加的平台图标；点某个图标，
 * 右侧从它旁边浮现该平台的账户卡片，再点一次收回。
 * 点账户行进入编辑页，右上角加号开平台选择浮层。
 */
@Composable
fun InterconnectScreen(
    onOpenAccountDetail: (Long?, String?) -> Unit,
    viewModel: InterconnectViewModel = hiltViewModel()
) {
    val accounts by viewModel.linkedAccounts.observeAsState()
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current
    val sites = userSettings.customSites
    val scope = rememberCoroutineScope()

    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }

    // 新建 / 编辑站点：null = 没在编辑；SiteDraft 为空 key 表示新建
    var siteDraft by remember { mutableStateOf<SiteDraft?>(null) }
    // 长按自建站点弹出的操作面板
    var actionSiteKey by remember { mutableStateOf<String?>(null) }
    // 待确认删除的站点
    var deleteSiteKey by remember { mutableStateOf<String?>(null) }
    // 正在给哪个站点挑账户（非空即打开选择器）
    var bindSite by remember { mutableStateOf<CustomSite?>(null) }

    val grouped = remember(accounts) {
        // 子账户不在这里过滤：ProviderPanel 内部会按 parent_id 把它们挂到所属父账户名下，
        // 父账户行右侧会出现展开箭头，展开后子账户就在这张卡片里显示。
        // 提前滤掉的话卡片永远看不到子账户，箭头和「最多显示 N 条」也就成了摆设。
        val all = accounts.orEmpty()
        val byId = all.associateBy { it.id }

        // 账户自己的归属平台：手写的 provider 优先，没有就按站点域名归类
        fun ownKeyOf(account: AccountModel): String? =
            account.provider?.takeIf { it.isNotBlank() }
                ?: Providers.providerKeyForSite(account.site)

        all.mapNotNull { account ->
            // 下游账户跟随**上游账户**的平台：它自己多半没有 provider，
            // 按自己的平台归类就会落进「无平台」，既不在任何卡片里、也挂不到上游那一行下面。
            // 跟着上游走，它才会真正出现在上游账号的列表下面。
            val upstream = account.parentId?.let { byId[it] }
            val key = (upstream?.let { ownKeyOf(it) }) ?: ownKeyOf(account)
            key?.let { it to account }
        }
            .groupBy({ it.first }, { it.second })
    }
    // 内置平台按 Providers 固定顺序，自建站点按创建时间追加在后面。
    // 自建站点即使一个账号都没绑也留在 rail 里，否则刚建完找不到入口。
    // 用户拖过一次之后，顺序以 providerOrder 为准，新出现的 key 追加到末尾。
    val providerOrder = userSettings.providerOrder
    val railItems = remember(grouped, sites, providerOrder) {
        val base = Providers.all.filter { grouped.containsKey(it.key) }.map { it.toDisplay() } +
            sites.sortedBy { it.createdAt }.map { it.toDisplay() }
        if (providerOrder.isEmpty()) {
            base
        } else {
            val rank = providerOrder.withIndex().associate { it.value to it.index }
            base.sortedBy { rank[it.key] ?: Int.MAX_VALUE }
        }
    }

    // 页面底色 + 内容
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Page)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                // 给底部 Dock 留位置
                .padding(bottom = 96.dp)
        ) {
            InterconnectHeader(onAdd = { pickerOpen = true })

            if (railItems.isEmpty()) {
                InterconnectEmptyState(onAdd = { pickerOpen = true })
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 22.dp, end = 20.dp)
                ) {
                    ProviderRail(
                        providers = railItems,
                        selectedKey = selectedKey,
                        onSelect = { key ->
                            selectedKey = if (selectedKey == key) null else key
                        },
                        // 只有自建站点能长按管理；内置平台的 key 是写死的，改名没意义
                        onLongPress = { item ->
                            if (item.isCustom) actionSiteKey = item.key
                        },
                        onMove = { from, to ->
                            val keys = railItems.map { it.key }.toMutableList()
                            if (from in keys.indices && to in keys.indices) {
                                keys.add(to, keys.removeAt(from))
                                scope.launch {
                                    context.updateUserSettings { it.copy(providerOrder = keys) }
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(ColumnGap))

                    AnimatedContent(
                        targetState = selectedKey,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            // 出场动画由卡片自身控制，这里只保留"收回"的收尾
                            EnterTransition.None togetherWith (
                                fadeOut(animationSpec = tween(140)) +
                                    scaleOut(
                                        targetScale = 0.94f,
                                        animationSpec = tween(140),
                                        transformOrigin = TransformOrigin(0f, 0.5f)
                                    )
                                )
                        },
                        label = "interconnectPanel"
                    ) { key ->
                        val provider = resolveProvider(key, sites)
                        val list = provider?.let { grouped[it.key] }.orEmpty()
                        when {
                            provider == null -> InterconnectHint()
                            // 自建站点刚建好、还没绑账号：给一个直接去绑的入口
                            list.isEmpty() && provider.isCustom -> SiteEmptyPanel(
                                provider = provider,
                                onBind = {
                                    sites.firstOrNull { it.key == provider.key }?.let {
                                        bindSite = it
                                    }
                                }
                            )

                            list.isEmpty() -> InterconnectHint()
                            else -> ProviderPanel(
                                provider = provider,
                                accounts = list,
                                onAccountClick = { account ->
                                    onOpenAccountDetail(account.id, account.provider)
                                },
                                // 自建站点可以继续往里挂账户；内置平台的归类是写死的，不给加
                                onAddAccount = if (provider.isCustom) {
                                    {
                                        sites.firstOrNull { it.key == provider.key }?.let {
                                            bindSite = it
                                        }
                                    }
                                } else null,
                                // 下游账户拖拽排序：位次直接写回 sort_order
                                onReorderChildren = { ordered ->
                                    viewModel.applySortOrder(ordered)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    ProviderPicker(
        visible = pickerOpen,
        onDismiss = { pickerOpen = false },
        sites = sites,
        onPick = { display ->
            pickerOpen = false
            onOpenAccountDetail(null, display.key)
        },
        onAddSite = {
            pickerOpen = false
            siteDraft = SiteDraft()
        }
    )

    // 新建 / 编辑站点
    siteDraft?.let { draft ->
        SiteEditorDialog(
            draft = draft,
            onDismiss = { siteDraft = null },
            onConfirm = { name, domain ->
                siteDraft = null
                val trimmed = name.trim()
                val existing = sites.firstOrNull { it.key == draft.key }
                    ?: sites.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }

                if (existing != null && draft.key.isBlank()) {
                    // 重名直接用已有的那个，避免 rail 里出现两个同名站点
                    selectedKey = existing.key
                    bindSite = existing
                } else if (existing != null) {
                    // 改名：key 不动，已绑账号自动跟着走
                    scope.launch {
                        context.setCustomSites(
                            sites.map {
                                if (it.key == existing.key) it.copy(name = trimmed, domain = domain.ifBlank { null })
                                else it
                            }
                        )
                    }
                } else {
                    val site = CustomSite(
                        key = newSiteKey(),
                        name = trimmed,
                        domain = domain.ifBlank { null },
                        createdAt = System.currentTimeMillis()
                    )
                    scope.launch {
                        context.setCustomSites(sites + site)
                        selectedKey = site.key
                        // 站点只是个容器：建完不填新账号，直接去「互联」已有账户里挑要绑谁
                        bindSite = site
                    }
                }
            }
        )
    }

    // 长按站点：改名 / 删除
    actionSiteKey?.let { key ->
        val site = sites.firstOrNull { it.key == key }
        if (site == null) {
            actionSiteKey = null
        } else {
            SiteActionDialog(
                site = site,
                onDismiss = { actionSiteKey = null },
                onRename = {
                    actionSiteKey = null
                    siteDraft = SiteDraft(key = site.key, name = site.name, domain = site.domain.orEmpty())
                },
                onDelete = {
                    actionSiteKey = null
                    deleteSiteKey = site.key
                }
            )
        }
    }

    // 删除站点：只解绑不删账号，先把"会解绑几个"说清楚
    deleteSiteKey?.let { key ->
        val site = sites.firstOrNull { it.key == key }
        if (site == null) {
            deleteSiteKey = null
        } else {
            DeleteSiteDialog(
                site = site,
                accountCount = grouped[key]?.size ?: 0,
                onDismiss = { deleteSiteKey = null },
                onConfirm = {
                    deleteSiteKey = null
                    viewModel.unbindAccountsOfProvider(site.key) {
                        scope.launch {
                            context.setCustomSites(sites.filterNot { it.key == site.key })
                        }
                    }
                    if (selectedKey == site.key) selectedKey = null
                }
            )
        }
    }

    // 站点的账户绑定：只能从「互联」已有账户里挑，不接受在这里新建；
    // 选中的人如果原本挂在别处，还要再过一道换绑确认。
    // 子账户排他归属，不对外可选——候选里同样要排掉
    bindSite?.let { site ->
        SiteBindDialog(
            site = site,
            sites = sites,
            candidates = withoutChildAccounts(accounts.orEmpty()).filter { it.provider != site.key },
            onDismiss = { bindSite = null },
            onConfirm = { ids ->
                bindSite = null
                viewModel.bindAccountsToSite(ids, site.key) {
                    selectedKey = site.key
                }
            }
        )
    }

    BackHandler(enabled = pickerOpen) { pickerOpen = false }
    BackHandler(enabled = bindSite != null) { bindSite = null }
    BackHandler(enabled = !pickerOpen && bindSite == null && selectedKey != null) { selectedKey = null }
}

/* ───────────── 标题行 ───────────── */

@Composable
private fun InterconnectHeader(onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.interconnect_title),
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.9).sp,
            color = Ink
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(38.dp)
                // 白圆 + 极淡投影：页底已经统一成 #F7F7F7，浅灰圆压上去会整块消失
                .softShadow(
                    shape = CircleShape,
                    blur = 8.dp,
                    spread = 0.dp,
                    offsetY = 2.dp,
                    color = Color(0x14000000)
                )
                .clip(CircleShape)
                .background(AddFill)
                .testTag("interconnectAdd")
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) {
            StrokePlus(size = 17.dp, color = AddInk, strokeWidth = 2.4.dp)
        }
    }
}

/* ───────────── 左栏 ───────────── */

/** 竖向白色胶囊：内容少时贴合内容高度，放不下时自己滚。 */
@Composable
private fun ProviderRail(
    providers: List<ProviderDisplay>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    onLongPress: (ProviderDisplay) -> Unit = {},
    onMove: (Int, Int) -> Unit = { _, _ -> }
) {
    val dragState = rememberDragReorderState(onMove)
    // 一格 = 图标 + 间距；等比等距，所以直接预设槽高，不用去量
    val slotPx = with(LocalDensity.current) { (NodeSize + 11.dp).toPx() }
    dragState.presetSlot(slotPx)

    Column(
        modifier = Modifier
            .width(RailWidth)
            .softShadow(
                shape = RailShape,
                blur = 12.dp,
                spread = 0.dp,
                offsetY = 3.dp,
                color = Color(0x14101828)
            )
            .clip(RailShape)
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            // 底部多留 96dp：Dock 浮在上面，不留就会被压住最后那个「新增站点」
            .padding(top = 16.dp, bottom = 16.dp + 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        providers.forEachIndexed { index, provider ->
            Box(
                modifier = Modifier.dragReorder(
                    state = dragState,
                    index = index,
                    count = providers.size,
                    shape = CircleShape,
                    // 长按不拖 = 打开站点管理菜单，拖了就不弹
                    onLongPressWithoutDrag = { onLongPress(provider) }
                )
            ) {
                ProviderNode(
                    provider = provider,
                    selected = selectedKey == provider.key,
                    onClick = { onSelect(provider.key) }
                )
            }
        }
    }
}

/**
 * 圆形图标节点。
 *
 * 选中：scale 1.08 + 三层光环（白 3px 间隔环 / 品牌色 34% 5px 环 / 品牌色 70% 投影）。
 * 未选中：hover 1.06、按下 0.94。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProviderNode(
    provider: ProviderDisplay,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()

    val target = when {
        selected -> 1.08f
        pressed -> 0.94f
        hovered -> 1.06f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "providerNodeScale"
    )

    Box(
        modifier = Modifier
            .size(NodeSize)
            .scale(scale)
            .then(if (selected) Modifier.selectedHalo(provider.color) else Modifier)
            .clip(CircleShape)
            .background(Color.White)
            .border(
                width = if (selected) 1.8.dp else 1.2.dp,
                color = (provider.outlineColor ?: provider.color)
                    .copy(alpha = if (selected) 0.95f else 0.42f),
                shape = CircleShape
            )
            .hoverable(interaction)
            // 长按交给外层 dragReorder：按住不动弹站点菜单，按住拖走则是排序
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .testTag("provider_node_${provider.key}"),
        contentAlignment = Alignment.Center
    ) {
        if (provider.iconRes != 0) {
            Image(
                painter = painterResource(id = provider.iconRes),
                contentDescription = provider.label(),
                modifier = Modifier.size(NodeSize * 0.54f)
            )
        } else {
            Text(
                text = provider.initial,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = provider.color.copy(alpha = if (selected) 1f else 0.80f)
            )
        }
    }
}

/**
 * 选中态的三层光环，对应 CSS：
 * `0 0 0 3px #fff, 0 0 0 5px brand/34%, 0 10px 18px -8px brand/70%`。
 *
 * Compose 的 shadow 不支持自定义模糊半径与负扩散，投影按 elevation 10dp 近似，
 * 两道实心环用 drawBehind 精确画出（3px 白环 + 5px 处 2px 宽的品牌环）。
 */
private fun Modifier.selectedHalo(brand: Color): Modifier = this
    .softShadow(
        shape = CircleShape,
        blur = 10.dp,
        spread = 1.dp,
        offsetY = 0.dp,
        color = brand.copy(alpha = 0.5f)
    )
    .drawBehind {
        val radius = size.minDimension / 2f
        // 0 0 0 3px #fff：从半径处向外扩 3dp 的白色间隔环
        drawCircle(
            color = Color.White,
            radius = radius + 1.5.dp.toPx(),
            style = Stroke(width = 3.dp.toPx())
        )
        // 0 0 0 5px brand/34%：3dp→5dp 这一圈，2dp 宽
        drawCircle(
            color = brand.copy(alpha = 0.34f),
            radius = radius + 4.dp.toPx(),
            style = Stroke(width = 2.dp.toPx())
        )
    }

/* ───────────── 右栏 ───────────── */

/** 右栏空态：居中两行提示。 */
@Composable
private fun InterconnectHint() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(id = R.string.interconnect_hint),
            fontSize = 13.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            color = HintInk
        )
    }
}

/**
 * 平台账户卡片：头部是迷你图标 + 平台名 + 账户数，下面一行一个账户，细线分隔。
 *
 * 出场：opacity 0→1、translateX(-16dp)→0、scale .9→1，origin 左侧居中，500ms。
 */
@Composable
private fun ProviderPanel(
    provider: ProviderDisplay,
    accounts: List<AccountModel>,
    onAccountClick: (AccountModel) -> Unit,
    onAddAccount: (() -> Unit)? = null,
    onReorderChildren: (List<AccountModel>) -> Unit = {}
) {
    // 展开状态跟着返回一起保留：listSaver 存的是 Long 列表，能进 Bundle
    val expandedParents = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })
    ) { mutableStateListOf<Long>() }
    val fullyShownParents = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })
    ) { mutableStateListOf<Long>() }

    val enter = remember(provider.key) { Animatable(0f) }
    LaunchedEffect(provider.key) {
        enter.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = CardEnterMillis, easing = CardEnterEasing)
        )
    }
    val progress = enter.value

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = progress
                translationX = -16.dp.toPx() * (1f - progress)
                val s = 0.9f + 0.1f * progress
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0f, 0.5f)
            }
            .softShadow(
                shape = CardShape,
                blur = 10.dp,
                spread = 0.dp,
                offsetY = 2.dp,
                color = Color(0x1A101828)
            )
            .clip(CardShape)
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // 父子分组先算出来：标题的账号数只统计父账号
        val knownIds = accounts.mapNotNull { it.id }.toSet()
        val parents = accounts
            .filter { it.parentId == null || it.parentId !in knownIds }
            .sortedForDisplay()
        val childrenByParent = accounts
            .filter { it.parentId != null && it.parentId in knownIds }
            .groupBy { it.parentId }
            .mapValues { (_, list) -> list.sortedForDisplay() }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderBadge(provider = provider, size = 30.dp, fontSize = 13.5.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = provider.label(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(id = R.string.interconnect_account_count, parents.size),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = Muted
            )
            if (onAddAccount != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("site_add_account")
                        .clip(CircleShape)
                        .background(Palette.ChipFill)
                        .clickable(onClick = onAddAccount),
                    contentAlignment = Alignment.Center
                ) {
                    StrokePlus(size = 12.dp, color = Ink, strokeWidth = 2.dp)
                }
            }
        }

        // 顶层账户与子账户分开计数：子账户不再占用顶层行的入场序号，
        // 否则第一个账户挂 5 个子账户时，第二个顶层行要多等 200ms 才上浮
        var topIndex = -1
        parents.forEach { parent ->
            val children = childrenByParent[parent.id].orEmpty()
            val parentId = parent.id
            val isExpanded = parentId != null && parentId in expandedParents

            topIndex++
            if (topIndex > 0) Hairline()
            AccountRow(
                account = parent,
                index = topIndex,
                childCount = children.size,
                expanded = isExpanded,
                onToggleExpand = if (children.isEmpty() || parentId == null) null else {
                    { if (isExpanded) expandedParents.remove(parentId) else expandedParents.add(parentId) }
                },
                onClick = { onAccountClick(parent) }
            )

            if (children.isNotEmpty()) {
                ChildrenSection(
                    children = children,
                    expanded = isExpanded,
                    showAll = parentId != null && parentId in fullyShownParents,
                    platformLabel = provider.label(),
                    onAccountClick = onAccountClick,
                    onShowMore = { if (parentId != null) fullyShownParents.add(parentId) },
                    onReorder = onReorderChildren
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * 一个父账户名下的下游账户区：高度动画展开。
 *
 * 高度是按行高**算出来**的（不是测出来的），所以动画全程只有 1 个 Animatable，
 * 下游账户行也不各自跑入场动画 —— 一次到位、180ms 线性收尾，不会逐条慢慢浮现。
 * 收起时内容继续留在盒子里被裁掉，看起来是"缩回去"而不是"啪地消失"。
 */
@Composable
private fun ChildrenSection(
    children: List<AccountModel>,
    expanded: Boolean,
    showAll: Boolean,
    platformLabel: String,
    onAccountClick: (AccountModel) -> Unit,
    onShowMore: () -> Unit,
    onReorder: (List<AccountModel>) -> Unit = {}
) {
    val visible = if (showAll) children else children.take(MAX_CHILDREN_VISIBLE)
    val hasMore = !showAll && children.size > MAX_CHILDREN_VISIBLE

    val dragState = rememberDragReorderState { from, to ->
        // 位次基于**全量** children 计算：visible 是它的前缀，下标一一对应，
        // 只改可见的那几条会把隐藏项留在旧位次上，排序后它们会突然窜到最前
        val list = children.toMutableList()
        if (from in list.indices && to in list.indices) {
            list.add(to, list.removeAt(from))
            onReorder(list)
        }
    }
    val slotPx = with(LocalDensity.current) { (ChildRowHeightDp.dp + 1.dp).toPx() }
    dragState.presetSlot(slotPx)

    val targetHeight = when {
        !expanded -> 0.dp
        else -> (visible.size * ChildRowHeightDp + if (hasMore) ShowMoreRowHeightDp else 0).dp
    }

    // 直接对高度补间：展开、收起、点「显示剩余 N 条」都是从当前值平滑过渡
    val height by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = tween(ChildrenAnimMillis, easing = LinearEasing),
        label = "childrenHeight"
    )

    Box(
        modifier = Modifier
            .height(height)
            // 拖到别的行上面时要能画出去，否则会被这一层的裁剪切掉
            .then(if (dragState.isDragging) Modifier else Modifier.clipToBounds())
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            visible.forEachIndexed { index, child ->
                Hairline()
                Box(
                    modifier = Modifier.dragReorder(
                        state = dragState,
                        index = index,
                        count = visible.size,
                        shape = RoundedCornerShape(12.dp)
                    )
                ) {
                    AccountRow(
                        account = child,
                        index = 0,
                        indent = 26.dp,
                        compact = true,
                        // 下游行不跑入场动画：整块由上面的高度动画带着出来
                        animateIn = false,
                        // 下游账户只给「平台名 + 账户名」，不显示账号
                        showSecondary = false,
                        platformLabel = platformLabel,
                        onClick = { onAccountClick(child) }
                    )
                }
            }
            if (hasMore) {
                Hairline()
                ShowMoreRow(remaining = children.size - MAX_CHILDREN_VISIBLE, onClick = onShowMore)
            }
        }
    }
}

/**
 * 排他归属：把子账户从列表里滤掉，它们只在所属父账户的详情页里收纳。
 * 上游失效（被删、转隐私、导入的脏 id）时放回顶层，避免账号凭空消失——与「全部」页查询同一规则。
 */
private fun withoutChildAccounts(all: List<AccountModel>): List<AccountModel> {
    val validParentIds = all.filter { !it.isPrivate }.mapNotNull { it.id }.toSet()
    return all.filter { it.parentId == null || it.parentId !in validParentIds }
}

/** 显示顺序：手动位次优先，同位次按名称兜底。全为 0 时等价于原来的纯名称排序 */
private fun List<AccountModel>.sortedForDisplay(): List<AccountModel> =
    sortedWith(compareBy({ it.sortOrder }, { it.title ?: it.username ?: "" }))

/** 行间分隔线：1px，左右各缩进 16。 */
@Composable
private fun Hairline() {
    Box(
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(Line)
    )
}

/** 一个父账号展开后最多先显示几条子账号，再多就折成一行提示 */
private const val MAX_CHILDREN_VISIBLE = 6

/** 下游账户行高（compact）与「显示剩余 N 条」行高：按行高直接算出展开高度，不做测量动画 */
private const val ChildRowHeightDp = 56
private const val ShowMoreRowHeightDp = 44

/** 展开/收起时长：线性、快，和高度动画同一条曲线，箭头与内容同步 */
private const val ChildrenAnimMillis = 180

/** 展开箭头：半透明圆底 + 向下箭头，展开时转 180° */
@Composable
private fun ExpandChevron(expanded: Boolean, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(ChildrenAnimMillis, easing = LinearEasing),
        label = "chevronRotation"
    )
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Palette.ChipFill)
            .clickable(onClick = onClick)
            .testTag("account_expand"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            modifier = Modifier
                .size(18.dp)
                .rotate(rotation),
            tint = Muted
        )
    }
}

/** 「点击显示 N 条」：子账号超过 6 条时的折叠提示行 */
@Composable
private fun ShowMoreRow(remaining: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable(onClick = onClick)
            .padding(start = 18.dp + 26.dp, end = 18.dp)
            .testTag("account_show_more"),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = stringResource(id = R.string.interconnect_show_more, remaining),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = Ink
        )
    }
}

/**
 * 账户行：父账号 66dp / 子账号 56dp 且左侧缩进。
 * 有子账号时右侧显示展开箭头，箭头是独立点击区，点行本身仍然进详情页。
 */
@Composable
private fun AccountRow(
    account: AccountModel,
    index: Int,
    indent: Dp = 0.dp,
    compact: Boolean = false,
    childCount: Int = 0,
    expanded: Boolean = false,
    animateIn: Boolean = true,
    showSecondary: Boolean = true,
    platformLabel: String? = null,
    onToggleExpand: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val appear = rememberRowAppear(
        key = account.id,
        delayMillis = RowDelayBaseMillis + index * RowDelayStepMillis,
        enabled = animateIn
    )
    val title = account.title?.takeIf { it.isNotBlank() } ?: account.username.orEmpty()
    val secondary = account.username?.takeIf { it.isNotBlank() && it != title }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 56.dp else 66.dp)
            .graphicsLayer {
                alpha = appear
                translationY = (1f - appear) * 9.dp.toPx()
            }
            .clickable(onClick = onClick)
            .padding(start = 18.dp + indent, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontSize = if (compact) 14.sp else 15.5.sp,
                    letterSpacing = 0.2.sp,
                    color = if (compact) Muted else InkBody,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                // 平台名跟在账户名同行右侧：下游账户只给「平台名 + 账户名」，不再单起一行
                if (platformLabel != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = platformLabel,
                        fontSize = 11.sp,
                        color = HintInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (showSecondary && secondary != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = secondary,
                    fontSize = if (compact) 11.5.sp else 12.sp,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (childCount > 0 && onToggleExpand != null) {
            ExpandChevron(expanded = expanded, onClick = onToggleExpand)
        }
    }
}

/** 迷你平台徽标：描边圆 + 首字，供卡片头部和选择浮层复用。 */
@Composable
private fun ProviderBadge(provider: ProviderDisplay, size: Dp, fontSize: TextUnit) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .border(
                width = 1.2.dp,
                color = (provider.outlineColor ?: provider.color).copy(alpha = 0.55f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (provider.iconRes != 0) {
            Image(
                painter = painterResource(id = provider.iconRes),
                contentDescription = provider.label(),
                modifier = Modifier.size(size * 0.62f)
            )
        } else {
            Text(
                text = provider.initial,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                color = provider.color.copy(alpha = 0.9f)
            )
        }
    }
}

/** 描边加号。Material 的 Add 图标是实心路径，这里直接用两条线画，保证"不填充"。 */
@Composable
private fun StrokePlus(size: Dp, color: Color, strokeWidth: Dp = 2.4.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        drawLine(
            color = color,
            start = Offset(cx, inset),
            end = Offset(cx, this.size.height - inset),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(inset, cy),
            end = Offset(this.size.width - inset, cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * 行级入场：首次组合后从 0→1，按序号带 delay，形成逐条上浮。
 *
 * [enabled] = false 时直接给 1f，不跑动画 —— 下游账户行由父级的高度动画带着出来，
 * 不能再各跑一次 360ms + 递增延迟，否则展开一次要等将近 700ms。
 */
@Composable
private fun rememberRowAppear(key: Any?, delayMillis: Int, enabled: Boolean = true): Float {
    var shown by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) { shown = true }
    val value by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            shown -> 1f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = 360,
            delayMillis = delayMillis,
            easing = CardEnterEasing
        ),
        label = "rowAppear"
    )
    return value
}

/* ───────────── 全空态 ───────────── */

@Composable
private fun InterconnectEmptyState(onAdd: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .softShadow(
                        shape = CircleShape,
                        blur = 18.dp,
                        spread = 2.dp,
                        offsetY = 6.dp,
                        color = Color(0x1A000000)
                    )
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("interconnectAddEmpty")
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center
            ) {
                StrokePlus(size = 34.dp, color = AddInk, strokeWidth = 2.6.dp)
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.interconnect_add_first),
                fontSize = 14.sp,
                color = Palette.TextSecondary
            )
        }
    }
}

/* ───────────── 平台选择浮层 ───────────── */

/** 底部对齐、占屏 88%、顶部 44dp 圆角、底部方角。 */
@Composable
private fun ProviderPicker(
    visible: Boolean,
    onDismiss: () -> Unit,
    sites: List<CustomSite>,
    onPick: (ProviderDisplay) -> Unit,
    onAddSite: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x33000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        ) { fullHeight -> fullHeight } + fadeIn(animationSpec = tween(200)),
        exit = slideOutVertically(
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        ) { fullHeight -> fullHeight } + fadeOut(animationSpec = tween(160))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .clip(SheetShape)
                    .background(Page)
                    // 吃掉自身区域的点击，避免点空白处穿透到遮罩把浮层关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(Shapes.Capsule)
                        .background(Palette.ChipFillStrong)
                )

                Text(
                    text = stringResource(id = R.string.interconnect_picker_title),
                    modifier = Modifier.padding(start = 22.dp, end = 22.dp, top = 18.dp),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Palette.TextPrimary
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        // 底部 Dock 画在 Dashboard 根层（NavHost 之上），会压住浮层最下面一截。
                        // 这里留出 Dock 的高度（70dp + 26dp 底距），「新增站点」按钮才点得到。
                        .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp)
                ) {
                    ProviderGroupBox(
                        title = stringResource(id = R.string.interconnect_group_domestic),
                        providers = Providers.domestic.map { it.toDisplay() },
                        onPick = onPick
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ProviderGroupBox(
                        title = stringResource(id = R.string.interconnect_group_overseas),
                        providers = Providers.overseas.map { it.toDisplay() },
                        onPick = onPick
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    if (sites.isNotEmpty()) {
                        ProviderGroupBox(
                            title = stringResource(id = R.string.interconnect_group_custom),
                            providers = sites.sortedBy { it.createdAt }.map { it.toDisplay() },
                            onPick = onPick
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }


                    // 自建站点入口：放在最后，不抢内置平台的位置
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("provider_add_site")
                                .clickable(onClick = onAddSite)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Palette.ChipFill),
                                contentAlignment = Alignment.Center
                            ) {
                                StrokePlus(size = 16.dp, color = Palette.TextPrimary, strokeWidth = 2.2.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(id = R.string.interconnect_add_site),
                                fontSize = 15.sp,
                                color = Palette.TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ProviderGroupBox(
    title: String,
    providers: List<ProviderDisplay>,
    onPick: (ProviderDisplay) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Palette.TextPrimary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            providers.forEachIndexed { index, provider ->
                ProviderRow(
                    provider = provider,
                    showDivider = index != providers.lastIndex,
                    onClick = { onPick(provider) }
                )
            }
        }
    }
}

@Composable
private fun ProviderRow(provider: ProviderDisplay, showDivider: Boolean, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("provider_${provider.key}")
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderBadge(provider = provider, size = 32.dp, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = provider.label(),
                    fontSize = 15.sp,
                    color = Palette.TextPrimary
                )
                if (!provider.domain.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = provider.domain,
                        fontSize = 12.sp,
                        color = Palette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .padding(start = 60.dp)
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(Color(0x14000000))
            )
        }
    }
}

/* ───────────── 自建站点 ───────────── */

/** 站点编辑草稿：[key] 为空表示新建，非空表示改已有站点。 */
private data class SiteDraft(
    val key: String = "",
    val name: String = "",
    val domain: String = ""
)

/** 站点还没有账号时的右栏：一句提示 + 直接去绑账号。 */
@Composable
private fun SiteEmptyPanel(
    provider: ProviderDisplay,
    onBind: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ProviderBadge(provider = provider, size = 44.dp, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = provider.label(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.site_empty_hint),
                fontSize = 13.sp,
                color = HintInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBind) {
                Text(
                    text = stringResource(id = R.string.site_bind_account),
                    fontSize = 14.sp,
                    color = provider.color
                )
            }
        }
    }
}

/** 新建 / 改名站点：名字必填，网址选填。 */
@Composable
private fun SiteEditorDialog(
    draft: SiteDraft,
    onDismiss: () -> Unit,
    onConfirm: (name: String, domain: String) -> Unit
) {
    var name by remember(draft.key) { mutableStateOf(draft.name) }
    var domain by remember(draft.key) { mutableStateOf(draft.domain) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(
                    if (draft.key.isBlank()) R.string.site_editor_title_new
                    else R.string.site_editor_title_edit
                ),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text(stringResource(id = R.string.site_name)) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text(stringResource(id = R.string.site_domain)) }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, domain) }
            ) {
                Text(text = stringResource(id = R.string.site_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.site_cancel))
            }
        }
    )
}

/** 长按站点后的操作面板。 */
@Composable
private fun SiteActionDialog(
    site: CustomSite,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = site.name,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(id = R.string.site_rename),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRename)
                        .padding(vertical = 14.dp),
                    fontSize = 15.sp,
                    color = Ink
                )
                Text(
                    text = stringResource(id = R.string.site_delete),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDelete)
                        .padding(vertical = 14.dp),
                    fontSize = 15.sp,
                    color = Color(0xFFC2453D)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.site_cancel))
            }
        }
    )
}

/** 删站点：只解绑不删账号，先把"会解绑几个、账号会去哪"说清楚。 */
@Composable
private fun DeleteSiteDialog(
    site: CustomSite,
    accountCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(id = R.string.site_delete_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        },
        text = {
            Text(
                text = if (accountCount > 0) {
                    stringResource(id = R.string.site_delete_message, site.name, accountCount)
                } else {
                    stringResource(id = R.string.site_delete_message_empty, site.name)
                },
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = Palette.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(id = R.string.site_delete_confirm),
                    color = Color(0xFFC2453D)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.site_cancel))
            }
        }
    )
}

/**
 * 给站点挑账户：只列「互联」里已经存在的账户，不提供新建入口。
 *
 * 站点本质是把已有账户归到一个名字下，所以这里做的是"搬移/归类"，
 * 而不是再让用户输一遍账号密码。
 *
 * 正因为是搬移：选中的人原本都挂在别处（内置平台或其他站点），
 * 按「绑定」不会立刻生效，先弹一层换绑确认，把"从哪搬到哪"讲明白。
 */
@Composable
private fun SiteBindDialog(
    site: CustomSite,
    sites: List<CustomSite>,
    candidates: List<AccountModel>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Long>) -> Unit
) {
    var selected by remember(site.key) { mutableStateOf(setOf<Long>()) }
    // 已点过「绑定」、正在等换绑确认的账户；非空即显示二次确认
    var pending by remember(site.key) { mutableStateOf<Set<Long>?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.CardContainer,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text(
                    text = stringResource(id = R.string.site_bind_title, site.name),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.site_bind_subtitle),
                    fontSize = 13.sp,
                    color = Muted
                )
            }
        },
        text = {
            if (candidates.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.site_bind_empty),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Muted
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    candidates.forEachIndexed { index, account ->
                        // id 为空的账户还没落库，无法绑定
                        val accountId = account.id ?: return@forEachIndexed
                        BindCandidateRow(
                            account = account,
                            platformName = providerLabel(account.provider, sites),
                            checked = accountId in selected,
                            showDivider = index != candidates.lastIndex,
                            onToggle = {
                                selected = if (accountId in selected) {
                                    selected - accountId
                                } else {
                                    selected + accountId
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected.isNotEmpty(),
                onClick = {
                    val moves = candidates.filter { it.id in selected && it.provider != site.key }
                    if (moves.isEmpty()) {
                        onConfirm(selected)
                    } else {
                        // 有账号要从别处挪过来 → 交给下面的二次确认
                        pending = selected
                    }
                }
            ) {
                Text(
                    text = stringResource(id = R.string.site_bind_confirm, selected.size),
                    color = if (selected.isEmpty()) HintInk else Palette.IconBlue
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.site_cancel), color = Muted)
            }
        }
    )

    pending?.let { ids ->
        val moving = candidates.filter { it.id in ids }
        RebindConfirmDialog(
            site = site,
            sites = sites,
            moving = moving,
            onDismiss = { pending = null },
            onConfirm = {
                pending = null
                onConfirm(ids)
            }
        )
    }
}

/**
 * 换绑二次确认：列出每个账号"原来在哪"，确认后才真正改 provider。
 *
 * 这一步不能省：改 provider 等于把账号从原平台/原站点摘走，
 * 原位置不再保留，属于会让人找不到东西的操作。
 */
@Composable
private fun RebindConfirmDialog(
    site: CustomSite,
    sites: List<CustomSite>,
    moving: List<AccountModel>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(id = R.string.site_rebind_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(id = R.string.site_rebind_message, moving.size, site.name),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Palette.TextSecondary
                )
                if (moving.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 168.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        moving.forEach { account ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "·",
                                    fontSize = 13.sp,
                                    color = HintInk
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        id = R.string.site_rebind_item,
                                        account.title?.takeIf { it.isNotBlank() }
                                            ?: account.username.orEmpty(),
                                        providerLabel(account.provider, sites)
                                            .ifBlank { stringResource(R.string.site_rebind_unbound) }
                                    ),
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = Ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(id = R.string.site_rebind_confirm),
                    color = Palette.IconBlue
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.site_cancel), color = Muted)
            }
        }
    )
}

/** 选择器里的一行：头像 + 账户 + 所属平台 + 勾选圈。 */
@Composable
private fun BindCandidateRow(
    account: AccountModel,
    platformName: String,
    checked: Boolean,
    showDivider: Boolean,
    onToggle: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Palette.ChipFill),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (account.title ?: account.username).orEmpty().trim().take(1).ifBlank { "账" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.title?.takeIf { it.isNotBlank() } ?: account.username.orEmpty(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOfNotNull(
                    platformName.takeIf { it.isNotBlank() },
                    account.username
                ).joinToString(" · ")
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (checked) Palette.IconBlue else Palette.ChipFill),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                }
            }
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Palette.Divider)
            )
        }
    }
}
