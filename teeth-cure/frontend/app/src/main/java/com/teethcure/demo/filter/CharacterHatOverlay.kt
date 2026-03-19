package com.teethcure.demo.filter

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.teethcure.demo.FaceOverlayState
import com.teethcure.demo.filter.config.HatConfigs
import com.teethcure.demo.filter.draw.drawHatBase
import com.teethcure.demo.filter.draw.drawParticle
import com.teethcure.demo.filter.engine.rememberHatParticles

/**
 * TeethCureApp.kt 에서 import 하는 유일한 진입점.
 *
 * 렌더링 기준:
 *   anchorX/Y = filterAnchorY(이마 위 앵커) 위치
 *   모자 베이스 원들은 모두 y<=0(위쪽)에 배치되어 이마 위로만 그려짐
 *   파티클도 y < 0 영역(모자 위쪽)에서 스폰되어 위로 올라감
 */
@Composable
fun CharacterHatOverlay(
    faceOverlay: FaceOverlayState,
    characterId: String,
    modifier: Modifier = Modifier,
) {
    val config    = HatConfigs.getConfig(characterId)
    val bob       = rememberBobState(config.bobAmplitude, config.bobDurationMs, config.bobRotationDeg)
    val particles = rememberHatParticles(config)

    Canvas(modifier = modifier.fillMaxSize()) {
        if (!faceOverlay.isDetected) return@Canvas

        // 정규화 좌표 → 실제 px
        val anchorX  = faceOverlay.centerX        * size.width
        val anchorY  = faceOverlay.filterAnchorY  * size.height

        // 얼굴 너비 기반 스케일
        // 기준값 100f: baseCircles가 약 ±50px 너비로 설계되어 있어서
        // faceWidth(정규화) * 화면너비 / 100 = 화면상 얼굴 너비에 맞는 스케일
        val hatScale = faceOverlay.faceWidth * size.width / 100f

        val totalRot = faceOverlay.rotation + bob.rotation

        translate(anchorX, anchorY + bob.offsetY) {
            rotate(degrees = totalRot, pivot = Offset.Zero) {
                scale(hatScale * bob.scale, pivot = Offset.Zero) {

                    // ① 뒤쪽 파티클 (짝수 index) — 모자 뒤에서 올라오는 느낌
                    particles.filterIndexed { i, _ -> i % 2 == 0 }
                        .forEach { drawParticle(it, config) }

                    // ② 모자 베이스
                    drawHatBase(config, glowPulseAlpha = bob.glowPulse)

                    // ③ 앞쪽 파티클 (홀수 index) — 모자 앞에서 올라오는 느낌
                    particles.filterIndexed { i, _ -> i % 2 != 0 }
                        .forEach { drawParticle(it, config) }
                }
            }
        }
    }
}