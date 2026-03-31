package com.teethcure.demo.photo

import android.util.Log
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime

private const val TAG = "PhotoApiRepository"

data class PhotoInfo(
    val photoId: Int,
    val photoUrl: String,
    val createdAt: LocalDateTime,
)

class PhotoApiRepository(
    private val baseUrl: String,
    private val accessToken: String?,
) {

    /**
     * POST /api/photos/upload
     * multipart/form-data: file 파트 + profileId, brushingLogId 쿼리 파라미터
     */
    fun uploadPhoto(file: File, profileId: Long, brushingLogId: Long): PhotoInfo? {
        val boundary = "Boundary${System.currentTimeMillis()}"
        val url = URL("${baseUrl.trimEnd('/')}/api/photos/upload?profileId=$profileId&brushingLogId=$brushingLogId")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            accessToken?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
        return try {
            val crlf = "\r\n"
            conn.outputStream.use { out ->
                val header = "--$boundary$crlf" +
                    "Content-Disposition: form-data; name=\"file\"; filename=\"${file.name}\"$crlf" +
                    "Content-Type: image/jpeg$crlf$crlf"
                out.write(header.toByteArray(Charsets.UTF_8))
                file.inputStream().use { it.copyTo(out) }
                out.write(("$crlf--$boundary--$crlf").toByteArray(Charsets.UTF_8))
            }
            val statusCode = conn.responseCode
            val body = readBody(conn, statusCode)
            Log.d(TAG, "uploadPhoto: status=$statusCode, body=$body")
            if (statusCode !in 200..299) null else parsePhotoResponse(body)
        } finally {
            conn.disconnect()
        }
    }

    /**
     * GET /api/photos?profileId={id}&brushingLogId={id}
     * brushingLogId 선택값
     */
    fun getPhotos(profileId: Long, brushingLogId: Long? = null): List<PhotoInfo> {
        val query = buildString {
            append("profileId=$profileId")
            if (brushingLogId != null) append("&brushingLogId=$brushingLogId")
        }
        return fetchPhotoList("/api/photos?$query")
    }

    /**
     * GET /api/photos/by-date?profileId={id}&date={YYYY-MM-DD}
     */
    fun getPhotosByDate(profileId: Long, date: LocalDate): List<PhotoInfo> =
        fetchPhotoList("/api/photos/by-date?profileId=$profileId&date=$date")

    /**
     * POST /api/brushing/result — 양치 결과 저장
     * 사진 업로드 전에 반드시 호출해서 brushingLog를 생성해야 함
     */
    fun saveBrushingResult(
        profileId: Long,
        characterId: Long,
        durationSec: Int,
        purificationPercent: Int,
    ): Boolean {
        val url = URL("${baseUrl.trimEnd('/')}/api/brushing/result")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            accessToken?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
        return try {
            val body = JSONObject()
                .put("profileId", profileId)
                .put("characterId", characterId)
                .put("durationSec", durationSec)
                .put("purificationPercent", purificationPercent)
                .toString()
            Log.d(TAG, "saveBrushingResult: request=$body")
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            val statusCode = conn.responseCode
            val responseBody = readBody(conn, statusCode)
            Log.d(TAG, "saveBrushingResult: status=$statusCode, response=$responseBody")
            statusCode in 200..299
        } finally {
            conn.disconnect()
        }
    }

    /**
     * GET /api/brushing/logs/{profileId} → 가장 최근 로그의 ID 반환
     * 사진 업로드 전에 brushingLogId를 얻기 위해 사용
     */
    fun getLatestBrushingLogId(profileId: Long): Long? {
        val url = URL("${baseUrl.trimEnd('/')}/api/brushing/logs/$profileId")
        val conn = openGetConnection(url)
        return try {
            val statusCode = conn.responseCode
            val body = readBody(conn, statusCode)
            Log.d(TAG, "getLatestBrushingLogId: status=$statusCode, body=$body")
            if (statusCode !in 200..299) return null
            val logs = JSONObject(body).optJSONArray("logs") ?: return null
            if (logs.length() == 0) return null
            logs.getJSONObject(0).optLong("brushingLogId", -1L).takeIf { it > 0L }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * GET /api/brushing/logs/{profileId} → 전체 로그 반환
     */
    fun getAllBrushingLogs(profileId: Long): List<LocalDateTime> {
        val url = URL("${baseUrl.trimEnd('/')}/api/brushing/logs/$profileId")
        val conn = openGetConnection(url)
        return try {
            val statusCode = conn.responseCode
            val body = readBody(conn, statusCode)
            if (statusCode !in 200..299) return emptyList()
            val logs = JSONObject(body).optJSONArray("logs") ?: return emptyList()
            buildList {
                for (i in 0 until logs.length()) {
                    val item = logs.optJSONObject(i) ?: continue
                    val createdAtStr = item.optString("createdAt", "")
                    if (createdAtStr.isNotBlank()) {
                        add(parseDateTime(createdAtStr))
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
    }


    private fun fetchPhotoList(path: String): List<PhotoInfo> {
        val url = URL("${baseUrl.trimEnd('/')}$path")
        val conn = openGetConnection(url)
        return try {
            val statusCode = conn.responseCode
            val body = readBody(conn, statusCode)
            Log.d(TAG, "fetchPhotoList $path → status=$statusCode, body=$body")
            if (statusCode !in 200..299) emptyList() else parsePhotoList(body)
        } catch (e: Exception) {
            Log.e(TAG, "fetchPhotoList failed: $path", e)
            emptyList()
        } finally {
            conn.disconnect()
        }
    }

    private fun openGetConnection(url: URL): HttpURLConnection =
        (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            accessToken?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }

    private fun readBody(conn: HttpURLConnection, statusCode: Int): String {
        val stream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun resolveUrl(rawUrl: String): String {
        if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) return rawUrl
        val base = baseUrl.trimEnd('/')
        return "$base/${rawUrl.trimStart('/')}"
    }

    private fun parsePhotoResponse(json: String): PhotoInfo? = runCatching {
        val obj = JSONObject(json)
        PhotoInfo(
            photoId = obj.optInt("photoId"),
            photoUrl = resolveUrl(obj.optString("photoUrl")),
            createdAt = parseDateTime(obj.optString("createdAt")),
        )
    }.getOrNull()

    private fun parsePhotoList(json: String): List<PhotoInfo> = runCatching {
        val arr = JSONObject(json).getJSONArray("photos")
        buildList {
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                add(
                    PhotoInfo(
                        photoId = item.optInt("photoId"),
                        photoUrl = resolveUrl(item.optString("photoUrl")),
                        createdAt = parseDateTime(item.optString("createdAt")),
                    ),
                )
            }
        }
    }.getOrElse { emptyList() }

    // 나노초 등 소수점 이하를 잘라내서 파싱
    private fun parseDateTime(raw: String): LocalDateTime =
        runCatching { LocalDateTime.parse(raw.substringBefore('.').ifBlank { raw }) }
            .getOrDefault(LocalDateTime.now())
}
