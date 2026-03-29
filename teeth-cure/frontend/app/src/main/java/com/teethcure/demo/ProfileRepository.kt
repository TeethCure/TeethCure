package com.teethcure.demo

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

data class ProfileSummary(
    val id: Long,
    val name: String,
    val birthDate: String? = null,
)

class ProfileRepository(
    private val baseUrl: String = BuildConfig.PROFILE_API_BASE_URL,
) {
    private var accessToken: String? = null

    fun updateAccessToken(token: String?) {
        accessToken = token
    }

    fun fetchProfiles(): List<ProfileSummary> {
        return runCatching {
            val endpoint = URL("${baseUrl.trimEnd('/')}/api/profiles")
            val connection = openJsonConnection(endpoint, "GET")

            try {
                val statusCode = connection.responseCode
                val responseBody = readBody(connection, statusCode)

                android.util.Log.d("ProfileRepo", "fetchProfiles status=$statusCode body=$responseBody")

                if (statusCode !in 200..299) {
                    throw IllegalStateException(
                        "\uD504\uB85C\uD544 \uBAA9\uB85D\uC744 \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4. (HTTP $statusCode)",
                    )
                }

                val profiles = parseProfiles(responseBody)
                android.util.Log.d("ProfileRepo", "fetchProfiles 완료 - profileIds: ${profiles.map { it.id }}")
                profiles
            } finally {
                connection.disconnect()
            }
        }.getOrElse {
            emptyList()
        }
    }

    fun createProfile(
        name: String,
        birthDate: String,
    ): ProfileSummary {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/profiles")
        val connection = openJsonConnection(endpoint, "POST").apply {
            doOutput = true
        }
        val payload = JSONObject()
            .put("profileName", name)
            .put("birthDate", birthDate)
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }

            val statusCode = connection.responseCode
            val responseBody = readBody(connection, statusCode)

            if (statusCode !in 200..299) {
                val detail = responseBody.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()
                throw IllegalStateException(
                    "\uD504\uB85C\uD544 \uC0DD\uC131\uC5D0 \uC2E4\uD328\uD588\uC2B5\uB2C8\uB2E4. (HTTP $statusCode)$detail",
                )
            }

            val profile = parseProfile(
                responseBody,
                fallbackId = System.currentTimeMillis(),
                fallbackName = name,
                fallbackBirthDate = birthDate,
            )
            android.util.Log.d("ProfileRepo", "createProfile 완료 - profileId: ${profile.id}, name: ${profile.name}")
            return profile
        } finally {
            connection.disconnect()
        }
    }

    fun updateProfile(
        profileId: Long,
        name: String,
        birthDate: String,
    ): ProfileSummary {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/profiles")
        val connection = openJsonConnection(endpoint, "PUT").apply {
            doOutput = true
        }
        val payload = JSONObject()
            .put("profileId", profileId)
            .put("profileName", name)
            .put("birthDate", birthDate)
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }

            val statusCode = connection.responseCode
            val responseBody = readBody(connection, statusCode)

            if (statusCode !in 200..299) {
                val detail = responseBody.takeIf { it.isNotBlank() }?.let { ": $it" }.orEmpty()
                throw IllegalStateException(
                    "프로필 수정에 실패했습니다. (HTTP $statusCode)$detail",
                )
            }

            return parseProfile(
                responseBody,
                fallbackId = -1L,
                fallbackName = name,
                fallbackBirthDate = birthDate,
            )
        } finally {
            connection.disconnect()
        }
    }

    data class LoginResponse(
        val accountId: Long,
        val accessToken: String,
    )

    data class SignupResponse(
        val accountId: Long,
    )

    fun login(userId: String, password: String): LoginResponse {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/accounts/login")
        val connection = openJsonConnection(endpoint, "POST").apply {
            doOutput = true
        }

        val payload = JSONObject()
            .put("userId", userId)
            .put("password", password)
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }

            val statusCode = connection.responseCode
            val responseBody = readBody(connection, statusCode)
            if (statusCode !in 200..299) {
                val message = try {
                    JSONObject(responseBody).optString("message", "로그인에 실패했습니다. (HTTP $statusCode)")
                } catch (_: Exception) {
                    "로그인에 실패했습니다. (HTTP $statusCode)"
                }
                throw IllegalStateException(message)
            }

            val json = JSONObject(responseBody)
            return LoginResponse(
                accountId = json.optLong("accountId", -1L),
                accessToken = json.optString("accessToken", ""),
            )
        } finally {
            connection.disconnect()
        }
    }

    fun signup(userId: String, password: String): SignupResponse {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/accounts/signup")
        val connection = openJsonConnection(endpoint, "POST").apply {
            doOutput = true
        }

        val payload = JSONObject()
            .put("userId", userId)
            .put("password", password)
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }

            val statusCode = connection.responseCode
            val responseBody = readBody(connection, statusCode)
            if (statusCode !in 200..299) {
                val message = try {
                    JSONObject(responseBody).optString("message", "회원가입에 실패했습니다. (HTTP $statusCode)")
                } catch (_: Exception) {
                    "회원가입에 실패했습니다. (HTTP $statusCode)"
                }
                throw IllegalStateException(message)
            }

            val json = JSONObject(responseBody)
            return SignupResponse(
                accountId = json.optLong("accountId", -1L),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun openJsonConnection(
        endpoint: URL,
        method: String,
    ): HttpURLConnection {
        return (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 5_000
            readTimeout = 5_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            accessToken
                ?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }
    }

    private fun readBody(
        connection: HttpURLConnection,
        statusCode: Int,
    ): String {
        val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
        return bodyStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun parseProfiles(rawJson: String): List<ProfileSummary> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()

        val profilesJson = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> extractArray(JSONObject(trimmed))
            else -> JSONArray()
        }

        return buildList {
            for (index in 0 until profilesJson.length()) {
                val item = profilesJson.optJSONObject(index) ?: continue
                add(
                    parseProfile(
                        raw = item.toString(),
                        fallbackId = index.toLong(),
                        fallbackName = "\uD504\uB85C\uD544 ${index + 1}",
                        fallbackBirthDate = null,
                    ),
                )
            }
        }
    }

    private fun parseProfile(
        raw: String,
        fallbackId: Long,
        fallbackName: String,
        fallbackBirthDate: String?,
    ): ProfileSummary {
        val json = raw.trim()
        if (json.isEmpty() || !json.startsWith("{")) {
            return ProfileSummary(
                id = fallbackId,
                name = fallbackName,
                birthDate = fallbackBirthDate,
            )
        }

        val item = JSONObject(json)
        return ProfileSummary(
            id = item.optLong("id", item.optLong("profileId", fallbackId)),
            name = item.optString("profileName")
                .ifBlank { item.optString("name") }
                .ifBlank { fallbackName },
            birthDate = item.optString("birthDate").ifBlank { fallbackBirthDate },
        )
    }

    private fun extractArray(root: JSONObject): JSONArray {
        val candidateKeys = listOf("profiles", "data", "result")
        candidateKeys.forEach { key ->
            root.optJSONArray(key)?.let { return it }
        }
        return JSONArray()
    }

    private fun mockProfiles(): List<ProfileSummary> {
        return listOf(
            ProfileSummary(
                id = 1L,
                name = "\uBBFC\uC9C0",
                birthDate = "2018-05-12",
            ),
            ProfileSummary(
                id = 2L,
                name = "\uC900\uD638",
                birthDate = "2020-09-03",
            ),
        )
    }
}
