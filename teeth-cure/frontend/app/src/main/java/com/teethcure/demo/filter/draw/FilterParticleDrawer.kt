package com.teethcure.demo.filter.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.teethcure.demo.filter.config.FilterAnimConfig
import com.teethcure.demo.filter.config.FilterParticleType
import com.teethcure.demo.filter.engine.FilterParticle
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawFilterParticle(p: FilterParticle, config: FilterAnimConfig) {
    when (config.particleType) {
        FilterParticleType.BUBBLE     -> drawBubble(p, config)
        FilterParticleType.SPARKLE    -> drawSparkle(p, config)
        FilterParticleType.LEAF       -> drawLeaf(p, config)
        FilterParticleType.LIGHTNING  -> drawLightning(p, config)
        FilterParticleType.HEART      -> drawHeart(p, config)
        FilterParticleType.SNOWFLAKE  -> drawSnowflake(p, config)
        FilterParticleType.MUSIC_NOTE -> drawMusicNote(p, config)
        FilterParticleType.STAR       -> drawStar(p, config)
    }
}

// BUBBLE
private fun DrawScope.drawBubble(p: FilterParticle, config: FilterAnimConfig) {
    val c = Offset(p.x, p.y)
    drawCircle(color = config.particleColor, radius = p.size, center = c, alpha = p.alpha * 0.30f)
    drawCircle(color = config.particleColorSecondary, radius = p.size, center = c,
        style = Stroke(1f), alpha = p.alpha * 0.75f)
    drawCircle(color = Color.White, radius = p.size * 0.26f,
        center = Offset(p.x - p.size * 0.3f, p.y - p.size * 0.3f), alpha = p.alpha * 0.85f)
}

// SPARKLE (4방향 십자 + 중심 원)
private fun DrawScope.drawSparkle(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        for (i in 0 until 4) {
            val a = Math.toRadians(i * 45.0).toFloat()
            drawLine(color = config.particleColor,
                start = Offset(p.x, p.y),
                end = Offset(p.x + p.size * cos(a), p.y + p.size * sin(a)),
                strokeWidth = 1.5f, alpha = p.alpha)
            drawCircle(color = config.particleColorSecondary, radius = p.size * 0.15f,
                center = Offset(p.x + p.size * cos(a), p.y + p.size * sin(a)), alpha = p.alpha * 0.8f)
        }
        drawCircle(color = Color.White, radius = p.size * 0.2f,
            center = Offset(p.x, p.y), alpha = p.alpha)
    }
}

// LEAF
private fun DrawScope.drawLeaf(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        val s = p.size
        val path = Path().apply {
            moveTo(p.x, p.y - s)
            cubicTo(p.x + s * 0.8f, p.y - s * 0.3f, p.x + s * 0.8f, p.y + s * 0.3f, p.x, p.y + s)
            cubicTo(p.x - s * 0.8f, p.y + s * 0.3f, p.x - s * 0.8f, p.y - s * 0.3f, p.x, p.y - s)
            close()
        }
        drawPath(path, config.particleColor.copy(alpha = p.alpha * 0.88f))
        drawPath(path, config.particleColorSecondary.copy(alpha = p.alpha * 0.55f), style = Stroke(1f))
        drawLine(config.particleColorSecondary.copy(alpha = p.alpha * 0.4f),
            Offset(p.x, p.y - s * 0.8f), Offset(p.x, p.y + s * 0.8f), 0.8f)
    }
}

// LIGHTNING
private fun DrawScope.drawLightning(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        val s = p.size
        val bolt = Path().apply {
            moveTo(p.x + s * 0.25f, p.y - s)
            lineTo(p.x - s * 0.05f, p.y - s * 0.05f)
            lineTo(p.x + s * 0.18f, p.y - s * 0.05f)
            lineTo(p.x - s * 0.25f, p.y + s)
            lineTo(p.x + s * 0.05f, p.y + s * 0.05f)
            lineTo(p.x - s * 0.18f, p.y + s * 0.05f)
            close()
        }
        if (config.glowColor != androidx.compose.ui.graphics.Color.Transparent) {
            drawPath(bolt, config.glowColor.copy(alpha = p.alpha * 0.5f))
        }
        drawPath(bolt, config.particleColor.copy(alpha = p.alpha * 0.95f))
        drawPath(bolt, config.particleColorSecondary.copy(alpha = p.alpha * 0.7f), style = Stroke(1f))
    }
}

// HEART
private fun DrawScope.drawHeart(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        val s = p.size * 0.8f
        val path = Path().apply {
            moveTo(p.x, p.y + s * 0.6f)
            cubicTo(p.x - s * 1.2f, p.y - s * 0.2f, p.x - s * 1.2f, p.y - s, p.x, p.y - s * 0.4f)
            cubicTo(p.x + s * 1.2f, p.y - s, p.x + s * 1.2f, p.y - s * 0.2f, p.x, p.y + s * 0.6f)
        }
        drawPath(path, config.particleColor.copy(alpha = p.alpha * 0.9f))
        drawPath(path, config.particleColorSecondary.copy(alpha = p.alpha * 0.5f), style = Stroke(0.8f))
    }
}

// SNOWFLAKE
private fun DrawScope.drawSnowflake(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        for (i in 0 until 6) {
            val a = Math.toRadians(i * 60.0).toFloat()
            drawLine(config.particleColor.copy(alpha = p.alpha),
                Offset(p.x, p.y),
                Offset(p.x + p.size * cos(a), p.y + p.size * sin(a)), 1.5f)
            val mx = p.x + p.size * 0.5f * cos(a)
            val my = p.y + p.size * 0.5f * sin(a)
            val pa = a + Math.PI.toFloat() / 2
            drawLine(config.particleColorSecondary.copy(alpha = p.alpha * 0.7f),
                Offset(mx - p.size * 0.2f * cos(pa), my - p.size * 0.2f * sin(pa)),
                Offset(mx + p.size * 0.2f * cos(pa), my + p.size * 0.2f * sin(pa)), 1f)
        }
    }
}

// MUSIC_NOTE
private fun DrawScope.drawMusicNote(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        val s = p.size
        drawCircle(config.particleColor.copy(alpha = p.alpha),
            s * 0.5f, Offset(p.x, p.y + s * 0.4f))
        drawLine(config.particleColor.copy(alpha = p.alpha),
            Offset(p.x + s * 0.45f, p.y + s * 0.4f),
            Offset(p.x + s * 0.45f, p.y - s * 0.6f), s * 0.2f)
        drawLine(config.particleColor.copy(alpha = p.alpha * 0.8f),
            Offset(p.x + s * 0.45f, p.y - s * 0.6f),
            Offset(p.x + s * 0.9f, p.y - s * 0.1f), s * 0.15f)
    }
}

// STAR (5각)
private fun DrawScope.drawStar(p: FilterParticle, config: FilterAnimConfig) {
    rotate(p.rotationDeg, Offset(p.x, p.y)) {
        val path = Path()
        for (i in 0 until 10) {
            val a = Math.toRadians(p.rotationDeg + i * 36.0 - 90).toFloat()
            val r = if (i % 2 == 0) p.size else p.size * 0.4f
            val x = p.x + r * cos(a)
            val y = p.y + r * sin(a)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, config.particleColor.copy(alpha = p.alpha * 0.9f))
        drawPath(path, config.particleColorSecondary.copy(alpha = p.alpha * 0.6f), style = Stroke(1f))
    }
}