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
}
