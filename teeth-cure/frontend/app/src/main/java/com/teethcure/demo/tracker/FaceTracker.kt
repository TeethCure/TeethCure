package com.teethcure.demo

import android.content.Context
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.framework.image.MediaImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.ImageProcessingOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

data class FaceOverlayState(
    val centerX: Float = 0f,
    val centerY: Float = 0f,
    val faceWidth: Float = 0f,
    val rotation: Float = 0f,
    val isDetected: Boolean = false,
    val filterWidthFraction: Float = 0f,
    val filterAnchorY: Float = 0f,
    val imageWidth: Int = 480,   // MediaPipe 입력 이미지의 portrait 기준 너비
    val imageHeight: Int = 640,  // MediaPipe 입력 이미지의 portrait 기준 높이
)

interface FaceTracker {
    fun start(
        onFaceDetected: (FaceOverlayState) -> Unit,
        onStatusChanged: (String) -> Unit = {}
    )
    fun processFrame(imageProxy: ImageProxy, isFrontCamera: Boolean)
    fun stop()
}

class MediaPipeFaceTracker(
    private val context: Context,
) : FaceTracker {

    private var onFaceDetected: (FaceOverlayState) -> Unit = {}
    private var onStatusChanged: (String) -> Unit = {}
    private var started = false
    private var faceLandmarker: FaceLandmarker? = null
    private var isFrontCameraLatest = false

    // 마지막으로 받은 sensorRotation 저장 — onLiveStreamResult에서 참조
    private var lastSensorRotation = 0

    override fun start(
        onFaceDetected: (FaceOverlayState) -> Unit,
        onStatusChanged: (String) -> Unit,
    ) {
        this.onFaceDetected = onFaceDetected
        this.onStatusChanged = onStatusChanged
        started = true
        ensureLandmarker()
    }

    override fun processFrame(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        if (!started || faceLandmarker == null) return
        isFrontCameraLatest = isFrontCamera

        var mpImage: MPImage? = null
        try {
            val mediaImage = imageProxy.image ?: return
            mpImage = MediaImageBuilder(mediaImage).build()

            val sensorRotation = imageProxy.imageInfo.rotationDegrees
            lastSensorRotation = sensorRotation

            val imageProcessingOptions = ImageProcessingOptions.builder()
                .setRotationDegrees(sensorRotation)
                .build()

            val timestampMs = imageProxy.imageInfo.timestamp / 1_000_000L
            faceLandmarker?.detectAsync(mpImage, imageProcessingOptions, timestampMs)
        } catch (t: Throwable) {
            mpImage?.close()
            onStatusChanged("FaceTracker error: ${t.message}")
        }
    }

    override fun stop() {
        started = false
        faceLandmarker?.close()
        faceLandmarker = null
    }

    private fun ensureLandmarker() {
        if (faceLandmarker != null) return
        runCatching {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("models/face_landmarker.task")
                .build()

            val options = FaceLandmarker.FaceLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumFaces(1)
                .setResultListener(this::onLiveStreamResult)
                .setErrorListener(this::onLiveStreamError)
                .build()

            faceLandmarker = FaceLandmarker.createFromOptions(context, options)
        }.onFailure {
            onStatusChanged("FaceLandmarker init failed: ${it.message}")
        }
    }

    private fun onLiveStreamResult(result: FaceLandmarkerResult, inputImage: MPImage) {
        try {
            val faceLandmarks = result.faceLandmarks().firstOrNull()

            if (faceLandmarks.isNullOrEmpty()) {
                onFaceDetected(FaceOverlayState(isDetected = false))
                return
            }

            // ── sensorRotation 90°/270° → portrait 기준으로 w/h 교환 ─
            val imgW = if (lastSensorRotation == 90 || lastSensorRotation == 270)
                inputImage.height else inputImage.width
            val imgH = if (lastSensorRotation == 90 || lastSensorRotation == 270)
                inputImage.width else inputImage.height

            // ── 센서 좌표 → portrait 화면 좌표 변환 ──────────────
            // MediaPipe는 반환 좌표를 원본 센서(landscape) 기준으로 줌.
            // sensorRotation=270: portrait_x = lm.y, portrait_y = 1 - lm.x
            fun toPortrait(lmX: Float, lmY: Float): Pair<Float, Float> = when (lastSensorRotation) {
                270  -> Pair(lmY, 1f - lmX)
                90   -> Pair(1f - lmY, lmX)
                180  -> Pair(1f - lmX, 1f - lmY)
                else -> Pair(lmX, lmY)
            }

            // x 미러링 (전면 카메라)
            fun mirrorX(x: Float) = if (isFrontCameraLatest) 1f - x else x

            // ── 주요 랜드마크 (portrait + 화면 x 기준) ───────────
            val (px234, py234) = toPortrait(faceLandmarks[234].x(), faceLandmarks[234].y())
            val (px454, py454) = toPortrait(faceLandmarks[454].x(), faceLandmarks[454].y())
            val (px10,  py10)  = toPortrait(faceLandmarks[10].x(),  faceLandmarks[10].y())
            val (px152, py152) = toPortrait(faceLandmarks[152].x(), faceLandmarks[152].y())

            // 화면 x 좌표 (전면 카메라 미러 반영)
            val sx234 = mirrorX(px234)   // 전면: 화면 오른쪽 / 후면: 화면 왼쪽
            val sx454 = mirrorX(px454)   // 전면: 화면 왼쪽  / 후면: 화면 오른쪽

            // ── 화면 기준 left→right 벡터 계산 ──────────────────
            // 전면 카메라: landmark 454 → 234 (454가 화면 왼쪽, 234가 화면 오른쪽)
            // 후면 카메라: landmark 234 → 454
            val (fromX, fromY, toX, toY) = if (isFrontCameraLatest)
                listOf(sx454, py454, sx234, py234)
            else
                listOf(sx234, py234, sx454, py454)

            val dx = toX - fromX   // 바른 얼굴에서 > 0
            val dy = toY - fromY   // 바른 얼굴에서 ≈ 0

            val faceWidth   = sqrt((dx * dx + dy * dy).toDouble()).toFloat()
            val faceHeight  = abs(py152 - py10)
            val centerX     = (fromX + toX) / 2f
            val topY        = py10

            // ── 회전각: 화면 기준 left→right 벡터 각도 ───────────
            // 바른 얼굴 = 0°, 시계방향 기울기 = 양수
            val rotationDegrees = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()

            // ── 필터 위치 계산 ────────────────────────────────
            val filterAnchorY       = topY + faceHeight * 0.3f
            val filterWidthFraction = faceWidth * 1.8f

            onFaceDetected(
                FaceOverlayState(
                    centerX             = centerX,
                    centerY             = topY,
                    faceWidth           = faceWidth,
                    rotation            = rotationDegrees,
                    isDetected          = true,
                    filterWidthFraction = filterWidthFraction,
                    filterAnchorY       = filterAnchorY,
                    imageWidth          = imgW,
                    imageHeight         = imgH,
                )
            )
        } finally {
            inputImage.close()
        }
    }

    private fun onLiveStreamError(t: RuntimeException) {
        onStatusChanged("FaceTracker error: ${t.message}")
    }
}