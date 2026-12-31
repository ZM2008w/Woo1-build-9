package com.example.c001apk.compose.util

import android.util.Base64
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.util.Utils.getBase64
import com.example.c001apk.compose.util.Utils.getMD5
import org.mindrot.jbcrypt.BCrypt
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.util.Random


object TokenDeviceUtils {

    fun encode(deviceInfo: String): String {
        val charset: Charset = StandardCharsets.UTF_8
        val bytes = deviceInfo.toByteArray(charset)
        val encodeToString = Base64.encodeToString(bytes, 0)
        val replace = StringBuilder(encodeToString).reverse().toString()
        return Regex("\\r\\n|\\r|\\n|=").replace(replace, EMPTY_STRING)
    }

    fun randHexString(@Suppress("SameParameterValue") n: Int): String {
        Random().setSeed(System.currentTimeMillis())
        return (0 until n).joinToString("") {
            Random().nextInt(256).toString(16)
        }.uppercase()
    }

    fun String.getTokenV2(): String {
        val timeStamp = (System.currentTimeMillis() / 1000f).toString()

        val base64TimeStamp = timeStamp.getBase64()
        val md5TimeStamp = timeStamp.getMD5()
        val md5DeviceCode = this.getMD5()

        val token = "${Constants.APP_LABEL}?$md5TimeStamp$$md5DeviceCode&${Constants.APP_ID}"
        val base64Token = token.getBase64()
        val md5Base64Token = base64Token.getMD5()
        val md5Token = token.getMD5()

        val bcryptSalt = "${"$2a$10$$base64TimeStamp/$md5Token".substring(0, 31)}u"
        val bcryptResult = BCrypt.hashpw(md5Base64Token, bcryptSalt)

        return "v2${bcryptResult.replaceRange(0, 3, "$2y").getBase64()}"
    }

    /** v3 协议查找表（来自 coolapk-desktop / c001apk flutter，BASE64 编码的 blob） */
    private const val TOKEN_V3_BLOB =
        "VFRCVU9GUXNRMEVsTFVNa1dERWpRU0VzVXlFbUxETkFVeTFEUEZZdUl5MGlNVU01SXpCVUpGY3RNeWtoTVVRMUpTMURPU1V4TXpoUUxWTXdWMDBzSXloU01UUXNXVEZEUkZFd1EwUlZNU1FrVVMwaktTTXRKRGhZTFZRa1VqRXpLU1FzTTBCVkxUUXdVaTAwTlNNc00yQlhMVk1sSkMxRE5GbE5MQ1EwV1RFekxTUXhRMEVoTEVNbElqRXpLRmN3TXowbExpTkVWekVqUFNZdU5Ea2tMRk13Vml4VEtGa3RRemhYTEZNc1dDNGpMU1l0VTJCVFRUQTBMRkV1TXpoVExqTWhJakZETUZNc0kwQlZMQ1FrVUN3ekpTSXNJekJTTUVNOFVDeEVMU0l0STJCUUxVUW9VeTBqTEZNc0l5VWtNRlF3VmswdFJDeFlNVE1sSkM0ME5TRXdVMFJRTEZNaElpMGtOU013VTJCUUxqTmdVeXdqT0ZFc05DeFRMRU13V0N4VUxTRXRJeVJUTEROQkl5MDBKRlpOTVVNc1VEQkVKRmd0TkMwa0xEUWtXQzFETUZNeFJDa2pMVk0wVml4VE1GZ3hJeTBtTFZNeEpTMHpKRlF4TTJCUUxTUTRXVEJETUZNdUkwVWhUU3d6UEZndFJEQlJNRE5FVVMwak9GWXVKRGtsTVNRMFV6QXpOU013UkRra01UTWtWU3hVTUZRdFJDeFlNVE5GSXl4RUxGWXNJelVoTGlRMFYwMHhOQ3hWTENNMFZ5NHpKRlV4TkN4VExGUTRWeTRqWUZZeEpEVWpMVU13VXpGRFBGSXNNMEVsTERNc1ZEQTBPU011TkNrbUxFUWtWaXhFTVNKTkxUTW9VaXd6TEZjdFUwUlFMaVF3VlRGREpTVXdVeWtqTVVNaEl5MHpJU1VzSTBFak1UTXdVUzFVTkZjeFJERWxMVVF0SlM0a05GSXNJemhaVFRCVFlGRXdReVJZTFNNbElTNDBMRmdzVkRSWkxVUW9XVEJEUUZZdFJDeFdMak5FVkRCRE1Ga3RORFVsTEZRNFZTMVVKRmd3TXpSV0xEUTRVVTB3UXkwbUxVUTRXUzFUTVNNc1V5VWlNVU5BVVN4VUxGWXVJMFJVTGlNc1dERkVMRk14STJCUUxWTTBXUzRrT0Zjd00wUlhMVk1vV0MwaktGRXhMQ00wVml4VE5GQXRSRFJXTFVRbEpDMVRKRkF3TkN4Z1lB"

    private val authBlob: ByteArray by lazy {
        android.util.Base64.decode(TOKEN_V3_BLOB, android.util.Base64.DEFAULT)
    }

    private const val V3_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    /**
     * v3 签名：服务端当前强制要求的请求签名。
     * 每次请求现场生成，appCode 用当前版本号（versionCode）。
     */
    fun String.getTokenV3(appCode: Int): String {
        val now = System.currentTimeMillis() / 1000
        for (offset in 0..15) {
            val time = now + offset
            val index = (((time + appCode) % 100) * 4 + 0x80).toInt()
            if (index < 0 || index + 0x80 > authBlob.size) continue
            val segmentB64 = String(authBlob, index, 0x80, StandardCharsets.US_ASCII)
            val segment = try {
                String(android.util.Base64.decode(segmentB64, android.util.Base64.DEFAULT), StandardCharsets.UTF_8)
            } catch (e: Exception) {
                continue
            }
            val plain = "${Constants.APP_ID}&$segment&${this.getMD5()}&$time&$appCode"
            val password = Base64.encodeToString(plain.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP).getMD5()
            val src = "${java.lang.Long.toHexString(time)}/${plain.getMD5()}".getBase64()
            if (src.length < 23) continue
            val source = src.substring(0, 22)
            val lastIdx = V3_ALPHABET.indexOf(source[21])
            if (lastIdx < 0) continue
            val salt = source.substring(0, 21) + V3_ALPHABET[(lastIdx - 5 + 64) % 64]
            if (!Regex("^[./A-Za-z0-9]{22}$").matches(salt)) continue
            val hash = BCrypt.hashpw(password, "\$2a\$04\$$salt")
            return "v3${hash.replaceRange(0, 3, "$2y").getBase64()}"
        }
        throw IllegalStateException("无法生成请求签名，请检查系统时间")
    }

}
