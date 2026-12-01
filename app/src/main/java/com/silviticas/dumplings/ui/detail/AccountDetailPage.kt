package com.silviticas.dumplings.ui.detail

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.common.data.AccountModel
import com.silviticas.common.utils.PasswordGenerator
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.detail.components.DeleteConfirmation
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.commonComponents.copyToClipboard
import com.silviticas.dumplings.ui.commonComponents.showToast
import com.silviticas.dumplings.ui.style.GlassChip
import com.silviticas.dumplings.ui.style.GlassDisclosureChip
import com.silviticas.dumplings.ui.style.GlassIconButton
import com.silviticas.dumplings.ui.style.GlassPrimaryButton
import com.silviticas.dumplings.ui.style.softShadow
import com.silviticas.dumplings.ui.style.GlassSection
import com.silviticas.dumplings.ui.style.GlassTextField
import com.silviticas.dumplings.ui.style.providerLabel
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.MalformedURLException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.silviticas.dumplings.ui.style.SimpleSwitch
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.Type

/*
* @author Yogesh Paliyal
* yogeshpaliyal.foss@gmail.com
* https://techpaliyal.com
* created on 31-01-2021 10:38
*/

/**
 * 账户新建 / 编辑页的卡片圆角。
 *
 * 28dp 与「互联」右栏卡片同值：两处都是"从页面底色上浮起来的一块白"，
 * 圆角一致才不会在切页时觉得是两套设计。
 */
private val DetailCardShape = RoundedCornerShape(28.dp)

/**
 * 账户新建 / 编辑页。
 *
 * 两种形态：
 * - 完整形态（provider 为 null）：账户 / 密码与密钥 / 链接到互联账户 / 更多
 * - compact 形态（provider 非空，从「互联」进入）：只有账号与密码，且不提供链接入口
 */
@Composable
fun AccountDetailPage(
    id: Long?,
    provider: String? = null,
    onBack: () -> Unit,
    onOpenChild: (Long?) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val showDeleteDialog = remember { mutableStateOf(false) }

    val accountModel = viewModel.accountModel.collectAsState().value
    val anchorAccounts = viewModel.anchorAccounts.collectAsState().value
    val childAccounts = viewModel.childAccounts.collectAsState().value

    LaunchedEffect(key1 = id, key2 = provider) {
        viewModel.loadAccount(id, provider)
    }

    // 候选池只随账户 id 变化重载：自己刚打开的开关不影响"我能选谁"，改的是"谁能选我"
    LaunchedEffect(accountModel.id) {
        viewModel.loadAnchorAccounts(accountModel.id)
        // 排他归属：子账户不进全局列表，父账户详情页是它唯一的查看/编辑/解绑入口
        viewModel.loadChildren(accountModel.id)
    }

    // compact 只用于「互联」里新建账户：新建 + 指定了平台。
    // 已经存在的账户（id 非空）始终走完整编辑页，否则标签、备注等信息没法维护。
    val compact = provider != null && id == null

    val goBack: () -> Unit = onBack

    // 进场：整张卡片从下方 20dp 推到位置并淡入，和互联页卡片的"切入"是同一套语言
    var cardEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardEntered = true }
    val cardAlpha by animateFloatAsState(
        targetValue = if (cardEntered) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "detailCardAlpha"
    )
    val cardOffset by animateDpAsState(
        targetValue = if (cardEntered) 0.dp else 20.dp,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "detailCardOffset"
    )

    // 页底统一成主页的 #F7F7F7，内容是一张铺满的白卡。
    // 原来这里是 GlassBackdrop 光斑 + 半透明奶白面板，和主页并排切页能明显看出两套色调。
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
        ) {
            AccountDetailTopBar(
                isEditing = accountModel.id != null,
                compact = compact,
                backPressed = goBack,
                onDeleteAccount = { showDeleteDialog.value = true }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                    .imePadding()
                    .offset(y = cardOffset)
                    .alpha(cardAlpha)
                    .softShadow(
                        shape = DetailCardShape,
                        blur = 20.dp,
                        spread = 0.dp,
                        offsetY = 6.dp,
                        color = Color(0x14000000)
                    )
                    .clip(DetailCardShape)
                    .background(Palette.CardContainer)
            ) {
                AccountDetailGlassContent(
                    accountModel = accountModel,
                    anchorAccounts = anchorAccounts,
                    childAccounts = childAccounts,
                    compact = compact,
                    updateAccountModel = { newAccountModel ->
                        viewModel.setAccountModel(newAccountModel)
                    },
                    copyToClipboardClicked = { value ->
                        context.copyToClipboard(value)
                        context.showToast(R.string.copied_to_clipboard)
                    },
                    onOpenChild = { childId ->
                        onOpenChild(childId)
                    },
                    onUnbindChild = { child ->
                        viewModel.unbindChild(child)
                    },
                    onSaveClicked = {
                        // compact 模式不填名称时用账号兜底，保证互联页卡片有标题可显示
                        val model = if (compact && accountModel.title.isNullOrBlank()) {
                            accountModel.copy(title = accountModel.username)
                        } else {
                            accountModel
                        }
                        viewModel.insertOrUpdate(model, goBack)
                    }
                )
            }
        }

    }

    // 自动归类提示：淡入 → 停 1.1s → 淡出，总计 1.5s
    val privacyMarked by viewModel.privacyJustMarked.collectAsState()
    LaunchedEffect(privacyMarked) {
        if (privacyMarked) {
            kotlinx.coroutines.delay(1500)
            viewModel.consumePrivacyMarked()
        }
    }
    androidx.compose.animation.AnimatedVisibility(
        visible = privacyMarked,
        enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(200)),
        exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "已为您自动添加到隐私",
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xE617191F))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
    }

    DeleteConfirmation(
        showDeleteDialog.value,
        updateDialogVisibility = {
            showDeleteDialog.value = it
        },
        onDelete = {
            viewModel.deleteAccount(accountModel, goBack)
        }
    )
}

@Composable
private fun AccountDetailTopBar(
    isEditing: Boolean,
    compact: Boolean,
    backPressed: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(
            icon = DumplingsIcons.ArrowBackIosNew,
            contentDescription = "返回",
            onClick = backPressed
        )

        Spacer(modifier = Modifier.weight(1f))

        if (isEditing) {
            GlassIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = "删除",
                modifier = Modifier.testTag("action_delete"),
                onClick = onDeleteAccount
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountDetailGlassContent(
    accountModel: AccountModel,
    anchorAccounts: List<AccountModel>,
    childAccounts: List<AccountModel>,
    compact: Boolean,
    updateAccountModel: (AccountModel) -> Unit,
    copyToClipboardClicked: (String) -> Unit,
    onOpenChild: (Long) -> Unit,
    onUnbindChild: (AccountModel) -> Unit,
    onSaveClicked: () -> Unit
) {
    val userSettings = LocalUserSettings.current
    val passwordConfig = userSettings.passwordConfig
    // 自建站点的名字存在设置里，不是字符串资源，链接列表与标题都要用它解析
    val sites = userSettings.customSites

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    val tagList = remember(accountModel.tags) {
        accountModel.tags
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()
    }

    // 自建站点的名字存在设置里，不是字符串资源，得一起传进去
    val platformName = providerLabel(accountModel.provider, sites)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 10.dp)
    ) {
        Text(
            text = if (compact) {
                stringResource(id = R.string.detail_compact_title, platformName)
            } else {
                stringResource(
                    id = if (accountModel.id == null) R.string.create_account else R.string.edit_account
                )
            },
            style = Type.PanelTitle
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (compact) {
                stringResource(id = R.string.detail_compact_subtitle, platformName)
            } else {
                stringResource(id = R.string.detail_panel_subtitle)
            },
            style = Type.PanelSubtitle
        )

        Spacer(modifier = Modifier.height(26.dp))

        if (compact) {
            // compact：昵称 + 账号 + 密码。昵称是给人看的，账号是给登录用的，两者不再挤在一个字段里
            GlassTextField(
                label = stringResource(id = R.string.detail_compact_nickname),
                value = accountModel.title,
                onValueChange = {
                    updateAccountModel(accountModel.copy(title = it))
                },
                testTag = "compactNickname"
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassTextField(
                label = stringResource(id = R.string.detail_compact_account),
                value = accountModel.username,
                onValueChange = {
                    updateAccountModel(accountModel.copy(username = it))
                },
                testTag = "username",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                trailing = {
                    CopyTrailing(
                        value = accountModel.username,
                        onClick = copyToClipboardClicked
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassTextField(
                label = stringResource(id = R.string.password),
                value = accountModel.password,
                onValueChange = {
                    updateAccountModel(accountModel.copy(password = it))
                },
                testTag = "password",
                singleLine = true,
                visualTransformation = visualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                // 「生成」始终可用；有内容时再并列一个眼睛
                        SmallIconAction(
                            icon = DumplingsIcons.Password,
                            contentDescription = stringResource(id = R.string.detail_generate_password),
                            onClick = {
                                updateAccountModel(
                                    accountModel.copy(
                                        password = PasswordGenerator(passwordConfig).generatePassword()
                                    )
                                )
                            }
                        )
                        if (!accountModel.password.isNullOrEmpty()) {
                            SmallIconAction(
                                icon = if (passwordVisible) DumplingsIcons.VisibilityOff else DumplingsIcons.Visibility,
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                onClick = { passwordVisible = !passwordVisible }
                            )
                        }
                        CopyTrailing(
                            value = accountModel.password,
                            onClick = copyToClipboardClicked
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

        } else {
            GlassSection(title = stringResource(id = R.string.detail_section_account)) {
                GlassTextField(
                    label = stringResource(id = R.string.account_name),
                    value = accountModel.title,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(title = it))
                    },
                    testTag = "accountName"
                )

                GlassTextField(
                    label = stringResource(id = R.string.username_email_phone),
                    value = accountModel.username,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(username = it))
                    },
                    testTag = "username",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    trailing = {
                        CopyTrailing(value = accountModel.username, onClick = copyToClipboardClicked)
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            GlassSection(title = stringResource(id = R.string.detail_section_credentials)) {
                GlassTextField(
                    label = stringResource(id = R.string.password),
                    value = accountModel.password,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(password = it))
                    },
                    testTag = "password",
                    singleLine = true,
                    visualTransformation = visualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SmallIconAction(
                                icon = if (passwordVisible) DumplingsIcons.VisibilityOff else DumplingsIcons.Visibility,
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                onClick = { passwordVisible = !passwordVisible }
                            )
                            CopyTrailing(
                                value = accountModel.password,
                                onClick = copyToClipboardClicked
                            )
                        }
                    }
                )


            }

            Spacer(modifier = Modifier.height(22.dp))

            // 账户父子层级绑定（排他归属），区块完全由账户状态决定，与入口无关：
            // - 独立账户 →「绑定账号」开关（操作A：标记为父账户）和「衍生账号」下拉（操作B：绑定上游）都显示
            // - 父账户 → 只有「绑定账号」开关（可撤销）+「子账户」列表；父账户不允许被设置为其他账户的子账户
            // - 子账户 → 只有「衍生账号」下拉（换绑/解绑）；子账户不能标记为父账户（禁止循环嵌套）
            // 隐私账户（银行卡）不参与绑定关系，整个区块不出现。
            if (!accountModel.isPrivate) {
                val isChildAccount = accountModel.parentId != null

                if (!isChildAccount) {
                    GlassSection(title = stringResource(id = R.string.detail_section_parent)) {
                        AnchorSwitchRow(
                            isAnchor = accountModel.isAnchor,
                            onToggle = { on ->
                                // 标记为父账户时清掉历史挂靠（脏数据兜底），保证父账户不会同时是子账户
                                updateAccountModel(accountModel.copy(isAnchor = on, parentId = null))
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }

                // 历史脏数据可能"既是父又是子"，此时也放行下拉，让人能换绑/解绑
                if (!accountModel.isAnchor || isChildAccount) {
                    GlassSection(title = stringResource(id = R.string.detail_derived_section)) {
                        // 排除自己；编辑已有账户时再排除"已经把我当上游"的账户——那种互绑会立刻形成环。
                        // 新建账户（id 为 null）没有"把我当上游"一说，直接放行全部候选
                        val selfId = accountModel.id
                        val candidates = anchorAccounts.filter {
                            it.id != selfId && (selfId == null || it.parentId != selfId)
                        }
                        UpstreamPicker(
                            candidates = candidates,
                            currentParentId = accountModel.parentId,
                            onPick = { parentId ->
                                // 绑定父账户即成为子账户，自动撤销父身份（排他归属）
                                updateAccountModel(accountModel.copy(parentId = parentId, isAnchor = false))
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }

                // 父账户详情页专属：子账户列表。子账户已从全部全局列表移除，
                // 这里是唯一的查看/编辑/解绑入口（操作C：解绑后恢复为独立账户）。
                // 条件带上 childAccounts.isNotEmpty()：历史数据里可能存在
                // "撤销了绑定身份、名下却还挂着子账户"的情况，列表得留着让人解绑，
                // 否则那些子账户会被全局列表隐藏又没有入口，等于消失
                if (accountModel.id != null && (accountModel.isAnchor || childAccounts.isNotEmpty())) {
                    GlassSection(title = stringResource(id = R.string.detail_children_section)) {
                        if (childAccounts.isEmpty()) {
                            Text(
                                text = stringResource(id = R.string.detail_children_empty),
                                style = Type.FieldLabel
                            )
                        } else {
                            Text(
                                text = stringResource(id = R.string.detail_children_hint),
                                style = Type.FieldLabel
                            )
                            childAccounts.forEach { child ->
                                ChildAccountRow(
                                    account = child,
                                    unbindLabel = stringResource(id = R.string.detail_child_unbind),
                                    onClick = { child.id?.let(onOpenChild) },
                                    onUnbind = { onUnbindChild(child) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }
            }

            GlassSection(title = stringResource(id = R.string.detail_section_more)) {
                GlassTextField(
                    label = stringResource(id = R.string.website_url_optional),
                    value = accountModel.site,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(site = it))
                    },
                    hint = "https://",
                    testTag = "website",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    trailing = {
                        CopyTrailing(value = accountModel.site, onClick = copyToClipboardClicked)
                    }
                )

                GlassTextField(
                    label = stringResource(id = R.string.notes_optional),
                    value = accountModel.notes,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(notes = it))
                    },
                    testTag = "notes"
                )

                Text(
                    text = stringResource(id = R.string.detail_notes_hint),
                    style = Type.FieldLabel
                )

                // 原「标签」分组的自由标签挪到这里，主页按 tag 筛选仍可用
                GlassTextField(
                    label = stringResource(id = R.string.tags_comma_separated_optional),
                    value = accountModel.tags,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(tags = it))
                    },
                    testTag = "tags"
                )

                if (tagList.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tagList.forEach { tag ->
                            GlassChip(
                                text = tag,
                                icon = Icons.Rounded.Close,
                                onClick = {
                                    val remaining = tagList - tag
                                    updateAccountModel(
                                        accountModel.copy(
                                            tags = remaining.joinToString(",").ifEmpty { null }
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        GlassPrimaryButton(
            text = stringResource(id = R.string.detail_save_account),
            modifier = Modifier.testTag("save"),
            onClick = onSaveClicked
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun AnchorSwitchRow(
    isAnchor: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.detail_is_anchor),
                fontSize = 15.sp,
                color = Palette.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = R.string.detail_is_anchor_desc),
                fontSize = 12.sp,
                color = Palette.TextSecondary
            )
        }
        SimpleSwitch(checked = isAnchor, onCheckedChange = onToggle)
    }
}

/**
 * 父账户详情页里的子账户行：整行点击进子账户编辑页，右侧「解绑」把它恢复成独立账户。
 * 样式与上游候选行同一套灰底小卡，不给密码与密钥。
 */
@Composable
private fun ChildAccountRow(
    account: AccountModel,
    unbindLabel: String,
    onClick: () -> Unit,
    onUnbind: () -> Unit
) {
    val title = account.title?.takeIf { it.isNotBlank() } ?: account.username.orEmpty()
    val secondary = account.username?.takeIf { it.isNotBlank() && it != title }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.FieldFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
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
        }
        Spacer(modifier = Modifier.width(10.dp))
        GlassChip(
            text = unbindLabel,
            icon = Icons.Rounded.Close,
            onClick = onUnbind
        )
    }
}

@Composable
private fun UpstreamPicker(
    candidates: List<AccountModel>,
    currentParentId: Long?,
    onPick: (Long?) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val sites = LocalUserSettings.current.customSites
    val current = candidates.firstOrNull { it.id == currentParentId }
    // 上游后来把开关关掉了，就不再出现在候选里；这里仍然显示并允许解除，
    // 否则会变成"界面上没有上游、库里却还挂着 parent_id"的状态
    val orphaned = currentParentId != null && current == null

    Spacer(modifier = Modifier.height(18.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassDisclosureChip(
            text = when {
                current != null -> stringResource(
                    id = R.string.detail_parent_bound,
                    current.title?.takeIf { it.isNotBlank() } ?: current.username.orEmpty()
                )
                orphaned -> stringResource(id = R.string.detail_parent_orphaned)
                else -> stringResource(id = R.string.detail_parent_unset)
            },
            expanded = expanded,
            icon = DumplingsIcons.Link,
            onClick = { expanded = !expanded }
        )
        if (currentParentId != null) {
            GlassChip(
                text = stringResource(id = R.string.detail_link_unbind),
                icon = Icons.Rounded.Close,
                onClick = { onPick(null) }
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = stringResource(id = R.string.detail_derived_hint),
        fontSize = 12.sp,
        color = Palette.TextSecondary
    )

    AnimatedVisibility(
        visible = expanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (candidates.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.detail_derived_empty),
                    style = Type.FieldLabel
                )
            } else {
                Text(
                    text = stringResource(id = R.string.detail_parent_tap),
                    style = Type.FieldLabel
                )
                candidates.forEach { candidate ->
                    UpstreamCandidateRow(
                        title = candidate.title?.takeIf { it.isNotBlank() }
                            ?: candidate.username.orEmpty(),
                        username = candidate.username.orEmpty(),
                        platform = providerLabel(candidate.provider, sites),
                        onClick = {
                            onPick(candidate.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/** 候选行：只给"认出这是哪个账户"的最小信息，不给密码与密钥 */
@Composable
private fun UpstreamCandidateRow(
    title: String,
    username: String,
    platform: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.FieldFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = Palette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (username.isNotBlank() && username != title) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = username,
                    fontSize = 12.sp,
                    color = Palette.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (platform.isNotBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = platform,
                fontSize = 10.5.sp,
                color = Palette.TextTertiary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CopyTrailing(value: String?, onClick: (String) -> Unit) {
    if (value.isNullOrBlank()) {
        return
    }
    SmallIconAction(
        icon = DumplingsIcons.ContentCopy,
        contentDescription = "复制到剪贴板",
        onClick = { onClick(value) }
    )
}

@Composable
private fun SmallIconAction(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(start = 6.dp)
            .size(28.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(17.dp),
            tint = Palette.TextSecondary
        )
    }
}

private fun saveQRCodeImage(context: Context, imageBitmap: ImageBitmap, displayName: String) {
    val currentTimeMillis = System.currentTimeMillis()
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date(currentTimeMillis))

    val fileName = "$displayName-$timeStamp.png"
    val resolver = context.contentResolver

    val bitmap: Bitmap = imageBitmap.asAndroidBitmap()

    val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
    val image = File(imagesDir, fileName)

    try {
        val fos: OutputStream = FileOutputStream(image)
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        fos.flush()
        fos.close()
        MediaStore.Images.Media.insertImage(resolver, image.absolutePath, fileName, null)
        Toast.makeText(context, "QR code saved to gallery", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "下载二维码时出错", Toast.LENGTH_SHORT).show()
    }
}
