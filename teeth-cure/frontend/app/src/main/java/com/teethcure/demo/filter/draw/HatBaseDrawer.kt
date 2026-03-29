package com.teethcure.demo.filter.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.teethcure.demo.filter.config.HatEffectConfig
import com.teethcure.demo.filter.config.ParticleShape
import com.teethcure.demo.filter.engine.HatParticle
import kotlin.math.cos
import kotlin.math.sin

// ── 모자 베이스 ───────────────────────────────────────

/**
 * @param glowPulseAlpha BobAnimator의 glowPulse 값을 받아 발광 강도를 실시간으로 조절
 */
fun DrawScope.drawHatBase(
    config: HatEffectConfig,
    glowPulseAlpha: Float = 0.3f,
) {
    // 발광 후광 (Zappy 등 hasGlowPulse 캐릭터)
    if (config.hasGlowPulse && config.glowColor != Color.Transparent) {
        drawCircle(
            color  = config.glowColor.copy(alpha = glowPulseAlpha),
            radius = 64f,
            center = Offset(0f, -12f),
        )
    }

    // 거품 원 하나씩
    config.baseCircles.forEach { (dx, dy, r) ->
        val center = Offset(dx, dy)

        // 본체
        drawCircle(
            color  = config.primaryColor.copy(alpha = 0.93f),
            radius = r,
            center = center,
        )
        // 테두리
        drawCircle(
            color  = config.secondaryColor.copy(alpha = 0.55f),
            radius = r,
            center = center,
            style  = Stroke(width = 1.5f),
        )
        // 좌상단 하이라이트 (반짝이는 느낌)
        drawCircle(
            color  = config.highlightColor.copy(alpha = 0.75f),
            radius = r * 0.22f,
            center = Offset(dx - r * 0.32f, dy - r * 0.32f),
        )
    }
}

// ── 파티클 디스패처 ───────────────────────────────────

fun DrawScope.drawParticle(particle: HatParticle, config: HatEffectConfig) {
    when (config.particleShape) {
        ParticleShape.BUBBLE    -> drawBubble(particle, config)
        ParticleShape.LEAF      -> drawLeaf(particle, config)
        ParticleShape.LIGHTNING -> drawLightning(particle, config)
    }
}

// ── Sparky — 비눗방울 ─────────────────────────────────

private fun DrawScope.drawBubble(p: HatParticle, config: HatEffectConfig) {
    val center = Offset(p.x, p.y)

    // 내부 반투명 채우기
    drawCircle(
        color  = config.secondaryColor.copy(alpha = p.alpha * 0.30f),
        radius = p.size,
        center = center,
    )
    // 테두리
    drawCircle(
        color  = config.secondaryColor.copy(alpha = p.alpha * 0.75f),
        radius = p.size,
        center = center,
        style  = Stroke(width = 1f),
    )
    // 빛 반사 하이라이트
    drawCircle(
        color  = config.highlightColor.copy(alpha = p.alpha * 0.85f),
        radius = p.size * 0.26f,
        center = Offset(p.x - p.size * 0.30f, p.y - p.size * 0.30f),
    )
}

// ── Minty — 나뭇잎 ───────────────────────────────────

private fun DrawScope.drawLeaf(p: HatParticle, config: HatEffectConfig) {
    rotate(degrees = p.rotationDeg, pivot = Offset(p.x, p.y)) {
        val s = p.size

        val path = Path().apply {
            moveTo(p.x, p.y - s)
            cubicTo(
                p.x + s * 0.8f, p.y - s * 0.3f,
                p.x + s * 0.8f, p.y + s * 0.3f,
                p.x, p.y + s,
            )
            cubicTo(
                p.x - s * 0.8f, p.y + s * 0.3f,
                p.x - s * 0.8f, p.y - s * 0.3f,
                p.x, p.y - s,
            )
            close()
        }

        drawPath(path = path, color = config.primaryColor.copy(alpha = p.alpha * 0.88f))
        drawPath(path = path, color = config.secondaryColor.copy(alpha = p.alpha * 0.55f),
            style = Stroke(width = 1f))

        // 잎맥 (중심선)
        drawLine(
            color       = config.secondaryColor.copy(alpha = p.alpha * 0.40f),
            start       = Offset(p.x, p.y - s * 0.8f),
            end         = Offset(p.x, p.y + s * 0.8f),
            strokeWidth = 0.8f,
        )
    }
}

// ── Zappy — 번개 볼트 ─────────────────────────────────

private fun DrawScope.drawLightning(p: HatParticle, config: HatEffectConfig) {
    rotate(degrees = p.rotationDeg, pivot = Offset(p.x, p.y)) {
        val s = p.size

        val bolt = Path().apply {
            moveTo(p.x + s * 0.25f,  p.y - s)
            lineTo(p.x - s * 0.05f,  p.y - s * 0.05f)
            lineTo(p.x + s * 0.18f,  p.y - s * 0.05f)
            lineTo(p.x - s * 0.25f,  p.y + s)
            lineTo(p.x + s * 0.05f,  p.y + s * 0.05f)
            lineTo(p.x - s * 0.18f,  p.y + s * 0.05f)
            close()
        }

        // 외곽 발광
        drawPath(path = bolt, color = config.glowColor.copy(alpha = p.alpha * 0.5f))
        // 본체
        drawPath(path = bolt, color = config.primaryColor.copy(alpha = p.alpha * 0.95f))
        // 테두리
        drawPath(path = bolt, color = config.secondaryColor.copy(alpha = p.alpha * 0.7f),
            style = Stroke(width = 1f))
        // 중앙 하이라이트
        drawCircle(
            color  = config.highlightColor.copy(alpha = p.alpha * 0.6f),
            radius = p.size * 0.18f,
            center = Offset(p.x, p.y),
        )
    }
}