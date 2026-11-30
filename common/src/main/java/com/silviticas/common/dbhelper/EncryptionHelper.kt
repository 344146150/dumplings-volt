package com.silviticas.common.dbhelper

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.InvalidAlgorithmParameterException
import java.security.InvalidKeyException
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.IllegalBlockSizeException
import javax.crypto.NoSuchPaddingException
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/*
* @author Yogesh Paliyal
* techpaliyal@gmail.com
* https://techpaliyal.com
* created on 07-02-2021 18:50
*/

/**
 * 备份文件加解密。
 *
 * 当前格式（v2）：`"DMBK"` + 版本号 1 字节 + 12 字节随机 IV + AES-GCM 密文（尾部 16 字节认证标签）
 * - 每次备份重新取随机 IV，相同口令、不同次备份的密文前缀不再相同
 * - GCM 自带认证标签，文件被改写或截断会在解密阶段报错，而不是解出一段被篡改的 JSON
 *
 * 旧格式（v1，无文件头）：AES-CBC/PKCS5 + 全零 IV。只保留解密能力，用于读取 v3.0 及更早导出的
 * `.keypass` 备份；新写入一律走 v2。判定依据是文件头四个字节，不含魔数即按旧格式处理。
 */
object EncryptionHelper {
    private const val ALGORITHM = "AES"

    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_SIZE = 12
    private const val GCM_TAG_BITS = 128
    private const val GCM_TAG_SIZE = GCM_TAG_BITS / 8

    private const val LEGACY_TRANSFORMATION = "AES/CBC/PKCS5Padding"

    private val LEGACY_IV = ByteArray(16)

    /** "DMBK"，旧文件首字节是密文，正常不会与之撞车 */
    private val MAGIC = byteArrayOf(0x44, 0x4D, 0x42, 0x4B)
    private const val FORMAT_V2: Byte = 2
    private const val HEADER_SIZE = 4 + 1 + GCM_IV_SIZE

    @Throws(CryptoException::class)
    fun doCryptoEncrypt(
        key: String,
        data: String,
        outputFile: OutputStream?
    ) {
        try {
            val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8), ALGORITHM)
            val iv = ByteArray(GCM_IV_SIZE).also { SecureRandom().nextBytes(it) }

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))

            val cipherText = cipher.doFinal(data.toByteArray(Charsets.UTF_8))

            outputFile?.use { out ->
                out.write(MAGIC)
                out.write(FORMAT_V2.toInt())
                out.write(iv)
                out.write(cipherText)
                out.flush()
            }
        } catch (ex: NoSuchPaddingException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: NoSuchAlgorithmException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: InvalidKeyException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: InvalidAlgorithmParameterException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: BadPaddingException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: IllegalBlockSizeException) {
            throw CryptoException("Error encrypting file", ex)
        } catch (ex: IOException) {
            throw CryptoException("Error encrypting file", ex)
        }
    }

    @Throws(CryptoException::class)
    fun doCryptoDecrypt(
        key: String,
        inputFile: InputStream?
    ): String {
        val payload = inputFile?.use { it.readBytes() }
            ?: throw CryptoException("Error decrypting file: empty input", null)

        return try {
            if (isCurrentFormat(payload)) {
                decryptV2(key, payload)
            } else {
                decryptLegacy(key, payload)
            }
        } catch (ex: NoSuchPaddingException) {
            throw CryptoException("Error decrypting file", ex)
        } catch (ex: NoSuchAlgorithmException) {
            throw CryptoException("Error decrypting file", ex)
        } catch (ex: InvalidKeyException) {
            throw CryptoException("Error decrypting file", ex)
        } catch (ex: InvalidAlgorithmParameterException) {
            throw CryptoException("Error decrypting file", ex)
        } catch (ex: BadPaddingException) {
            // GCM 认证标签校验失败、旧格式填充错误都归到这里：口令错或文件被改过
            throw CryptoException("Error decrypting file: wrong key or corrupted file", ex)
        } catch (ex: IllegalBlockSizeException) {
            throw CryptoException("Error decrypting file", ex)
        } catch (ex: IOException) {
            throw CryptoException("Error decrypting file", ex)
        }
    }

    private fun isCurrentFormat(payload: ByteArray): Boolean {
        if (payload.size < HEADER_SIZE + GCM_TAG_SIZE) return false
        for (i in MAGIC.indices) {
            if (payload[i] != MAGIC[i]) return false
        }
        return true
    }

    private fun decryptV2(key: String, payload: ByteArray): String {
        val version = payload[4]
        if (version != FORMAT_V2) {
            throw CryptoException("Unsupported backup format version: $version", null)
        }

        val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8), ALGORITHM)
        val iv = payload.copyOfRange(5, HEADER_SIZE)
        val cipherText = payload.copyOfRange(HEADER_SIZE, payload.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))

        return String(cipher.doFinal(cipherText), Charsets.UTF_8)
    }

    private fun decryptLegacy(key: String, payload: ByteArray): String {
        val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8), ALGORITHM)
        val cipher = Cipher.getInstance(LEGACY_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(LEGACY_IV))

        return String(cipher.doFinal(payload), Charsets.UTF_8)
    }
}
