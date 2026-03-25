package com.teethcure.demo.gargle

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

// 프레임 순서: 1→2→3→2→3→4
private val GARGLE_FRAME_SEQUENCE = listOf(1, 2, 3, 2, 3, 4)

// 총 반복 횟수 (5회 = 30초)
private const val GARGLE_TOTAL_CYCLES = 4

// 프레임당 표시 시간 (1초)
private const val GARGLE_FRAME_DURATION_MS = 1000L

private fun gargleImagePath(frameNumber: Int): String =
    "file:///android_asset/gargle/gargle_$frameNumber.png"

@Composable
fun GargleScreen(
    onFinished: () -> Unit,
) {
    val totalFrames = GARGLE_FRAME_SEQUENCE.size * GARGLE_TOTAL_CYCLES
    var currentTick by remember { mutableStateOf(0) }

    val currentFrameNumber = GARGLE_FRAME_SEQUENCE[currentTick % GARGLE_FRAME_SEQUENCE.size]
    val progress = currentTick.toFloat() / totalFrames

    // 타이머 루프: 1초마다 tick 증가 → 전체 프레임 소화 후 onFinished 호출
    LaunchedEffect(Unit) {
        repeat(totalFrames) { tick ->
            currentTick = tick
            delay(GARGLE_FRAME_DURATION_MS)
        }
        onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF4FF))
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "가글해요!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF16324F),
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 프레임 전환 애니메이션 (ScaleInScreen과 동일한 스타일)
        AnimatedContent(
            targetState = currentFrameNumber,
            transitionSpec = {
                (scaleIn(
                    initialScale = 0.85f,
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = FastOutSlowInEasing,
                    ),
                ) + fadeIn(animationSpec = tween(durationMillis = 300)))
                    .togetherWith(scaleOut(targetScale = 0.85f) + fadeOut())
            },
            label = "gargle_frame",
        ) { frameNumber ->
            AsyncImage(
                model = gargleImagePath(frameNumber),
                contentDescription = "가글 동작 $frameNumber",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentScale = ContentScale.Fit,
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 진행 바
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF4FC3F7),
            trackColor = Color(0xFFB3E5FC),
        )
    }
}