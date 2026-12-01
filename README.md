# 饺子馅儿 / dumplings-volt

> 一个本地离线运行的 Android 密码管理器。凭据只存在手机本地一个 SQLCipher 加密库里，不注册、不联网同步、不依赖任何服务器。
>
> 仓库名 `dumplings-volt`，应用显示名「饺子馅儿」，包名 `com.silviticas.dumplings`。

<p align="left">
  <img alt="version" src="https://img.shields.io/badge/version-4.0.2-blue">
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-23-green">
  <img alt="license" src="https://img.shields.io/badge/license-MIT-black">
</p>

---

## 它解决什么问题

**1. 同一平台的账号太多。** 微信、QQ、钉钉、飞书各挂两个以上账号（工作号、私人号、小号），常规密码管理器只能一条记录一个账号平铺，找起来靠翻列表。本项目加了「互联」页：按第三方平台聚合，一个平台下挂多个账号，账户与平台双向可查可跳。

**2. 密码管理器要求你信任它的服务器。** 本项目没有账号体系，没有云端，备份文件由你自己保管（可加密），整库密钥只在本机。

所以定位不是通用密码管理器，而是**单人自用、单机存储、按平台归档的本地凭据本**。

## 功能

| 功能 | 说明 |
|---|---|
| 账户管理 | 标题 / 账号 / 密码 / 站点 / 备注 / 标签 / TOTP 密钥 |
| 主页 | 内置 16 个平台（国内 10：QQ、微信、百度、抖音、小米、华为、钉钉、飞书、京东、微博；国外 6：Google、Apple、Microsoft、Meta、X、GitHub），另支持自建站点；一个平台可挂多个账号 |
| 互联 | 按 WiFi / 支付 / API 三个分类归档（`category` 字段，与主页的平台口径互相独立），分类下按第一个标签分组；三个分类各有自己的添加页 |
| 账号 | 全部账户按名称首字母分组，下游账户也在列表里，右侧挂绿色「绑」标 |
| 加密存储 | Room + SQLCipher 整库加密，密钥随机生成后存于本机私有偏好设置 |
| 应用锁 | 设备 PIN / 图案 / 生物识别 |
| 防截屏 | 主界面 `FLAG_SECURE` |
| 自动填充 | 实现 Android `AutofillService`，在系统输入框上方直接填充 |
| TOTP | 解析 `otpauth://` 二维码，生成动态口令 |
| 备份恢复 | 导出加密备份（文件名 `dumplings.keypass`，重复备份覆盖同一文件）、从备份恢复；自动备份在每次增改账户时写入指定目录 |
| 导入 | Chrome CSV、KeePass CSV、本应用备份 |
| 更新检查 | 可选，更新源留空则完全不走网络 |

## 与上游 KeyPass 的关系

本项目是 [KeyPass](https://github.com/yogeshpaliyal/KeyPass)（MIT）的衍生版本，不是汉化包。相对上游的实质改动：

- **视觉**：Material 3 默认风格 → iCost 风格（毛玻璃面板、奶白底、灰调胶囊、大圆角浮层），配色收敛到 `ui/style/` 下的 Palette 令牌
- **导航**：底部「主页 / 生成密码 / 设置」→「主页 / 互联 / 账号 / 设置」（`homepage` / `sorted` / `default` / `settings`），加号并入 Dock 右端，生成密码页代码保留但入口下线
- **新增互联模块**：`ui/interconnect/` + `ui/style/Providers.kt`，含自建站点与双向绑定
- **数据层**：数据库升到 v8，手写迁移；库文件名与显示名解耦，并保留旧文件搬运兜底
- **身份**：包名、签名、显示名全部替换为自有
- **更新检查**：新增可选的版本检查，更新源由本地配置决定

## 技术栈

Kotlin 2.0.21 · Jetpack Compose (Material 3) · AGP 8.10.0 / Gradle 8.14 · JDK 21 · Hilt · Room · SQLCipher · DataStore · 单 Activity + Navigation Compose（`ui/nav/`）

| 项 | 值 |
|---|---|
| applicationId | `com.silviticas.dumplings` |
| minSdk / targetSdk | 23 / 35 |
| versionName / versionCode | 4.0.2 / 4002 |
| 变体 | `free`（默认）、`pro`（`.pro` 后缀），debug 带 `.staging` 后缀 |

## 目录结构

```
app/              主应用：UI、导航、自动填充、导入导出、备份
common/           数据层：Room 实体与 DAO、SQLCipher、DI
baselineprofile/  Baseline Profile 生成模块（可选）
buildSrc/         依赖与版本集中声明
docs/             设计文档（prd-*）
gradle/           wrapper
```

## 构建

环境：**JDK 21**、Android SDK（`compileSdk 35`）。`local.properties` 里至少要有 `sdk.dir`。

> 注意：Android Studio 自带的 JBR 25 会让 Kotlin 2.0.21 编译器报 `IllegalArgumentException: 25.0.4`。在 Settings → Build → Build Tools → Gradle → **Gradle JDK** 里切到 21（或 17）。

```bash
export JAVA_HOME=<JDK21 路径>
./gradlew :app:assembleFreeDebug     # 调试包
./gradlew :app:assembleFreeRelease   # 发布包（需本地签名配置，见下）
```

### 签名

发布包使用仓库之外的私有密钥签名，参数从 `local.properties` 读取（该文件已忽略，不会入库）：

```properties
RELEASE_STORE_FILE=<绝对路径>/dumplings-release.jks
RELEASE_STORE_PASSWORD=<口令>
RELEASE_KEY_ALIAS=dumplings
RELEASE_KEY_PASSWORD=<口令>
```

四项缺失时自动退回 debug 签名，保证 clone 下来能编译，但产物不可用于升级已装应用。**keystore 与口令都不进仓库**；丢了就无法再给已安装用户发更新。

## 安装注意

- `free` 与 `pro` 的 applicationId 不同，是两个独立应用、各一份数据库，互不可见。换变体前先导出备份。
- 与上游 KeyPass 包名、签名均不同，**无法覆盖安装，也不能直升**；从 KeyPass 迁移必须走「旧版导出备份 → 装本应用 → 导入」。
- 首次安装建议先进设置授予自动填充服务权限，否则系统输入框上不会出现填充提示。

## 数据存放位置

```
/data/data/com.silviticas.dumplings/databases/
    dumplings.encrypted          # release
    dumplings_debug.encrypted    # debug
    dumplings_pro.encrypted      # pro
    *.encrypted-wal / -shm       # 附属文件，手工备份时要一起拷
```

库文件名由 `AppModule.resolveDbName()` 按变体决定，与显示名解耦——改显示名不会再指向一个新的空库。`migrateLegacyDbFiles()` 负责搬运历史命名的旧库文件。

## 网络行为

唯一发起网络请求的代码是 `ui/settings/UpdateChecker.kt`，只在用户手动点「检查更新」且 `BuildConfig.UPDATE_CHECK_URL` 非空时执行；未配置时会如实提示「未配置更新源」。

清单申请 `CAMERA`（扫码）、`INTERNET`（更新检查）与 `ACCESS_NETWORK_STATE`（读网络状态）。
最后这条是 WorkManager 评估网络约束时必须要的——它属普通权限，不弹授权框；
早先为了最小权限把它 `tools:node="remove"` 掉，结果打开自动更新后后台任务一评估约束就抛
`SecurityException`，4.0.2 起改成正常声明。

## 已知限制

- 只有整库加密，没有单条记录单独加密
- 导出仅自有格式；Chrome / KeePass 只支持导入，不支持反向导回
- 自签名证书，无法上架 Google Play（需 Play App Signing）

## 下载

见 [Releases](../../releases)。仓库只发布 release 包：debug 包 `android:debuggable=true`，`adb` 可以直接读应用私有目录，对存密码的应用等于把库和库口令一起敞开，因此不进发布物。

## 备份文件格式

`.keypass` 是加密后的 JSON。当前写入 v2 格式：

```
"DMBK" | 版本(1B) | IV(12B) | AES-GCM 密文 + 认证标签(16B)
├─ 每次备份重新取随机 IV，同样的内容不会产生同样的密文
└─ 认证标签让文件被改写、截断时直接报错，而不是解出一段被篡改的 JSON
```

v3.0 及更早导出的旧备份是 AES-CBC + 全零 IV、无文件头，仍可导入：解密时按文件头四个字节判定格式，不含魔数即走旧路径。**只保留读，不再写旧格式**——新备份一律 v2。

密钥是 16 字符随机串，首次备份时生成并提示你保存，存在 `user-settings.json`（由 Android Keystore 内的 AES 密钥封装）。丢了密钥，旧备份无法恢复；改用新口令重新导出一次即可轮换。

## 许可证

MIT。上游部分版权归原作者，本项目修改部分版权归本项目作者，见 [LICENSE](LICENSE)。
