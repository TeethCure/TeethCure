package com.teethcure.demo

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class CharacterRepository(
    private val baseUrl: String = BuildConfig.PROFILE_API_BASE_URL,
) {
    private var accessToken: String? = null

    fun updateAccessToken(token: String?) {
        accessToken = token
    }

    fun fetchCharacters(): List<CharacterInfo> {
        return runCatching {
            val responseBody = get("/api/characters")
            parseCharacters(responseBody)
                .sortedWith(compareBy<CharacterInfo> { it.regionId }.thenBy { it.characterId })
                .ifEmpty { mockCharacters() }
        }.getOrElse {
            mockCharacters()
        }
    }

    fun fetchUnlockedCharacterIds(profileId: Long): Set<Long> {
        val fallback = setOf(GameCatalog.DEFAULT_MAIN_CHARACTER_ID)
        if (profileId <= 0L) return fallback

        return runCatching {
            val responseBody = get("/api/collections/$profileId")
            parseCharacters(responseBody)
                .mapTo(linkedSetOf()) { it.characterId }
                .ifEmpty { fallback }
        }.getOrElse {
            fallback
        }
    }

    fun selectCharacter(
        profileId: Long,
        characterId: Long,
    ) {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/collections/select")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            connectTimeout = 5_000
            readTimeout = 5_000
            doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            accessToken
                ?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }

        val payload = JSONObject()
            .put("profileId", profileId)
            .put("characterId", characterId)
            .toString()

        try {
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(payload)
            }

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                throw IllegalStateException("Character selection failed. (HTTP $statusCode)")
            }
        } finally {
            connection.disconnect()
        }
    }

    // 양치 결과 전송
    data class BrushingResultResponse(
        val succeed: Boolean,
        val rewardAvailable: Boolean,
        val lastBrushingAt: String,
    )

    fun submitBrushingResult(
        profileId: Long,
        characterId: Long,
        durationSec: Int,
        purificationPercent: Int,
    ): BrushingResultResponse {
        val endpoint = URL("${baseUrl.trimEnd('/')}/api/brushing/result")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 5_000
            readTimeout = 5_000
            doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            accessToken
                ?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }

        val payload = JSONObject()
            .put("profileId", profileId.toString())
            .put("characterId", characterId.toString())
            .put("durationSec", durationSec.toString())
            .put("purificationPercent", purificationPercent.toString())
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }

            val statusCode = connection.responseCode
            val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = bodyStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                throw IllegalStateException("양치 결과 전송에 실패했습니다. (HTTP $statusCode)")
            }

            val json = JSONObject(responseBody)
            return BrushingResultResponse(
                succeed = json.optBoolean("succeed", false),
                rewardAvailable = json.optBoolean("RewardAvailable", false),
                lastBrushingAt = json.optString("lastBrushingAt", ""),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun get(path: String): String {
        val endpoint = URL("${baseUrl.trimEnd('/')}$path")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5_000
            readTimeout = 5_000
            setRequestProperty("Accept", "application/json")
            accessToken
                ?.takeIf { it.isNotBlank() }
                ?.let { setRequestProperty("Authorization", "Bearer $it") }
        }

        try {
            val statusCode = connection.responseCode
            val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = bodyStream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                throw IllegalStateException("Character request failed. (HTTP $statusCode)")
            }

            return responseBody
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
        val characterId = item.optLongAny("characters_id", "charactersId", "characterId", "id")
        val regionId = item.optLongAny("regions_id", "regionsId", "regionId")
        val name = item.optStringAny("characters_name", "charactersName", "characterName", "name")
        val imageUrl = item.optStringAny(
            "characters_main_image_url",
            "charactersMainImageUrl",
            "characterMainImageUrl",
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

    private fun mockCharacters(): List<CharacterInfo> {
        return listOf(
            CharacterInfo(1L, "AquaTeeth", "characters/AquaTeeth.png", 1L, true),
            CharacterInfo(2L, "BubbleTeeth", "characters/BubbleTeeth.png", 1L, false),
            CharacterInfo(3L, "MinTeeth", "characters/MinTeeth.png", 1L, false),
            CharacterInfo(4L, "SodaTeeth", "characters/SodaTeeth.png", 1L, false),
            CharacterInfo(5L, "Sparkyis", "characters/Sparkyis.png", 1L, false),
            CharacterInfo(6L, "SunnyTeeth", "characters/SunnyTeeth.png", 1L, false),
            CharacterInfo(7L, "BerryTeeth", "characters/BerryTeeth.png", 2L, false),
            CharacterInfo(8L, "CherryTeeth", "characters/CherryTeeth.png", 2L, false),
            CharacterInfo(9L, "PeachTeeth", "characters/PeachTeeth.png", 2L, false),
            CharacterInfo(10L, "SugarTeeth", "characters/SugarTeeth.png", 2L, false),
            CharacterInfo(11L, "TaffyTeeth", "characters/TaffyTeeth.png", 2L, false),
            CharacterInfo(12L, "CrystalTeeth", "characters/CrystalTeeth.png", 3L, false),
            CharacterInfo(13L, "GlimmerTeeth", "characters/GlimmerTeeth.png", 3L, false),
            CharacterInfo(14L, "SalTeeth", "characters/SalTeeth.png", 3L, false),
            CharacterInfo(15L, "ShiningTeeth", "characters/ShiningTeeth.png", 3L, false),
            CharacterInfo(16L, "DewyTeeth", "characters/DewyTeeth.png", 4L, false),
            CharacterInfo(17L, "GuardTeeth", "characters/GuardTeeth.png", 4L, false),
            CharacterInfo(18L, "LullyTeeth", "characters/LullyTeeth.png", 4L, false),
            CharacterInfo(19L, "Melodyis", "characters/Melodyis.png", 4L, false),
            CharacterInfo(20L, "MilkyTeeth", "characters/MilkyTeeth.png", 4L, false),
            CharacterInfo(21L, "BrushTeeth", "characters/BrushTeeth.png", 5L, false),
            CharacterInfo(22L, "CocoTeeth", "characters/CocoTeeth.png", 5L, false),
            CharacterInfo(23L, "GlowTeeth", "characters/GlowTeeth.png", 5L, false),
            CharacterInfo(24L, "Plossyis", "characters/Plossyis.png", 5L, false),
            CharacterInfo(25L, "ViviTeeth", "characters/ViviTeeth.png", 5L, false),
        )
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
