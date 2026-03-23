package com.teethcure.demo.filter

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.teethcure.demo.FaceOverlayState
import com.teethcure.demo.filter.config.FilterAnimConfigs
import com.teethcure.demo.filter.draw.drawFilterParticle
import com.teethcure.demo.filter.engine.rememberFilterParticles

private const val TAG = "PngFilter"

@Composable
fun PngFilterOverlay(
    faceOverlay: FaceOverlayState,
    characterId: String,
    modifier: Modifier = Modifier,
) {
    SideEffect {
        Log.e(TAG, "▶ 호출됨 characterId=$characterId isDetected=${faceOverlay.isDetected}")
    }

    val config = FilterAnimConfigs.getConfig(characterId)
    if (config == null) {
        Log.e(TAG, "✗ config NULL — '$characterId' 가 FilterAnimConfigs에 없음")
        return
    }

    val context = LocalContext.current

    val bitmap = remember(config.pngAssetPath) {
        Log.e(TAG, "▶ PNG 로드 시도: ${config.pngAssetPath}")
        val result = runCatching {
            context.assets.open(config.pngAssetPath)
                .use { BitmapFactory.decodeStream(it) }
                ?.asImageBitmap()
        }
        result.onFailure { Log.e(TAG, "✗ PNG 로드 실패: ${it.message}") }
        val bmp = result.getOrNull()
        if (bmp != null) Log.e(TAG, "✓ PNG 로드 성공 ${bmp.width}x${bmp.height}")
        bmp
    }
    if (bitmap == null) return

    val bob = rememberBobState(
        amplitudePx = config.bobAmplitude,
        durationMs  = config.bobDurationMs,
        rotationDeg = config.bobRotationDeg,
    )

    val tr = rememberInfiniteTransition(label = "filter_${config.characterId}")
    val glowAlpha by tr.animateFloat(
        initialValue  = 0.0f,
        targetValue   = 0.4f,
        animationSpec = infiniteRepeatable(
            animation  = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )

    val particles = rememberFilterParticles(config)

    Canvas(modifier = modifier.fillMaxSize()) {
        if (!faceOverlay.isDetected) return@Canvas

        // ── FILL_CENTER 좌표 보정 ──────────────────────────
        // PreviewView는 카메라 이미지를 FILL_CENTER로 표시 (비율 유지, 넘치는 부분 자름)
        // MediaPipe 좌표는 원본 이미지 기준 normalized → canvas 픽셀로 올바르게 변환 필요
        val imgW = faceOverlay.imageWidth.toFloat()
        val imgH = faceOverlay.imageHeight.toFloat()
        val scaleFactor = maxOf(size.width / imgW, size.height / imgH)
        val scaledImgW  = imgW * scaleFactor
        val scaledImgH  = imgH * scaleFactor
        val offsetX     = (size.width  - scaledImgW) / 2f
        val offsetY     = (size.height - scaledImgH) / 2f

        // anchorX/Y = 이마 위 앵커 포인트 (픽셀)
        val anchorX = faceOverlay.centerX       * scaledImgW + offsetX
        val anchorY = faceOverlay.filterAnchorY * scaledImgH + offsetY

        // 이미지를 화면 너비의 filterWidthFraction 비율로 맞춤
        // ex) filterWidthFraction=0.63 → 카메라 이미지 너비의 63%로 PNG를 그림
        val targetImgW = scaledImgW * faceOverlay.filterWidthFraction
        val imgScale   = targetImgW / bitmap.width.toFloat()

        // 실제 화면에 그려질 이미지 크기
        val drawnW = bitmap.width  * imgScale
        val drawnH = bitmap.height * imgScale

        // 이미지 내 콘텐츠 위치에 따른 수직 앵커 비율 (캐릭터별 개별 설정)
        // → 값이 크면 모자가 위로, 작으면 아래로 (0.5 = 이미지 중앙이 앵커)
        val verticalAnchorRatio = config.anchorYRatio
        val drawLeft = anchorX - drawnW / 2f
        val drawTop  = anchorY - drawnH * verticalAnchorRatio + bob.offsetY

        val totalRot = faceOverlay.rotation + bob.rotation

        Log.d(TAG, "anchorY=$anchorY drawnW=$drawnW drawnH=$drawnH " +
                "drawTop=$drawTop imgScale=$imgScale canvasH=${size.height}")

        // ── 이미지 + bob 회전 ───────────────────────────────
        translate(anchorX, anchorY + bob.offsetY) {
            rotate(degrees = totalRot, pivot = Offset.Zero) {

                // glow — 이미지 스케일과 무관하게 픽셀 단위로 직접 그림
                if (config.glowColor != Color.Transparent) {
                    drawCircle(
                        color  = config.glowColor,
                        radius = drawnW * 0.5f,
                        center = Offset(0f, -drawnH * 0.5f),
                        alpha  = glowAlpha,
                    )
                }

                // PNG 이미지 — scale() 없이 직접 크기 지정
                drawIntoCanvas { canvas ->
                    canvas.drawImageRect(
                        image     = bitmap,
                        dstOffset = IntOffset(
                            x = (-drawnW / 2f).toInt(),
                            y = (-drawnH * verticalAnchorRatio).toInt(),
                        ),
                        dstSize   = IntSize(drawnW.toInt(), drawnH.toInt()),
                        paint     = Paint(),
                    )
                }
            }
        }

        // ── 파티클 — 이미지 스케일과 독립적으로 렌더링 ────────
        // 파티클은 앵커 기준 픽셀 좌표로 직접 그려서 항상 적절한 크기 유지
        val particleScale = drawnW / 200f   // 파티클 좌표계 기준 스케일
        translate(anchorX, anchorY + bob.offsetY) {
            rotate(degrees = totalRot, pivot = Offset.Zero) {
                scale(particleScale, pivot = Offset.Zero) {
                    particles.filterIndexed { i, _ -> i % 2 == 0 }
                        .forEach { drawFilterParticle(it, config) }
                }
            }
        }

        translate(anchorX, anchorY + bob.offsetY) {
            rotate(degrees = totalRot, pivot = Offset.Zero) {
                scale(particleScale, pivot = Offset.Zero) {
                    particles.filterIndexed { i, _ -> i % 2 != 0 }
                        .forEach { drawFilterParticle(it, config) }
                }
            }
        }
    }
}