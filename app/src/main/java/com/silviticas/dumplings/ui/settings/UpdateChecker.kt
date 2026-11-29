package com.silviticas.dumplings.ui.settings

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
    data class NewVersion(val versionName: String, val downloadUrl: String?) : UpdateResult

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
suspend fun checkForUpdate(): UpdateResult = withContext(Dispatchers.IO) {
    val source = BuildConfig.UPDATE_CHECK_URL
    if (source.isBlank()) {
        return@withContext UpdateResult.NoSource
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
                versionName = json.optString("versionName", "?"),
                downloadUrl = json.optString("downloadUrl").ifBlank { null }
            )
        }
    }.getOrElse {
        UpdateResult.Failed(it.message ?: "unknown")
    }
}
