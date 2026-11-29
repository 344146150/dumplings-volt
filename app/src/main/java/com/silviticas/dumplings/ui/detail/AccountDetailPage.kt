package com.silviticas.dumplings.ui.detail

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.constants.ScannerType
import com.silviticas.common.data.AccountModel
import com.silviticas.common.utils.PasswordGenerator
import com.silviticas.common.utils.TOTPHelper
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.detail.components.DeleteConfirmation
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.redux.actions.CopyToClipboard
import com.silviticas.dumplings.ui.redux.actions.GoBackAction
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.redux.states.AccountDetailState
import com.silviticas.dumplings.ui.style.GlassChip
import com.silviticas.dumplings.ui.style.GlassDisclosureChip
import com.silviticas.dumplings.ui.style.GlassIconButton
import com.silviticas.dumplings.ui.style.GlassPrimaryButton
import com.silviticas.dumplings.ui.style.softShadow
import com.silviticas.dumplings.ui.style.GlassSection
import com.silviticas.dumplings.ui.style.GlassTextField
import com.silviticas.dumplings.ui.style.providerLabel
import org.reduxkotlin.compose.rememberDispatcher
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.MalformedURLException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.silviticas.dumplings.ui.style.Palette
import com.silviticas.dumplings.ui.style.Shapes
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
    onDismiss: (() -> Unit)? = null,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val dispatchAction = rememberDispatcher()
    val generatedQrCodeBitmap = remember { mutableStateOf<Bitmap?>(null) }
    val showDialog = remember { mutableStateOf(false) }
    val showDeleteDialog = remember { mutableStateOf(false) }

    val accountModel = viewModel.accountModel.collectAsState().value
    val linkedAccounts = viewModel.linkedAccounts.collectAsState().value

    LaunchedEffect(key1 = id, key2 = provider) {
        viewModel.loadAccount(id, provider)
    }

    // compact 只用于「互联」里新建账户：新建 + 指定了平台。
    // 已经存在的账户（id 非空）始终走完整编辑页，否则标签、备注等信息没法维护。
    val compact = provider != null && id == null

    LaunchedEffect(accountModel.id) {
        viewModel.loadLinkedAccounts(accountModel.id)
    }

    val goBack: () -> Unit = {
        if (onDismiss != null) {
            onDismiss()
        } else {
            dispatchAction(GoBackAction)
        }
    }

    val launcher = rememberLauncherForActivityResult(QRScanner()) {
        when (it.type) {
            ScannerType.Password -> {
                viewModel.setAccountModel(accountModel.copy(password = it.scannedText))
            }
            ScannerType.Secret -> {
                it.scannedText ?: return@rememberLauncherForActivityResult
                var totp: TOTPHelper? = null
                try {
                    totp = TOTPHelper(it.scannedText)
                } catch (e: MalformedURLException) {
                    dispatchAction(ToastAction(R.string.invalid_secret_key))
                    return@rememberLauncherForActivityResult
                }
                var newAccountModel = accountModel.copy(secret = totp.secret)

                if (newAccountModel.title.isNullOrEmpty()) {
                    newAccountModel = newAccountModel.copy(title = totp.label)
                }

                if (newAccountModel.username.isNullOrEmpty()) {
                    newAccountModel = newAccountModel.copy(username = totp.issuer)
                }
                viewModel.setAccountModel(newAccountModel)
            }
        }
    }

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
                onDeleteAccount = { showDeleteDialog.value = true },
                generateQrCodeClicked = {
                    showDialog.value = true
                    generatedQrCodeBitmap.value = viewModel.generateQrCode(accountModel)
                }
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
                    linkedAccounts = linkedAccounts,
                    compact = compact,
                    // 从「互联」进来的编辑页不再提供链接入口（链接由互联页统一管理）
                    showLinkSection = provider == null,
                    updateAccountModel = { newAccountModel ->
                        viewModel.setAccountModel(newAccountModel)
                    },
                    copyToClipboardClicked = { value ->
                        dispatchAction(CopyToClipboard(value))
                    },
                    scanClicked = { launcher.launch(it) },
                    // 点一条关联账户 = 把当前账户归到它所在的分组，不跳转到对方详情页
                    onBindLinked = { linked ->
                        val target = linked.provider
                        if (!target.isNullOrBlank()) {
                            viewModel.setAccountModel(accountModel.copy(provider = target))
                            // 已落库的账户同时写库；未保存的新账户只改本地，保存时一起落库
                            viewModel.setProvider(accountModel.id, target)
                        }
                    },
                    onUnbind = {
                        viewModel.setAccountModel(accountModel.copy(provider = null))
                        viewModel.setProvider(accountModel.id, null)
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

        if (showDialog.value) {
            QrCodeDialog(
                imageBitmap = generatedQrCodeBitmap.value?.asImageBitmap(),
                onDismiss = { showDialog.value = false }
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
    onDeleteAccount: () -> Unit,
    generateQrCodeClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(
            icon = Icons.Rounded.ArrowBackIosNew,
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
            if (!compact) {
                Spacer(modifier = Modifier.width(10.dp))
                GlassIconButton(
                    icon = Icons.Rounded.QrCode2,
                    contentDescription = "导出为二维码",
                    modifier = Modifier.testTag("action_export_qr"),
                    onClick = generateQrCodeClicked
                )
            }
        }

        // 「生成密码」Tab 已下线，密码配置入口一并停用（页面代码仍保留）
        // Spacer(modifier = Modifier.width(10.dp))
        // GlassIconButton(
        //     icon = Icons.Rounded.Password,
        //     contentDescription = "打开密码配置",
        //     modifier = Modifier.testTag("action_configure_password"),
        //     onClick = { dispatchAction(NavigationAction(PasswordGeneratorState(showDock = false))) }
        // )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountDetailGlassContent(
    accountModel: AccountModel,
    linkedAccounts: List<AccountModel>,
    compact: Boolean,
    showLinkSection: Boolean,
    updateAccountModel: (AccountModel) -> Unit,
    copyToClipboardClicked: (String) -> Unit,
    scanClicked: (Int) -> Unit,
    onBindLinked: (AccountModel) -> Unit,
    onUnbind: () -> Unit,
    onSaveClicked: () -> Unit
) {
    val userSettings = LocalUserSettings.current
    val passwordConfig = userSettings.passwordConfig
    // 自建站点的名字存在设置里，不是字符串资源，链接列表与标题都要用它解析
    val sites = userSettings.customSites

    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val visualTransformation =
        if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    var linkExpanded by rememberSaveable { mutableStateOf(false) }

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
            // compact：只有账号与密码。字段名本身就是标题，所以不再叠一层分组标题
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
                        SmallIconAction(
                            icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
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

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassChip(
                    text = stringResource(id = R.string.detail_generate_password),
                    icon = Icons.Rounded.Refresh,
                    onClick = {
                        updateAccountModel(
                            accountModel.copy(
                                password = PasswordGenerator(passwordConfig).generatePassword()
                            )
                        )
                    }
                )
                GlassChip(
                    text = stringResource(id = R.string.detail_scan_fill),
                    icon = Icons.Rounded.Password,
                    onClick = { scanClicked(ScannerType.Password) }
                )
            }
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
                                icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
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

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassChip(
                        text = stringResource(id = R.string.detail_generate_password),
                        icon = Icons.Rounded.Refresh,
                        onClick = {
                            updateAccountModel(
                                accountModel.copy(
                                    password = PasswordGenerator(passwordConfig).generatePassword()
                                )
                            )
                        }
                    )
                    GlassChip(
                        text = stringResource(id = R.string.detail_scan_fill),
                        icon = Icons.Rounded.Password,
                        onClick = { scanClicked(ScannerType.Password) }
                    )
                }

                GlassTextField(
                    label = stringResource(id = R.string.secret_key),
                    value = accountModel.secret,
                    onValueChange = {
                        updateAccountModel(accountModel.copy(secret = it))
                    },
                    testTag = "secretKey",
                    trailing = {
                        SmallIconAction(
                            icon = Icons.Rounded.QrCode2,
                            contentDescription = stringResource(id = R.string.scan_password),
                            onClick = { scanClicked(ScannerType.Secret) }
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 链接：只在主页进入的完整编辑页出现；从「互联」进入的编辑页不提供
            if (showLinkSection) {
                Spacer(modifier = Modifier.height(22.dp))

                GlassSection(title = stringResource(id = R.string.detail_section_links)) {
                    val unbound = accountModel.provider.isNullOrBlank()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassDisclosureChip(
                            text = if (unbound) {
                                stringResource(id = R.string.detail_link_unlinked)
                            } else {
                                stringResource(id = R.string.detail_link_bound, platformName)
                            },
                            expanded = linkExpanded,
                            icon = Icons.Rounded.Link,
                            onClick = { linkExpanded = !linkExpanded }
                        )
                        // 已绑定就给一条撤销路径：不然只有删站点才能解绑
                        if (!unbound) {
                            GlassChip(
                                text = stringResource(id = R.string.detail_link_unbind),
                                icon = Icons.Rounded.Close,
                                onClick = onUnbind
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = linkExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        if (linkedAccounts.isEmpty()) {
                            Text(
                                text = stringResource(id = R.string.detail_link_empty_all),
                                style = Type.FieldLabel
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.detail_link_tap_to_bind),
                                    style = Type.FieldLabel
                                )
                                linkedAccounts.forEach { linked ->
                                    // 只列名称与账号，密码这类敏感字段不在这里出现；
                                    // 平台名做行尾灰字，避免跨平台重名时分不清
                                    LinkAccountRow(
                                        title = linked.title?.takeIf { it.isNotBlank() }
                                            ?: linked.username.orEmpty(),
                                        username = linked.username.orEmpty(),
                                        platform = providerLabel(linked.provider, sites),
                                        onClick = { onBindLinked(linked) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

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

                // 附注（notes）已按需求去掉输入入口；字段保留，旧数据不丢也不影响备份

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
private fun CopyTrailing(value: String?, onClick: (String) -> Unit) {
    if (value.isNullOrBlank()) {
        return
    }
    SmallIconAction(
        icon = Icons.Rounded.ContentCopy,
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

@Composable
private fun QrCodeDialog(imageBitmap: ImageBitmap?, onDismiss: () -> Unit) {
    var download by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, Shapes.PanelCorner)
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "二维码",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Palette.TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = null,
                        modifier = Modifier.size(180.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassChip(
                        text = "下载二维码",
                        modifier = Modifier.weight(1f),
                        onClick = { download = true }
                    )
                    GlassChip(
                        text = stringResource(id = R.string.cancel),
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss
                    )
                }
            }
        }

        if (download && imageBitmap != null) {
            LaunchedEffect(imageBitmap) {
                saveQRCodeImage(context = context, imageBitmap = imageBitmap, displayName = "QRCode")
                download = false
            }
        }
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

/**
 * 「链接」里的一行关联账户。
 *
 * 只显示名称与账号两个字段——这一栏的作用是"认出这是哪个账户"，不是查看凭据，
 * 所以密码、TOTP 密钥都不出现。平台名降级成行尾灰字：跨平台混排时，
 * 两个都叫"工作号"的账户去掉平台名就分不清了。
 */
@Composable
private fun LinkAccountRow(
    title: String,
    username: String,
    platform: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Shapes.ListItem)
            .background(Palette.FieldFill)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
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
