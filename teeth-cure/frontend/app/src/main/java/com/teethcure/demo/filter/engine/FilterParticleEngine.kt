package com.teethcure.demo.filter.engine

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.teethcure.demo.filter.config.FilterAnimConfig
import com.teethcure.demo.filter.config.FilterParticleType
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private const val TICK_MS = 16L

data class FilterParticle(
    val id: Int,
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float,
    val speedY: Float,
    val wobbleFreq: Float,
    val wobbleAmp: Float,
    val rotationDeg: Float = 0f,
    val rotSpeedDeg: Float = 0f,
)

@Composable
fun rememberFilterParticles(config: FilterAnimConfig): List<FilterParticle> {
    var particles by remember(config.characterId) {
        mutableStateOf(spawnInitial(config))
    }
    LaunchedEffect(config.characterId) {
        var tick = 0
        while (true) {
            delay(TICK_MS)
            tick++
            particles = tick(particles, config, tick)
        }
    }
    return particles
}

private fun spawnInitial(config: FilterAnimConfig) =
    (0 until config.particleCount).map { id -> spawnOne(id, config, randomY = true) }

private fun tick(
    current: List<FilterParticle>,
    config: FilterAnimConfig,
    tick: Int,
): List<FilterParticle> {
    val updated = current.map { p ->
        p.copy(
            x           = p.x + sin(tick * p.wobbleFreq) * p.wobbleAmp,
            y           = p.y - p.speedY,
            alpha       = p.alpha - 0.004f,
            rotationDeg = p.rotationDeg + p.rotSpeedDeg,
        )
    }
    val alive  = updated.filter { it.alpha > 0f && it.y > -220f }
    val needed = config.particleCount - alive.size
    return alive + (0 until needed).map { i -> spawnOne(alive.size + i, config) }
}

private fun spawnOne(id: Int, config: FilterAnimConfig, randomY: Boolean = false): FilterParticle {
    val sizeMin  = config.particleSizeRange.start
    val sizeMax  = config.particleSizeRange.endInclusive
    val speedMin = config.particleSpeedRange.start
    val speedMax = config.particleSpeedRange.endInclusive

    val rotSpeed = when (config.particleType) {
        FilterParticleType.LEAF       -> Random.nextFloat() * 3f + 1f
        FilterParticleType.LIGHTNING  -> Random.nextFloat() * 5f - 2.5f
        FilterParticleType.STAR       -> Random.nextFloat() * 2f
        FilterParticleType.MUSIC_NOTE -> Random.nextFloat() * 1.5f
        else                          -> 0f
    }

    return FilterParticle(
        id          = id,
        x           = Random.nextFloat() * 100f - 50f,
        y           = if (randomY) -(Random.nextFloat() * 70f + 20f)
        else         -(Random.nextFloat() * 20f + 20f),
        size        = Random.nextFloat() * (sizeMax - sizeMin) + sizeMin,
        alpha       = Random.nextFloat() * 0.4f + 0.5f,
        speedY      = Random.nextFloat() * (speedMax - speedMin) + speedMin,
        wobbleFreq  = Random.nextFloat() * 0.04f + 0.02f,
        wobbleAmp   = Random.nextFloat() * 0.8f + 0.3f,
        rotationDeg = Random.nextFloat() * 360f,
        rotSpeedDeg = rotSpeed,
    )
}