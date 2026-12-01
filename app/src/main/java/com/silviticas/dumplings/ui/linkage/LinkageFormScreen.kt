package com.silviticas.dumplings.ui.linkage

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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import com.silviticas.common.data.AccountModel
import com.silviticas.dumplings.ui.detail.DetailViewModel
import com.silviticas.dumplings.ui.detail.components.DeleteConfirmation
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.dumplings.ui.style.Palette

private val CardShape = RoundedCornerShape(22.dp)
private val FieldShape = RoundedCornerShape(18.dp)
private val PillShape = RoundedCornerShape(999.dp)

/** 未归入分类时用的中性强调色，不借任何分类的颜色 */
private val NeutralAccent = Color(0xFF7C8695)

/**
 * 互联的「新账户 / 编辑账户」页。
 *
 * 三个分类各有自己的形状，但共用这一个页面：进去时分类就定了，必填项也跟着变——
 * WiFi 要管理地址、支付要账号、API 要密钥。编辑已有账户时分类可以改回「未分类」，
 * 改回去就等于离开互联页。
 *
 * 与主页/账号共用的那个编辑页是两套东西：这里没有「作为上游账号」开关，
 * 那个开关只出现在主页的编辑页里。
 */
@Composable
fun LinkageFormScreen(
    accountId: Long?,
    category: String?,
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val model by viewModel.accountModel.collectAsState()
    val anchors by viewModel.anchorAccounts.collectAsState()

    val isEditing = accountId != null
    val fixed = AccountCategory.byKey(category)
    val cat = AccountCategory.byKey(model.category) ?: fixed

    LaunchedEffect(accountId, category) {
        viewModel.loadAccount(accountId, provider = null, category = category)
    }
    LaunchedEffect(model.id) { viewModel.loadAnchorAccounts(model.id) }

    val accent = cat?.accent ?: NeutralAccent
    val update: (AccountModel) -> Unit = { viewModel.setAccountModel(it) }

    var categoryMenu by remember { mutableStateOf(false) }
    var deriveOpen by rememberSaveable { mutableStateOf(false) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var tagDialog by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    val tags = remember(model.tags) { parseTags(model.tags) }
    val scroll = rememberScrollState()
    // 大标题滚出去之后，顶栏才淡入标题，避免上下重复
    val titleVisible by remember { derivedStateOf { scroll.value > 90 } }

    val requiredLabel = requiredLabelOf(cat, isEditing)
    val requiredValue = requiredValueOf(cat, model, isEditing)
    val canSave = requiredValue != null && requiredValue.isNotBlank()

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
                titleVisible = titleVisible,
                accent = accent,
                categoryLabel = cat?.label ?: "不归入分类",
                allowPick = isEditing,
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
                    .verticalScroll(scroll)
                    .padding(horizontal = 18.dp)
            ) {
                Text(
                    text = if (isEditing) "编辑账户" else "新账户",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Palette.TextPrimary,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 10.dp)
                )

                LoginCard(
                    model = model,
                    cat = cat,
                    isEditing = isEditing,
                    passwordVisible = passwordVisible,
                    requiredLabel = requiredLabel,
                    onTogglePassword = { passwordVisible = !passwordVisible },
                    update = update
                )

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

                Spacer(modifier = Modifier.height(11.dp))

                MoreCard(
                    open = moreOpen,
                    cat = cat,
                    model = model,
                    tags = tags,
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
                    cat?.let { "保存后会归到「${it.short}」" } ?: "保存后不归入任何分类"
                } else {
                    "还需填写：${requiredLabel.orEmpty()}"
                },
                ready = canSave,
                enabled = canSave,
                onSave = {
                    val fallbackTitle = model.username?.takeIf { it.isNotBlank() }
                        ?: model.site?.takeIf { it.isNotBlank() && cat == AccountCategory.WIFI }
                        ?: "${cat?.short ?: "账户"}账户"
                    val title = model.title?.takeIf { it.isNotBlank() } ?: fallbackTitle
                    viewModel.insertOrUpdate(
                        model.copy(title = title, category = cat?.key)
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
                val next = (tags + tag).distinct()
                update(model.copy(tags = next.joinToString(",")))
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
    titleVisible: Boolean,
    accent: Color,
    categoryLabel: String,
    allowPick: Boolean,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onDelete: (() -> Unit)? = null,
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
                    .clickable(enabled = allowPick) { onMenuOpenChange(true) }
                    .padding(horizontal = 10.dp),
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
                    text = if (allowPick) "归入 $categoryLabel" else categoryLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    maxLines = 1
                )
                if (allowPick) {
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
                    .testTag("linkageDelete"),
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

/* ───────────── 登录信息 ───────────── */

@Composable
private fun LoginCard(
    model: AccountModel,
    cat: AccountCategory?,
    isEditing: Boolean,
    passwordVisible: Boolean,
    requiredLabel: String?,
    onTogglePassword: () -> Unit,
    update: (AccountModel) -> Unit
) {
    val secretLabel = when (cat) {
        AccountCategory.WIFI -> "管理员密码"
        AccountCategory.API -> "密钥"
        else -> "密码"
    }
    val secretPlaceholder = when (cat) {
        AccountCategory.API -> "粘贴密钥"
        else -> "设置一个密码"
    }
    val usernameRequired = requiredLabel == "账号"

    FormCard(title = "登录信息") {
        FieldRow(
            label = "账户名称",
            optional = true,
            value = model.title,
            placeholder = "不填则沿用登录名",
            testTag = "linkageName",
            onValueChange = { update(model.copy(title = it)) }
        )
        Hairline()
        FieldRow(
            label = "用户名 / 邮箱 / 手机号",
            required = usernameRequired,
            value = model.username,
            placeholder = "登录时用来识别你",
            testTag = "linkageUser",
            keyboardType = KeyboardType.Email,
            onValueChange = { update(model.copy(username = it)) }
        )
        Hairline()
        PasswordRow(
            label = secretLabel,
            required = requiredLabel == "密钥",
            value = model.password,
            placeholder = secretPlaceholder,
            visible = passwordVisible,
            mono = cat == AccountCategory.API,
            onToggleVisible = onTogglePassword,
            onValueChange = { update(model.copy(password = it)) }
        )

        if (cat == AccountCategory.WIFI) {
            Hairline()
            FieldRow(
                label = "管理地址",
                required = requiredLabel == "管理地址",
                value = model.site,
                placeholder = "192.168.31.1",
                testTag = "linkageSite",
                onValueChange = { update(model.copy(site = it)) }
            )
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
                        text = "还没有可选的衍生来源。到主页的账户编辑页把「作为上游账号」打开，它才会出现在这里。",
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
    cat: AccountCategory?,
    model: AccountModel,
    tags: List<String>,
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                text = "网站 · 备注 · 标签",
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
                // WiFi 的管理地址已经在登录信息里填过了，这里不再重复
                if (cat != AccountCategory.WIFI) {
                    FieldRow(
                        label = "网站",
                        optional = true,
                        value = model.site,
                        placeholder = "example.com",
                        onValueChange = { update(model.copy(site = it)) }
                    )
                    Hairline()
                }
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
                        text = "第一个标签决定它在互联页里的分组",
                        fontSize = 10.sp,
                        color = Palette.TextTertiary
                    )
                }
            }
        }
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
    enabled: Boolean,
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
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(if (enabled) Palette.Cta else Palette.ChipFillStrong)
                .clickable(enabled = enabled, onClick = onSave)
                .testTag("linkageSave"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "保存账户",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else Palette.TextTertiary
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
            textStyle = TextStyle(
                fontSize = 15.5.sp,
                color = Palette.TextPrimary
            ),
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
    mono: Boolean,
    required: Boolean,
    onToggleVisible: () -> Unit,
    onValueChange: (String) -> Unit
) {
    val level = remember(value) { strengthOf(value) }
    // 强度条只在有输入时才占位，避免空表单上多出一条灰线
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
            if (required) {
                Text(
                    text = " *",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5484D)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "选填", fontSize = 9.5.sp, color = Palette.TextTertiary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value.orEmpty(),
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = if (mono) 13.5.sp else 15.5.sp,
                    color = Palette.TextPrimary,
                    fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                    letterSpacing = if (mono) 0.5.sp else 0.sp
                ),
                cursorBrush = SolidColor(Palette.TextPrimary),
                visualTransformation = if (visible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("linkagePassword"),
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
    androidx.compose.material3.AlertDialog(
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
            androidx.compose.material3.TextButton(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) }
            ) { Text("添加") }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/* ───────────── 规则 ───────────── */

private fun AccountModel.displayName(): String =
    title?.takeIf { it.isNotBlank() } ?: username.orEmpty().ifBlank { "未命名" }

private fun parseTags(raw: String?): List<String> =
    raw?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()

/** 每个分类只有一个必填项，编辑态没有必填（老账户可能本来就是空的） */
private fun requiredLabelOf(cat: AccountCategory?, isEditing: Boolean): String? = when {
    isEditing -> null
    cat == AccountCategory.WIFI -> "管理地址"
    cat == AccountCategory.PAY -> "账号"
    cat == AccountCategory.API -> "密钥"
    else -> null
}

private fun requiredValueOf(
    cat: AccountCategory?,
    model: AccountModel,
    isEditing: Boolean
): String? = when {
    isEditing -> null
    cat == AccountCategory.WIFI -> model.site
    cat == AccountCategory.PAY -> model.username
    cat == AccountCategory.API -> model.password
    else -> null
}

/** 密码强度：长度、数字、符号各一分，最少 1 分最多 3 分 */
private fun strengthOf(value: String?): Int {
    if (value.isNullOrEmpty()) return 0
    var score = 0
    if (value.length >= 6) score++
    if (value.length >= 10 && value.any { it.isDigit() }) score++
    if (value.length >= 10 && value.any { !it.isLetterOrDigit() }) score++
    return score.coerceIn(1, 3)
}
