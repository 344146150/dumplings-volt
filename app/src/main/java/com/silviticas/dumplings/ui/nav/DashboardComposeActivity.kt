package com.silviticas.dumplings.ui.nav

import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.hilt.navigation.compose.hiltViewModel
import com.silviticas.common.data.UserSettings
import com.silviticas.common.utils.getUserSettings
import com.silviticas.common.utils.getUserSettingsFlow
import com.silviticas.common.utils.migrateOldDataToNewerDataStore
import com.silviticas.common.utils.setUserSettings
import com.silviticas.dumplings.BuildConfig
import com.silviticas.dumplings.MyApplication
import com.silviticas.dumplings.ui.auth.AuthMode
import com.silviticas.dumplings.ui.auth.AuthScreen
import com.silviticas.dumplings.ui.backupsImport.BackupImporter
import com.silviticas.dumplings.ui.backup.BackupScreen
import com.silviticas.dumplings.ui.changePassword.ChangePassword
import com.silviticas.dumplings.ui.detail.AccountDetailPage
import com.silviticas.dumplings.ui.dialogs.RestoreChromeBackupDialog
import com.silviticas.dumplings.ui.dialogs.RestoreKeyPassBackupDialog
import com.silviticas.dumplings.ui.dialogs.ValidateKeyPhraseDialog
import com.silviticas.dumplings.ui.home.Homepage
import com.silviticas.dumplings.ui.home.components.ForgotKeyPhraseDialog
import com.silviticas.dumplings.ui.interconnect.InterconnectScreen
import com.silviticas.dumplings.ui.linkage.LinkageScreen
import com.silviticas.dumplings.ui.nav.AppDialog.ForgotKeyPhrase
import com.silviticas.dumplings.ui.nav.AppDialog.RestoreChrome
import com.silviticas.dumplings.ui.nav.AppDialog.RestoreKeyPass
import com.silviticas.dumplings.ui.nav.AppDialog.ValidateKeyPhrase
import com.silviticas.dumplings.ui.nav.components.DashboardBottomSheet
import com.silviticas.dumplings.ui.nav.components.DumplingsBottomBar
import com.silviticas.dumplings.ui.passwordHint.PasswordHintScreen
import com.silviticas.dumplings.ui.privacy.PrivacyScreen
import com.silviticas.dumplings.ui.settings.MySettingCompose
import com.silviticas.dumplings.ui.settings.UpdateResult
import com.silviticas.dumplings.ui.settings.applyUpdateCheckResult
import com.silviticas.dumplings.ui.settings.checkForUpdate
import com.silviticas.dumplings.ui.settings.scheduleUpdateCheck
import com.silviticas.dumplings.ui.style.DumplingsTheme
import dagger.hilt.android.AndroidEntryPoint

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

      CompositionLocalProvider(LocalUserSettings provides localUserSettings) {
        DumplingsTheme { Dashboard() }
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
fun Dashboard(viewModel: BottomNavViewModel = hiltViewModel()) {
  val navController = rememberNavController()
  val context = androidx.compose.ui.platform.LocalContext.current
  val userSettings = LocalUserSettings.current

  // 全局弹窗槽位（原 redux 的 dialog 槽）：恢复备份弹窗由导入页触发，
  // 密钥短语弹窗目前无外部入口，类型与接线保留
  var appDialog by remember { mutableStateOf<AppDialog?>(null) }
  // 底部导航弹层（原 redux bottomSheet 槽）：与原状一致，当前没有打开入口
  var showNavSheet by remember { mutableStateOf(false) }

  val goBack: () -> Unit = { navController.popBackStack() }

  // 清空返回栈再进入：对应原 NavigationAction(clearBackStack = true)
  val navigateFresh: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(0) { inclusive = true }
      launchSingleTop = true
    }
  }

  // Dock 切页：清栈并保存/恢复各 Tab 的页面状态（滚动位置、ViewModel）
  val selectTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(0) { inclusive = true; saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  val openAccountDetail: (Long?, String?, Boolean) -> Unit = { accountId, provider, linked ->
    val params = mutableListOf<String>()
    accountId?.let { params.add("accountId=$it") }
    provider?.let { params.add("provider=${Uri.encode(it)}") }
    // linked = true 表示从「互联」页进来：这类页面才给「作为上游账号」开关
    if (linked) params.add("linked=true")
    val route =
        if (params.isEmpty()) "accountDetail" else "accountDetail?" + params.joinToString("&")
    navController.navigate(route)
  }

  // 自动锁：切后台回到桌面/其他应用时打回登录页并清栈。
  // 原 redux 路径不清栈，返回键能绕过锁回到已解锁页面，这里顺手修正为清栈。
  LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
    if (userSettings.autoLockEnabled == true &&
        (context.applicationContext as? MyApplication)?.isKnownActivityLaunchTriggered() == false) {
      navigateFresh("auth/login")
    }
  }

  // 自动更新：每个进程查一次，5 分钟防抖，挡住进程被系统反复回收重建时的连续请求
  var updateChecked by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    if (updateChecked) return@LaunchedEffect
    updateChecked = true

    // 这里必须直接读 DataStore，不能用 LocalUserSettings.current：
    // 组合里的初值是 UserSettings()（autoUpdateEnabled = false），DataStore 的首次发射
    // 要等磁盘读完才到，而 LaunchedEffect(Unit) 只跑一次。用快照的后果是——
    // 每次冷启动都把周期任务取消掉、并且永远进不了下面的检查分支，
    // 自动更新看起来开着，实际一次都不会跑。
    val settings = context.getUserSettings()

    // 周期任务与开关对齐：开着排队、关着撤销
    context.scheduleUpdateCheck(settings.autoUpdateEnabled)
    if (!settings.autoUpdateEnabled) return@LaunchedEffect

    val lastCheck = settings.lastUpdateCheckTime ?: 0L
    if (System.currentTimeMillis() - lastCheck < 5 * 60 * 1000L) return@LaunchedEffect

    when (val result = checkForUpdate()) {
      // 不再在这里弹 toast：新版本改由「账号」页搜索框右侧的「更新」胶囊提示
      is UpdateResult.NewVersion, is UpdateResult.UpToDate -> {
        context.applyUpdateCheckResult(result)
      }
      // 未配置更新源或网络失败都不提示，也不记录时间
      else -> Unit
    }
  }

  val currentRoute =
      navController.currentBackStackEntryAsState().value?.destination?.route?.substringBefore('?')

  Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = "auth/login",
        modifier = Modifier.fillMaxSize(),
        // Tab 与普通页之间沿用原来的淡入淡出
        enterTransition = { fadeIn(animationSpec = tween(200)) },
        exitTransition = { fadeOut(animationSpec = tween(150)) },
        popEnterTransition = { fadeIn(animationSpec = tween(200)) },
        popExitTransition = { fadeOut(animationSpec = tween(150)) },
    ) {
      composable("auth/login") {
        AuthScreen(
            authMode = AuthMode.Login,
            confirmPin = null,
            onLoginSuccess = { navigateFresh("homepage") },
            // 指纹成功去「全部」、PIN 成功去「平台」——两边不一致是现状，保持
            onBiometricSuccess = { navigateFresh("default") },
            onGoToCreate = { navigateFresh("auth/create") },
            onGoToLogin = { navigateFresh("auth/login") },
            onGoToConfirm = { pin -> navigateFresh("auth/confirm/$pin") },
        )
      }

      composable("auth/create") {
        AuthScreen(
            authMode = AuthMode.CreatePassword,
            confirmPin = null,
            onLoginSuccess = { navigateFresh("homepage") },
            onBiometricSuccess = { navigateFresh("default") },
            onGoToCreate = { navigateFresh("auth/create") },
            onGoToLogin = { navigateFresh("auth/login") },
            onGoToConfirm = { pin -> navigateFresh("auth/confirm/$pin") },
        )
      }

      composable("auth/confirm/{pin}") { entry ->
        AuthScreen(
            authMode = AuthMode.ConfirmPassword,
            confirmPin = entry.arguments?.getString("pin"),
            onLoginSuccess = { navigateFresh("homepage") },
            onBiometricSuccess = { navigateFresh("default") },
            onGoToCreate = { navigateFresh("auth/create") },
            onGoToLogin = { navigateFresh("auth/login") },
            onGoToConfirm = { pin -> navigateFresh("auth/confirm/$pin") },
        )
      }

      composable(
          route = "default?tag={tag}",
          arguments =
              listOf(
                  navArgument("tag") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                  })) { entry ->
        Homepage(
            tag = entry.arguments?.getString("tag"),
            onOpenPrivacy = { navController.navigate("privacy") },
            onOpenAccountDetail = { id -> openAccountDetail(id, null, false) },
            onClearTag = { navigateFresh("default") },
        )
      }

      composable("homepage") {
        InterconnectScreen(
            onOpenAccountDetail = { id, provider -> openAccountDetail(id, provider, true) })
      }

      // 「互联」：按分类（WiFi / 支付 / API）归档，与主页的平台口径互相独立。
      // 新增账户走三个独立的分类页，编辑走互联自己的表单，都不复用主页的编辑页。
      composable("sorted") {
        LinkageScreen(
            onOpenAccount = { id -> navController.navigate("linkageForm?accountId=$id") },
            onAddAccount = { category ->
              navController.navigate("linkageForm?category=${category.key}")
            }
        )
      }

      composable(
          route = "linkageForm?accountId={accountId}&category={category}",
          arguments =
              listOf(
                  navArgument("accountId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                  },
                  navArgument("category") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                  }),
          enterTransition = {
            slideInVertically(
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            ) { fullHeight -> fullHeight / 8 } + fadeIn(animationSpec = tween(220))
          },
          popExitTransition = {
            slideOutVertically(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            ) { fullHeight -> fullHeight / 8 } + fadeOut(animationSpec = tween(200))
          },
      ) { entry ->
        com.silviticas.dumplings.ui.linkage.LinkageFormScreen(
            accountId = entry.arguments?.getString("accountId")?.toLongOrNull(),
            category = entry.arguments?.getString("category"),
            onBack = goBack,
        )
      }

      composable("privacy") {
        PrivacyScreen(onOpenAccountDetail = { id -> openAccountDetail(id, null, false) })
      }

      composable("settings") {
        MySettingCompose(
            onOpenBackup = { navController.navigate("backup") },
            onOpenRestore = { navController.navigate("backupImporter") },
            onOpenChangePassword = { navController.navigate("changePassword") },
        )
      }

      composable(
          route = "accountDetail?accountId={accountId}&provider={provider}&linked={linked}",
          arguments =
              listOf(
                  navArgument("accountId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                  },
                  navArgument("provider") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                  },
                  navArgument("linked") {
                    type = NavType.BoolType
                    defaultValue = false
                  }),
          // 账户编辑页：进场整页上推 + 淡入，退场反向回落（原 AnimatedContent 的出入栈动画）
          enterTransition = {
            slideInVertically(
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            ) { fullHeight -> fullHeight / 8 } + fadeIn(animationSpec = tween(220))
          },
          popExitTransition = {
            slideOutVertically(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            ) { fullHeight -> fullHeight / 8 } + fadeOut(animationSpec = tween(200))
          },
      ) { entry ->
        // 主页 / 账号共用的新表单（旧 AccountDetailPage 保留，随时可回滚）
        com.silviticas.dumplings.ui.detail2.AccountFormScreen(
            id = entry.arguments?.getString("accountId")?.toLongOrNull(),
            provider = entry.arguments?.getString("provider"),
            onBack = goBack,
            // 只有从主页进来的才给「作为上游账号」开关
            allowAnchor = entry.arguments?.getBoolean("linked") == true,
        )
      }

      composable("backup") {
        BackupScreen(onBack = goBack)
      }

      composable("backupImporter") {
        BackupImporter(onShowDialog = { appDialog = it })
      }

      composable("changePassword") {
        ChangePassword(onBack = goBack)
      }

      composable("changeHint") {
        // 密码提示语页：设置里的入口已下线，路由与页面按需求保留
        PasswordHintScreen(onBack = goBack)
      }
    }

    if (showNavSheet) {
      DashboardBottomSheet(
          viewModel = viewModel,
          onTagSelected = { tag -> navController.navigate("default?tag=${Uri.encode(tag)}") },
          onDismiss = { showNavSheet = false },
      )
    }

    appDialog?.let { dialog ->
      when (dialog) {
        ValidateKeyPhrase ->
            ValidateKeyPhraseDialog(
                onForgot = { appDialog = ForgotKeyPhrase },
                onDismiss = { appDialog = null },
            )
        ForgotKeyPhrase ->
            ForgotKeyPhraseDialog(onBackToValidate = { appDialog = ValidateKeyPhrase })
        is RestoreKeyPass ->
            RestoreKeyPassBackupDialog(fileUri = dialog.fileUri, onDismiss = { appDialog = null })
        is RestoreChrome ->
            RestoreChromeBackupDialog(fileUri = dialog.fileUri, onDismiss = { appDialog = null })
      }
    }

    Box(modifier = Modifier.align(Alignment.BottomCenter)) {
      DumplingsBottomBar(
          currentRoute = currentRoute,
          onTabSelected = selectTab,
          onAddAccount = { openAccountDetail(null, null, false) },
      )
    }
  }
}
