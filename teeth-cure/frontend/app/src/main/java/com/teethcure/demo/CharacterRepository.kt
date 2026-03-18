package com.teethcure.demo

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class CharacterRepository(
    private val baseUrl: String = BuildConfig.PROFILE_API_BASE_URL,
) {
    fun fetchCharacters(): List<CharacterInfo> {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/characters")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5_000
            readTimeout = 5_000
            setRequestProperty("Accept", "application/json")
        }

        try {
            val statusCode = connection.responseCode
            val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = bodyStream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                throw IllegalStateException("캐릭터 목록을 불러오지 못했습니다. (HTTP $statusCode)")
            }

            return parseCharacters(responseBody)
                .sortedWith(compareBy<CharacterInfo> { it.regionId }.thenBy { it.characterId })
        } finally {
            connection.disconnect()
        }
    }

    private fun parseCharacters(rawJson: String): List<CharacterInfo> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()

        val charactersJson = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> extractArray(JSONObject(trimmed))
            else -> JSONArray()
        }

        return buildList {
            for (index in 0 until charactersJson.length()) {
                val item = charactersJson.optJSONObject(index) ?: continue
                parseCharacter(item)?.let(::add)
            }
        }
    }

    private fun parseCharacter(item: JSONObject): CharacterInfo? {
        val characterId = item.optLongAny("characters_id", "charactersId", "id")
        val regionId = item.optLongAny("regions_id", "regionsId", "regionId")
        val name = item.optStringAny("characters_name", "charactersName", "name")
        val imageUrl = item.optStringAny(
            "characters_main_image_url",
            "charactersMainImageUrl",
            "mainImageUrl",
            "imageUrl",
        )
        val isDefault = item.optBooleanAny("is_default", "isDefault")

        if (characterId == null || regionId == null || name.isBlank() || imageUrl.isBlank()) {
            return null
        }

        return CharacterInfo(
            characterId = characterId,
            name = name,
            imageUrl = imageUrl,
            regionId = regionId,
            isDefault = isDefault,
        )
    }

    private fun extractArray(root: JSONObject): JSONArray {
        val candidateKeys = listOf("characters", "data", "result")
        candidateKeys.forEach { key ->
            root.optJSONArray(key)?.let { return it }
        }
        return JSONArray()
    }
}

private fun JSONObject.optStringAny(vararg keys: String): String {
    keys.forEach { key ->
        val value = optString(key).trim()
        if (value.isNotEmpty() && value != "null") return value
    }
    return ""
}

private fun JSONObject.optLongAny(vararg keys: String): Long? {
    keys.forEach { key ->
        if (has(key) && !isNull(key)) {
            val value = optLong(key, Long.MIN_VALUE)
            if (value != Long.MIN_VALUE) return value
        }
    }
    return null
}

private fun JSONObject.optBooleanAny(vararg keys: String): Boolean {
    keys.forEach { key ->
        if (has(key) && !isNull(key)) {
            return optBoolean(key, false)
        }
    }
    return false
}
