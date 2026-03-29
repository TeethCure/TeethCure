package com.teethcure.demo.filter.engine

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.teethcure.demo.filter.config.HatEffectConfig
import com.teethcure.demo.filter.config.ParticleShape
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private const val TICK_MS = 16L

data class HatParticle(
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
fun rememberHatParticles(config: HatEffectConfig): List<HatParticle> {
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

private fun spawnInitial(config: HatEffectConfig): List<HatParticle> =
    (0 until config.particleCount).map { id -> spawnOne(id, config, randomY = true) }

private fun tick(
    current: List<HatParticle>,
    config: HatEffectConfig,
    tick: Int,
): List<HatParticle> {
    val updated = current.map { p ->
        p.copy(
            x           = p.x + sin(tick * p.wobbleFreq) * p.wobbleAmp,
            y           = p.y - p.speedY,
            alpha       = p.alpha - 0.004f,
            rotationDeg = p.rotationDeg + p.rotSpeedDeg,
        )
    }
    // 모자 꼭대기(y=-100)보다 위로 올라가거나 투명해지면 소멸
    val alive  = updated.filter { it.alpha > 0f && it.y > -200f }
    val needed = config.particleCount - alive.size
    return alive + (0 until needed).map { i -> spawnOne(alive.size + i, config) }
}

private fun spawnOne(
    id: Int,
    config: HatEffectConfig,
    randomY: Boolean = false,
): HatParticle {
    val sizeMin  = config.particleSizeRange.start
    val sizeMax  = config.particleSizeRange.endInclusive
    val speedMin = config.particleSpeedRange.start
    val speedMax = config.particleSpeedRange.endInclusive

    val rotSpeed = when (config.particleShape) {
        ParticleShape.LEAF      -> Random.nextFloat() * 3f + 1f
        ParticleShape.LIGHTNING -> Random.nextFloat() * 5f - 2.5f
        else                    -> 0f
    }

    // x: 모자 너비(±50px)에 맞게 분산
    // y: 모자 1층(-20) ~ 꼭대기(-90) 사이에서 스폰 → 모자 위쪽에 퍼짐
    //    randomY=true(초기): -20 ~ -90 전체에 분산
    //    randomY=false(리스폰): -20 ~ -40 (1~2층 사이)에서만 스폰 후 위로 올라감
    return HatParticle(
        id          = id,
        x           = Random.nextFloat() * 100f - 50f,
        y           = if (randomY) -(Random.nextFloat() * 70f + 20f)
        else        -(Random.nextFloat() * 20f + 20f),
        size        = Random.nextFloat() * (sizeMax - sizeMin) + sizeMin,
        alpha       = Random.nextFloat() * 0.4f + 0.5f,
        speedY      = Random.nextFloat() * (speedMax - speedMin) + speedMin,
        wobbleFreq  = Random.nextFloat() * 0.04f + 0.02f,
        wobbleAmp   = Random.nextFloat() * 0.8f + 0.3f,
        rotationDeg = Random.nextFloat() * 360f,
        rotSpeedDeg = rotSpeed,
    )
}