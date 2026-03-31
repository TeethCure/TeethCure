package com.teethcure.demo.filter.config

import androidx.compose.ui.graphics.Color

// ── 파티클 타입 ───────────────────────────────────────

enum class FilterParticleType {
    BUBBLE,      // 물/거품 계열
    SPARKLE,     // 빛/반짝임 계열
    LEAF,        // 자연/식물 계열
    LIGHTNING,   // 전기 계열
    HEART,       // 달콤/사랑 계열
    SNOWFLAKE,   // 얼음 계열
    MUSIC_NOTE,  // 음악 계열
    STAR,        // 별/황금 계열
}

// ── 캐릭터별 PNG 필터 설정 ────────────────────────────

data class FilterAnimConfig(
    val characterId: String,       // GameCatalog.characters[n].id 와 반드시 일치
    val pngAssetPath: String,      // assets/ 기준 경로

    val particleType: FilterParticleType,
    val particleCount: Int = 18,
    val particleColor: Color,
    val particleColorSecondary: Color,
    val particleSizeRange: ClosedFloatingPointRange<Float> = 4f..12f,
    val particleSpeedRange: ClosedFloatingPointRange<Float> = 0.5f..1.8f,

    val glowColor: Color = Color.Transparent,
    val glowRadius: Float = 120f,

    val bobAmplitude: Float = 10f,
    val bobDurationMs: Int = 1200,
    val bobRotationDeg: Float = 3f,

    // PNG 이미지 내에서 콘텐츠 위치 보정
    // 0.5 = 이미지 중앙이 앵커, 0.75 = 이미지 상단 75% 지점이 앵커 (기본값)
    // 캐릭터가 이미지 하단에 있으면 값 낮춤, 상단에 있으면 값 높임
    val anchorYRatio: Float = 0.75f,
)

// ── 25개 캐릭터 설정 ──────────────────────────────────
// characterId = GameCatalog의 id 그대로 사용

object FilterAnimConfigs {

    val ALL = listOf(

        // ══ Foam Waterfall Forest ════════════════════

        // aqua — 물방울 + 얼음 결정잎
        FilterAnimConfig(
            characterId            = "aqua",
            pngAssetPath           = "characters_filter/AquaFilter.png",
            particleType           = FilterParticleType.BUBBLE,
            particleCount          = 20,
            particleColor          = Color(0xFF7EC8F0),
            particleColorSecondary = Color(0xFF0077CC),
            particleSizeRange      = 4f..14f,
            particleSpeedRange     = 0.5f..1.6f,
            glowColor              = Color(0x440088FF),
            glowRadius             = 130f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.65f,
        ),

        // bubbleeth — 거품 구름 아치 + 파란 비눗방울
        FilterAnimConfig(
            characterId            = "bubbleeth",
            pngAssetPath           = "characters_filter/BubbleFilter.png",
            particleType           = FilterParticleType.BUBBLE,
            particleCount          = 26,
            particleColor          = Color(0xFFCCEEFF),
            particleColorSecondary = Color(0xFF55AAEE),
            particleSizeRange      = 3f..16f,
            particleSpeedRange     = 0.4f..1.6f,
            glowColor              = Color(0x3355AAFF),
            glowRadius             = 140f,
            bobAmplitude           = 11f,
            bobDurationMs          = 1150,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // minteeth — 초록 잎 날개 + 소용돌이
        FilterAnimConfig(
            characterId            = "minteeth",
            pngAssetPath           = "characters_filter/MintyFilter.png",
            particleType           = FilterParticleType.LEAF,
            particleCount          = 18,
            particleColor          = Color(0xFFCCFF99),
            particleColorSecondary = Color(0xFF44BB44),
            particleSizeRange      = 5f..14f,
            particleSpeedRange     = 0.4f..1.3f,
            glowColor              = Color(0x4455CC55),
            glowRadius             = 135f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1300,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.50f,
        ),

        // soda — 구름 + 눈송이 머리띠
        FilterAnimConfig(
            characterId            = "soda",
            pngAssetPath           = "characters_filter/SodaFilter.png",
            particleType           = FilterParticleType.SNOWFLAKE,
            particleCount          = 18,
            particleColor          = Color(0xFFEEF8FF),
            particleColorSecondary = Color(0xFF99CCEE),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.3f..1.1f,
            glowColor              = Color(0x3399CCFF),
            glowRadius             = 130f,
            bobAmplitude           = 8f,
            bobDurationMs          = 1400,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.60f,
        ),

        // sparkeeth — 거품 구름 + 파란 비눗방울
        FilterAnimConfig(
            characterId            = "sparkeeth",
            pngAssetPath           = "characters_filter/SparkyFilter.png",
            particleType           = FilterParticleType.BUBBLE,
            particleCount          = 22,
            particleColor          = Color(0xFFB8D8F8),
            particleColorSecondary = Color(0xFF5599CC),
            particleSizeRange      = 4f..14f,
            particleSpeedRange     = 0.5f..1.6f,
            glowColor              = Color(0x337EC8F0),
            glowRadius             = 125f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.60f,
        ),

        // sunnyteeth — 주황 구슬 왕관 + 번개
        FilterAnimConfig(
            characterId            = "sunnyteeth",
            pngAssetPath           = "characters_filter/SunnyFilter.png",
            particleType           = FilterParticleType.LIGHTNING,
            particleCount          = 14,
            particleColor          = Color(0xFFFFDD44),
            particleColorSecondary = Color(0xFFFF8800),
            particleSizeRange      = 6f..16f,
            particleSpeedRange     = 1.2f..2.8f,
            glowColor              = Color(0x55FF9900),
            glowRadius             = 145f,
            bobAmplitude           = 13f,
            bobDurationMs          = 950,
            bobRotationDeg         = 5f,
            anchorYRatio           = 0.55f,
        ),

        // ══ Sweet Refreshing Fruit Garden ════════════

        // berryteeth — 포도 왕관 + 고양이귀
        FilterAnimConfig(
            characterId            = "berryteeth",
            pngAssetPath           = "characters_filter/BerryFilter.png",
            particleType           = FilterParticleType.SPARKLE,
            particleCount          = 16,
            particleColor          = Color(0xFFCC88FF),
            particleColorSecondary = Color(0xFF8833CC),
            particleSizeRange      = 4f..11f,
            particleSpeedRange     = 0.6f..1.5f,
            glowColor              = Color(0x33AA44FF),
            glowRadius             = 115f,
            bobAmplitude           = 9f,
            bobDurationMs          = 1300,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // cherryteeth — 체리 머리띠 + 흰 날개
        FilterAnimConfig(
            characterId            = "cherryteeth",
            pngAssetPath           = "characters_filter/CherryFilter.png",
            particleType           = FilterParticleType.HEART,
            particleCount          = 16,
            particleColor          = Color(0xFFFF8899),
            particleColorSecondary = Color(0xFFDD2244),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.6f..1.6f,
            glowColor              = Color(0x44FF3355),
            glowRadius             = 120f,
            bobAmplitude           = 11f,
            bobDurationMs          = 1100,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.75f,
        ),

        // peachyeeth — 핑크 리본 + 흰 꽃
        FilterAnimConfig(
            characterId            = "peachyeeth",
            pngAssetPath           = "characters_filter/PeachFilter.png",
            particleType           = FilterParticleType.HEART,
            particleCount          = 14,
            particleColor          = Color(0xFFFFCCCC),
            particleColorSecondary = Color(0xFFFF9999),
            particleSizeRange      = 3f..10f,
            particleSpeedRange     = 0.4f..1.2f,
            glowColor              = Color(0x33FFAAAA),
            glowRadius             = 105f,
            bobAmplitude           = 8f,
            bobDurationMs          = 1350,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.40f,
        ),

        // sugarteeth — 핑크 사탕 + 꽃
        FilterAnimConfig(
            characterId            = "sugarteeth",
            pngAssetPath           = "characters_filter/SugerFilter.png",
            particleType           = FilterParticleType.HEART,
            particleCount          = 18,
            particleColor          = Color(0xFFFFAACC),
            particleColorSecondary = Color(0xFFFF4499),
            particleSizeRange      = 4f..13f,
            particleSpeedRange     = 0.6f..1.6f,
            glowColor              = Color(0x44FF66BB),
            glowRadius             = 120f,
            bobAmplitude           = 11f,
            bobDurationMs          = 1100,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.45f,
        ),

        // taffyteeth — 황금 고양이귀 머리띠
        FilterAnimConfig(
            characterId            = "taffyteeth",
            pngAssetPath           = "characters_filter/TaffyFilter.png",
            particleType           = FilterParticleType.STAR,
            particleCount          = 16,
            particleColor          = Color(0xFFFFF0AA),
            particleColorSecondary = Color(0xFFFFBB00),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.5f..1.5f,
            glowColor              = Color(0x44FFCC00),
            glowRadius             = 120f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // ══ Sparkling Crystal Cave ════════════════════

        // crystalteeth — 얼음 결정 왕관 + 반짝이
        FilterAnimConfig(
            characterId            = "crystalteeth",
            pngAssetPath           = "characters_filter/CrystalFilter.png",
            particleType           = FilterParticleType.SNOWFLAKE,
            particleCount          = 16,
            particleColor          = Color(0xFFCCEEFF),
            particleColorSecondary = Color(0xFF66BBFF),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.3f..1.0f,
            glowColor              = Color(0x4466BBFF),
            glowRadius             = 130f,
            bobAmplitude           = 6f,
            bobDurationMs          = 1600,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.60f,
        ),

        // glimmereeth — 황금+분홍 결정 왕관
        FilterAnimConfig(
            characterId            = "glimmereeth",
            pngAssetPath           = "characters_filter/GlimmerFilter.png",
            particleType           = FilterParticleType.STAR,
            particleCount          = 22,
            particleColor          = Color(0xFFFFF3AA),
            particleColorSecondary = Color(0xFFFFAA00),
            particleSizeRange      = 5f..16f,
            particleSpeedRange     = 0.6f..1.8f,
            glowColor              = Color(0x66FFCC00),
            glowRadius             = 150f,
            bobAmplitude           = 12f,
            bobDurationMs          = 1100,
            bobRotationDeg         = 4f,
            anchorYRatio           = 0.55f,
        ),

        // coolteeth — 다이아몬드/소금 결정 왕관
        FilterAnimConfig(
            characterId            = "coolteeth",
            pngAssetPath           = "characters_filter/SaltyFilter.png",
            particleType           = FilterParticleType.SNOWFLAKE,
            particleCount          = 14,
            particleColor          = Color(0xFFF0F4FF),
            particleColorSecondary = Color(0xFFBBCCDD),
            particleSizeRange      = 4f..11f,
            particleSpeedRange     = 0.3f..1.0f,
            glowColor              = Color(0x22CCDDEE),
            glowRadius             = 115f,
            bobAmplitude           = 6f,
            bobDurationMs          = 1500,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.65f,
        ),

        // shiningteeth — 얼음 결정 왕관 + 노란 반짝이
        FilterAnimConfig(
            characterId            = "shiningteeth",
            pngAssetPath           = "characters_filter/ShiningFilter.png",
            particleType           = FilterParticleType.SPARKLE,
            particleCount          = 20,
            particleColor          = Color(0xFFFFFFCC),
            particleColorSecondary = Color(0xFFAADDFF),
            particleSizeRange      = 4f..13f,
            particleSpeedRange     = 0.5f..1.5f,
            glowColor              = Color(0x44AADDFF),
            glowRadius             = 140f,
            bobAmplitude           = 9f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.60f,
        ),

        // ══ Clouds Of Slight Night ════════════════════

        // dewyteeth — 뿔 모양 물컵 + 물방울
        FilterAnimConfig(
            characterId            = "dewyteeth",
            pngAssetPath           = "characters_filter/DewyFilter.png",
            particleType           = FilterParticleType.BUBBLE,
            particleCount          = 18,
            particleColor          = Color(0xFFAADDFF),
            particleColorSecondary = Color(0xFF5599EE),
            particleSizeRange      = 4f..11f,
            particleSpeedRange     = 0.5f..1.5f,
            glowColor              = Color(0x335599FF),
            glowRadius             = 115f,
            bobAmplitude           = 9f,
            bobDurationMs          = 1250,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // guardteeth — 기사 투구 + 파란 깃털
        FilterAnimConfig(
            characterId            = "guardteeth",
            pngAssetPath           = "characters_filter/GuardFilter.png",
            particleType           = FilterParticleType.SPARKLE,
            particleCount          = 14,
            particleColor          = Color(0xFFDDEEFF),
            particleColorSecondary = Color(0xFF8899BB),
            particleSizeRange      = 4f..11f,
            particleSpeedRange     = 0.4f..1.2f,
            glowColor              = Color(0x228899CC),
            glowRadius             = 110f,
            bobAmplitude           = 7f,
            bobDurationMs          = 1500,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.65f,
        ),

        // lullyeeth — 구름+양 + 달 슬리퍼 모자
        FilterAnimConfig(
            characterId            = "lullyeeth",
            pngAssetPath           = "characters_filter/LullyFilter.png",
            particleType           = FilterParticleType.SPARKLE,
            particleCount          = 14,
            particleColor          = Color(0xFFEEDDFF),
            particleColorSecondary = Color(0xFFBB88EE),
            particleSizeRange      = 4f..10f,
            particleSpeedRange     = 0.2f..0.8f,
            glowColor              = Color(0x33BB88FF),
            glowRadius             = 120f,
            bobAmplitude           = 7f,
            bobDurationMs          = 1600,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.60f,
        ),

        // melodyeeth — 핑크 곱슬머리 + 리본 + 고양이귀
        FilterAnimConfig(
            characterId            = "melodyeeth",
            pngAssetPath           = "characters_filter/MelodyFilter.png",
            particleType           = FilterParticleType.HEART,
            particleCount          = 16,
            particleColor          = Color(0xFFFFCCDD),
            particleColorSecondary = Color(0xFFFF77AA),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.6f..1.5f,
            glowColor              = Color(0x44FF88BB),
            glowRadius             = 125f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1150,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // milkyteeth — 꽃 + 토끼귀 머리띠
        FilterAnimConfig(
            characterId            = "milkyteeth",
            pngAssetPath           = "characters_filter/MilkyFilter.png",
            particleType           = FilterParticleType.SPARKLE,
            particleCount          = 14,
            particleColor          = Color(0xFFFFEEF4),
            particleColorSecondary = Color(0xFFFFAACC),
            particleSizeRange      = 3f..9f,
            particleSpeedRange     = 0.4f..1.1f,
            glowColor              = Color(0x33FFBBDD),
            glowRadius             = 110f,
            bobAmplitude           = 8f,
            bobDurationMs          = 1350,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.50f,
        ),

        // ══ High Tech Dental City ═════════════════════

        // brushteeth — 황금 왕관 + 흰 깃털
        FilterAnimConfig(
            characterId            = "brushteeth",
            pngAssetPath           = "characters_filter/BrushFilter.png",
            particleType           = FilterParticleType.STAR,
            particleCount          = 18,
            particleColor          = Color(0xFFFFF0AA),
            particleColorSecondary = Color(0xFFFFAA00),
            particleSizeRange      = 5f..14f,
            particleSpeedRange     = 0.5f..1.4f,
            glowColor              = Color(0x55FFCC00),
            glowRadius             = 145f,
            bobAmplitude           = 8f,
            bobDurationMs          = 1400,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.60f,
        ),

        // cocoteeth — 타마린드 뿌리 + 초록 잎
        FilterAnimConfig(
            characterId            = "cocoteeth",
            pngAssetPath           = "characters_filter/CocoFilter.png",
            particleType           = FilterParticleType.LEAF,
            particleCount          = 14,
            particleColor          = Color(0xFFD4A870),
            particleColorSecondary = Color(0xFF886633),
            particleSizeRange      = 5f..13f,
            particleSpeedRange     = 0.4f..1.2f,
            glowColor              = Color(0x22AA7733),
            glowRadius             = 110f,
            bobAmplitude           = 8f,
            bobDurationMs          = 1400,
            bobRotationDeg         = 2f,
            anchorYRatio           = 0.55f,
        ),

        // gloweeth — 초록 식물 + 꽃
        FilterAnimConfig(
            characterId            = "gloweeth",
            pngAssetPath           = "characters_filter/GlowFilter.png",
            particleType           = FilterParticleType.LEAF,
            particleCount          = 18,
            particleColor          = Color(0xFFAAFFCC),
            particleColorSecondary = Color(0xFF33CC77),
            particleSizeRange      = 5f..13f,
            particleSpeedRange     = 0.4f..1.3f,
            glowColor              = Color(0x4433DD88),
            glowRadius             = 140f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1300,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.60f,
        ),

        // flossyeeth — 치약 + 파란 귀 머리띠
        FilterAnimConfig(
            characterId            = "flossyeeth",
            pngAssetPath           = "characters_filter/PlossyFilter.png",
            particleType           = FilterParticleType.BUBBLE,
            particleCount          = 22,
            particleColor          = Color(0xFFDDEEFF),
            particleColorSecondary = Color(0xFF4499EE),
            particleSizeRange      = 5f..15f,
            particleSpeedRange     = 0.5f..1.5f,
            glowColor              = Color(0x444499FF),
            glowRadius             = 125f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.55f,
        ),

        // viviteeth — 빨간 사과 링 + 초록 잎
        FilterAnimConfig(
            characterId            = "viviteeth",
            pngAssetPath           = "characters_filter/ViviFilter.png",
            particleType           = FilterParticleType.HEART,
            particleCount          = 16,
            particleColor          = Color(0xFFFFAAAA),
            particleColorSecondary = Color(0xFFDD2222),
            particleSizeRange      = 4f..12f,
            particleSpeedRange     = 0.5f..1.4f,
            glowColor              = Color(0x44FF3333),
            glowRadius             = 120f,
            bobAmplitude           = 10f,
            bobDurationMs          = 1200,
            bobRotationDeg         = 3f,
            anchorYRatio           = 0.80f,
        ),
    )

    private val map: Map<String, FilterAnimConfig> by lazy {
        ALL.associateBy { it.characterId }
    }

    /** GameCatalog.characters[n].id 를 그대로 넘기면 됨 */
    fun getConfig(characterId: String): FilterAnimConfig? = map[characterId]

    // DB의 Long characterId → 필터 string ID 매핑
    // (GameCatalog 주석의 언락 순서 기준)
    private val dbIdToFilterId: Map<Long, String> = mapOf(
        1L  to "aqua",
        2L  to "bubbleeth",
        3L  to "minteeth",
        4L  to "soda",
        5L  to "sparkeeth",
        6L  to "sunnyteeth",
        7L  to "berryteeth",
        8L  to "cherryteeth",
        9L  to "peachyeeth",
        10L to "sugarteeth",
        11L to "taffyteeth",
        12L to "crystalteeth",
        13L to "glimmereeth",
        14L to "coolteeth",
        15L to "shiningteeth",
        16L to "dewyteeth",
        17L to "guardteeth",
        18L to "lullyeeth",
        19L to "melodyeeth",
        20L to "milkyteeth",
        21L to "brushteeth",
        22L to "cocoteeth",
        23L to "gloweeth",
        24L to "flossyeeth",
        25L to "viviteeth",
    )

    /** DB Long ID로 필터 config 조회 */
    fun getConfigByDbId(dbId: Long): FilterAnimConfig? =
        dbIdToFilterId[dbId]?.let { getConfig(it) }
}