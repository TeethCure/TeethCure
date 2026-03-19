package com.teethcure.demo.filter

// ============================================================
// DEBUG ONLY — 출시 전 이 파일 전체 삭제
// ============================================================

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teethcure.demo.FaceOverlayState
import com.teethcure.demo.filter.config.FilterAnimConfigs

/**
 * DEBUG ONLY — BrushingScreen 카메라 박스 위에 한 줄로 올리는 필터 테스트 레이어.
 *
 * 기능:
 *  - 토글 버튼으로 debug 모드 on/off
 *  - on 상태에서 실제 faceOverlay 대신 더미 faceOverlay 주입
 *  - 하단 캐릭터 바에서 탭하면 해당 캐릭터 필터 즉시 프리뷰
 *  - off 상태에서는 완전히 아무것도 그리지 않음 (성능 영향 없음)
 *
 * 사용법 (BrushingScreen 카메라 Box 안):
 *   // region DEBUG
 *   FilterDebugOverlay(realFaceOverlay = faceOverlay, currentCharacterId = target.id)
 *   // endregion DEBUG
 *
 * 출시 전 삭제:
 *   1. 이 파일(FilterDebugOverlay.kt) 삭제
 *   2. BrushingScreen의 // region DEBUG ~ // endregion DEBUG 블록 2줄 삭제
 */
@Composable
fun FilterDebugOverlay(
    realFaceOverlay: FaceOverlayState,
    currentCharacterId: String,
) {
    var debugOn by remember { mutableStateOf(false) }

    // FilterAnimConfigs에 등록된 캐릭터 전체 목록
    val allIds = remember { FilterAnimConfigs.ALL.map { it.characterId } }
    var selectedIndex by remember(currentCharacterId) {
        mutableIntStateOf(allIds.indexOf(currentCharacterId).coerceAtLeast(0))
    }
    val selectedId = allIds.getOrElse(selectedIndex) { currentCharacterId }

    // debug 모드일 때 주입할 더미 faceOverlay (화면 중앙 기준)
    val dummyFace = FaceOverlayState(
        isDetected          = true,
        centerX             = 0.5f,
        centerY             = 0.4f,
        faceWidth           = 0.35f,
        rotation            = 0f,
        filterAnchorY       = 0.28f,
        filterWidthFraction = 0.63f,
    )

    Box(modifier = Modifier.fillMaxSize()) {

        // ── 필터 렌더링 ────────────────────────────────────
        if (debugOn) {
            PngFilterOverlay(
                faceOverlay = dummyFace,
                characterId = selectedId,
                modifier    = Modifier.fillMaxSize(),
            )
        } else {
            // debug off → 실제 faceOverlay 그대로 사용
            PngFilterOverlay(
                faceOverlay = realFaceOverlay,
                characterId = currentCharacterId,
                modifier    = Modifier.fillMaxSize(),
            )
        }

        // ── DEBUG UI (debug on일 때만 표시) ─────────────────
        if (debugOn) {
            // 캐릭터 선택 바 (하단)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text       = "DEBUG  현재: $selectedId",
                    color      = Color(0xFFFFCC44),
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.padding(horizontal = 10.dp),
                )
                LazyRow(
                    modifier            = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding      = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                ) {
                    itemsIndexed(allIds) { index, id ->
                        val isSelected = index == selectedIndex
                        Text(
                            text     = id,
                            color    = if (isSelected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) Color(0xFFFFCC44) else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFFFFCC44) else Color.White.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(6.dp),
                                )
                                .clickable { selectedIndex = index }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        // ── 토글 버튼 (항상 표시) ────────────────────────────
        Text(
            text     = if (debugOn) "DEBUG ON" else "D",
            color    = if (debugOn) Color.Black else Color.White.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .background(
                    color = if (debugOn) Color(0xFFFFCC44) else Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(6.dp),
                )
                .clickable { debugOn = !debugOn }
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}