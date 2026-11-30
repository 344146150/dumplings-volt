package com.silviticas.dumplings.ui.settings

import android.content.Context
import com.silviticas.common.utils.getUserSettings
import com.silviticas.common.utils.setUserSettings
import com.silviticas.dumplings.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 更新检查结果。
 *
 * 这里的语义必须诚实：[NoSource] 和 [Failed] 是两种完全不同的状态，
 * 不能都显示成"已是最新版本"。
 */
/** 用户忽略更新后，隔多久才会再提醒一次 */
const val UPDATE_PROMPT_INTERVAL_MS = 24L * 60 * 60 * 1000

sealed interface UpdateResult {
    /** 没有配置更新源，功能未接入 */
    data object NoSource : UpdateResult

    /** 已是最新 */
    data object UpToDate : UpdateResult

    /** 有新版本 */
    data class NewVersion(
        val versionCode: Int,
        val versionName: String,
        val downloadUrl: String?
    ) : UpdateResult

    /** 网络或解析失败 */
    data class Failed(val message: String) : UpdateResult
}

/**
 * 读取 [BuildConfig.UPDATE_CHECK_URL] 指向的版本描述文件并比对 versionCode。
 *
 * 期望的 JSON 结构（宿主可以是公开 Gist 的 raw 地址，仓库本身不必开源）：
 * ```json
 * { "versionCode": 2600, "versionName": "2.6.0", "downloadUrl": "https://..." }
 * ```
 */
/**
 * 把一次检查结果落盘：记录时间戳，并把"待提示的新版本"缓存下来，
 * 供首页在 PIN 通过后显示「更新」胶囊。
 *
 * 一次性 `copy` 写回，而不是"先写时间、再写 pending"——两次都基于旧快照的话，
 * 后一次会把前一次写进去的字段抹掉。
 */
suspend fun Context.applyUpdateCheckResult(result: UpdateResult) {
    val settings = getUserSettings()
    var next = settings.copy(lastUpdateCheckTime = System.currentTimeMillis())
    next = when (result) {
        is UpdateResult.NewVersion ->
            next.copy(
                pendingUpdateCode = result.versionCode,
                pendingUpdateVersion = result.versionName,
                pendingUpdateUrl = result.downloadUrl
            )

        // 已是最新：把可能残留的待提示清掉，否则装完新版还会挂着一个胶囊
        is UpdateResult.UpToDate -> next.copy(
            pendingUpdateCode = null,
            pendingUpdateVersion = null,
            pendingUpdateUrl = null
        )

        else -> next
    }
    setUserSettings(next)
}

suspend fun checkForUpdate(): UpdateResult = withContext(Dispatchers.IO) {
    val source = BuildConfig.UPDATE_CHECK_URL
    if (source.isBlank()) {
        return@withContext if (BuildConfig.DEBUG && BuildConfig.FAKE_UPDATE) {
            // 仅调试：给一个比当前版本高一号的假结果，用来验证首页「更新」胶囊
            UpdateResult.NewVersion(
                versionCode = BuildConfig.VERSION_CODE + 1,
                versionName = "debug-fake",
                downloadUrl = null
            )
        } else {
            UpdateResult.NoSource
        }
    }

    runCatching {
        val connection = (URL(source).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            instanceFollowRedirects = true
        }
        try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }.map { body ->
        val json = JSONObject(body)
        val remoteCode = json.optInt("versionCode", 0)
        if (remoteCode <= BuildConfig.VERSION_CODE) {
            UpdateResult.UpToDate
        } else {
            UpdateResult.NewVersion(
                versionCode = remoteCode,
                versionName = json.optString("versionName", "?"),
                downloadUrl = json.optString("downloadUrl").ifBlank { null }
            )
        }
    }.getOrElse {
        UpdateResult.Failed(it.message ?: "unknown")
    }
}
