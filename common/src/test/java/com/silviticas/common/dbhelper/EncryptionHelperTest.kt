package com.silviticas.common.dbhelper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * 备份文件的加解密行为约定。
 *
 * 重点验证三件事：
 * 1. 新格式能加密后原样解回；
 * 2. v3.0 及更早导出的旧格式（CBC + 全零 IV，无文件头）仍然能解开，不会因为升级把老备份废掉；
 * 3. 密文被改动或口令不对时必须抛错，而不是解出一段静默损坏的 JSON。
 */
class EncryptionHelperTest {

    private val key = "Abc123!@#xyzQWER"

    private val plainJson =
        """{"version":8,"data":[{"site":"github.com","username":"me","password":"p@ss"}]}"""

    private fun encrypt(data: String, withKey: String = key): ByteArray {
        val out = ByteArrayOutputStream()
        EncryptionHelper.doCryptoEncrypt(withKey, data, out)
        return out.toByteArray()
    }

    private fun decrypt(payload: ByteArray, withKey: String = key): String =
        EncryptionHelper.doCryptoDecrypt(withKey, ByteArrayInputStream(payload))

    @Test
    fun currentFormat_roundTrip() {
        val payload = encrypt(plainJson)

        // "DMBK" + 版本 + 12 字节 IV + 至少一个认证标签
        assertTrue(payload.size >= 4 + 1 + 12 + 16)
        assertEquals('D'.code.toByte(), payload[0])
        assertEquals('M'.code.toByte(), payload[1])
        assertEquals('B'.code.toByte(), payload[2])
        assertEquals('K'.code.toByte(), payload[3])
        assertEquals(2.toByte(), payload[4])

        assertEquals(plainJson, decrypt(payload))
    }

    @Test
    fun currentFormat_sameInputProducesDifferentCipherText() {
        val first = encrypt(plainJson)
        val second = encrypt(plainJson)

        assertNotEquals(
            "IV 应每次重新随机，否则相同内容会产出相同密文",
            first.toList().subList(5, 17),
            second.toList().subList(5, 17)
        )
        // 明文一致、密钥一致，只有头部与 IV 不同，密文体也不应相同
        assertNotEquals(first.toList(), second.toList())
        assertEquals(plainJson, decrypt(first))
        assertEquals(plainJson, decrypt(second))
    }

    @Test
    fun currentFormat_tamperedCipherTextIsRejected() {
        val payload = encrypt(plainJson).copyOf()
        payload[payload.size - 20] = (payload[payload.size - 20] + 1).toByte()

        assertThrows(CryptoException::class.java) { decrypt(payload) }
    }

    @Test
    fun currentFormat_truncatedFileIsRejected() {
        val payload = encrypt(plainJson)
        val truncated = payload.copyOf(20)

        assertThrows(CryptoException::class.java) { decrypt(truncated) }
    }

    @Test
    fun currentFormat_wrongKeyIsRejected() {
        val payload = encrypt(plainJson)

        assertThrows(CryptoException::class.java) { decrypt(payload, "WrongKey12345678") }
    }

    @Test
    fun legacyFormat_zeroIvCbcStillDecrypts() {
        val legacyPayload = legacyEncrypt(plainJson)

        assertEquals(plainJson, decrypt(legacyPayload))
    }

    /** 复刻 v3.0 的旧实现：AES/CBC/PKCS5，IV 全零，无文件头 */
    private fun legacyEncrypt(data: String): ByteArray {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(key.toByteArray(), "AES"),
            IvParameterSpec(ByteArray(16))
        )
        return cipher.doFinal(data.toByteArray())
    }
}
