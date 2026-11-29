package com.silviticas.dumplings.ui.settings

import android.content.Intent
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.silviticas.common.data.UserSettings
import com.silviticas.common.utils.email
import com.silviticas.common.utils.enableAutoFillService
import com.silviticas.common.utils.isAutoFillServiceEnabled
import com.silviticas.common.utils.setBiometricEnable
import com.silviticas.common.utils.setBiometricLoginTimeoutEnable
import com.silviticas.common.utils.setUserSettings
import com.silviticas.dumplings.BuildConfig
import com.silviticas.dumplings.MyApplication
import com.silviticas.dumplings.R
import com.silviticas.dumplings.ui.generate.ui.components.DEFAULT_PASSWORD_LENGTH
import com.silviticas.dumplings.ui.nav.LocalUserSettings
import com.silviticas.dumplings.ui.style.IcostSearchField
import com.silviticas.dumplings.ui.style.IcostSettingsCapsule
import com.silviticas.dumplings.ui.style.IcostChevron
import com.silviticas.dumplings.ui.style.IcostSwitch
import com.silviticas.dumplings.ui.redux.actions.Action
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.actions.ToastAction
import com.silviticas.dumplings.ui.redux.actions.ToastActionStr
import com.silviticas.dumplings.ui.redux.actions.UpdateDialogAction
import com.silviticas.dumplings.ui.redux.states.BackupImporterState
import com.silviticas.dumplings.ui.redux.states.BackupScreenState
import com.silviticas.dumplings.ui.redux.states.ChangeAppHintState
import com.silviticas.dumplings.ui.redux.states.ChangeAppPasswordState
import com.silviticas.dumplings.ui.redux.states.ChangeDefaultPasswordLengthState
import com.silviticas.dumplings.ui.redux.states.ValidateKeyPhrase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.reduxkotlin.compose.rememberTypedDispatcher
import com.silviticas.dumplings.ui.style.Palette

/**
 * Represents a setting category with its preferences
 */
data class SettingsCategory(
    val titleRes: Int,
    val preferences: List<SettingsPreference>
)

/**
 * Represents a single preference item
 */
data class SettingsPreference(
    val type: PreferenceType,
    val titleRes: Int,
    val summaryRes: Int? = null,
    val iconRes: Any? = null,
    val onClick: (() -> Unit)? = null,
    val isVisible: Boolean = true,
    val summaryStr: String? = null
)

enum class PreferenceType {
    NORMAL, AUTO_FILL, BIOMETRIC, AUTO_LOCK, AUTO_DISABLE_BIOMETRIC, AUTO_UPDATE
}

@Composable
fun MySettingCompose() {
  val dispatchAction = rememberTypedDispatcher<Action>()
  val context = LocalContext.current
  val userSettings = LocalUserSettings.current
  var isAutoFillServiceEnable by remember { mutableStateOf(false) }
  val coroutineScope = rememberCoroutineScope()

  // Search functionality
  var searchQuery by remember { mutableStateOf("") }

  // Expandable sections
  var isSecurityExpanded by remember { mutableStateOf(true) }
  var isHelpExpanded by remember { mutableStateOf(true) }

  // Retrieving saved password length
  var savedPasswordLength by remember { mutableStateOf(DEFAULT_PASSWORD_LENGTH) }
  LaunchedEffect(key1 = Unit) {
    userSettings.passwordConfig.length.let { value -> savedPasswordLength = value }
  }

  LaunchedEffect(context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      isAutoFillServiceEnable = context.isAutoFillServiceEnabled()
    }
  }

  // Biometrics related states
  var canAuthenticate by remember { mutableStateOf(BiometricManager.BIOMETRIC_STATUS_UNKNOWN) }
  var isBiometricEnable by remember { mutableStateOf(false) }
  var biometricSubtitle by remember { mutableStateOf<Int?>(null) }

  LaunchedEffect(key1 = context) { 
    isBiometricEnable = userSettings.isBiometricEnable 
    val biometricManager = BiometricManager.from(context)
    canAuthenticate = biometricManager.canAuthenticate(BIOMETRIC_STRONG)
  }

  // 背景图选择已随壁纸功能下线移除

  LaunchedEffect(key1 = canAuthenticate, isBiometricEnable) {
    biometricSubtitle = when (canAuthenticate) {
      BiometricManager.BIOMETRIC_SUCCESS ->
          if (isBiometricEnable) R.string.enabled else R.string.disabled
      BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
          R.string.biometric_error_no_hardware
      BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
          R.string.biometric_error_hw_unavailable
      BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
          R.string.biometric_error_none_enrolled
      else -> null
    }
  }

  // Create settings categories
  val securitySettings = SettingsCategory(
    titleRes = R.string.security,
    preferences = listOf(
      SettingsPreference(
        type = PreferenceType.NORMAL,
        titleRes = R.string.credentials_backups,
        summaryRes = R.string.credentials_backups_desc,
        iconRes = painterResource(id = R.drawable.credentials_backup),
        onClick = { dispatchAction(NavigationAction(BackupScreenState())) }
      ),
      SettingsPreference(
        type = PreferenceType.NORMAL,
        titleRes = R.string.restore_credentials,
        summaryRes = R.string.restore_credentials_desc,
        iconRes = painterResource(id = R.drawable.import_credentials),
        onClick = { dispatchAction(NavigationAction(BackupImporterState())) }
      ),
      SettingsPreference(
        type = PreferenceType.NORMAL,
        titleRes = R.string.change_app_password,
        summaryRes = R.string.change_app_password,
        iconRes = Icons.Rounded.Password,
        onClick = { dispatchAction(NavigationAction(ChangeAppPasswordState())) }
      ),
      SettingsPreference(
        type = PreferenceType.NORMAL,
        titleRes = R.string.app_password_hint,
        summaryRes = if (userSettings.passwordHint != null) R.string.change_app_password_hint else R.string.set_app_password_hint,
        iconRes = Icons.Outlined.Info,
        onClick = { dispatchAction(NavigationAction(ChangeAppHintState)) }
      ),
      // 「更改密码长度」「密钥短语检查」两项已按需求下线（路由与页面保留，设置里不再露出）
      SettingsPreference(
        type = PreferenceType.AUTO_FILL,
        titleRes = R.string.autofill_service,
        summaryRes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          if (isAutoFillServiceEnable) R.string.autofill_service_disable else R.string.autofill_service_enable
        } else R.string.autofill_not_available
      ),
      SettingsPreference(
        type = PreferenceType.BIOMETRIC,
        titleRes = R.string.unlock_with_biometric,
        summaryRes = biometricSubtitle,
        iconRes = Icons.Rounded.Fingerprint
      ),
      SettingsPreference(
        type = PreferenceType.AUTO_DISABLE_BIOMETRIC,
        titleRes = R.string.biometric_login_timeout,
        summaryRes = if (userSettings.biometricLoginTimeoutEnable == true) R.string.enabled else R.string.disabled,
        iconRes = Icons.Rounded.LockReset,
        isVisible = userSettings.isBiometricEnable
      ),
      SettingsPreference(
        type = PreferenceType.AUTO_LOCK,
        titleRes = R.string.auto_lock,
        summaryRes = if (userSettings.autoLockEnabled == true) R.string.enabled else R.string.disabled,
        iconRes = Icons.Rounded.LockReset
      )
    )
  )

  val helpSettings = SettingsCategory(
    titleRes = R.string.help,
    preferences = listOf(
      SettingsPreference(
        type = PreferenceType.NORMAL,
        titleRes = R.string.send_feedback,
        summaryRes = R.string.send_feedback_desc,
        iconRes = Icons.Rounded.Feedback,
        onClick = { context.email(context.getString(R.string.feedback_to_keypass), "silvaronsun@gmail.com") }
      ),
      SettingsPreference(
        type = PreferenceType.AUTO_UPDATE,
        titleRes = R.string.auto_update,
        summaryStr = updateSummary(context, userSettings),
        iconRes = Icons.Rounded.SystemUpdate
      )
    )
  )

  // Filter preferences based on search
  val filteredSecuritySettings = remember(searchQuery, securitySettings) {
    derivedStateOf {
      if (searchQuery.isEmpty()) {
        securitySettings.preferences
      } else {
        securitySettings.preferences.filter { preference ->
          val titleMatches = context.getString(preference.titleRes).contains(searchQuery, ignoreCase = true)
          val summaryMatches = preference.summaryRes?.let { 
            context.getString(it).contains(searchQuery, ignoreCase = true) 
          } ?: false
          val summaryStrMatches = preference.summaryStr?.contains(searchQuery, ignoreCase = true) ?: false
          
          titleMatches || summaryMatches || summaryStrMatches
        }
      }
    }
  }

  val filteredHelpSettings = remember(searchQuery, helpSettings) {
    derivedStateOf {
      if (searchQuery.isEmpty()) {
        helpSettings.preferences
      } else {
        helpSettings.preferences.filter { preference ->
          val titleMatches = context.getString(preference.titleRes).contains(searchQuery, ignoreCase = true)
          val summaryMatches = preference.summaryRes?.let { 
            context.getString(it).contains(searchQuery, ignoreCase = true) 
          } ?: false
          
          titleMatches || summaryMatches
        }
      }
    }
  }

  @Composable
  fun IcostSectionLabel(text: String) {
    Text(
      text = text,
      modifier = Modifier.padding(start = 28.dp, top = 18.dp, bottom = 8.dp),
      style = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = Palette.TextSecondary
      )
    )
  }

  @Composable
  fun IcostSettingsRow(preference: SettingsPreference) {
    val title = context.getString(preference.titleRes)
    val summary = preference.summaryRes?.let { context.getString(it) } ?: preference.summaryStr

    val iconPainter = preference.iconRes as? Painter
    val iconVector = preference.iconRes as? ImageVector
      ?: when {
        preference.type == PreferenceType.AUTO_FILL -> Icons.Rounded.Key
        preference.titleRes == R.string.change_password_length -> Icons.Rounded.LockReset
        preference.titleRes == R.string.validate_keyphrase -> Icons.Rounded.Key
        else -> Icons.Outlined.Info
      }
    val tint = when {
      preference.type == PreferenceType.BIOMETRIC ||
        preference.type == PreferenceType.AUTO_DISABLE_BIOMETRIC -> Palette.IconGreen
      preference.type == PreferenceType.AUTO_LOCK -> Palette.IconOrange
      preference.type == PreferenceType.AUTO_FILL -> Palette.IconBlue
      preference.type == PreferenceType.AUTO_UPDATE -> Palette.IconGreen
      preference.titleRes == R.string.change_app_password ||
        preference.titleRes == R.string.app_password_hint -> Palette.IconPurple
      preference.titleRes == R.string.change_password_length -> Palette.IconOrange
      preference.titleRes == R.string.validate_keyphrase -> Palette.IconGreen
      else -> Palette.IconBlue
    }

    when (preference.type) {
      PreferenceType.NORMAL -> {
        IcostSettingsCapsule(
          iconTint = tint,
          icon = iconVector,
          iconPainter = iconPainter,
          title = title,
          summary = summary,
          trailing = { IcostChevron() },
          onClick = preference.onClick
        )
      }

      PreferenceType.AUTO_FILL -> {
        IcostSettingsCapsule(
          iconTint = tint,
          icon = iconVector,
          iconPainter = iconPainter,
          title = title,
          summary = summary,
          trailing = { IcostChevron() },
          onClick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            {
              (context.applicationContext as? MyApplication)?.knownActivityLaunchTriggered()
              context.enableAutoFillService()
            }
          } else null
        )
      }

      PreferenceType.BIOMETRIC -> {
        IcostSettingsCapsule(
          iconTint = tint,
          icon = iconVector,
          iconPainter = iconPainter,
          title = title,
          summary = summary,
          trailing = {
            IcostSwitch(
              checked = isBiometricEnable,
              onCheckedChange = {
                when (canAuthenticate) {
                  BiometricManager.BIOMETRIC_SUCCESS -> {
                    coroutineScope.launch {
                      context.setBiometricEnable(!isBiometricEnable)
                      isBiometricEnable = !isBiometricEnable
                    }
                  }
                  BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                      val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(
                          Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                          BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                        )
                      }
                      context.startActivity(enrollIntent)
                    } else {
                      dispatchAction(ToastAction(R.string.password_set_from_settings))
                    }
                  }
                }
              }
            )
          }
        )
      }

      PreferenceType.AUTO_LOCK -> {
        IcostSettingsCapsule(
          iconTint = tint,
          icon = iconVector,
          iconPainter = iconPainter,
          title = title,
          summary = summary,
          trailing = {
            IcostSwitch(
              checked = userSettings.autoLockEnabled == true,
              onCheckedChange = {
                coroutineScope.launch {
                  context.setUserSettings(
                    userSettings.copy(autoLockEnabled = userSettings.autoLockEnabled == false)
                  )
                }
              }
            )
          }
        )
      }

      PreferenceType.AUTO_DISABLE_BIOMETRIC -> {
        if (preference.isVisible) {
          IcostSettingsCapsule(
            iconTint = tint,
            icon = iconVector,
            iconPainter = iconPainter,
            title = title,
            summary = summary,
            trailing = {
              IcostSwitch(
                checked = userSettings.biometricLoginTimeoutEnable == true,
                onCheckedChange = {
                  coroutineScope.launch {
                    context.setBiometricLoginTimeoutEnable(
                      userSettings.biometricLoginTimeoutEnable != true
                    )
                  }
                }
              )
            }
          )
        }
      }
      PreferenceType.AUTO_UPDATE -> {
        IcostSettingsCapsule(
          iconTint = tint,
          icon = iconVector,
          iconPainter = iconPainter,
          title = title,
          summary = summary,
          trailing = {
            IcostSwitch(
              checked = userSettings.autoUpdateEnabled,
              onCheckedChange = {
                coroutineScope.launch {
                  context.setUserSettings(
                    userSettings.copy(autoUpdateEnabled = !userSettings.autoUpdateEnabled)
                  )
                }
              }
            )
          },
          onClick = {
            coroutineScope.launch {
              val result = checkForUpdate()
              when (result) {
                is UpdateResult.NoSource -> dispatchAction(
                  ToastAction(R.string.auto_update_no_source)
                )
                is UpdateResult.UpToDate -> dispatchAction(
                  ToastAction(R.string.auto_update_up_to_date)
                )
                is UpdateResult.NewVersion -> dispatchAction(
                  ToastActionStr("发现新版本 ${result.versionName}")
                )
                is UpdateResult.Failed -> dispatchAction(
                  ToastActionStr("检查失败：${result.message}")
                )
              }
              // 只有真的问到结果才记时间，失败和未配置都不算"检查过"
              if (result is UpdateResult.UpToDate || result is UpdateResult.NewVersion) {
                context.setUserSettings(
                  userSettings.copy(lastUpdateCheckTime = System.currentTimeMillis())
                )
              }
            }
          }
        )
      }
    }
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
      .verticalScroll(rememberScrollState())
  ) {
    // Search bar
    IcostSearchField(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = "搜索设置..."
    )

    IcostSectionLabel(text = context.getString(R.string.security))

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      filteredSecuritySettings.value.forEach { preference ->
        IcostSettingsRow(preference = preference)
      }
    }

    IcostSectionLabel(text = context.getString(R.string.help))

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      filteredHelpSettings.value.forEach { preference ->
        IcostSettingsRow(preference = preference)
      }
    }

    // App version
    Card(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Text(
        text = "应用版本 ${BuildConfig.VERSION_NAME}",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
      )
    }
  }
  }
}

// The existing helper functions (AutoFillPreferenceItem, BiometricsOption, AutoLockPreferenceItem, AutoDisableBiometric)
// are no longer needed as their functionality has been integrated into the main composable

/**
 * 自动更新那一行的副标题。
 *
 * 没配更新源就直说"未配置更新源"，不冒充"已是最新版本"。
 */
private fun updateSummary(context: Context, userSettings: UserSettings): String {
    if (BuildConfig.UPDATE_CHECK_URL.isBlank()) {
        return context.getString(R.string.auto_update_no_source)
    }
    val lastCheck = userSettings.lastUpdateCheckTime
        ?: return context.getString(R.string.auto_update_never)
    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return context.getString(R.string.auto_update_checked, formatter.format(Date(lastCheck)))
}
