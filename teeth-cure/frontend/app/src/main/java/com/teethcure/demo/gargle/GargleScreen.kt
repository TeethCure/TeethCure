package com.teethcure.demo.gargle

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

// 프레임 순서: 1→2→3→2→3→4
private val GARGLE_FRAME_SEQUENCE = listOf(1, 2, 3, 2, 3, 4)

// 총 반복 횟수
private const val GARGLE_TOTAL_CYCLES = 4

// 프레임별 표시 시간: 2, 3번은 0.5초로 빠르게, 1, 4번은 1초
private val GARGLE_FRAME_DURATION_MS: Map<Int, Long> = mapOf(
    1 to 1000L,
    2 to 500L,
    3 to 500L,
    4 to 1000L,
)

private val GARGLE_CYCLE_DURATION_MS =
    GARGLE_FRAME_SEQUENCE.sumOf { GARGLE_FRAME_DURATION_MS[it] ?: 1000L }

private fun gargleImagePath(frameNumber: Int): String =
    "file:///android_asset/gargle/gargle_$frameNumber.png"

@Composable
fun GargleScreen(
    onFinished: () -> Unit,
) {
    var currentTick by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0f) }

    val currentFrameNumber = GARGLE_FRAME_SEQUENCE[currentTick % GARGLE_FRAME_SEQUENCE.size]

    // 타이머 루프: 프레임별 duration 적용, progress는 set 완료 시점마다 1/GARGLE_TOTAL_CYCLES 증가
    LaunchedEffect(Unit) {
        repeat(GARGLE_TOTAL_CYCLES) { cycle ->
            GARGLE_FRAME_SEQUENCE.forEachIndexed { frameIndex, frameNum ->
                currentTick = cycle * GARGLE_FRAME_SEQUENCE.size + frameIndex
                val duration = GARGLE_FRAME_DURATION_MS[frameNum] ?: 1000L
                delay(duration)
            }
            progress = (cycle + 1).toFloat() / GARGLE_TOTAL_CYCLES
        }
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 배경 이미지: 화면 꽉 채우기
        AnimatedContent(
            targetState = currentFrameNumber,
            transitionSpec = {
                if (targetState == 2 || targetState == 3) {
                    // 2, 3번 프레임은 즉시 전환
                    fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                } else {
                    (scaleIn(
                        initialScale = 0.85f,
                        animationSpec = tween(
                            durationMillis = 300,
                            easing = FastOutSlowInEasing,
                        ),
                    ) + fadeIn(animationSpec = tween(durationMillis = 300)))
                        .togetherWith(scaleOut(targetScale = 0.85f) + fadeOut())
                }
            },
            label = "gargle_frame",
        ) { frameNumber ->
            AsyncImage(
                model = gargleImagePath(frameNumber),
                contentDescription = "가글 동작 $frameNumber",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }

        // 오버레이: 텍스트 + 진행 바
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
        ) {
            val text = "가글해요!"
            var fontSize by remember { mutableStateOf(120.sp) }
            Box {
                // 테두리 레이어
                Text(
                    text = text,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = fontSize,
                        drawStyle = Stroke(width = 10f, join = StrokeJoin.Round),
                        color = Color(0xFF4FC3F7),
                    ),
                )
                // 채움 레이어 (크기 조정 기준)
                Text(
                    text = text,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = fontSize),
                    color = Color.White,
                    onTextLayout = { result ->
                        if (result.didOverflowWidth) fontSize = fontSize * 0.95f
                    },
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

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
}