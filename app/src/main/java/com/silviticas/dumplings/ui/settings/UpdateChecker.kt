package com.silviticas.dumplings.ui.settings

import android.content.Context
import android.util.Log
import com.silviticas.common.utils.updateUserSettings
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
 * 镜像源：主源（GitHub raw）在国内网络常常连不上，
 * 失败时依次回退到这些地址，jsDelivr 的可达性比 raw 好很多。
 */
private val MIRROR_SOURCES = listOf(
    "https://cdn.jsdelivr.net/gh/344146150/dumplings-volt@main/update.json"
)

private const val LOG_TAG = "UpdateCheck"

/** 单次请求的超时：两个源都尝试，最坏 16 秒 */
private const val TIMEOUT_MS = 8000

/**
 * 把一次检查结果落盘：记录时间戳，并把"待提示的新版本"缓存下来，
 * 供首页在 PIN 通过后显示「更新」胶囊。
 *
 * 用 [updateUserSettings] 做原子的读-改-写，而不是"先读快照、再整份写回"：
 * 后者会把同一时刻用户刚拨动的自动更新开关覆盖回旧值。
 */
suspend fun Context.applyUpdateCheckResult(result: UpdateResult) {
    updateUserSettings { current ->
        val next = current.copy(lastUpdateCheckTime = System.currentTimeMillis())
        when (result) {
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
    }
}

suspend fun checkForUpdate(): UpdateResult = withContext(Dispatchers.IO) {
    val source = BuildConfig.UPDATE_CHECK_URL
    if (source.isBlank()) {
        Log.w(LOG_TAG, "未配置更新源（BuildConfig.UPDATE_CHECK_URL 为空）")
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

    val sources = listOf(source) + MIRROR_SOURCES
    val result = runUpdateCheck(
        sources = sources,
        currentVersionCode = BuildConfig.VERSION_CODE,
        fetch = ::httpGet
    )
    Log.d(LOG_TAG, "检查结果：$result")
    return@withContext result
}

/**
 * 依次尝试 [sources]，第一个拿到结果就返回；全部失败才返回 [UpdateResult.Failed]。
 *
 * 网络请求和 JSON 解析都包在 runCatching / mapCatching 里：解析抛异常
 * （源返回了 200 的 HTML 错误页、被运营商劫持插入的页面）必须当成"这个源不可用"
 * 并回退，而不是把异常抛给调用方——调用方是 WorkManager 的 worker 和首页的
 * LaunchedEffect，抛出去就是一次崩溃。
 *
 * [fetch] 抽成参数是为了能测：单元测试里换成假实现，不碰网络。
 */
internal suspend fun runUpdateCheck(
    sources: List<String>,
    currentVersionCode: Int,
    fetch: suspend (String) -> String
): UpdateResult {
    var lastError: Throwable? = null

    for (src in sources) {
        Log.d(LOG_TAG, "检查更新源：$src")
        val result = runCatching { fetch(src) }
            .mapCatching { body -> evaluateUpdatePayload(body, currentVersionCode) }
            .getOrElse { error ->
                lastError = error
                Log.w(LOG_TAG, "更新源失败：$src → ${error.message}")
                UpdateResult.Failed(error.message ?: "unknown")
            }

        if (result !is UpdateResult.Failed) {
            return result
        }
    }

    return UpdateResult.Failed(lastError?.message ?: "unknown")
}

/**
 * 解析更新源返回的 JSON 并与当前 versionCode 比对。
 *
 * 期望结构：`{ "versionCode": 2600, "versionName": "2.6.0", "downloadUrl": "https://..." }`
 *
 * versionCode 缺失或非正数一律判为源有问题，不能当成"已是最新"——
 * 否则字段改名、返回 `{}` 这类事故会静默变成"你用的是最新版"，比报错更糟。
 */
internal fun evaluateUpdatePayload(body: String, currentVersionCode: Int): UpdateResult {
    val json = JSONObject(body)
    val remoteCode = json.optInt("versionCode", 0)
    if (remoteCode <= 0) {
        error("更新源缺少有效的 versionCode")
    }
    return if (remoteCode <= currentVersionCode) {
        UpdateResult.UpToDate
    } else {
        UpdateResult.NewVersion(
            versionCode = remoteCode,
            versionName = json.optString("versionName", "?"),
            downloadUrl = json.optString("downloadUrl").ifBlank { null }
        )
    }
}

/** 读一次更新源；非 2xx 由 HttpURLConnection 自己抛，交给上层统一处理 */
private fun httpGet(url: String): String {
    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = TIMEOUT_MS
        readTimeout = TIMEOUT_MS
        requestMethod = "GET"
        instanceFollowRedirects = true
    }
    return try {
        connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
        connection.disconnect()
    }
}
