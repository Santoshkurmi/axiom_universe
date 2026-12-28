package dev.axiom.wake

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

class ServiceError(val status: Int) : IOException("HTTP $status")

interface GuestApi {
    val origin: String
    fun request(method: String, path: String, token: String? = null, body: String? = null): String
}

/** A fixed build-time origin. Never forward the guest token on a redirect. */
class HttpGuestApi(override val origin: String, debug: Boolean) : GuestApi {
    private val uri = URI(origin)
    init {
        require(!uri.host.isNullOrEmpty() && uri.rawUserInfo == null && uri.rawQuery == null &&
            uri.rawFragment == null && uri.rawPath.isEmpty())
        require(uri.scheme == "https" ||
            (debug && uri.scheme == "http" && uri.host == "127.0.0.1"))
    }

    override fun request(method: String, path: String, token: String?, body: String?): String {
        require(path.startsWith("/v1/"))
        val conn = uri.resolve(path).toURL().openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 5_000
            conn.readTimeout = 8_000
            conn.instanceFollowRedirects = false
            conn.useCaches = false
            conn.requestMethod = method
            conn.setRequestProperty("Accept", "application/json")
            if (token != null) conn.setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                val bytes = body.toByteArray(Charsets.UTF_8)
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.setFixedLengthStreamingMode(bytes.size)
                conn.outputStream.use { it.write(bytes) }
            }
            val code = conn.responseCode
            if (code != 200) {
                conn.errorStream?.close()
                throw ServiceError(code)
            }
            return conn.inputStream.use { input ->
                val bytes = ByteArrayOutputStream()
                val buf = ByteArray(2048)
                while (true) {
                    val read = input.read(buf)
                    if (read < 0) break
                    if (bytes.size() + read > 32768) throw IOException("Unexpected response size")
                    bytes.write(buf, 0, read)
                }
                bytes.toString("UTF-8")
            }
        } finally {
            conn.disconnect()
        }
    }
}
