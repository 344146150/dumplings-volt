# 饺子馅儿 v3.8.0

> 版本：3.8.0 / versionCode 3800
> 变体：`free`（默认）、`pro`（`.pro` 后缀）

这一版是一次**架构级重构 + 交互梳理**：把自研的 redux 状态管理换成官方 Navigation Compose，删掉一批死代码，下线 TOTP，并把账户的「上游／下游」绑定关系重新梳理了一遍。

---

## ✨ 架构重构：redux → Navigation Compose

原来这套自研的 redux（`ui/redux/`，20 个文件 + `redux-kotlin-compose` 依赖）整体下线，换成官方 **Navigation Compose**：

- **12 条路由**接替原来的 `ScreenState` 路由，页面切换、返回栈、参数传递全部交给 NavHost
- **账户数据留在 ViewModel 里**，不再把 ViewModel 塞进全局 state（原来的 `UpdateViewModalAction` 那套反模式）
- **Toast / 复制剪贴板改成普通函数**（`Context.showToast` / `copyToClipboard`），中间件删掉
- **弹窗与底部弹层改成页面本地状态**，全局 dialog 槽位由根组合持有
- 自动锁现在会**清空返回栈**——之前从锁屏按返回键能绕回已解锁的页面，这个漏洞顺手修了

## 🧹 死代码清理

- 删除 6 个无引用文件（含两个重复的导入器、一个未使用的底部导航栏、一个备份弹窗）
- `IcostStyle` / `IcostSettingsComponents` 更名为 `SimpleStyle` / `SimpleSettingsComponents`，相关组件同步改名
- `DialogState` / `ScreenState` 的残留引用点全部清理
- AGP 统一到 8.10.0，移除 `settings.gradle.kts` 里多余的 compose-dev 仓库

## 🔐 TOTP 功能下线

按 PRD-3.7.0 的反转分支执行，**彻底删除**而非保留：

- 删除 `TOTPHelper.kt` / `TokenCalculator.kt`
- `AccountModel` 去掉 `secret` 字段与 `getOtp()` / `getTOtpProgress()`
- **Room 升到 v13**：v12 → v13 迁移会重建 `account` 表并移除 `secret` 列（minSdk 23 不支持 `DROP COLUMN`，按重建表方式做）
- 老备份里的 `secret` 字段由 Gson 静默忽略

## 🏗️ 构建配置清理

- 根 `build.gradle.kts` 的 `buildscript {}` 块整体删除，插件统一走 `plugins {}`
- **ruler 插件迁入 `plugins {}`**：它官方至今没发布 plugin marker（README 里仍教 buildscript 写法），所以在 `settings.gradle.kts` 的 `pluginManagement.resolutionStrategy` 里把 id 显式映射到实现模块

## 🔗 绑定关系（上游／下游）重新梳理

- **「作为上游账号」开关只在互联页的编辑页出现**，从「账号」页进来的不再显示这个开关——绑定关系统一在互联那条线上管理
- **下游账户改到互联页的平台卡片里**：展开上游账户那一行，下游账户就在它下面；最多先显示 6 条，多余的折成「点击显示剩余 N 条」
- **下游账户跟随上游账户的平台归类**：下游账户自己多半没有 provider，按自己的平台归类会落进「无平台」而挂不到上游行下面；跟着上游走，它才会真正出现在上游账号的列表下面
- 解绑入口保留在子账户自己的编辑页（「衍生账号」行旁的 × 解绑）

## ✨ 动画优化：下游账户展开

展开动画原来是**逐条浮现**：每个下游账户行各自跑一次 360ms 入场动画 + 递增延迟，展开 6 行要等将近 700ms，6 个动画同时跑也容易掉帧；收起则是瞬间消失。

现在改为**容器高度动画**：

- 高度按行高**算出来**（不是测出来的），动画全程只有 1 个动画驱动
- 下游账户行不再各跑入场动画，一次到位
- **180ms · 线性曲线**，展开、收起、展开更多、箭头旋转共用同一条曲线
- 收起也有收尾动画，内容跟着缩回去而不是「啪」地消失

平台卡片入场时的逐条上浮效果按原样保留。

## 🐛 修复

- **修复从「账号」页切换时崩溃**：页面进入 NavHost 后 ViewModel 的所有者变成 NavBackStackEntry，默认 factory 无法注入 Hilt 依赖，改用 `hiltViewModel()` 后正常

## 📦 升级说明

- **数据库版本 v12 → v13**，首次启动会跑一次迁移（重建 `account` 表移除 `secret` 列），数据不受影响
- 签名未变，**可以覆盖安装升级**；`free` 与 `pro` 是两个独立应用，各自升级
- 升级前建议先在应用内导出一次备份
