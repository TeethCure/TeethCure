package com.teethcure.demo.filter

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

// ── Bob 상태 모델 ─────────────────────────────────────

data class BobState(
    val offsetY: Float   = 0f,
    val rotation: Float  = 0f,
    val scale: Float     = 1f,
    val glowPulse: Float = 0.3f,  // hasGlowPulse 캐릭터(Zappy 등)의 발광 강도
)

// ── 3파형 조합 bob 애니메이션 ─────────────────────────

/**
 * Y축 / 회전 / 크기 세 파형을 서로 다른 속도로 돌려서
 * 절대 완전히 동기화되지 않도록 → 살아있는 느낌
 *
 *  Y축     durationMs        (메인 리듬)
 *  회전     durationMs × 0.85 (살짝 어긋남)
 *  크기     durationMs × 0.50 (숨쉬는 느낌)
 *  발광     durationMs × 0.75 (glowPulse 캐릭터용)
 */
@Composable
fun rememberBobState(
    amplitudePx: Float = 10f,
    durationMs: Int    = 1200,
    rotationDeg: Float = 4f,
): BobState {
    val tr = rememberInfiniteTransition(label = "bob")

    val bobY by tr.animateFloat(
        initialValue  = -amplitudePx,
        targetValue   = amplitudePx,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobY",
    )

    val bobRot by tr.animateFloat(
        initialValue  = -rotationDeg,
        targetValue   = rotationDeg,
        animationSpec = infiniteRepeatable(
            animation  = tween((durationMs * 0.85f).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobRot",
    )

    val bobScale by tr.animateFloat(
        initialValue  = 0.97f,
        targetValue   = 1.03f,
        animationSpec = infiniteRepeatable(
            animation  = tween((durationMs * 0.50f).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bobScale",
    )

    val glowPulse by tr.animateFloat(
        initialValue  = 0.15f,
        targetValue   = 0.45f,
        animationSpec = infiniteRepeatable(
            animation  = tween((durationMs * 0.75f).toInt(), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowPulse",
    )

    return BobState(
        offsetY   = bobY,
        rotation  = bobRot,
        scale     = bobScale,
        glowPulse = glowPulse,
    )
}