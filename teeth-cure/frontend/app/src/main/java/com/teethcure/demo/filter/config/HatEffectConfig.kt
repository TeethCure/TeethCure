package com.teethcure.demo.filter.config

import androidx.compose.ui.graphics.Color

enum class ParticleShape {
    BUBBLE,
    LEAF,
    LIGHTNING,
}

data class HatEffectConfig(
    val characterId: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val highlightColor: Color = Color.White,
    val glowColor: Color = Color.Transparent,
    val particleShape: ParticleShape,
    val particleCount: Int = 20,
    val particleSizeRange: ClosedFloatingPointRange<Float> = 4f..14f,
    val particleSpeedRange: ClosedFloatingPointRange<Float> = 0.6f..1.8f,
    val bobAmplitude: Float = 10f,
    val bobDurationMs: Int = 1200,
    val bobRotationDeg: Float = 4f,
    val baseCircles: List<Triple<Float, Float, Float>> = DEFAULT_BASE_CIRCLES,
    val hasGlowPulse: Boolean = false,
)

// ── 모자 베이스 프리셋 ────────────────────────────────
//
// 좌표 기준:
//   (0, 0) = filterAnchorY = 이마 바로 위 앵커포인트
//   y 음수 = 위쪽  ← 모든 원이 y <= 0 이어야 이마 위로만 그려짐
//
//   y=-88 ●   ●   ●      ← 3층(꼭대기)
//   y=-56   ●●●●●        ← 2층
//   y=-20  ●●●●●●        ← 1층(이마에 맞닿음)
//   (0,0) ─────────────── 이마 앵커

/** 기본 보글보글 모자 (Sparky, Minty) */
val DEFAULT_BASE_CIRCLES = listOf(
    // 1층 — 이마에 맞닿는 아랫줄
    Triple(-30f, -22f, 22f),
    Triple(  0f, -18f, 26f),
    Triple( 30f, -22f, 22f),
    // 2층 — 중간
    Triple(-42f, -52f, 18f),
    Triple(-16f, -56f, 22f),
    Triple( 16f, -56f, 22f),
    Triple( 42f, -52f, 18f),
    // 3층 — 꼭대기
    Triple(-22f, -84f, 16f),
    Triple(  0f, -88f, 20f),
    Triple( 22f, -84f, 16f),
)

/** 넓고 낮은 모자 (Zappy — 번개 에너지 느낌) */
val WIDE_BASE_CIRCLES = listOf(
    // 1층
    Triple(-36f, -20f, 20f),
    Triple(  0f, -16f, 24f),
    Triple( 36f, -20f, 20f),
    // 2층
    Triple(-50f, -48f, 16f),
    Triple(-20f, -52f, 22f),
    Triple( 20f, -52f, 22f),
    Triple( 50f, -48f, 16f),
    // 3층
    Triple(-28f, -78f, 14f),
    Triple(  0f, -82f, 18f),
    Triple( 28f, -78f, 14f),
)

object HatConfigs {

    val SPARKY = HatEffectConfig(
        characterId        = "sparky",
        primaryColor       = Color(0xFFF0F8FF),
        secondaryColor     = Color(0xFFB8D8F8),
        highlightColor     = Color.White,
        glowColor          = Color(0x207EC8F0),
        particleShape      = ParticleShape.BUBBLE,
        particleCount      = 22,
        particleSizeRange  = 4f..14f,
        particleSpeedRange = 0.5f..1.6f,
        bobAmplitude       = 10f,
        bobDurationMs      = 1200,
        bobRotationDeg     = 4f,
        hasGlowPulse       = false,
    )

    val MINTY = HatEffectConfig(
        characterId        = "minty",
        primaryColor       = Color(0xFFD4F5D4),
        secondaryColor     = Color(0xFF66BB66),
        highlightColor     = Color(0xFFEEFFEE),
        glowColor          = Color(0x2260B060),
        particleShape      = ParticleShape.LEAF,
        particleCount      = 15,
        particleSizeRange  = 5f..12f,
        particleSpeedRange = 0.4f..1.2f,
        bobAmplitude       = 8f,
        bobDurationMs      = 1400,
        bobRotationDeg     = 3f,
        hasGlowPulse       = false,
    )

    val ZAPPY = HatEffectConfig(
        characterId        = "zappy",
        primaryColor       = Color(0xFFFFF3CD),
        secondaryColor     = Color(0xFFFFCC00),
        highlightColor     = Color(0xFFFFFF99),
        glowColor          = Color(0x44FFCC00),
        particleShape      = ParticleShape.LIGHTNING,
        particleCount      = 14,
        particleSizeRange  = 6f..16f,
        particleSpeedRange = 1.4f..3.0f,
        bobAmplitude       = 14f,
        bobDurationMs      = 900,
        bobRotationDeg     = 6f,
        baseCircles        = WIDE_BASE_CIRCLES,
        hasGlowPulse       = true,
    )

    private val ALL: Map<String, HatEffectConfig> = mapOf(
        "sparky" to SPARKY,
        "minty"  to MINTY,
        "zappy"  to ZAPPY,
    )

    fun getConfig(characterId: String): HatEffectConfig =
        ALL[characterId] ?: SPARKY
}