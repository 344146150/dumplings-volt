package com.silviticas.dumplings.ui.settings

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 更新检查的单元测试：只测纯逻辑（解析 + 比对 + 多源回退），不碰网络。
 *
 * 网络那层（[checkForUpdate] 里的 httpGet）没有在这里覆盖——它只是
 * HttpURLConnection 的一层薄包装，真正容易出错的是解析和回退顺序。
 */
class UpdateCheckerTest {

    private val current = 4000

    /* ───────── 解析与比对 ───────── */

    @Test
    fun `远端版本更高时给出新版本`() {
        val body = """
            {"versionCode": 4100, "versionName": "4.1.0", "downloadUrl": "https://example.com/a.apk"}
        """.trimIndent()

        val result = evaluateUpdatePayload(body, current)

        assertTrue(result is UpdateResult.NewVersion)
        result as UpdateResult.NewVersion
        assertEquals(4100, result.versionCode)
        assertEquals("4.1.0", result.versionName)
        assertEquals("https://example.com/a.apk", result.downloadUrl)
    }

    @Test
    fun `版本号相同算最新`() {
        val result = evaluateUpdatePayload("""{"versionCode": 4000}""", current)
        assertEquals(UpdateResult.UpToDate, result)
    }

    @Test
    fun `远端版本更低也算最新`() {
        // 用户装了更新的包、源还没更新时会出现，不能一直提示"有新版本"
        val result = evaluateUpdatePayload("""{"versionCode": 3900}""", current)
        assertEquals(UpdateResult.UpToDate, result)
    }

    @Test
    fun `缺少 versionCode 不能当成最新`() {
        // 字段改名或返回空对象时，宁可报错也不能静默说"已是最新"
        val result = runCatching { evaluateUpdatePayload("""{"versionName": "4.1.0"}""", current) }
        assertTrue(result.isFailure)
    }

    @Test
    fun `非 JSON 响应抛出异常而不是当成最新`() {
        val html = "<html><body>404 Not Found</body></html>"
        val result = runCatching { evaluateUpdatePayload(html, current) }
        assertTrue(result.isFailure)
    }

    @Test
    fun `downloadUrl 为空时返回 null`() {
        val body = """{"versionCode": 4100, "versionName": "4.1.0", "downloadUrl": ""}"""
        val result = evaluateUpdatePayload(body, current)
        result as UpdateResult.NewVersion
        assertEquals(null, result.downloadUrl)
    }

    /* ───────── 多源回退 ───────── */

    @Test
    fun `主源失败时回退镜像`() = runBlocking {
        val body = """{"versionCode": 4100, "versionName": "4.1.0"}"""
        val tried = mutableListOf<String>()

        val result = runUpdateCheck(
            sources = listOf("primary", "mirror"),
            currentVersionCode = current,
            fetch = { src ->
                tried += src
                if (src == "primary") error("timeout") else body
            }
        )

        assertTrue(result is UpdateResult.NewVersion)
        assertEquals(listOf("primary", "mirror"), tried)
    }

    @Test
    fun `主源返回 HTML 错误页时回退镜像`() = runBlocking {
        val tried = mutableListOf<String>()

        val result = runUpdateCheck(
            sources = listOf("primary", "mirror"),
            currentVersionCode = current,
            fetch = { src ->
                tried += src
                if (src == "primary") "<html>502 Bad Gateway</html>" else """{"versionCode": 4100}"""
            }
        )

        assertTrue(result is UpdateResult.NewVersion)
        assertEquals(2, tried.size)
    }

    @Test
    fun `全部源失败时返回 Failed 而不是抛异常`() = runBlocking {
        val result = runUpdateCheck(
            sources = listOf("primary", "mirror"),
            currentVersionCode = current,
            fetch = { error("no network") }
        )

        assertTrue(result is UpdateResult.Failed)
    }

    @Test
    fun `主源已是最新时不再请求镜像`() = runBlocking {
        val tried = mutableListOf<String>()

        val result = runUpdateCheck(
            sources = listOf("primary", "mirror"),
            currentVersionCode = current,
            fetch = { src ->
                tried += src
                """{"versionCode": 4000}"""
            }
        )

        assertEquals(UpdateResult.UpToDate, result)
        assertEquals(listOf("primary"), tried)
    }
}
