# PRD：互联模块 + 编辑账户页改版

- 版本：v1（待确认）
- 范围：`app` 模块 UI + `common` 模块数据层
- 目标：下线"生成密码"Tab，用"互联"替代；编辑账户页改为内嵌标题式输入 + 灰色胶囊 + 链接行；建立账户与第三方平台的双向关联。

---

## 0. 你的原始表述 → 规范化条目

| 原话 | 规范化为 |
|---|---|
| 编辑账户每个圆形胶囊标签颜色加灰一点，和半透奶白底有差异，但保持低饱和 | R1-1：胶囊底色 token 改为中性灰低透明度，全应用统一 |
| 将"标签"这行改为"链接"，但圆形胶囊别删，胶囊右侧给一个下拉箭头（点胶囊后半部分也能触发） | R1-2：模块标题文案改「链接」，胶囊右侧加 chevron，整条可点击展开 |
| 点击之后出现"互联"里面已添加的账户信息 | R1-3：展开区列出与该账户同平台的所有互联账户 |
| 主页界面的标签效果保留，色调和编辑账户的一样；第一个标签距离下调一点 | R2：主页胶囊换同一灰调；胶囊行顶部间距 +6dp |
| 每个大标题下的灰色小标题嵌入到标题里面；输入时渐变消失，清空时渐变出现 | R3：字段名改为输入框内嵌占位（floating label），占位随内容有无淡入淡出 |
| 生成密码功能注释掉（保留但不使用），替换为"第三方关联"，底部导航写"互联" | R4-1：Dock 第二项 → 互联；生成密码代码保留、路由断开 |
| 点开"互联"正中心出现比普通导航栏大一点的加号 | R4-2：空状态中央 88dp 圆形加号 |
| 点击加号从下往上滑出卡片，顶部超级圆角、底部不圆角，占屏 80%–90% | R4-3：88% 屏高上滑浮层，顶部 44dp 圆角，底部方角 |
| 胶囊卡片分"国内账户""国外账户"两组，细长灰色横线分隔，左边圆形首字图标 | R4-4：两组分组列表 + 0.5dp 分隔线 + 32dp 首字圆 |
| 点某个标签调用"编辑账户"，但只有账户标签、密码标签 | R5：详情页 compact 模式，只渲染 2–3 个字段 |
| 同一平台可加多个账户 | R5-2：不加唯一约束，靠自增 id 区分 |
| 已添加账户：图标+平台名同一个圆形胶囊；点击自适应展开成卡片，卡片内小胶囊显示账户名称和账户名 | R6：平台聚合胶囊 → 展开卡片 → 账户小胶囊 |
| 双向链接：编辑账户里"互联"胶囊栏点开能看到该账户下面管理的所有账户 | R7：同一 provider 双向可查、可跳转 |

---

## 1. 现状（代码事实，作为改造基线）

| 项 | 现状 |
|---|---|
| Tab 结构 | `KeyPassBottomBar` 硬编码 3 项：主页 / 生成密码 / 设置，均发 `NavigationAction(state, clearBackStack = true)` |
| Dock 右侧 | 另有 56dp 白色圆形 `+`（testTag `btnAdd`）→ `AccountDetailState()` |
| 详情页 | `AccountDetailPage` 全屏页 + 居中 `GlassPanel`；字段结构 = `GlassSection(大标题)` + `GlassTextField(label = 小标题)` |
| 胶囊 | `GlassColors.ChipFill = 0x66FFFFFF`（白 40%），在 `PanelTint = 0xB3FFFFFF` 上几乎无对比 |
| 数据 | `AccountModel`：id / title / uniqueId / username / password / secret / site / notes / tags / type；DB v8，SQLCipher 加密，迁移在 `AppModule` 手写 |
| 主页 | `AssistChip` 只在有 tag 筛选时出现；账户卡片不显示 tags |

---

## 2. 需求详述

### R1 编辑账户页：胶囊配色 + 「链接」行

**R1-1 胶囊加灰**
- 新增/修改 token（`GlassStyle.kt`）：
  - `ChipFill = Color(0x2E6B7280)`（中性灰，约 18% 不透明度）
  - `ChipFillPressed = Color(0x3D6B7280)`
  - 不加描边，文字仍 `TextPrimary`
- 影响范围：编辑页所有胶囊（生成 / 扫码 / 标签 / 二维码弹窗），主页筛选胶囊。
- 验收：在奶白面板上能看出胶囊轮廓，但不显"脏"、不抢标题层级。

**R1-2 「标签」→「链接」**
- 模块标题文案：`detail_section_tags`（标签）→ 新增 `detail_section_links`（链接），不改动原字符串以免影响备份/其他语言。
- 该行改为一条 disclosure 控件：
  ```
  [ ○ 平台首字  平台名  ⌄ ]        ← 胶囊整体可点（含右侧箭头）
  ```
- 点击行为：胶囊 + 箭头同时触发展开（命中区域覆盖整行，不是只有箭头）。
- 展开动效：`animateFloatAsState` 控制箭头 0°→180°（220ms），内容 `AnimatedVisibility(expandVertically + fadeIn)`。
- 展开内容（R1-3）：该账户同 `provider` 下的所有账户，每条一个小胶囊「账户名称 · 账号」；点击跳 `AccountDetailState(accountId)`。
- 空态：未关联时胶囊显示「未关联」，展开显示一行灰色提示「在互联页添加后会出现在这里」。

**R1-3 与互联互通**
- 数据来源与 R7 同一份：`AccountModel.provider`。

### R2 主页胶囊统一

- 胶囊改用与编辑页相同的 `GlassColors.ChipFill` 灰调：把主页 `AssistChip` 替换为 `GlassChip`（带关闭图标）。
- 间距：胶囊行 `padding(vertical = 8.dp)` → `padding(top = 14.dp, bottom = 8.dp)`（首标签下移 6dp）。
- 账户卡片若展示 tags，也用同一胶囊（当前未展示，本次不改卡片结构）。

### R3 字段标题内嵌（floating label）

**改造后结构**
```
[ 分组大标题 「账户」 ]                    ← 保留，18sp Bold
┌──────────────────────────────┐
│  账户名称                      │        ← 空值时：占位文字（16sp，TextTertiary）
└──────────────────────────────┘
```
- 删除字段上方独立的 12sp 灰色小标题行，字段名进入输入框内部作为占位。
- 动效：`value` 由空 → 非空：占位 alpha 1→0（180ms，`FastOutSlowIn`）；非空 → 空：0→1（220ms）。
- 输入框高度：`minHeight = 56.dp`，水平 padding 16dp，垂直 15dp。
- 冲突规则：字段自带 `hint`（如 `TOTP`、`https://`）时，占位优先显示字段名，hint 不再显示（避免一行两段灰字）。
- 密码框、备注多行框同样适用；多行框占位顶部对齐。
- 分组标题保留（账户 / 密码与密钥 / 链接 / 更多）；单字段分组（链接）的标题即控件自身。

### R4 底部导航：生成密码 → 互联

**R4-1 下线生成密码**
- `KeyPassBottomBar` 第二项：图标 `Icons.Outlined.VpnKey` → `Icons.Outlined.Link`，文案「互联」，路由 `InterconnectState()`，仍 `clearBackStack = true`。
- `PasswordGeneratorState`、`GeneratePasswordScreen`、`GeneratePasswordContent` 文件全部保留；`CurrentPage` 中的 `is PasswordGeneratorState ->` 分支保留但加注释「已下线，Tab 不再可达」。
- `AccountDetailPage` 顶栏「密码配置」按钮（`Icons.Rounded.Password`）一并注释，避免进入不可达页面。
- 编辑页「生成」胶囊（随机密码）保留 —— 它是功能，不是 Tab 页面。

**R4-2 互联页骨架**
- 新 `InterconnectState : ScreenState(showMainBottomAppBar = true)`。
- 顶部：`statusBars` 留白 + 标题「互联」26sp Bold + 副标题「同一个平台的多个账号，收在一起」13sp 灰。
- 空状态：屏幕正中 88dp 圆形加号（白 0.92、软阴影、灰色 + 图标 32dp），下方一行提示「添加第一个互联账户」。
- 有数据：平台聚合列表（R6），加号缩为 56dp 圆形、固定在右上角（不遮挡列表）。

**R4-3 平台选择浮层**
- 触发：点加号。
- 形态：自绘浮层（非 Material BottomSheet），底部对齐，高度 = 屏高 × 0.88；顶部圆角 44dp、底部 0 圆角；从 `Offset(0, height)` 滑入（320ms `FastOutSlowIn`），关闭反向 260ms。
- 背景遮罩 `Color(0x33000000)`，点击遮罩关闭；返回键关闭（`BackHandler`）。
- 顶部 36×4dp 灰色把手条 + 标题「添加互联账户」。

**R4-4 两组平台列表**
- 「国内账户」：QQ、微信、百度、抖音、小米、华为、钉钉、飞书、京东、微博
- 「国外账户」：谷歌、苹果、微软、Meta、X、GitHub
- 组标题：14sp Bold、`TextPrimary`、左对齐、与卡片间距 10dp。
- 组容器：圆角 28dp、白 0.60、无描边；行高 52dp，左右 16dp。
- 行内：32dp 圆形（灰 0.10 底 + 首字 `Q`/`微`/`G`，14sp Medium）→ 12dp 间距 → 名称 15sp。
- 行间分隔：0.5dp 细线 `Color(0x14000000)`，左缩进 60dp（从文字左边缘起），不贯穿整行。
- 底部 `navigationBarsPadding`，列表可滚动（国外组超出时）。

### R5 平台 → 编辑账户（compact 模式）

- `AccountDetailState` 增加 `provider: String? = null`；新建时 `AccountModel(provider = provider)`。
- compact 判定：`provider != null`。
- compact 下渲染：
  - 「账户」分组：账户名称（title）+ 账号（username）—— **待确认 Q1**
  - 「密码」分组：密码（password）+ 生成胶囊
  - 隐藏：密钥 / 链接 / 更多（网站、备注）
  - 顶栏隐藏：删除、二维码；保留返回 + 保存
- 面包屑：返回时回到互联页并保持该平台卡片展开。
- 同平台多账户：无唯一性限制，`insertOrUpdateAccount` 走 REPLACE 但 id 为 null 时自增。

### R6 互联页账户聚合

- 平台聚合胶囊（每个已绑定平台一条，56dp 高，全宽）：
  ```
  [ (Q)  QQ  ·  3 个账户            ⌄ ]
  ```
  圆形首字 + 平台名 + 账户数 + chevron。
- 点击：`animateContentSize()` + `AnimatedVisibility` 展开为卡片（圆角 28dp，白 0.72），卡片内小胶囊（36dp 高，胶囊 999）：
  ```
  [ 我的QQ  ·  12345@qq.com ]
  ```
- 小胶囊点击 → `AccountDetailState(accountId, provider)` 完整编辑页（非 compact）。
- 空平台不显示。

### R7 双向链接

| 方向 | 入口 | 展示 |
|---|---|---|
| 平台 → 账户 | 互联页平台胶囊展开 | 该平台下全部账户 |
| 账户 → 平台 | 编辑页「链接」行展开 | 同平台全部账户（含自己，自己标灰不可点） |

同一 `provider` 值驱动两处，无冗余表。

---

## 3. 数据模型

```kotlin
@ColumnInfo(name = "provider")
@SerializedName("provider")
var provider: String? = null   // 平台 key，null = 普通账户
```

- `AppDatabase`：`DB_VERSION_9 = 9`。
- 迁移（`AppModule`）：
  ```kotlin
  builder.addMigrations(object : Migration(DB_VERSION_8, DB_VERSION_9) {
      override fun migrate(database: SupportSQLiteDatabase) {
          database.execSQL("ALTER TABLE `account` ADD COLUMN `provider` TEXT DEFAULT NULL")
      }
  })
  ```
- DAO 新增：
  ```kotlin
  @Query("SELECT * FROM account WHERE provider IS NOT NULL ORDER BY title ASC")
  fun getLinkedAccounts(): LiveData<List<AccountModel>>
  ```
- 备份兼容：`Gson` 反序列化缺字段 → null，旧备份导入后退化为普通账户，无需改 `DbBackupRestore`。

平台 key 常量（新文件 `ui/style/Providers.kt`）：

```kotlin
data class Provider(val key: String, val label: String, val initial: String, val group: Int)
// 国内：qq/wechat/baidu/douyin/xiaomi/huawei/dingtalk/feishu/jd/weibo
// 国外：google/apple/microsoft/meta/x/github
```

---

## 4. 修改顺序（严格按依赖，每阶段可独立编译）

| 阶段 | 内容 | 文件 | 完成标志 |
|---|---|---|---|
| **P0** | 本 PRD 确认 | docs/ | 你点头 |
| **P1** | 数据层：provider 字段 + v9 迁移 + DAO 查询 | `common/data/AccountModel.kt`、`common/AppDatabase.kt`、`common/di/module/AppModule.kt`、`common/db/DbDao.kt` | 编译过，旧库可正常打开 |
| **P2** | 样式基座：灰胶囊 token、内嵌 label 版 `GlassTextField`、带 chevron 的 `GlassChip`、平台常量表 | `ui/style/GlassStyle.kt`、`ui/style/Providers.kt` | 视觉改动上线，编辑页立刻生效 |
| **P3** | 编辑页：内嵌标题、链接行+展开、compact 模式、注释密码配置按钮 | `AccountDetailPage.kt`、`AccountDetailState.kt`、strings | 普通新建/编辑/compact 三种形态可跑 |
| **P4** | Tab 替换：Dock 第二项 → 互联，生成密码路由断开 | `KeyPassBottomBar.kt`、`DashboardComposeActivity.kt`、`InterconnectState.kt` | 三 Tab 可达，生成密码不可达但代码在 |
| **P5** | 互联页：标题、空态大加号、平台聚合列表 | `ui/interconnect/InterconnectScreen.kt` | 空态可见，数据为空时不崩 |
| **P6** | 平台选择浮层：88% 上滑卡片、两组列表、分隔线 | `ui/interconnect/ProviderPicker.kt` | 加号能开合，列表可滚 |
| **P7** | 添加闭环：选平台 → compact 编辑 → 保存 → 回互联且卡片展开 | P3+P5+P6 串联 | 同平台可加多个账户 |
| **P8** | 双向链接：链接行读取同平台账户，点击互跳 | `AccountDetailPage.kt` | 两方向数据一致 |
| **P9** | 主页胶囊灰调 + 首标签间距 | `Homepage.kt` | 与编辑页同色 |
| **P10** | 编译、打包、自测清单过一遍；同步 androidTest 中受影响的断言 | `:app:assembleFreeDebug`、`app/src/androidTest/...` | APK 产出 + 手工验收 |

依赖关系：P1 → P3/P5/P7；P2 → P3/P6/P9；P4 → P5；P7 依赖 P3+P5+P6。

---

## 5. 验收清单

- [ ] 编辑页每个胶囊能看出与奶白底的层次差，整体仍是低饱和
- [ ] 「标签」变「链接」，点胶囊任意位置（含箭头）都能展开
- [ ] 展开能看到同平台账户，点击可跳转
- [ ] 字段小灰标题消失，字段名进输入框；输入后占位淡出，清空后淡入
- [ ] Dock 三项：主页 / 互联 / 设置；生成密码点不到
- [ ] 互联页空态中央 88dp 加号
- [ ] 加号 → 88% 上滑卡片，顶圆底方，点遮罩/返回键可关
- [ ] 两组平台、0.5dp 分隔线、首字圆占位
- [ ] 选 QQ → 只出现账户/密码字段 → 保存 → 互联页出现 QQ 胶囊
- [ ] 同 QQ 再加一个，数量变 2，展开两条
- [ ] 编辑页链接行能看到同平台其他账户
- [ ] 主页胶囊与编辑页同色，首标签下移
- [ ] 旧数据升级后不丢、不崩

---

## 6. 风险

1. **SQLCipher 迁移**：数据库是加密的，`ALTER TABLE` 必须走 `builder.addMigrations`，不能 `fallbackToDestructiveMigration`（会清库）。已在 P1 单列验证。
2. **`Modifier.blur` 在 API < 31 是空操作**：磨砂仍靠半透 + 柔光渐变 + 软阴影，观感接近但非真 backdropBlur。
3. **内嵌 label 与 testTag**：UI 测试用 `onNodeWithTag("accountName")` 定位输入框，改造后 tag 仍打在 `BasicTextField` 上，不断言 label 文本即可。
4. **生成密码注释的连带**：编辑页密码生成胶囊仍调用 `PasswordGenerator`（common 工具），与 `GeneratePasswordScreen` 无耦合，可安全保留。
5. **88% 浮层 + 键盘**：浮层内是纯列表，不弹键盘；若后续加搜索框需重算 `imePadding`。

---

## 7. 待确认（阻塞执行）

| # | 问题 | 我的建议 |
|---|---|---|
| Q1 | compact 编辑页到底几个字段？「账户标签、密码标签」若只有 2 个，卡片就没"账户名"可显示 | 3 个：账户名称 / 账号 / 密码。若坚持 2 个，卡片副标题显示账号空 → 只显示名称 |
| Q2 | 「主页界面的标签效果」指哪个？当前主页只有 tag 筛选胶囊，账户卡片不带标签 | 按"筛选胶囊"处理，并统一灰调 |
| Q3 | 原「标签」分组里的自由标签输入框（逗号分隔）怎么办？ | 移到「更多」里保留，避免主页 tag 筛选功能失效 |
| Q4 | Dock 右侧那个 56dp 白色 `+` 还留吗？互联页已有中央大加号 | 保留（快速加普通账户），与互联加号职责分开 |
| Q5 | 分组大标题（账户 / 密码与密钥）保留吗？还是连标题一起做成内嵌占位？ | 保留分组标题，只把字段级小标题内嵌 |
| Q6 | 平台名中文硬编码还是走 strings？ | 走 strings（zh 主，en 兜底），后续接真实图标只换 `initial` 为 drawable |

---

## 8. 确认结果与执行记录（2026-11-29）

| # | 结论 | 落地方式 |
|---|---|---|
| Q1 | compact 就 2 个字段：账号 + 密码 | 字段名即标题，连分组标题都不叠（避免"账号"出现两次）；保存时 title 用账号兜底，保证互联页卡片有主标题 |
| Q2 | 「主页界面的标签」= 账户卡片 | 账户卡片新增 tags 胶囊（`GlassColors.ChipFill` 同色，11sp 小号），首个胶囊前留 8dp |
| Q3 | 自由标签输入框保留 | 挪到「更多」分组末尾，主页 tag 筛选仍可用 |
| Q4 | Dock 右侧 `+` 保留 | 仍指向普通账户新建（`AccountDetailState()`） |
| Q5 | 分组大标题保留 | 完整形态保留 4 个分组标题，只把字段级小标题内嵌 |
| Q6 | 平台名走 strings | 16 个 `provider_*` 字符串，中英各一份；`Providers` 只存 key + labelRes + 首字 |

**与 PRD 的偏差（执行时修正）**

1. compact 判定改为 `provider != null && id == null`。原设计只看 provider，会导致"从互联点开已有账户"也变成两字段，用户改不了标签/备注。现在只有新建才 compact。
2. 平台选择浮层的面板本身加了无反馈点击拦截，否则点面板空白处会穿透到遮罩、把浮层误关。
3. 主页筛选胶囊从 Material `AssistChip` 换成 `GlassChip`，否则同为"标签"但两处色调不一致。

**已完成阶段**：P1–P9 全部实现，`:app:assembleFreeDebug` 通过，产物 `app/build/outputs/apk/free/debug/app-free-debug.apk`。
**未验证**：真机/模拟器观感（emulator-5554 持续 offline），只做到编译与打包。

