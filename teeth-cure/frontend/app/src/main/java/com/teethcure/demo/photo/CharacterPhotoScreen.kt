package com.teethcure.demo.photo

import android.app.Activity
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import android.widget.VideoView
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.suspendCancellableCoroutine
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.teethcure.demo.FaceOverlayState
import com.teethcure.demo.MediaPipeFaceTracker
import com.teethcure.demo.filter.PngFilterOverlay
import com.teethcure.demo.filter.config.FilterAnimConfigs
import java.util.concurrent.Executors
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.teethcure.demo.CharacterInfo
import kotlinx.coroutines.delay

private enum class PhotoPhase {
    STORY,       // 캐릭터 스토리 영상
    INTRO,       // "같이 사진 찍어볼까요?" 메시지
    COUNTDOWN,   // 3 → 2 → 1
    FLASH,       // 흰 화면 + 촬영
    DONE,
}

@Composable
fun CharacterStoryScreen(
    character: CharacterInfo,
    videoUrl: String?,
    onNext: () -> Unit,
) {
    var isVideoReady by remember(videoUrl) { mutableStateOf(videoUrl.isNullOrBlank()) }
    LaunchedEffect(videoUrl, isVideoReady) {
        if (videoUrl.isNullOrBlank()) {
            android.util.Log.d("StoryFlow", "story screen fallback image mode")
            delay(3_000)
            onNext()
            return@LaunchedEffect
        }
        if (!isVideoReady) {
            android.util.Log.d("StoryFlow", "story screen waiting for video")
            delay(5_000)
            if (!isVideoReady) {
                android.util.Log.d("StoryFlow", "story screen timeout; advancing without prepared callback")
                onNext()
            }
            return@LaunchedEffect
        }
        android.util.Log.d("StoryFlow", "story screen video ready; advancing after hold")
        delay(3_000)
        onNext()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1B2A)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // 비디오 또는 캐릭터 이미지 영역
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF102033)),
                contentAlignment = Alignment.Center,
            ) {
                if (!videoUrl.isNullOrBlank()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            VideoView(context).apply {
                                setVideoURI(Uri.parse(videoUrl))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    isVideoReady = true
                                    android.util.Log.d("StoryFlow", "story video prepared url=$videoUrl")
                                    start()
                                }
                                setOnErrorListener { _, _, _ ->
                                    isVideoReady = true
                                    android.util.Log.d("StoryFlow", "story video error url=$videoUrl")
                                    false
                                }
                            }
                        },
                    )
                } else {
                    AsyncImage(
                        model = character.imageUrl.let {
                            if (it.startsWith("http")) it else "file:///android_asset/$it"
                        },
                        contentDescription = character.name,
                        modifier = Modifier.fillMaxSize(0.7f),
                        contentScale = ContentScale.Fit,
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "${character.name}이(가) 구출됐어요!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF4FD3FF),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 자동 진행 (3초 후)
        }
    }
}

@Composable
fun CharacterPhotoScreen(
    character: CharacterInfo,
    mainCharacterId: Long?,
    onPhotoCaptured: (java.io.File) -> Unit = {},
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val characterPhotoDir = remember(context) {
        File(context.filesDir, "character_photos").also { it.mkdirs() }
    }

    // 페이스 필터
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { analyzerExecutor.shutdown() } }

    var faceOverlay by remember { mutableStateOf(FaceOverlayState()) }
    val faceTracker = remember(context) { MediaPipeFaceTracker(context) }
    DisposableEffect(faceTracker) {
        faceTracker.start(onFaceDetected = { state -> faceOverlay = state })
        onDispose {
            faceTracker.stop()
            faceOverlay = FaceOverlayState()
        }
    }

    val filterId = remember(mainCharacterId) {
        mainCharacterId?.let { FilterAnimConfigs.getConfigByDbId(it)?.characterId }
    }

    var phase by remember { mutableStateOf(PhotoPhase.INTRO) }
    var countdown by remember { mutableIntStateOf(3) }
    var previewBounds by remember { mutableStateOf(Rect()) }
    val flashAlpha = remember { Animatable(0f) }
    var stickerDragOffset by remember { mutableStateOf(Offset.Zero) }

    // INTRO → COUNTDOWN → 촬영 자동 진행
    LaunchedEffect(phase) {
        when (phase) {
            PhotoPhase.INTRO -> {
                delay(2_500)
                phase = PhotoPhase.COUNTDOWN
            }
            PhotoPhase.COUNTDOWN -> {
                for (i in 3 downTo 1) {
                    countdown = i
                    delay(1_000)
                }
                phase = PhotoPhase.FLASH
            }
            PhotoPhase.FLASH -> {
                // 1) "1" fadeOut 완료 대기 (기본 300ms + 여유)
                delay(400)
                // 2) 플래시 없는 상태에서 캡처
                if (activity != null && !previewBounds.isEmpty) {
                    suspendCancellableCoroutine<Unit> { cont ->
                        captureToCharacterPhotos(
                            window = activity.window,
                            bounds = previewBounds,
                            dir = characterPhotoDir,
                            onDone = { file ->
                                if (file != null) onPhotoCaptured(file)
                                if (cont.isActive) cont.resume(Unit)
                            },
                        )
                    }
                }
                // 3) 캡처 완료 후 플래시 효과
                flashAlpha.animateTo(1f, animationSpec = tween(100))
                flashAlpha.animateTo(0f, animationSpec = tween(350))
                phase = PhotoPhase.DONE
            }
            PhotoPhase.DONE -> {
                delay(300)
                onFinished()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 카메라 프리뷰 (전면)
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    val bounds = coords.boundsInWindow()
                    previewBounds = Rect(
                        bounds.left.toInt(),
                        bounds.top.toInt(),
                        bounds.right.toInt(),
                        bounds.bottom.toInt(),
                    )
                },
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    val provider = future.get()
                    val preview = Preview.Builder().build()
                    preview.surfaceProvider = previewView.surfaceProvider

                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setTargetResolution(android.util.Size(480, 640))
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()
                    analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                        try {
                            faceTracker.processFrame(imageProxy, isFrontCamera = true)
                        } finally {
                            imageProxy.close()
                        }
                    }

                    runCatching {
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            analysis,
                        )
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
        )

        // 페이스 필터 오버레이
        if (filterId != null) {
            PngFilterOverlay(
                faceOverlay = faceOverlay,
                characterId = filterId,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 상단 리본 꾸밈 요소
        RibbonOverlay(modifier = Modifier.align(Alignment.TopCenter))

        // 캐릭터 오버레이 (우하단 고정)
        AsyncImage(
            model = character.imageUrl.let {
                if (it.startsWith("http")) it else "file:///android_asset/$it"
            },
            contentDescription = character.name,
            modifier = Modifier
                .size(210.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-16).dp, y = (-80).dp)
                .offset { IntOffset(stickerDragOffset.x.roundToInt(), stickerDragOffset.y.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->
                        stickerDragOffset += dragAmount
                    }
                },
            contentScale = ContentScale.Fit,
        )

        // 인트로 메시지
        AnimatedVisibility(
            visible = phase == PhotoPhase.INTRO,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "그럼 이제 ${character.name}과(와)\n함께 사진을 찍어볼까요~?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // 카운트다운 숫자
        AnimatedVisibility(
            visible = phase == PhotoPhase.COUNTDOWN,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(
                text = "$countdown",
                fontSize = 160.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                style = MaterialTheme.typography.displayLarge,
            )
        }

        // 촬영 플래시
        if (flashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha.value))
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun captureToCharacterPhotos(
    window: android.view.Window,
    bounds: Rect,
    dir: File,
    onDone: (File?) -> Unit,
) {
    val bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888)
    PixelCopy.request(window, bounds, bitmap, { result ->
        if (result == PixelCopy.SUCCESS) {
            val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val file = File(dir, "${date}_${System.currentTimeMillis()}.jpg")
            val saved = runCatching {
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                file
            }.getOrNull()
            onDone(saved)
        } else {
            onDone(null)
        }
    }, Handler(Looper.getMainLooper()))
}

@Composable
private fun RibbonOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(
                color = Color(0xCCFFE4F0),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "✨  오늘의 기념 사진  ✨",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFD63A7A),
        )
    }
}
