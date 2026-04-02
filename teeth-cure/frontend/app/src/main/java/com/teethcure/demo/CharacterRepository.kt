package com.teethcure.demo

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

data class BrushingReadyInfo(
    val profileId: Long,
    val mainCharacterId: Long,
    val mainCharacterMainImageUrl: String,
    val rescueCharacterId: Long?,
    val rescueCharacterMainImageUrl: String?,
    val canRescue: Boolean,
)

data class BrushingStatusInfo(
    val lastBrushingAt: String?,
)

data class CharacterCollectionDetail(
    val profileCharacterId: Long?,
    val isSelected: Boolean,
    val characterId: Long,
    val characterName: String,
    val regionId: Long?,
    val characterStoryVideoUrl: String?,
    val characterMainImageUrl: String?,
    val characterDescription: String,
)

class CharacterRepository(
    private val baseUrl: String = BuildConfig.PROFILE_API_BASE_URL,
) {
    private var accessToken: String? = null
    private val collectionDetailCache = mutableMapOf<Pair<Long, Long>, CharacterCollectionDetail>()

    fun updateAccessToken(token: String?) {
        accessToken = token
    }

    fun fetchCharacters(profileId: Long? = null): List<CharacterInfo> {
        // 1) 전체 캐릭터 목록 확보 (잠긴 캐릭터 실루엣 표시용)
        val allCharacters = runCatching {
            val responseBody = get("/api/characters")
            parseCharacters(responseBody)
                .sortedWith(compareBy<CharacterInfo> { it.regionId }.thenBy { it.characterId })
                .ifEmpty { mockCharacters() }
        }.getOrElse { mockCharacters() }

        // 2) profileId가 있으면 collections/all에서 한국어 이름만 가져와 병합
        if (profileId != null && profileId > 0L) {
            val koreanNameMap = runCatching {
                val responseBody = get("/api/collections/all?profileId=$profileId")
                parseCharacters(responseBody).associate { it.characterId to it.name }
            }.getOrElse { emptyMap() }

            if (koreanNameMap.isNotEmpty()) {
                return allCharacters.map { character ->
                    val koreanName = koreanNameMap[character.characterId]
                    if (koreanName != null) character.copy(name = koreanName) else character
                }
            }
        }

        return allCharacters
    }

    fun fetchUnlockedCharacterIds(profileId: Long): Set<Long> {
        val fallback = setOf(GameCatalog.DEFAULT_MAIN_CHARACTER_ID)
        if (profileId <= 0L) return fallback

        return runCatching {
            val responseBody = get("/api/collections/all?profileId=$profileId") // 버그 수정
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
            synchronized(collectionDetailCache) {
                collectionDetailCache.keys.removeAll { (cachedProfileId, _) -> cachedProfileId == profileId }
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
        val brushingLogId: Long? = null,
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
            .put("profileId", profileId)
            .put("characterId", characterId)
            .put("durationSec", durationSec)
            .put("purificationPercent", purificationPercent)
            .toString()

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }

            val statusCode = connection.responseCode
            val bodyStream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseBody = bodyStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                throw IllegalStateException("양치 결과 전송에 실패했습니다. (HTTP $statusCode)")
            }

            android.util.Log.d("BrushingResult", "response: $responseBody")
            val json = JSONObject(responseBody)
            return BrushingResultResponse(
                succeed = json.optBoolean("succeed", false),
                rewardAvailable = json.optBoolean("RewardAvailable", false),
                lastBrushingAt = json.optString("lastBrushingAt", ""),
                brushingLogId = json.optLong("brushingLogId", -1L).takeIf { it > 0L },
            )
        } finally {
            connection.disconnect()
        }
    }

    fun fetchBrushingReady(profileId: Long): BrushingReadyInfo {
        val responseBody = get("/api/brushing/ready?profileId=$profileId")
        return parseBrushingReady(responseBody)
    }

    fun fetchBrushingStatus(profileId: Long): BrushingStatusInfo {
        val responseBody = get("/api/brushing/status?profileId=$profileId")
        return parseBrushingStatus(responseBody)
    }

    fun fetchCharacterCollectionDetail(
        profileId: Long,
        characterId: Long,
    ): CharacterCollectionDetail {
        val cacheKey = profileId to characterId
        synchronized(collectionDetailCache) {
            collectionDetailCache[cacheKey]?.let {
                android.util.Log.d("StoryFlow", "detail cache hit profileId=$profileId characterId=$characterId")
                return it
            }
        }
        android.util.Log.d("StoryFlow", "detail fetch start profileId=$profileId characterId=$characterId")
        val responseBody = get("/api/collections/detail?profileId=$profileId&characterId=$characterId")
        return parseCharacterCollectionDetail(responseBody).also { detail ->
            synchronized(collectionDetailCache) {
                collectionDetailCache[cacheKey] = detail
            }
            android.util.Log.d(
                "StoryFlow",
                "detail fetch success profileId=$profileId characterId=$characterId hasVideo=${!detail.characterStoryVideoUrl.isNullOrBlank()}",
            )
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
            val responseBody = bodyStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (statusCode !in 200..299) {
                throw IllegalStateException("양치 준비 정보를 불러오지 못했습니다. (HTTP $statusCode)")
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
        // API에서 한국어 characterName을 그대로 사용
        val name = item.optStringAny("characters_name", "charactersName", "characterName", "name")
        val rawImageUrl = item.optStringAny(
            "characters_main_image_url",
            "charactersMainImageUrl",
            "characterMainImageUrl",
            "mainImageUrl",
            "imageUrl",
        )
        val isDefault = item.optBooleanAny("is_default", "isDefault")

        if (characterId == null || regionId == null || name.isBlank() || rawImageUrl.isBlank()) {
            return null
        }

        // 백엔드 URL → 로컬 에셋 경로로 변환 (이름은 한국어, 이미지는 로컬 에셋)
        // ex) "https://.../AquaTeeth.png" → "characters/AquaTeeth.png"
        val imageUrl = if (rawImageUrl.startsWith("http://") || rawImageUrl.startsWith("https://")) {
            "characters/${rawImageUrl.substringAfterLast("/")}"
        } else {
            rawImageUrl
        }

        return CharacterInfo(
            characterId = characterId,
            name = name,
            imageUrl = imageUrl,
            regionId = regionId,
            isDefault = isDefault,
        )
    }

    private fun parseBrushingReady(rawJson: String): BrushingReadyInfo {
        val root = JSONObject(rawJson)
        val profileId = root.optLongAny("profileId", "profile_id")
            ?: throw IllegalStateException("양치 준비 정보에 profileId가 없습니다.")
        val mainCharacterId = root.optLongAny("mainCharacterId", "main_character_id")
            ?: throw IllegalStateException("양치 준비 정보에 mainCharacterId가 없습니다.")
        val mainCharacterMainImageUrl = root.optStringAny(
            "mainCharacterMainImageUrl",
            "main_character_main_image_url",
        )
        if (mainCharacterMainImageUrl.isBlank()) {
            throw IllegalStateException("양치 준비 정보에 메인 캐릭터 이미지가 없습니다.")
        }

        return BrushingReadyInfo(
            profileId = profileId,
            mainCharacterId = mainCharacterId,
            mainCharacterMainImageUrl = mainCharacterMainImageUrl,
            rescueCharacterId = root.optLongAny("rescueCharacterId", "rescue_character_id"),
            rescueCharacterMainImageUrl = root.optStringAny(
                "rescueCharactedMainImageUrl",
                "rescueCharacterMainImageUrl",
                "rescue_character_main_image_url",
            ).ifBlank { null },
            canRescue = root.optBooleanAny("canRescue", "can_rescue"),
        )
    }

    private fun parseBrushingStatus(rawJson: String): BrushingStatusInfo {
        val root = JSONObject(rawJson)
        return BrushingStatusInfo(
            lastBrushingAt = root.optStringAny(
                "lastBrushingAt",
                "last_brushing_at",
            ).ifBlank { null },
        )
    }

    private fun parseCharacterCollectionDetail(rawJson: String): CharacterCollectionDetail {
        val root = JSONObject(rawJson)
        val characterId = root.optLongAny("characterId", "charactersId", "characters_id")
            ?: throw IllegalStateException("Character detail response is missing characterId.")
        val characterName = root.optStringAny("characterName", "charactersName", "characters_name")
            .ifBlank { "Unknown Character" }
        val regionId = root.optLongAny("regionId", "regionsId", "regions_id")
            ?: root.optStringAny("regionId").toLongOrNull()
        val storyVideoUrl = root.optStringAny(
            "characterStoryVideoUrl",
            "charactersStoryVideoUrl",
            "storyVideoUrl",
        ).ifBlank { null }
        val mainImageUrl = root.optStringAny(
            "characterMainImageUrl",
            "charactersMainImageUrl",
            "mainImageUrl",
        ).ifBlank { null }
        val description = root.optStringAny(
            "characterDescription",
            "charactersDescription",
            "description",
        )

        return CharacterCollectionDetail(
            profileCharacterId = root.optLongAny("profileCharacterId", "profile_character_id"),
            isSelected = root.optBooleanAny("isSelected", "selected"),
            characterId = characterId,
            characterName = characterName,
            regionId = regionId,
            characterStoryVideoUrl = storyVideoUrl,
            characterMainImageUrl = mainImageUrl,
            characterDescription = description,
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
