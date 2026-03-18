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
            name = "Foam Waterfall Forest",
            assetPath = "world_map/World1_FoamWaterfallForest.png",
        ),
        RegionInfo(
            id = 2L,
            slug = "sweet-refreshing-fruit-garden",
            name = "Sweet Refreshing Fruit Garden",
            assetPath = "world_map/World2_SweetRefreshingFruitGarden.png",
        ),
        RegionInfo(
            id = 3L,
            slug = "sparkling-crystal-cave",
            name = "Sparkling Crystal Cave",
            assetPath = "world_map/World3_SparklingCrystalCave.png",
        ),
        RegionInfo(
            id = 4L,
            slug = "clouds-of-slight-night",
            name = "Clouds Of Slight Night",
            assetPath = "world_map/World4_CloudsOfSlightNight.png",
        ),
        RegionInfo(
            id = 5L,
            slug = "high-tech-dental-city",
            name = "High Tech Dental City",
            assetPath = "world_map/World5_HighTechDentalCity.png",
        ),
    )

    fun regionById(regionId: Long): RegionInfo? = regions.firstOrNull { it.id == regionId }
}
