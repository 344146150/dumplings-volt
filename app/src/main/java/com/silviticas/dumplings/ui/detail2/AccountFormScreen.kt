package com.silviticas.dumplings.ui.detail2

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.commonComponents.copyToClipboard
import com.silviticas.dumplings.ui.commonComponents.showToast
import com.silviticas.dumplings.ui.detail.DetailViewModel
import com.silviticas.dumplings.ui.detail.components.DeleteConfirmation
import com.silviticas.dumplings.ui.linkage.AccountCategory
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.Providers
import com.silviticas.dumplings.ui.style.SimpleSwitch
import com.silviticas.dumplings.ui.style.label
import com.silviticas.dumplings.ui.style.providerLabel
import com.silviticas.dumplings.ui.style.toDisplay

private val CardShape = RoundedCornerShape(22.dp)
private val PillShape = RoundedCornerShape(999.dp)

/** 没选分类时用的中性强调色，不借任何分类的颜色 */
private val NeutralAccent = Color(0xFF7C8695)

/**
 * 主页 / 账号共用的「新账户 · 编辑账户」页。
 *
 * 一套版式两种形态：新建时是空白表单，编辑时回填并多一个删除入口。
 * 与互联那套表单是两份代码——那边进去就定了分类、必填项跟着分类变；
 * 这边是通用表单，「归属分类」可以留空，留空就只在「账号」页里出现。
 *
 * 「作为上游账号」开关只在这个页面出现，且只有从主页进来（[allowAnchor]）才给，
 * 因为上游是主页那套「平台 → 账户」关系里的角色。
 */
@Composable
fun AccountFormScreen(
    id: Long?,
    provider: String?,
    allowAnchor: Boolean,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val model by viewModel.accountModel.collectAsState()
    val anchors by viewModel.anchorAccounts.collectAsState()
    val userSettings = LocalUserSettings.current
    val sites = userSettings.customSites
    val context = androidx.compose.ui.platform.LocalContext.current

    val isEditing = id != null
    val cat = AccountCategory.byKey(model.category)

    LaunchedEffect(id, provider) { viewModel.loadAccount(id, provider) }
    // 上游候选只用于「衍生账号」展开后的列表，晚 120ms 再查：
    // 和主账户同时查会让页面首帧多等一次加数据库（SQLCipher 解密查询），
    // 那一下正好落在进场动画上，看起来就是"卡"。
    LaunchedEffect(model.id) {
        delay(120)
        viewModel.loadAnchorAccounts(model.id)
    }

    val accent = cat?.accent ?: NeutralAccent
    val update: (AccountModel) -> Unit = { viewModel.setAccountModel(it) }

    var categoryMenu by remember { mutableStateOf(false) }
    var platformMenu by remember { mutableStateOf(false) }
    var deriveOpen by rememberSaveable { mutableStateOf(false) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var tagDialog by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    val tags = remember(model.tags) { parseTags(model.tags) }
    val canSave = !(model.title.isNullOrBlank() && model.username.isNullOrBlank())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.PageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .imePadding()
        ) {
            TopBar(
                title = if (isEditing) "编辑账户" else "新账户",
                accent = accent,
                categoryLabel = cat?.label ?: "不归入分类",
                menuOpen = categoryMenu,
                onMenuOpenChange = { categoryMenu = it },
                onBack = onBack,
                onDelete = if (isEditing) ({ showDelete = true }) else null,
                onPickCategory = { key ->
                    categoryMenu = false
                    update(model.copy(category = key))
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Text(
                    text = if (isEditing) "编辑账户" else "新账户",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Palette.TextPrimary,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 10.dp)
                )

                FormCard(title = "登录信息") {
                    FieldRow(
                        label = "账户名称",
                        optional = true,
                        value = model.title,
                        placeholder = "不填则沿用登录名",
                        testTag = "accountName",
                        onValueChange = { update(model.copy(title = it)) }
                    )
                    Hairline()
                    FieldRow(
                        label = "用户名 / 邮箱 / 手机号",
                        required = false,
                        value = model.username,
                        placeholder = "登录时用来识别你",
                        testTag = "username",
                        keyboardType = KeyboardType.Email,
                        onValueChange = { update(model.copy(username = it)) }
                    )
                    Hairline()
                    PasswordRow(
                        label = "密码",
                        value = model.password,
                        placeholder = "设置一个密码",
                        visible = passwordVisible,
                        onToggleVisible = { passwordVisible = !passwordVisible },
                        onValueChange = { update(model.copy(password = it)) },
                        // 复制留在编辑页里：从「账号」页点进来通常就是为了把密码复制走
                        onCopy = model.password?.takeIf { it.isNotBlank() }?.let { secret ->
                            {
                                context.copyToClipboard(secret)
                                context.showToast(R.string.copied_to_clipboard)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(11.dp))

                DeriveCard(
                    open = deriveOpen,
                    accent = accent,
                    anchors = anchors,
                    currentParentId = model.parentId,
                    onToggle = { deriveOpen = !deriveOpen },
                    onPick = { parentId ->
                        deriveOpen = false
                        update(model.copy(parentId = parentId))
                    }
                )

                // 「作为上游账号」只从主页进来时给，且已经挂在别人下面的不能再当上游
                if (allowAnchor && model.parentId == null) {
                    Spacer(modifier = Modifier.height(11.dp))
                    FormCard {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "作为上游账号",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Palette.TextPrimary
                                )
                                Text(
                                    text = "打开后，别的账户可以挂在它下面",
                                    fontSize = 10.5.sp,
                                    color = Palette.TextTertiary
                                )
                            }
                            SimpleSwitch(
                                checked = model.isAnchor,
                                onCheckedChange = { update(model.copy(isAnchor = it)) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(11.dp))

                MoreCard(
                    open = moreOpen,
                    model = model,
                    tags = tags,
                    platformLabel = providerLabel(model.provider, sites),
                    platformMenu = platformMenu,
                    onPlatformMenuChange = { platformMenu = it },
                    platformSites = sites.map { it.toDisplay() },
                    onPickProvider = { key ->
                        platformMenu = false
                        update(model.copy(provider = key))
                    },
                    onToggle = { moreOpen = !moreOpen },
                    onAddTag = { tagDialog = true },
                    onRemoveTag = { tag -> update(model.copy(tags = (tags - tag).joinToString(","))) },
                    update = update
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            CtaBar(
                accent = accent,
                tip = if (canSave) {
                    cat?.let { "保存后会归到「${it.short}」" } ?: "不归入分类，保存后只在「账号」页里出现"
                } else {
                    "还需填写：账户名称或用户名"
                },
                ready = canSave,
                onSave = {
                    val fallback = model.username?.takeIf { it.isNotBlank() }
                        ?: model.site?.takeIf { it.isNotBlank() }
                        ?: "账户"
                    viewModel.insertOrUpdate(
                        model.copy(title = model.title?.takeIf { it.isNotBlank() } ?: fallback)
                    ) { onBack() }
                }
            )
        }
    }

    if (tagDialog) {
        TagDialog(
            onDismiss = { tagDialog = false },
            onConfirm = { tag ->
                tagDialog = false
                update(model.copy(tags = (tags + tag).distinct().joinToString(",")))
            }
        )
    }

    DeleteConfirmation(
        openDialog = showDelete,
        updateDialogVisibility = { showDelete = it },
        onDelete = { viewModel.deleteAccount(model, onBack) }
    )
}

/* ───────────── 顶栏 ───────────── */

@Composable
private fun TopBar(
    title: String,
    accent: Color,
    categoryLabel: String,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onDelete: (() -> Unit)?,
    onPickCategory: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 18.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Palette.FieldFill)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = DumplingsIcons.ArrowBackIosNew,
                contentDescription = "返回",
                tint = Palette.TextPrimary,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Palette.TextPrimary,
            modifier = Modifier.padding(start = 2.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Box {
            Row(
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.08f))
                    .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(11.dp))
                    .clickable { onMenuOpenChange(true) }
                    .padding(horizontal = 10.dp)
                    .testTag("categoryPill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = categoryLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.7f),
                    modifier = Modifier
                        .size(13.dp)
                        .rotate(if (menuOpen) 180f else 0f)
                )
            }

            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { onMenuOpenChange(false) }
            ) {
                DropdownMenuItem(
                    text = { Text("不归入任何分类", fontSize = 13.sp) },
                    onClick = { onPickCategory(null) }
                )
                AccountCategory.entries.forEach { entry ->
                    DropdownMenuItem(
                        text = { Text(entry.label, fontSize = 13.sp) },
                        onClick = { onPickCategory(entry.key) }
                    )
                }
            }
        }

        if (onDelete != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDelete)
                    .testTag("action_delete"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "删除",
                    tint = Palette.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/* ───────────── 衍生账号 ───────────── */

@Composable
private fun DeriveCard(
    open: Boolean,
    accent: Color,
    anchors: List<AccountModel>,
    currentParentId: Long?,
    onToggle: () -> Unit,
    onPick: (Long?) -> Unit
) {
    val current = anchors.firstOrNull { it.id == currentParentId }

    FormCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (open) accent.copy(alpha = 0.09f) else Palette.FieldFill),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = DumplingsIcons.Link,
                    contentDescription = null,
                    tint = if (open) accent else Palette.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "衍生账号",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.TextPrimary
                )
                Text(
                    text = if (current != null) {
                        "已挂在「${current.displayName()}」下面"
                    } else {
                        "从已有的账户派生，共用一套登录信息"
                    },
                    fontSize = 10.5.sp,
                    color = Palette.TextTertiary
                )
            }
            Text(
                text = current?.displayName() ?: "未设置",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (current != null) accent else Palette.TextTertiary,
                maxLines = 1,
                modifier = Modifier.widthIn(max = 92.dp)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Palette.TextTertiary,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(14.dp)
                    .rotate(if (open) 180f else 0f)
            )
        }

        AnimatedVisibility(
            visible = open,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(bottom = 6.dp)) {
                ParentOption(
                    avatar = "—",
                    label = "不关联，独立账户",
                    picked = currentParentId == null,
                    neutral = true,
                    onClick = { onPick(null) }
                )
                if (anchors.isEmpty()) {
                    Text(
                        text = "还没有可选的衍生来源。把某个账户的「作为上游账号」打开，它才会出现在这里。",
                        fontSize = 10.5.sp,
                        color = Palette.TextTertiary,
                        modifier = Modifier.padding(start = 57.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)
                    )
                }
                anchors.forEach { anchor ->
                    ParentOption(
                        avatar = anchor.displayName().take(1),
                        label = anchor.displayName(),
                        picked = anchor.id == currentParentId,
                        neutral = false,
                        onClick = { onPick(anchor.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentOption(
    avatar: String,
    label: String,
    picked: Boolean,
    neutral: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 57.dp, end = 16.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Palette.FieldFill),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = avatar,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Palette.TextTertiary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (picked) FontWeight.SemiBold else FontWeight.Normal,
            color = if (neutral) Palette.TextSecondary else Palette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (picked) Palette.TextPrimary else Color.Transparent)
                .border(1.5.dp, if (picked) Palette.TextPrimary else Palette.ChipFillStrong, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (picked) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

/* ───────────── 更多 ───────────── */

@Composable
private fun MoreCard(
    open: Boolean,
    model: AccountModel,
    tags: List<String>,
    platformLabel: String,
    platformMenu: Boolean,
    onPlatformMenuChange: (Boolean) -> Unit,
    platformSites: List<com.silviticas.dumplings.ui.style.ProviderDisplay>,
    onPickProvider: (String?) -> Unit,
    onToggle: () -> Unit,
    onAddTag: () -> Unit,
    onRemoveTag: (String) -> Unit,
    update: (AccountModel) -> Unit
) {
    FormCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("moreToggle"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "更多",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Palette.TextPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "平台 · 网站 · 备注 · 标签",
                fontSize = 10.5.sp,
                color = Palette.TextTertiary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Palette.TextTertiary,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(if (open) 180f else 0f)
            )
        }

        AnimatedVisibility(
            visible = open,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                // 平台 = 主页那套口径（QQ / 微信 / 自建站点），与上面的「分类」是两个字段，
                // 一个账户可以同时属于某个平台和某个分类，也可以两样都不属于。
                Box {
                    SelectRow(
                        label = "平台",
                        value = platformLabel.ifBlank { "未归入平台" },
                        onClick = { onPlatformMenuChange(true) }
                    )
                    DropdownMenu(
                        expanded = platformMenu,
                        onDismissRequest = { onPlatformMenuChange(false) }
                    ) {
                        DropdownMenuItem(
                            text = { Text("未归入平台", fontSize = 13.sp) },
                            onClick = { onPickProvider(null) }
                        )
                        Providers.all.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(stringResource(item.labelRes), fontSize = 13.sp) },
                                onClick = { onPickProvider(item.key) }
                            )
                        }
                        platformSites.forEach { site ->
                            DropdownMenuItem(
                                text = { Text(site.label(), fontSize = 13.sp) },
                                onClick = { onPickProvider(site.key) }
                            )
                        }
                    }
                }
                Hairline()
                FieldRow(
                    label = "网站",
                    optional = true,
                    value = model.site,
                    placeholder = "example.com",
                    testTag = "website",
                    onValueChange = { update(model.copy(site = it)) }
                )
                Hairline()
                FieldRow(
                    label = "备注",
                    optional = true,
                    value = model.notes,
                    placeholder = "例如：公司报销用",
                    onValueChange = { update(model.copy(notes = it)) }
                )
                Hairline()

                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = "标签",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.TextTertiary
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tags.forEachIndexed { index, tag ->
                            TagPill(
                                text = tag,
                                primary = index == 0,
                                onRemove = { onRemoveTag(tag) }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .border(1.dp, Palette.ChipFillStrong, RoundedCornerShape(9.dp))
                                .clickable(onClick = onAddTag)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "＋ 添加",
                                fontSize = 11.5.sp,
                                color = Palette.TextTertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "第一个标签会作为互联页里的分组",
                        fontSize = 10.sp,
                        color = Palette.TextTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Palette.TextSecondary
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = Palette.TextTertiary,
            modifier = Modifier
                .padding(start = 4.dp)
                .size(14.dp)
                .rotate(-90f)
        )
    }
}

@Composable
private fun TagPill(text: String, primary: Boolean, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (primary) Palette.TextPrimary.copy(alpha = 0.06f) else Palette.FieldFill)
            .padding(start = 10.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = if (primary) FontWeight.SemiBold else FontWeight.Normal,
            color = if (primary) Palette.TextPrimary else Palette.TextSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "移除",
            tint = Palette.TextTertiary,
            modifier = Modifier
                .size(13.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onRemove
                )
        )
    }
}

/* ───────────── 底部提交 ───────────── */

@Composable
private fun CtaBar(
    accent: Color,
    tip: String,
    ready: Boolean,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Palette.PageBackground)
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp)
    ) {
        Text(
            text = tip,
            fontSize = 10.5.sp,
            color = if (ready) accent.copy(alpha = 0.9f) else Palette.TextTertiary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(if (ready) Palette.Cta else Palette.ChipFillStrong)
                .clickable(enabled = ready, onClick = onSave)
                .testTag("save"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "保存账户",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (ready) Color.White else Palette.TextTertiary
            )
        }
    }
}

/* ───────────── 字段零件 ───────────── */

@Composable
private fun FormCard(title: String? = null, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Color.White)
    ) {
        if (title != null) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Palette.TextSecondary
                )
            }
        }
        content()
    }
}

@Composable
private fun Hairline() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(Palette.Divider)
    )
}

@Composable
private fun FieldRow(
    label: String,
    value: String?,
    placeholder: String,
    onValueChange: (String) -> Unit,
    optional: Boolean = false,
    required: Boolean = false,
    testTag: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Palette.TextTertiary
            )
            if (required) {
                Text(
                    text = " *",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5484D)
                )
            }
            if (optional) {
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "选填", fontSize = 9.5.sp, color = Palette.TextTertiary)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = value.orEmpty(),
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = 15.5.sp, color = Palette.TextPrimary),
            cursorBrush = SolidColor(Palette.TextPrimary),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            decorationBox = { inner ->
                Box {
                    if (value.isNullOrEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 15.5.sp,
                            color = Palette.TextTertiary.copy(alpha = 0.7f)
                        )
                    }
                    inner()
                }
            }
        )
    }
}

@Composable
private fun PasswordRow(
    label: String,
    value: String?,
    placeholder: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    onValueChange: (String) -> Unit,
    onCopy: (() -> Unit)? = null
) {
    val level = remember(value) { strengthOf(value) }
    val meterAlpha by animateFloatAsState(
        targetValue = if (level > 0) 1f else 0f,
        animationSpec = tween(200),
        label = "meterAlpha"
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Palette.TextTertiary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "选填", fontSize = 9.5.sp, color = Palette.TextTertiary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value.orEmpty(),
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.5.sp, color = Palette.TextPrimary),
                cursorBrush = SolidColor(Palette.TextPrimary),
                visualTransformation = if (visible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("password"),
                decorationBox = { inner ->
                    Box {
                        if (value.isNullOrEmpty()) {
                            Text(
                                text = placeholder,
                                fontSize = 15.5.sp,
                                color = Palette.TextTertiary.copy(alpha = 0.7f)
                            )
                        }
                        inner()
                    }
                }
            )
            if (onCopy != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onCopy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = DumplingsIcons.ContentCopy,
                        contentDescription = "复制密码",
                        tint = Palette.TextTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleVisible),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (visible) DumplingsIcons.VisibilityOff else DumplingsIcons.Visibility,
                    contentDescription = if (visible) "隐藏密码" else "显示密码",
                    tint = Palette.TextTertiary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (meterAlpha > 0f) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                (1..3).forEach { step ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(PillShape)
                            .background(
                                if (step <= level) {
                                    when (level) {
                                        1 -> Color(0xFFE5484D)
                                        2 -> Color(0xFFF0A020)
                                        else -> Color(0xFF12B76A)
                                    }
                                } else {
                                    Palette.ChipFillStrong
                                }
                            )
                    )
                    if (step < 3) Spacer(modifier = Modifier.width(4.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (level) {
                        1 -> "弱"
                        2 -> "中"
                        3 -> "强"
                        else -> ""
                    },
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Palette.TextTertiary
                )
            }
        }
    }
}

@Composable
private fun TagDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加标签", fontSize = 16.sp) },
        text = {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = Palette.TextPrimary),
                cursorBrush = SolidColor(Palette.TextPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Palette.FieldFill)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text("标签名", fontSize = 15.sp, color = Palette.TextTertiary)
                        }
                        inner()
                    }
                }
            )
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onConfirm(text.trim()) }) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ───────────── 规则 ───────────── */

private fun AccountModel.displayName(): String =
    title?.takeIf { it.isNotBlank() } ?: username.orEmpty().ifBlank { "未命名" }

private fun parseTags(raw: String?): List<String> =
    raw?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

private fun strengthOf(value: String?): Int {
    if (value.isNullOrEmpty()) return 0
    var score = 0
    if (value.length >= 6) score++
    if (value.length >= 10 && value.any { it.isDigit() }) score++
    if (value.length >= 10 && value.any { !it.isLetterOrDigit() }) score++
    return score.coerceIn(1, 3)
}
