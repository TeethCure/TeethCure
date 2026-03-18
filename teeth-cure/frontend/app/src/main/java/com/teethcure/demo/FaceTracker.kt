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
import kotlin.math.*

data class FaceOverlayState(
    val centerX: Float = 0f,   // 0.0 ~ 1.0
    val centerY: Float = 0f,   // 0.0 ~ 1.0
    val faceWidth: Float = 0f, // normalized width
    val rotation: Float = 0f,  // degrees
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

    override fun start(
        onFaceDetected: (FaceOverlayState) -> Unit,
        onStatusChanged: (String) -> Unit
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
            val mediaImage = imageProxy.image ?: return // ImageProxy?먯꽌 ?먮낯 ?대?吏 爰쇰깂
            mpImage = MediaImageBuilder(mediaImage).build() // MediaPipe媛 ?????덈룄濡?MPImage濡?蹂??
            val sensorRotation = imageProxy.imageInfo.rotationDegrees    // 移대찓???쇱꽌媛 媛먯????뚯쟾 媛곷룄
            // 移대찓???뚯쟾 蹂댁젙 ?곸슜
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
            onStatusChanged("FaceLandmarker init failed")
        }
    }

    private fun onLiveStreamResult(result: FaceLandmarkerResult, inputImage: MPImage) {
        try {
            val faceLandmarks = result.faceLandmarks().firstOrNull()

            if (faceLandmarks.isNullOrEmpty()) {
                onFaceDetected(FaceOverlayState(isDetected = false))
                return
            }

            val leftFace = faceLandmarks[234]
            val rightFace = faceLandmarks[454]
            val topFace = faceLandmarks[10]
            val bottomFace = faceLandmarks[152]


            val rawCenterX = (leftFace.x() + rightFace.x()) / 2f
            val centerX = if (isFrontCameraLatest) 1f - rawCenterX else rawCenterX
            val centerY = topFace.y()


            val dx = rightFace.x() - leftFace.x()
            val dy = rightFace.y() - leftFace.y()
            val faceWidth = kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
            val faceHeight = kotlin.math.abs(bottomFace.y() - topFace.y())

            val angleRad = kotlin.math.atan2(dy.toDouble(), dx.toDouble())
            var rotationDegrees = Math.toDegrees(angleRad).toFloat() - 90f
            val filterAnchorY = topFace.y() - faceHeight * 0.1f
            val filterWidthFraction = faceWidth * 1.8f

            if (isFrontCameraLatest) rotationDegrees = -rotationDegrees

            onFaceDetected(
                FaceOverlayState(
                    centerX = centerX,
                    centerY = centerY,
                    faceWidth = faceWidth,
                    rotation = rotationDegrees,
                    isDetected = true,
                    filterWidthFraction = filterWidthFraction,
                    filterAnchorY = filterAnchorY,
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
