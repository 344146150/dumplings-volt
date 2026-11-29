package com.silviticas.dumplings.ui.auth.components

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt as SystemBiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.actions.ToastActionStr
import com.silviticas.dumplings.ui.redux.states.HomeState
import kotlinx.coroutines.suspendCancellableCoroutine
import org.reduxkotlin.compose.rememberTypedDispatcher
import kotlin.coroutines.resume

/**
 * 系统指纹弹窗。
 *
 * 外观由系统决定，改不了；这里只控制四件事：什么时候弹、失败怎么计数、
 * 满 [failLimit] 次后主动撤下、以及**哪些系统回调不该弹提示**。
 *
 * @param onFailLimitReached 连续不匹配达到上限时回调，调用方据此降到数字密码
 * @param onCanceledByUser 用户主动点「取消」时回调，调用方据此不再自动重弹
 */
@Composable
fun BiometricPrompt(
    show: Boolean,
    onDismiss: () -> Unit,
    failLimit: Int = 5,
    onFailLimitReached: () -> Unit = {},
    onCanceledByUser: () -> Unit = {}
) {
    if (!show) {
        return
    }

    val context = LocalContext.current
    val dispatch = rememberTypedDispatcher<Action>()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val promptHolder = remember { mutableStateOf<SystemBiometricPrompt?>(null) }
    val failedCount = remember { mutableIntStateOf(0) }
    val cancelledByUs = remember { mutableStateOf(false) }

    // 弹窗还在系统层活着时组件被移除，必须手动 cancel，否则会一直挂在屏幕上。
    // 先置标记再撤下，否则 cancel 回调会被当成"验证出错"弹一条 toast。
    DisposableEffect(Unit) {
        onDispose {
            cancelledByUs.value = true
            promptHolder.value?.cancelAuthentication()
        }
    }

    LaunchedEffect(show, lifecycle) {
        val fragmentActivity = context as? FragmentActivity ?: return@LaunchedEffect
        val executor = ContextCompat.getMainExecutor(fragmentActivity)

        // 后台状态下直接 authenticate()，系统会立刻回调「已取消」，
        // 用户再切回前台就只看到一条莫名其妙的错误提示。等真正回到前台再弹。
        lifecycle.awaitResumed()

        val prompt = SystemBiometricPrompt(
            fragmentActivity,
            executor,
            object : SystemBiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    super.onAuthenticationError(errorCode, errString)
                    if (cancelledByUs.value) {
                        onDismiss()
                        return
                    }

                    when (errorCode) {
                        // 用户自己关掉、点「取消」：正常操作，不该弹错误提示
                        SystemBiometricPrompt.ERROR_USER_CANCELED,
                        SystemBiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                            onDismiss()
                            onCanceledByUser()
                        }

                        // 系统撤销（切后台、锁屏、来电）。静默收起，回到前台再弹
                        SystemBiometricPrompt.ERROR_CANCELED -> {
                            onDismiss()
                        }

                        // 连错太多次，指纹通道被系统锁一会，直接用密码更快
                        SystemBiometricPrompt.ERROR_LOCKOUT,
                        SystemBiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                            onDismiss()
                            onFailLimitReached()
                            dispatch(
                                ToastActionStr(
                                    context.getString(R.string.biometric_lockout_fallback)
                                )
                            )
                        }

                        // 硬件被占/不存在/没录入：静默退回密码，不反复弹提示
                        SystemBiometricPrompt.ERROR_HW_NOT_PRESENT,
                        SystemBiometricPrompt.ERROR_HW_UNAVAILABLE,
                        SystemBiometricPrompt.ERROR_NO_BIOMETRICS,
                        SystemBiometricPrompt.ERROR_NO_DEVICE_CREDENTIAL -> {
                            onDismiss()
                            onFailLimitReached()
                        }

                        else -> {
                            onDismiss()
                            dispatch(
                                ToastActionStr(
                                    context.getString(R.string.authentication_error, errString)
                                )
                            )
                        }
                    }
                }

                override fun onAuthenticationSucceeded(
                    result: SystemBiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    dispatch(NavigationAction(HomeState(), true))
                }

                override fun onAuthenticationFailed() {
                    // 单次指纹不匹配，系统弹窗不会关，继续累加
                    super.onAuthenticationFailed()
                    failedCount.intValue += 1
                    if (failedCount.intValue >= failLimit) {
                        cancelledByUs.value = true
                        promptHolder.value?.cancelAuthentication()
                        onFailLimitReached()
                    }
                }
            }
        )

        promptHolder.value = prompt

        val promptInfo = SystemBiometricPrompt.PromptInfo.Builder()
            .setTitle(context.getString(R.string.app_name))
            .setSubtitle(context.getString(R.string.login_to_enter_keypass))
            .setAllowedAuthenticators(BIOMETRIC_STRONG or BIOMETRIC_WEAK)
            .setNegativeButtonText(context.getText(R.string.cancel))
            .build()

        prompt.authenticate(promptInfo)
    }
}

/** 挂起到宿主真正回到前台（RESUMED）。已经在前台就直接返回。 */
private suspend fun Lifecycle.awaitResumed() {
    if (currentState.isAtLeast(Lifecycle.State.RESUMED)) return

    suspendCancellableCoroutine<Unit> { continuation ->
        lateinit var observer: LifecycleEventObserver
        observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && continuation.isActive) {
                removeObserver(observer)
                continuation.resume(Unit)
            }
        }
        addObserver(observer)
        continuation.invokeOnCancellation { removeObserver(observer) }
    }
}
