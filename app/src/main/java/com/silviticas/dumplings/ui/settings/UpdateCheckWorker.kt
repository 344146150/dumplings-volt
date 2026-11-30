package com.silviticas.dumplings.ui.settings

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.silviticas.common.utils.getUserSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

private const val UPDATE_WORK_NAME = "UpdateCheckWorker"

/**
 * 24 小时一次的后台版本检查。
 *
 * 这是全应用唯一会主动出网的行为，所以只在「自动更新」开关打开时才入队；
 * 开关关掉会立刻撤掉已排队的任务（见 [scheduleUpdateCheck]）。
 *
 * 查到结果只写进设置（[applyUpdateCheckResult]），不弹任何东西——
 * 真正的提示发生在下次 PIN 通过、进入首页时由「更新」胶囊承担。
 */
@HiltWorker
class UpdateCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val settings = applicationContext.getUserSettings()
        // 用户可能在排队之后把开关关了，这里再确认一次
        if (!settings.autoUpdateEnabled) return Result.success()

        when (val result = checkForUpdate()) {
            is UpdateResult.NewVersion, is UpdateResult.UpToDate ->
                applicationContext.applyUpdateCheckResult(result)
            // 未配置更新源 / 网络失败：什么都不写，等下一轮
            else -> Unit
        }
        return Result.success()
    }
}

/**
 * 让周期任务与开关保持一致。每次进首页都会调用一次：
 * 开着就（重新）排队，关着就撤销。
 */
fun Context.scheduleUpdateCheck(enabled: Boolean) {
    val workManager = WorkManager.getInstance(applicationContext)
    if (!enabled) {
        workManager.cancelUniqueWork(UPDATE_WORK_NAME)
        return
    }

    val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(24, TimeUnit.HOURS)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .build()

    // UPDATE：间隔或约束改了能生效，同时又不会每次启动都重置计时
    workManager.enqueueUniquePeriodicWork(
        UPDATE_WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}
