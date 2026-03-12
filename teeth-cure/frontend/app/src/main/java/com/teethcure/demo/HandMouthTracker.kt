package com.teethcure.demo

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import kotlin.math.abs

data class SkeletonPoint(
    val x: Float,
    val y: Float,
)

data class SkeletonFrame(
    val facePoints: List<SkeletonPoint> = emptyList(),
    val handPoints: List<SkeletonPoint> = emptyList(),
) {
    companion object {
        val Empty = SkeletonFrame()
    }
}

interface HandMouthTracker {
    fun start(
        onStrokeDetected: (MouthZone) -> Unit,
        onSkeletonDetected: (SkeletonFrame) -> Unit = {},
        onStatusChanged: (String) -> Unit = {},
    )

    fun processFrame(imageProxy: ImageProxy, isFrontCamera: Boolean)

    fun stop()
}

class MediaPipeHandMouthTracker(
    private val context: Context,
) : HandMouthTracker {
    private val strokeCounter = StrokeCounter()
    private var onStrokeDetected: (MouthZone) -> Unit = {}
    private var onSkeletonDetected: (SkeletonFrame) -> Unit = {}
    private var onStatusChanged: (String) -> Unit = {}
    private var started = false
    private var handLandmarker: HandLandmarker? = null
    private var faceLandmarker: FaceLandmarker? = null
    private var lastTimestampMs = 0L
    private var lastSkeletonFrame: SkeletonFrame = SkeletonFrame.Empty
    private var lastSkeletonAtMs: Long = 0L

    override fun start(
        onStrokeDetected: (MouthZone) -> Unit,
        onSkeletonDetected: (SkeletonFrame) -> Unit,
        onStatusChanged: (String) -> Unit,
    ) {
        this.onStrokeDetected = onStrokeDetected
        this.onSkeletonDetected = onSkeletonDetected
        this.onStatusChanged = onStatusChanged
        started = true
        ensureLandmarkers()
        if (handLandmarker != null && faceLandmarker != null) {
            onStatusChanged("MediaPipe tracking")
        }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun processFrame(imageProxy: ImageProxy, isFrontCamera: Boolean) {
        if (!started || handLandmarker == null || faceLandmarker == null) {
            imageProxy.close()
            return
        }

        try {
            val rawTimestampMs = imageProxy.imageInfo.timestamp / 1_000_000L
            val baseTimestampMs = if (rawTimestampMs > 0L) rawTimestampMs else SystemClock.elapsedRealtime()
            val timestampMs = if (baseTimestampMs <= lastTimestampMs) lastTimestampMs + 1L else baseTimestampMs
            lastTimestampMs = timestampMs
            val bitmap = imageProxyToBitmap(imageProxy) ?: return
            val mpImage = BitmapImageBuilder(bitmap).build()

            val handResult = handLandmarker?.detectForVideo(mpImage, timestampMs)
            val faceResult = faceLandmarker?.detectForVideo(mpImage, timestampMs)

            val handLandmarks = handResult?.landmarks()?.firstOrNull()
            val faceLandmarks = faceResult?.faceLandmarks()?.firstOrNull()
            if (handLandmarks.isNullOrEmpty() || faceLandmarks.isNullOrEmpty()) {
                val keepRecent = (timestampMs - lastSkeletonAtMs) <= 200L
                onSkeletonDetected(if (keepRecent) lastSkeletonFrame else SkeletonFrame.Empty)
                return
            }

            fun fx(x: Float): Float = if (isFrontCamera) 1f - x else x
            fun point(x: Float, y: Float) = SkeletonPoint(fx(x), y)

            val handForUi = listOf(0, 5, 9, 13, 17, 8)
                .filter { it < handLandmarks.size }
                .map { point(handLandmarks[it].x(), handLandmarks[it].y()) }

            val faceForUi = listOf(33, 263, 1, 61, 13, 291, 14)
                .filter { it < faceLandmarks.size }
                .map { point(faceLandmarks[it].x(), faceLandmarks[it].y()) }

            val frame = SkeletonFrame(facePoints = faceForUi, handPoints = handForUi)
            lastSkeletonFrame = frame
            lastSkeletonAtMs = timestampMs
            onSkeletonDetected(frame)

            if (faceLandmarks.size <= 291 || handLandmarks.size <= 8) return

            val mouthLeft = faceLandmarks[61]
            val mouthRight = faceLandmarks[291]
            val upperLip = faceLandmarks[13]
            val lowerLip = faceLandmarks[14]
            val wrist = handLandmarks[0]

            val mouthCenterX = fx((mouthLeft.x() + mouthRight.x()) / 2f)
            val mouthCenterY = (upperLip.y() + lowerLip.y()) / 2f
            val mouthWidth = abs(mouthRight.x() - mouthLeft.x()).coerceAtLeast(0.05f)
            val fist = isFist(handLandmarks)

            strokeCounter.observe(
                MouthObservation(
                    handX = fx(wrist.x()),
                    handY = wrist.y(),
                    mouthCenterX = mouthCenterX,
                    mouthCenterY = mouthCenterY,
                    mouthWidth = mouthWidth,
                    isFist = fist,
                    timestampMs = timestampMs,
                ),
            )?.let { zone ->
                onStrokeDetected(zone)
            }
        } catch (t: Throwable) {
            val reason = t.message?.take(100) ?: t::class.java.simpleName
            onStatusChanged("MediaPipe frame error: $reason")
        } finally {
            imageProxy.close()
        }
    }

    override fun stop() {
        started = false
        lastTimestampMs = 0L
        lastSkeletonFrame = SkeletonFrame.Empty
        lastSkeletonAtMs = 0L
        onSkeletonDetected(SkeletonFrame.Empty)
    }

    private fun ensureLandmarkers() {
        if (handLandmarker != null && faceLandmarker != null) return
        if (!assetExists("models/hand_landmarker.task") || !assetExists("models/face_landmarker.task")) {
            handLandmarker = null
            faceLandmarker = null
            onStatusChanged("Missing model files in assets/models")
            return
        }

        runCatching {
            val baseHand = BaseOptions.builder()
                .setModelAssetPath("models/hand_landmarker.task")
                .build()
            val handOptions = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseHand)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setResultListener { result, image -> /* 여기서 결과 처리 */ }
                .setErrorListener { /* 에러 처리 */ }
                .setNumHands(1)
                .build()
            handLandmarker = HandLandmarker.createFromOptions(context, handOptions)

            val baseFace = BaseOptions.builder()
                .setModelAssetPath("models/face_landmarker.task")
                .build()
            val faceOptions = FaceLandmarker.FaceLandmarkerOptions.builder()
                .setBaseOptions(baseFace)
                .setRunningMode(RunningMode.LIVE_STREAM) // 실시간 스트림
                .setResultListener { result, image -> /* 여기서 결과 처리 */ }
                .setErrorListener { /* 에러 처리 */ }
                .setNumFaces(1)
                .build()
            faceLandmarker = FaceLandmarker.createFromOptions(context, faceOptions)
        }.onFailure {
            handLandmarker = null
            faceLandmarker = null
            onStatusChanged("MediaPipe init failed")
        }
    }

    private fun assetExists(path: String): Boolean {
        return runCatching {
            context.assets.open(path).close()
            true
        }.getOrDefault(false)
    }

    // 픽셀을 한 줄씩 그대로 복사해서 Bitmap을 만듦
    // 누워있는 원본 이미지를 회전시키지 X, MediaPipe에 그대로 밀어 넣고 있음
    private fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap? {
//        val width = imageProxy.width
//        val height = imageProxy.height
//        if (imageProxy.planes.isEmpty() || width <= 0 || height <= 0) return null

        // [수정] 1. YUV -> RGBA 변환: CameraX 내장 API를 사용해 픽셀 깨짐 없이 변환
        val originalBitmap = try{
            imageProxy.toBitmap()
        } catch(e: Exception) {
            e.printStackTrace()
            return null
        }

        // [수정] 2. 센서 회전 각도 파악: 누워있는 원본 데이터의 회전값(90,270) 추출
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees.toFloat()

        // [수정] Matrix 회전: 추출한 각도만큼 이미지를 정방향으로 세워줄 도화지 준비
        val matrix = android.graphics.Matrix().apply{
            postRotate(rotationDegrees)
        }

//        val buffer = plane.buffer
//        val rowStride = plane.rowStride
//        val pixelStride = plane.pixelStride
//        if (pixelStride <= 0 || rowStride <= 0) return null
//
//        val pixels = IntArray(width * height)
//        buffer.rewind()

        return android.graphics.Bitmap.createBitmap(
            originalBitmap,
            0,
            0,
            originalBitmap.width,
            originalBitmap.height,
            matrix,
            true
        )
    }

    private fun isFist(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>): Boolean {
        // Tip-MCP distance for each finger; smaller distances indicate closed fist.
        if (hand.size <= 20) return false
        fun d(a: Int, b: Int): Float {
            val dx = hand[a].x() - hand[b].x()
            val dy = hand[a].y() - hand[b].y()
            return kotlin.math.sqrt(dx * dx + dy * dy)
        }
        val index = d(8, 5)
        val middle = d(12, 9)
        val ring = d(16, 13)
        val pinky = d(20, 17)
        val avg = (index + middle + ring + pinky) / 4f
        return avg < 0.08f
    }
}
