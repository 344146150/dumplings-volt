package com.silviticas.dumplings.ui.auth

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.silviticas.dumplings.ui.style.DumplingsIcons
import com.silviticas.common.utils.setDumplingsPassword
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.auth.components.BiometricPrompt
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.style.GlassBackdrop
import com.silviticas.dumplings.ui.style.GlassTextField
import com.silviticas.dumplings.ui.style.PIN_LENGTH
import com.silviticas.dumplings.ui.style.PinDots
import com.silviticas.dumplings.ui.style.PinKeypad
import com.silviticas.dumplings.ui.style.Palette

/** 合法锁密码：固定 6 位数字 */
private val PIN_PATTERN = Regex("^\\d{$PIN_LENGTH}$")

/** 指纹连续失败到这个次数就让位给数字密码 */
private const val BIOMETRIC_FAIL_LIMIT = 5

/**
 * 应用锁界面的三种形态（原 AuthState 去 ScreenState 化）。
 * 各形态对应一条独立路由，由 NavHost 按 route 传入。
 */
enum class AuthMode(@StringRes val title: Int, @StringRes val description: Int?) {
    Login(R.string.login_to_enter_keypass, null),
    CreatePassword(R.string.create_password, R.string.create_password_description),
    ConfirmPassword(R.string.confirm_password, R.string.confirm_password_description)
}

/**
 * 应用锁界面。
 *
 * 三种形态共用一套数字键盘：
 * - 新建：输两遍 6 位数字
 * - 登录：输 6 位数字，或直接用指纹
 * - 旧版密码迁移：先用原密码登录一次，随后强制设置 6 位数字
 */
@Composable
fun AuthScreen(
    authMode: AuthMode,
    confirmPin: String?,
    onLoginSuccess: () -> Unit,
    onBiometricSuccess: () -> Unit,
    onGoToCreate: () -> Unit,
    onGoToLogin: () -> Unit,
    onGoToConfirm: (String) -> Unit
) {
    val userSettings = LocalUserSettings.current
    val context = LocalContext.current

    val storedPassword = userSettings.keyPassPassword
    // 旧版本允许任意长度字符串，这类密码没法在数字键盘上敲，只能走一次迁移
    val isLegacyPassword = !storedPassword.isNullOrBlank() && !PIN_PATTERN.matches(storedPassword)
    val isMigrating = isLegacyPassword && authMode == AuthMode.CreatePassword

    var pin by rememberSaveable { mutableStateOf("") }
    var legacyInput by rememberSaveable { mutableStateOf("") }
    var errorRes by rememberSaveable { mutableStateOf<Int?>(null) }
    var shakeTrigger by rememberSaveable { mutableIntStateOf(0) }
    var biometricFailCount by rememberSaveable { mutableIntStateOf(0) }
    var showBiometric by rememberSaveable { mutableStateOf(false) }
    // 用户主动点了「取消」之后就不再自动弹，直到他再点一次指纹按钮
    var biometricSuppressed by rememberSaveable { mutableStateOf(false) }
    // 首次判定完成前先不画键盘，避免"登录"闪一下又被换成"创建密码"
    var decidable by remember { mutableStateOf(false) }

    BackHandler(authMode == AuthMode.ConfirmPassword) {
        onGoToCreate()
    }

    /**
     * 首次判定：进到这一屏时确定是"设密码"还是"解锁"，只做一次。
     *
     * 不能用 LaunchedEffect(storedPassword) 来判：刚建完密码时它从 null 变成值，
     * 那个回调会把已经进主页的人再踢回登录页，而且用户敲到一半的密码会被清掉。
     * 所以这里只看"当前落在哪个状态"和"到底有没有密码"这两件事对不对得上。
     */
    LaunchedEffect(Unit) {
        when {
            // 没有密码（含空串），却落在解锁态 → 切到设置密码
            storedPassword.isNullOrBlank() && authMode == AuthMode.Login ->
                onGoToCreate()

            // 已经有密码，却落在设置态（旧密码迁移路径除外） → 切回解锁
            !storedPassword.isNullOrBlank() &&
                authMode == AuthMode.CreatePassword &&
                !isMigrating ->
                onGoToLogin()
        }
        decidable = true
    }

    // 开启指纹后，登录态一进来就弹，不用用户自己点
    LaunchedEffect(authMode, isLegacyPassword, storedPassword) {
        if (authMode == AuthMode.Login &&
            !isLegacyPassword &&
            userSettings.isBiometricEnable &&
            !biometricSuppressed &&
            biometricFailCount < BIOMETRIC_FAIL_LIMIT
        ) {
            showBiometric = true
        }
    }

    // 系统把弹窗撤销后（切后台、锁屏、来电），人回到前台时补弹一次。
    // 只由 ON_RESUME 触发，同一段前台的重复取消不会造成连环弹窗。
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (authMode == AuthMode.Login &&
            !isLegacyPassword &&
            userSettings.isBiometricEnable &&
            !biometricSuppressed &&
            pin.isEmpty() &&
            biometricFailCount < BIOMETRIC_FAIL_LIMIT
        ) {
            showBiometric = true
        }
    }

    // 输满 6 位自动提交
    LaunchedEffect(pin) {
        if (pin.length != PIN_LENGTH) return@LaunchedEffect

        when (authMode) {
            AuthMode.Login -> {
                if (pin == storedPassword) {
                    onLoginSuccess()
                } else {
                    errorRes = R.string.incorrect_password
                    shakeTrigger += 1
                    pin = ""
                }
            }

            AuthMode.CreatePassword -> {
                errorRes = null
                onGoToConfirm(pin)
            }

            AuthMode.ConfirmPassword -> {
                if (pin == confirmPin) {
                    context.setDumplingsPassword(pin)
                    onLoginSuccess()
                } else {
                    errorRes = R.string.password_no_match
                    shakeTrigger += 1
                    pin = ""
                }
            }
        }
    }

    if (!decidable) {
        // 首次判定还没落地：先只铺底，不画标题和键盘，
        // 否则会先闪一屏"登录"，用户照着敲完 6 位才发现状态被换掉了
        Box(modifier = Modifier.fillMaxSize()) {
            GlassBackdrop()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 渐变底作为唯一背景层
        GlassBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = authMode.title),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = Palette.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                val subtitle = when {
                    isMigrating -> stringResource(id = R.string.auth_migrate_hint)
                    authMode == AuthMode.Login && isLegacyPassword ->
                        stringResource(id = R.string.auth_legacy_hint)
                    authMode == AuthMode.Login -> stringResource(id = R.string.auth_pin_hint)
                    else -> authMode.description?.let { stringResource(id = it) }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        color = Palette.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(34.dp))

                if (authMode == AuthMode.Login && isLegacyPassword) {
                    // 旧密码只能用文本框，输入一次完成身份确认
                    GlassTextField(
                        label = stringResource(id = R.string.password),
                        value = legacyInput,
                        onValueChange = { legacyInput = it },
                        testTag = "legacy_password",
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    TextButton(
                        onClick = {
                            if (legacyInput == storedPassword) {
                                legacyInput = ""
                                errorRes = null
                                onGoToCreate()
                            } else {
                                errorRes = R.string.incorrect_password
                                shakeTrigger += 1
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(id = R.string.str_continue),
                            color = Palette.TextPrimary
                        )
                    }
                } else {
                    PinDots(
                        filled = pin.length,
                        shakeTrigger = shakeTrigger,
                        error = errorRes != null
                    )
                }

                val currentError = errorRes
                if (currentError != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(id = currentError),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        color = Color(0xFFC2453D),
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (!(authMode == AuthMode.Login && isLegacyPassword)) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    PinKeypad(
                        onDigit = { digit ->
                            if (pin.length < PIN_LENGTH) {
                                errorRes = null
                                pin += digit
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 指纹入口：登录态且已开启、且没到失败上限时才出现
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (authMode == AuthMode.Login &&
                    !isLegacyPassword &&
                    userSettings.isBiometricEnable &&
                    biometricFailCount < BIOMETRIC_FAIL_LIMIT
                ) {
                    TextButton(onClick = {
                        biometricSuppressed = false
                        showBiometric = true
                    }) {
                        Icon(
                            imageVector = DumplingsIcons.Fingerprint,
                            contentDescription = null,
                            tint = Palette.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.unlock_with_biometric),
                            color = Palette.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                } else if (biometricFailCount >= BIOMETRIC_FAIL_LIMIT && authMode == AuthMode.Login) {
                    Text(
                        text = stringResource(id = R.string.auth_biometric_locked),
                        color = Palette.TextTertiary,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        if (authMode == AuthMode.ConfirmPassword) {
            // 确认阶段给一个回退入口，避免输错第一遍后卡死
            TextButton(
                modifier = Modifier.align(Alignment.TopStart),
                onClick = {
                    onGoToCreate()
                }
            ) {
                Text(
                    text = stringResource(id = R.string.back),
                    color = Palette.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }

        BiometricPrompt(
            show = showBiometric,
            failLimit = BIOMETRIC_FAIL_LIMIT,
            onAuthenticated = onBiometricSuccess,
            onFailLimitReached = {
                biometricFailCount = BIOMETRIC_FAIL_LIMIT
                showBiometric = false
            },
            onCanceledByUser = {
                biometricSuppressed = true
                showBiometric = false
            },
            onDismiss = { showBiometric = false }
        )
    }
}
