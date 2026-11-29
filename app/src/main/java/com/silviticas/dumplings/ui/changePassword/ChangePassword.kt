package com.silviticas.dumplings.ui.changePassword

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silviticas.common.utils.setDumplingsPassword
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.GoBackAction
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.redux.states.ChangeAppPasswordState
import com.silviticas.dumplings.ui.style.GlassBackdrop
import com.silviticas.dumplings.ui.style.PIN_LENGTH
import com.silviticas.dumplings.ui.style.PinDots
import com.silviticas.dumplings.ui.style.PinKeypad
import org.reduxkotlin.compose.rememberTypedDispatcher
import com.silviticas.dumplings.ui.style.Palette

private const val STEP_CURRENT = 0
private const val STEP_NEW = 1
private const val STEP_CONFIRM = 2

/**
 * 改锁密码。
 *
 * 原来是三个自由文本框，现在锁只接受 6 位数字，所以拆成三步走：
 * 当前密码 → 新密码 → 再输一遍新密码。每步输满自动进下一步。
 */
@Composable
fun ChangePassword(state: ChangeAppPasswordState) {
    val dispatchAction = rememberTypedDispatcher<Action>()
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current

    var step by rememberSaveable { mutableIntStateOf(STEP_CURRENT) }
    var verifiedOldPin by rememberSaveable { mutableStateOf("") }
    var newPin by rememberSaveable { mutableStateOf("") }
    var pin by rememberSaveable(step) { mutableStateOf("") }
    var errorRes by rememberSaveable { mutableStateOf<Int?>(null) }
    var shakeTrigger by rememberSaveable { mutableIntStateOf(0) }

    val titleRes = when (step) {
        STEP_CURRENT -> R.string.old_password
        STEP_NEW -> R.string.new_password
        else -> R.string.confirm_password
    }

    LaunchedEffect(pin) {
        if (pin.length != PIN_LENGTH) return@LaunchedEffect

        when (step) {
            STEP_CURRENT -> {
                if (pin == userSettings.keyPassPassword) {
                    verifiedOldPin = pin
                    errorRes = null
                    pin = ""
                    step = STEP_NEW
                } else {
                    errorRes = R.string.incorrect_old_password
                    shakeTrigger += 1
                    pin = ""
                }
            }

            STEP_NEW -> {
                if (pin == verifiedOldPin) {
                    // 新密码和旧密码一样，等于没改
                    errorRes = R.string.password_same_as_old
                    shakeTrigger += 1
                    pin = ""
                } else {
                    newPin = pin
                    errorRes = null
                    pin = ""
                    step = STEP_CONFIRM
                }
            }

            else -> {
                if (pin == newPin) {
                    context.setDumplingsPassword(pin)
                    dispatchAction(ToastAction(R.string.password_change_success))
                    dispatchAction(GoBackAction)
                } else {
                    errorRes = R.string.password_no_match
                    shakeTrigger += 1
                    pin = ""
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        when (step) {
                            STEP_CURRENT -> dispatchAction(GoBackAction)
                            STEP_NEW -> {
                                step = STEP_CURRENT
                                pin = ""
                                errorRes = null
                            }
                            else -> {
                                step = STEP_NEW
                                pin = ""
                                errorRes = null
                            }
                        }
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.back),
                        color = Palette.TextSecondary,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // 三步进度：已完成的点填充
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index <= step) Palette.TextPrimary
                                    else Color(0x336B7280)
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(id = titleRes),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Palette.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(id = R.string.auth_pin_hint),
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 13.sp,
                    color = Palette.TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(30.dp))

                PinDots(filled = pin.length, shakeTrigger = shakeTrigger, error = errorRes != null)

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

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
