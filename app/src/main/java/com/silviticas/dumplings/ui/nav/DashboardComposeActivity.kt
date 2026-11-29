package com.silviticas.dumplings.ui.nav

import android.os.Bundle
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.silviticas.common.data.UserSettings
import com.silviticas.common.utils.getUserSettings
import com.silviticas.common.utils.getUserSettingsFlow
import com.silviticas.common.utils.migrateOldDataToNewerDataStore
import com.silviticas.common.utils.setUserSettings
import com.silviticas.dumplings.BuildConfig
import com.silviticas.dumplings.MyApplication
import com.silviticas.dumplings.ui.auth.AuthScreen
import com.silviticas.dumplings.ui.backup.BackupScreen
import com.silviticas.dumplings.ui.backupsImport.BackupImporter
import com.silviticas.dumplings.ui.changeDefaultPasswordLength.ChangeDefaultPasswordLengthScreen
import com.silviticas.dumplings.ui.changePassword.ChangePassword
import com.silviticas.dumplings.ui.detail.AccountDetailPage
import com.silviticas.dumplings.ui.dialogs.RestoreChromeBackupDialog
import com.silviticas.dumplings.ui.dialogs.RestoreKeePassBackupDialog
import com.silviticas.dumplings.ui.dialogs.RestoreKeyPassBackupDialog
import com.silviticas.dumplings.ui.dialogs.ValidateKeyPhraseDialog
import com.silviticas.dumplings.ui.generate.ui.GeneratePasswordScreen
import com.silviticas.dumplings.ui.home.Homepage
import com.silviticas.dumplings.ui.home.components.ForgotKeyPhraseDialog
import com.silviticas.dumplings.ui.interconnect.InterconnectScreen
import com.silviticas.dumplings.ui.nav.components.DashboardBottomSheet
import com.silviticas.dumplings.ui.nav.components.DumplingsBottomBar
import com.silviticas.dumplings.ui.passwordHint.PasswordHintScreen
import com.silviticas.dumplings.ui.redux.DumplingsRedux
import com.silviticas.dumplings.ui.redux.actions.GoBackAction
import com.silviticas.dumplings.ui.redux.actions.NavigationAction
import com.silviticas.dumplings.ui.redux.actions.UpdateContextAction
import com.silviticas.dumplings.ui.redux.states.AccountDetailState
import com.silviticas.dumplings.ui.redux.states.AuthState
import com.silviticas.dumplings.ui.redux.states.BackupImporterState
import com.silviticas.dumplings.ui.redux.states.BackupScreenState
import com.silviticas.dumplings.ui.redux.states.ChangeAppHintState
import com.silviticas.dumplings.ui.redux.states.ChangeAppPasswordState
import com.silviticas.dumplings.ui.redux.states.ChangeDefaultPasswordLengthState
import com.silviticas.dumplings.ui.redux.states.ForgotKeyPhraseState
import com.silviticas.dumplings.ui.redux.states.HomeState
import com.silviticas.dumplings.ui.redux.states.InterconnectState
import com.silviticas.dumplings.ui.redux.states.DumplingsState
import com.silviticas.dumplings.ui.redux.states.PasswordGeneratorState
import com.silviticas.dumplings.ui.redux.states.RestoreChromeBackupState
import com.silviticas.dumplings.ui.redux.states.RestoreKeePassBackupState
import com.silviticas.dumplings.ui.redux.states.RestoreKeyPassBackupState
import com.silviticas.dumplings.ui.redux.states.SettingsState
import com.silviticas.dumplings.ui.redux.states.ValidateKeyPhrase
import com.silviticas.dumplings.ui.settings.MySettingCompose
import com.silviticas.dumplings.ui.style.DumplingsTheme
import dagger.hilt.android.AndroidEntryPoint
import org.reduxkotlin.compose.StoreProvider
import org.reduxkotlin.compose.rememberDispatcher
import com.silviticas.dumplings.ui.redux.selectState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import com.silviticas.dumplings.ui.redux.actions.ToastActionStr
import com.silviticas.dumplings.ui.settings.UpdateResult
import com.silviticas.dumplings.ui.settings.checkForUpdate
import androidx.compose.runtime.setValue
import com.silviticas.dumplings.ui.style.Palette

val LocalUserSettings = compositionLocalOf { UserSettings() }

@AndroidEntryPoint
class DashboardComposeActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (BuildConfig.DEBUG.not()) {
      window.setFlags(
          WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
    }

    setContent {
      val localUserSettings by getUserSettingsFlow().collectAsState(initial = UserSettings())

      // store 必须整棵组合只建一次。
      // 之前这里直接 DumplingsRedux.createStore()，而这段 lambda 会随 localUserSettings 重组：
      // 首次启动写版本号、迁移旧数据、刚建完密码写密码，任意一次设置变化都会重建 store，
      // 导航栈被打回默认的 AuthState.Login，用户刚敲的密码随之清零。
      val store = remember { DumplingsRedux.createStore() }

      CompositionLocalProvider(LocalUserSettings provides localUserSettings) {
        DumplingsTheme { StoreProvider(store = store) { Dashboard() } }
      }

      LaunchedEffect(
          key1 = Unit,
          block = {
            migrateOldDataToNewerDataStore()
            val userSettings = getUserSettings()
            val buildConfigVersion = BuildConfig.VERSION_CODE
            val currentAppVersion = userSettings.currentAppVersion
            if (buildConfigVersion != currentAppVersion) {
              applicationContext.setUserSettings(
                  userSettings.copy(
                      lastAppVersion = currentAppVersion, currentAppVersion = buildConfigVersion))
            }
          })
    }
  }
}

@Composable
fun Dashboard(viewModel: BottomNavViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
  val systemBackPress by selectState<DumplingsState, Boolean> { this.systemBackPress }

  val context = LocalContext.current
  val userSettings = LocalUserSettings.current
  val dispatch = rememberDispatcher()

  BackHandler(!systemBackPress) { dispatch(GoBackAction) }

  // Call this like any other SideEffect in your composable
  LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
    if (userSettings.autoLockEnabled == true &&
        (context.applicationContext as? MyApplication)?.isKnownActivityLaunchTriggered() == false) {
      dispatch(NavigationAction(AuthState.Login))
    }
  }

  LaunchedEffect(
      key1 = systemBackPress,
      block = {
        if (systemBackPress) {
          (context as? ComponentActivity)?.finishAffinity()
        }
      })

  DisposableEffect(DumplingsRedux, context) {
    dispatch(UpdateContextAction(context))
    onDispose { dispatch(UpdateContextAction(null)) }
  }

  // 自动更新：只在本次进程里查一次，最短间隔 12 小时，避免每次回到前台都发请求
  var updateChecked by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    if (updateChecked) return@LaunchedEffect
    updateChecked = true
    if (!userSettings.autoUpdateEnabled) return@LaunchedEffect
    val lastCheck = userSettings.lastUpdateCheckTime ?: 0L
    if (System.currentTimeMillis() - lastCheck < 12 * 60 * 60 * 1000L) return@LaunchedEffect

    when (val result = checkForUpdate()) {
      is UpdateResult.NewVersion -> {
        dispatch(ToastActionStr("发现新版本 ${result.versionName}"))
        context.setUserSettings(userSettings.copy(lastUpdateCheckTime = System.currentTimeMillis()))
      }
      is UpdateResult.UpToDate -> {
        context.setUserSettings(userSettings.copy(lastUpdateCheckTime = System.currentTimeMillis()))
      }
      // 未配置更新源或网络失败都不提示，也不记录时间
      else -> Unit
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    CurrentPage()

    DashboardBottomSheet(viewModel)

    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
      DumplingsBottomBar(viewModel = viewModel)
    }
  }
}

@Composable
fun CurrentPage() {
  val currentScreen by selectState<DumplingsState, DumplingsState> { this }

  //    val currentDialog by selectState<DumplingsState, DialogState?> { this.dialog }

  AnimatedContent(
      targetState = currentScreen.currentScreen,
      transitionSpec = {
        when {
          // 进入账户编辑页：全屏页面整体上推 + 淡入，读起来是"页面入栈"，不是底部弹窗
          targetState is AccountDetailState -> {
            slideInVertically(
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            ) { fullHeight -> fullHeight / 8 } +
                fadeIn(animationSpec = tween(durationMillis = 220)) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 160))
          }
          // 退出账户编辑页：反向回落
          initialState is AccountDetailState -> {
            fadeIn(animationSpec = tween(durationMillis = 220)) togetherWith
                slideOutVertically(
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                ) { fullHeight -> fullHeight / 8 } +
                fadeOut(animationSpec = tween(durationMillis = 200))
          }
          // Tab 之间切换：纯淡入淡出，避免页面位移造成的"上下滑动"错觉
          else -> fadeIn(animationSpec = tween(200)) togetherWith
              fadeOut(animationSpec = tween(150))
        }
      },
      label = "dashboardPageTransition"
  ) { screen ->
    when (screen) {
      is HomeState -> {
        Homepage(homeState = screen)
      }

      is SettingsState -> {
        MySettingCompose()
      }

      is AccountDetailState -> {
        AccountDetailPage(id = screen.accountId, provider = screen.provider)
      }

      is InterconnectState -> {
        InterconnectScreen(state = screen)
      }

      is AuthState -> {
        AuthScreen(screen)
      }

      is BackupScreenState -> {
        BackupScreen(state = screen)
      }

      is ChangeAppPasswordState -> {
        ChangePassword(screen)
      }

      is ChangeDefaultPasswordLengthState -> {
        ChangeDefaultPasswordLengthScreen()
      }

      is BackupImporterState -> BackupImporter(state = screen)
      // 「生成密码」Tab 已下线：Dock 不再有入口，代码与页面保留，路由分支仅作兜底
      is PasswordGeneratorState -> {
        GeneratePasswordScreen(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.PageBackground)
                .windowInsetsPadding(WindowInsets.statusBars)
                // 作为 Tab 打开时给底部 Dock 留出空间；二级页面则不留
                .padding(bottom = if (screen.showDock) 96.dp else 0.dp)
        )
      }
      is ChangeAppHintState -> PasswordHintScreen()
    }
  }

  currentScreen.dialog?.let {
    when (it) {
      is ValidateKeyPhrase -> ValidateKeyPhraseDialog()
      is ForgotKeyPhraseState -> ForgotKeyPhraseDialog()
      is RestoreKeyPassBackupState -> RestoreKeyPassBackupDialog(it)
      is RestoreChromeBackupState -> RestoreChromeBackupDialog(it)
      is RestoreKeePassBackupState -> RestoreKeePassBackupDialog(it)
    }
  }
}
