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

            // ── 랜드마크 포인트 ───────────────────────────────
            val leftFace  = faceLandmarks[234]   // 왼쪽 귀 방향
            val rightFace = faceLandmarks[454]   // 오른쪽 귀 방향
            val topFace   = faceLandmarks[10]    // 이마 중앙
            val bottomFace = faceLandmarks[152]  // 턱 중앙

            // ── sensorRotation에 따른 x/y 축 교환 처리 ───────
            //
            // 안드로이드 세로 모드 전면 카메라:
            //   CameraX가 ImageAnalysis에 setRotationDegrees()를 통해
            //   자동으로 imageProxy.imageInfo.rotationDegrees = 270을 줌.
            //
            // MediaPipe는 setRotationDegrees(270)을 받으면 내부에서 이미지를
            // 회전 보정하므로, 반환되는 랜드마크 x/y는 "세로 화면 기준"으로
            // 정렬되어 있음 — 즉 x = 가로(0=왼쪽), y = 세로(0=위쪽).
            //
            // 따라서 추가 축 교환 없이 x=가로, y=세로로 그냥 읽으면 됨.
            // 단, 전면 카메라는 x축이 미러링되어 있으므로 (1 - x) 반전 필요.

            val rawCenterX = (leftFace.x() + rightFace.x()) / 2f
            val rawCenterY = topFace.y()

            // 전면 카메라 좌우 반전
            val centerX = if (isFrontCameraLatest) 1f - rawCenterX else rawCenterX
            val centerY = rawCenterY

            // ── 얼굴 크기 계산 ────────────────────────────────
            val dx = rightFace.x() - leftFace.x()
            val dy = rightFace.y() - leftFace.y()
            val faceWidth  = sqrt((dx * dx + dy * dy).toDouble()).toFloat()
            val faceHeight = abs(bottomFace.y() - topFace.y())

            // ── 회전각 계산 ───────────────────────────────────
            // 전면 카메라: 좌우가 반전되므로 roll 방향도 반전
            val angleRad = atan2(dy.toDouble(), dx.toDouble())
            var rotationDegrees = Math.toDegrees(angleRad).toFloat() - 90f
            if (isFrontCameraLatest) rotationDegrees = -rotationDegrees

            // ── 필터 위치 계산 ────────────────────────────────
            // filterAnchorY: 이마(topFace)에서 얼굴 높이의 50% 위
            //   → 모자가 이마 위에 올라가도록
            val filterAnchorY      = topFace.y() - faceHeight * 0.5f
            val filterWidthFraction = faceWidth * 1.8f

            onFaceDetected(
                FaceOverlayState(
                    centerX             = centerX,
                    centerY             = centerY,
                    faceWidth           = faceWidth,
                    rotation            = rotationDegrees,
                    isDetected          = true,
                    filterWidthFraction = filterWidthFraction,
                    filterAnchorY       = filterAnchorY,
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