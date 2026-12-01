# 饺子馅儿 v4.0.2

> 版本：4.0.2 / versionCode 4002
> 变体：`free`（默认）、`pro`（`.pro` 后缀）
> 数据库：与 4.0.1 相同（v16），升级不迁移

这是一个紧急修复版：4.0.0 / 4.0.1 打开「自动更新」后会崩溃。

---

## 🐞 崩溃：SecurityException: ACCESS_NETWORK_STATE

```
java.lang.SecurityException: ConnectivityService: Neither user 10360 nor current process
has android.permission.ACCESS_NETWORK_STATE
  at android.net.ConnectivityManager.getActiveNetworkInfo(...)
  at androidx.work.impl.background.greedy.GreedyScheduler...
```

**成因是一条自相矛盾的配置：**

1. 清单里用 `tools:node="remove"` 把 WorkManager 自带的 `ACCESS_NETWORK_STATE` 主动删掉了，
   追求的是"只申请 CAMERA 和 INTERNET"
2. 但周期任务又设置了 `NetworkType.CONNECTED` 约束
3. WorkManager 评估这个约束时要读网络状态，权限被删 → 抛 `SecurityException`
4. 异常发生在 WorkManager 的后台线程，没人接，进程直接崩

**为什么以前没爆：** 更早的版本在冷启动时会用组合里的默认值（开关为 `false`）去撤销周期任务，
任务从来没真正跑起来过，约束也就从没被评估。4.0.0 修掉那个 bug 之后，任务真的开始跑了，
这个坑才露出来。

### 修法（两处，互为保险）

- **清单正常声明 `ACCESS_NETWORK_STATE`**。这是普通权限，不弹授权框，也不涉及用户数据。
  保留它的另一个原因：已经装在用户手机上的旧版本，WorkManager 库里还存着带约束的任务，
  升级后到首次打开应用之间，那个旧任务仍可能被触发。
- **周期任务不再设置网络约束**。没有网络时 worker 会自己走到「失败」分支、不写任何东西，
  等下一个 24 小时周期即可，代价只是每 24 小时多醒一次。
- 顺带给排队动作包了 `runCatching`：WorkManager 未初始化之类的异常只记日志，不影响界面。

## ⚠️ 影响范围

只有**打开过「自动更新」开关**的设备会崩；开关关着不会排周期任务，也就不会触发。
升级到本版后恢复正常，无需清数据。

## 其他

无功能变更。4.0.1 的拖拽排序、左滑删除、Dock 顺序调整都保持原样。
