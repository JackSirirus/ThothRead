package io.legado.app.utils

import java.io.InputStream
import java.security.MessageDigest
import kotlin.concurrent.getOrSet

/**
 * 将字符串转化为MD5
 *
 * 注意：不使用 Hutool 的 DigestUtil，因为其内部依赖 BouncyCastle，
 * 在部分 Android 设备上 BC provider 不支持 MD5 算法，
 * 会抛出 NoSuchAlgorithmException: no such algorithm: MD5 for provider BC。
 * 改用 java.security.MessageDigest，Android 内置 JCE 始终支持 MD5。
 */
@Suppress("unused")
object MD5Utils {

    private val threadLocal = ThreadLocal<MessageDigest>()

    private val md5Digest
        get() = threadLocal.getOrSet {
            MessageDigest.getInstance("MD5")
        }

    fun md5Encode(str: String?): String {
        val digest = md5Digest
        digest.reset()
        val hash = digest.digest(str?.toByteArray() ?: byteArrayOf())
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun md5Encode(inputStream: InputStream): String {
        val digest = md5Digest
        digest.reset()
        val buffer = ByteArray(8192)
        var read: Int
        while (inputStream.read(buffer).also { read = it } != -1) {
            digest.update(buffer, 0, read)
        }
        val hash = digest.digest()
        return hash.joinToString("") { "%02x".format(it) }
    }

    fun md5Encode16(str: String): String {
        var reStr = md5Encode(str)
        reStr = reStr.substring(8, 24)
        return reStr
    }
}
