# PRD · KeyPass 2.5.0（饺子的保险库）

> 状态：待确认　|　版本：versionCode 2500 / versionName "2.5.0"　|　基线提交：`1719f9b`
> 本文只描述要做什么、动哪些文件、有什么风险。确认后才改代码。

---

## 0. 先看三个可能翻车的地方

| # | 事实 | 后果 | 我的处理 |
|---|---|---|---|
| R1 | `AppModule.getDb()` 里数据库文件名 = `context.getString(R.string.app_name)` | 改应用名会**换一个数据库文件名**，用户已有账户全部"消失"（其实是新建了空库） | 索引名改成硬编码常量 `"KeyPass"`，与显示名解耦。这条必须做，否则改名前功尽弃 |
| R2 | 现有 `keyPassPassword` 是任意长度字符串 | 锁改成 6 位纯数字后，**老用户输不进去**，直接锁死 | 走"旧密码登录 → 强制设置 6 位 PIN"的一次性升级流程。见 Q1 |
| R3 | 指纹解锁是系统 `BiometricPrompt` 弹窗 | 弹窗样式是系统的，**我们改不了**（想要圆形液态玻璃只能做在数字键盘上） | 只能控制"什么时候弹、失败几次后不弹"，外观不动 |

另外一个前置事实：**上一轮互联模块的改动全部未提交**（20 个修改 + 5 个新增）。push 前必须一起提交，否则推上去的是残缺版本。

---

## 1. 需求逐条落地方案

### 1.1 编辑账户「更多」删除附注

- 文件：`ui/detail/AccountDetailPage.kt` 第 617–629 行
- 删掉 `notes` 那个 `GlassTextField`。`更多` 分组保留「网站」（site）+「标签」（tags）+ 标签胶囊
- `AccountModel.notes` 字段**保留**，不删列 —— 旧数据还能靠搜索命中，且备份兼容。只是不再有输入入口
- 影响：主页搜索仍按 notes 匹配（无害）

### 1.2 主页第一个卡片与搜索框拉开距离

- 文件：`ui/home/components/AccountsList.kt` 第 79 行
- `contentPadding = PaddingValues(bottom = 100.dp)` → `PaddingValues(top = 14.dp, bottom = 100.dp)`
- 只作用于有数据态。空态 `NoDataFound()` 是居中布局，不受影响

### 1.3 应用锁改为 6 位数字 + 指纹，PIN 键盘 + 圆形液态玻璃

一个 PIN 键盘组件要同时服务三个场景：创建、确认、登录。改密码页也复用。

| 新增/改动 | 说明 |
|---|---|
| 新建 `ui/style/PinKeypad.kt` | `PinDots`（6 个圆点，已输入实心、未输入空心，错误时整排抖动 300ms）+ `PinKeypad`（3×4 网格：1-9 / 空 / 0 / 退格） |
| 按钮视觉 | 每个键 72dp 圆形，填充 `GlassColors.ChipFillStrong`（半透灰白）+ 顶部圆角柔光渐变层模拟液态玻璃厚度，无边框，按下缩放 0.94；数字 24sp Medium，退格用图标 |
| 键盘整体 | 键间 18dp 间距，底部留 `navigationBarsPadding()`，不放背景板（浮在页面渐变上） |
| `ui/auth/AuthScreen.kt` | 登录态、创建态、确认态全部改用 `PinDots` + `PinKeypad`，去掉 `PasswordInputField`。输满 6 位自动提交，不设"继续"按钮 |
| 新建 `ui/auth/components/PinLength.kt` | 常量 `PIN_LENGTH = 6`，全局唯一来源 |
| `ui/changePassword/ChangePassword.kt` | 老密码 / 新密码 / 确认 三段也换 PIN 键盘（该页现在是三个文本框） |
| 校验 | 只接受 `0-9`；6 位固定长度；确认不一致提示"两次输入不一致"并清空重输 |
| 创建时可以开关指纹 | 创建 PIN 成功后弹一次性询问"是否开启指纹解锁"（若设备支持），替代现在去设置里手动开 |

### 1.4 指纹优先 + 失败 5 次降级

- 文件：`ui/auth/AuthScreen.kt` + `ui/auth/components/BiometricPrompt.kt`
- 现有逻辑：指纹是登录页右下角一个按钮，**必须手动点**。改成：
  - `AuthState.Login` 且 `isBiometricEnable` 且 `canAuthenticate == SUCCESS` → **进入页面即自动弹指纹**（`LaunchedEffect` 一次，不重复弹）
  - 数字键盘同时可见，指纹成功直接进主页，用户也可以直接敲 PIN
- 失败计数：
  - `BiometricPrompt.AuthenticationCallback.onAuthenticationFailed()` 是"单次不匹配、弹窗不关"，在此累加
  - 累计 5 次 → 主动 `prompt.cancel()` → 记 `biometricFailedCount = 5` → 本次启动不再自动弹，只留 PIN
  - 计数写在内存（`rememberSaveable`），**杀掉进程重开就重置** —— 你要不要跨进程持久化见 Q2
  - `onAuthenticationError`（用户取消、系统锁定）不计数，只关弹窗
- 设置页指纹开关旁增加副标题："连续失败 5 次需用数字密码解锁"

### 1.5 胶囊再灰一点

- 文件：`ui/style/GlassStyle.kt` 第 74–76 行

| token | 现在 | 改为 |
|---|---|---|
| `ChipFill` | `0x2E6B7280` | `0x4A6B7280` |
| `ChipFillPressed` | `0x3D6B7280` | `0x5C6B7280` |
| `ChipFillStrong` | `0x3A6B7280` | `0x556B7280` |

- 仍是同一色相（#6B7280，中性灰），只提透明度 2E→4A（约 18%→29%），保持低饱和。一次改三处，编辑页 / 主页卡片 / 筛选胶囊 / 互联页同步生效
- 如果装上还是偏淡，只调这三个数

### 1.6 反馈邮箱

- 文件：`ui/settings/MySettingsFragment.kt` 第 242 行
- `"yogeshpaliyal.foss@gmail.com"` → `"silvaronsun@gmail.com"`
- 主题沿用 `R.string.feedback_to_keypass`，不改

### 1.7 删除「分享」

- 删 `MySettingsFragment.kt` 第 244–250 行的 `share` preference
- 顺带清理 `IntentNavigation.ShareApp`（`ui/redux/actions/IntentNavigation.kt`）与中间件分支（`IntentNavigationMiddleware.kt` 第 38 行）—— 全项目只有设置页一个入口，删干净不留死代码
- `R.string.share` / `share_desc` 保留在 strings 里（不影响编译，避免动 xml 引入风险）

### 1.8 删「关于我们」，换成「自动更新」开关

- 删 `ui/about/AboutScreen.kt`、`AboutState`、`DashboardComposeActivity` 里的路由分支、设置页 `about_us` preference、`IcostSettingsRow` 里 `about_us` 的紫色 tint 分支
- 新增 preference `PreferenceType.AUTO_UPDATE`，标题「自动更新」，副标题显示开关状态 + 上次检查时间
- `UserSettings` 加两个字段：`autoUpdateEnabled: Boolean = true`、`lastUpdateCheckTime: Long? = null`
- **开关是真开关，但检查逻辑必须如实**：仓库 `344146150/KeyPass_Refine` 是私有仓库，匿名 GitHub API 返回 404，**没法做真实在线检查**。见 Q3

### 1.9 应用名改为「饺子的保险库」

- `app/src/release/res/values/strings.xml`：`KeyPass` → `饺子的保险库`
- `app/src/debug/res/values/strings.xml`：`Staging KeyPass` → `饺子的保险库（调试）`
- `app/src/pro/res/values/strings.xml`：`KeyPass Pro` → `饺子的保险库 Pro`
- **必须同步**：`common/.../di/module/AppModule.kt` 第 32 行 `val dbName = context.getString(R.string.app_name)` → `const val dbName = "KeyPass"`。这是 R1
- 桌面图标名跟着变，`ic_launcher` 图标不动

### 1.10 版本号 + push

- `app/build.gradle.kts`：`versionCode = 2500`、`versionName = "2.5.0"`
- 提交范围：上一轮互联模块 + 本轮全部改动，分两个 commit（`feat: 互联模块` / `release: 2.5.0`）便于回滚
- push 到 `origin master`（`https://github.com/344146150/KeyPass_Refine.git`）。已确认 `git ls-remote` 能通，凭据有效
- 提交前跑一次 `:app:assembleFreeDebug`，APK 一并产出

---

## 2. 执行顺序（按依赖排，每步可单独编译）

| 阶段 | 内容 | 依赖 |
|---|---|---|
| P0 | `dbName` 解耦（R1）+ 应用名三处 + 版本号 | 无。先做，否则改名即丢数据 |
| P1 | 胶囊三色 token + 主页列表 top padding + 删附注输入框 | 无 |
| P2 | `PinKeypad.kt` + `PinDots` + `PIN_LENGTH` | 无 |
| P3 | `AuthScreen` 三段改 PIN + 验证逻辑 | P2 |
| P4 | 指纹自动弹 + 5 次失败降级 | P3 |
| P5 | `ChangePassword` 改 PIN | P2 |
| P6 | 设置页：删分享、删关于、加自动更新、改邮箱 | P0（要 BuildConfig 版本号） |
| P7 | `UserSettings` 加字段 + 自动更新开关落地 | P6 |
| P8 | 构建 + 提交 + push | 全部 |

---

## 3. 必须你决定的 4 个点

### Q1｜老密码怎么办（最重要）

你现在的锁是任意长度字符串。改成 6 位数字，老密码输不进去。

| 选项 | 做法 | 代价 |
|---|---|---|
| **A（推荐）** | 升级后首次打开仍显示旧文本框输入原密码，登录成功后**强制**进入"设置 6 位 PIN"页，设完即完成迁移；此后只走 PIN | 多一次引导，但最终状态统一干净 |
| B | 登录页自动识别：存的是 6 位数字就用 PIN，否则永久保留旧文本框 | 零改动，但"只能数字"这条永远不成立 |
| C | 直接只允许 PIN | 老用户锁死，不可接受 |

### Q2｜指纹失败 5 次的计数范围

- **A（推荐）**：只本次启动内有效，杀掉 App 重开重置。符合"防手滑"的直觉
- B：持久化，失败满 5 次后必须输 PIN 才重置。更安全，但重启手机也要先输 PIN

### Q3｜「自动更新」到底要做到什么程度

仓库私有，匿名 API 404，真实在线检查做不了。

| 选项 | 语义 | 诚实度 |
|---|---|---|
| **A（推荐）** | 开关控制"启动时检查更新"；检查源 URL 从 `local.properties` 读进 `BuildConfig.UPDATE_CHECK_URL`，默认空。空时开关可切换、点检查显示"未配置更新源"，不假装成功 | 开关是真的，功能等接上源就通 |
| B | 纯 UI 开关，只存偏好，检查函数留空 | 就是个摆设，点了显示"已是最新版本"属于骗人 |
| C | 接 GitHub Releases API + 你把 Personal Access Token 填到 `local.properties`，真能检查私有仓库版本 | 真能用，但每次换 token 麻烦，且 token 落在本地文件有泄露风险 |

### Q4｜PIN 输入时的「确认」步骤

- **A（推荐）**：6 位输满自动提交，创建时输两遍（输入 → 再输一遍）。少一个按钮，手感最接近系统锁屏
- B：输满后显示"继续"按钮再提交。多一步，误触少

---

## 4. 验收清单

- [ ] 改名后旧账户仍在（R1 验证：升级前后账户数一致）
- [ ] 老密码用户能通过升级引导设出 6 位 PIN，设完能用 PIN 登录
- [ ] 创建 PIN：输两遍不一致会提示并清空
- [ ] 输错 PIN 有抖动 + 错误提示
- [ ] 开启指纹后打开 App，指纹自动弹出；连错 5 次后不再弹，只留 PIN 键盘
- [ ] 指纹成功直接进主页
- [ ] 编辑账户「更多」里没有附注栏，网站和标签还在
- [ ] 主页第一个卡片与搜索框之间有 14dp 空隙
- [ ] 胶囊比 2.0.0 明显更灰，仍不发黑
- [ ] 设置里没有「分享」「关于我们」，有「自动更新」开关且状态可持久化
- [ ] 反馈邮件收件人为 `silvaronsun@gmail.com`
- [ ] 桌面图标名显示「饺子的保险库」，设置页版本显示 2.5.0
- [ ] `git push` 成功，远端 master 顶部是本轮提交

---

## 5. 本次不做的

- 不改 `AccountModel.notes` 字段（只去掉输入入口）
- 不改指纹弹窗外观（系统组件）
- 不接真实更新服务器（见 Q3）
- 不动 `ic_launcher` 图标资源

---

## 6. 执行结果（2026-11-29）

| 项 | 状态 | 落地位置 |
|---|---|---|
| 应用名「饺子馅儿」 | 完成 | `app/src/{debug,release,pro}/res/values/strings.xml` |
| 桌面图标（手绘猫） | 完成 | 5 个密度 × 3 类 webp + adaptive xml，背景色 `#FCE4CB`；移除 monochrome |
| 库名解耦 `dumplings*` | 完成 | `AppModule.resolveDbName()` + `migrateLegacyDbFiles()`（含 -wal/-shm/-journal，跨变体兜底） |
| 6 位数字 PIN 键盘 | 完成 | `ui/style/PinKeypad.kt`（`PIN_LENGTH`、`PinDots`、`PinKeypad`） |
| 锁屏 / 建锁 / 迁移 | 完成 | `ui/auth/AuthScreen.kt` |
| 指纹优先 + 5 次降级 | 完成 | `ui/auth/components/BiometricPrompt.kt`（`failLimit`、主动 cancel） |
| 改密码改三步 PIN | 完成 | `ui/changePassword/ChangePassword.kt` |
| 删附注栏 | 完成 | `AccountDetailPage.kt`（字段 `notes` 保留） |
| 首卡与搜索框 14dp | 完成 | `AccountsList.kt` contentPadding top |
| 胶囊加深 | 完成 | `GlassStyle.kt` ChipFill 0x2E→0x4A |
| 反馈邮箱 | 完成 | `MySettingsFragment.kt` → silvaronsun@gmail.com |
| 删「分享」 | 完成 | 设置项 + `IntentNavigation.ShareApp` + 中间件分支 |
| 删「关于我们」+ 自动更新 | 完成 | 删 `ui/about/`、`AboutState`；新增 `UpdateChecker.kt`、`PreferenceType.AUTO_UPDATE` |
| 版本 2.5.0 / 2500 | 完成 | `app/build.gradle.kts` |
| push | 完成 | `0844613` + `dc8a338` → origin/master |

### 与原 PRD 的偏差

1. **一次提交而不是两次**：互联模块与 2.5.0 修改落在同一批文件（`AccountDetailPage`、strings、DbDao、build.gradle），无法干净拆分，合并为 `0844613`，回滚基线仍是 `1719f9b`。
2. **debug 包显示名不带后缀**：原计划「饺子馅儿（调试）」，按需求统一为「饺子馅儿」。
3. **新增 INTERNET 权限**：更新检查需要；除此之外应用不发起网络请求。
4. **旧密码迁移改为「先按变体、再兜底」**：只按当前变体找旧库，换变体安装会读空库。

### 未验证

emulator-5554 全程 offline，本轮只做到编译 + 打包 + APK 元数据校验。以下需要真机确认：
- 液体玻璃按键的实际观感与触感
- 旧库文件迁移是否成功（升级后账户数是否一致）
- 指纹 5 次失败降级的实际行为
- 猫图标在各 launcher 下的裁切
