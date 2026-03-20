package com.teethcure.demo

data class CharacterInfo(
    val characterId: Long,
    val name: String,
    val imageUrl: String,
    val regionId: Long,
    val isDefault: Boolean,
)

data class RegionInfo(
    val id: Long,
    val slug: String,
    val name: String,
    val assetPath: String,
)

object GameCatalog {
    const val WORLD_MAP_ASSET = "world_map/World1_FoamWaterfallForest.png"
    const val STROKES_PER_ZONE = 50
    const val SESSION_DURATION_SEC = 120

    private val unveilRegionOrder = listOf(1L, 2L, 3L, 4L)
    // DB seed 기준 다음 언락 순서.
    // Region 1: 5 스파키스 -> 3 민티스 -> 2 버블티스 -> 1 아쿠아티스 -> 6 써니티스 -> 4 소다티스
    // Region 2: 9 피치티스 -> 7 베리티스 -> 10 슈가티스 -> 11 태피티스 -> 8 체리티스
    // Region 3: 13 글리머티스 -> 12 크리스탈티스 -> 14 솔티스 -> 15 샤이닝티스
    // Region 4: 18 룰리티스 -> 19 멜로디스 -> 16 듀이티스 -> 20 밀키티스 -> 17 가드티스
    // Region 5는 현재 다음 언락 가이드 순서에서 제외.
    private val unveilCharacterIdsInOrder = listOf(
        5L, 3L, 2L, 1L, 6L, 4L,
        9L, 7L, 10L, 11L, 8L,
        13L, 12L, 14L, 15L,
        18L, 19L, 16L, 20L, 17L,
    )

    val regions = listOf(
        RegionInfo(
            id = 1L,
            slug = "foam-waterfall-forest",
            name = "거품 폭포의 숲",
            assetPath = "world_map/World1_FoamWaterfallForest.png",
        ),
        RegionInfo(
            id = 2L,
            slug = "sweet-refreshing-fruit-garden",
            name = "달콤상큼 과일 정원",
            assetPath = "world_map/World2_SweetRefreshingFruitGarden.png",
        ),
        RegionInfo(
            id = 3L,
            slug = "sparkling-crystal-cave",
            name = "반짝반짝 수정 동굴",
            assetPath = "world_map/World3_SparklingCrystalCave.png",
        ),
        RegionInfo(
            id = 4L,
            slug = "clouds-of-slight-night",
            name = "고요한 밤의 구름",
            assetPath = "world_map/World4_CloudsOfSlightNight.png",
        ),
        RegionInfo(
            id = 5L,
            slug = "high-tech-dental-city",
            name = "하이테크 덴탈 시티",
            assetPath = "world_map/World5_HighTechDentalCity.png",
        ),
    )

    fun regionById(regionId: Long): RegionInfo? = regions.firstOrNull { it.id == regionId }

    fun nextUnveilCharacter(
        characters: List<CharacterInfo>,
        unlockedCharacterIds: Set<Long>,
    ): CharacterInfo? {
        val orderedCharacters = charactersByUnveilOrder(characters)
        return orderedCharacters.firstOrNull { it.characterId !in unlockedCharacterIds }
    }

    fun charactersByUnveilOrder(characters: List<CharacterInfo>): List<CharacterInfo> {
        val ordered = buildList {
            val byId = characters.associateBy { it.characterId }

            unveilCharacterIdsInOrder.forEach { characterId ->
                byId[characterId]?.let(::add)
            }

            characters
                .filterNot { candidate -> any { it.characterId == candidate.characterId } }
                .sortedWith(
                    compareBy<CharacterInfo> { character ->
                        unveilRegionOrder.indexOf(character.regionId).let { index ->
                            if (index == -1) Int.MAX_VALUE else index
                        }
                    }.thenBy { it.regionId }.thenBy { it.characterId },
                )
                .forEach(::add)
        }

        return ordered
    }
}
