package com.teethcure.demo.brushing

import android.util.Log
import com.teethcure.demo.MouthZone
import com.teethcure.demo.SkeletonFrame
import com.teethcure.demo.SkeletonPoint
import kotlin.math.abs
import kotlin.math.sqrt

class BrushingAnalyzer {

    // 디버그용 노출
    var lastIsFist: Boolean = false
        private set
    var lastHandX: Float = 0f
        private set
    var lastMouthCenterX: Float = 0f
        private set
    var lastZone: MouthZone = MouthZone.LEFT
        private set
    var lastVecX: Float = 0f   // classifyZone의 relativeX 저장
        private set
    var lastDScale: Float = 0f
        private set

    private var lastX: Float? = null
    private var lastScale: Float? = null
    private var lastCountedAt: Long = 0L
    private val minDxToCount: Float = 0.015f
    private val minDScaleToCount: Float = 0.02f
    private val cooldownMs: Long = 110L

    // 입 위아래 허용 범위
    // toleranceDown을 크게 잡아 손 위치가 입보다 아래쪽이어도 인식
    private val toleranceUp: Float = 1.2f
    private val toleranceDown: Float = 1.8f

    // 프레임 분석 → 스트로크 hit 여부와 zone 반환
    // hit이 없으면 null 반환
    fun analyzeFrame(frame: SkeletonFrame, timestampMs: Long): MouthZone? {
        if (frame.facePoints.size < 7 || frame.handPoints.size < 7) {
            lastIsFist = false
            lastX = null
            lastScale = null
            return null
        }

        // ── 얼굴 랜드마크 ──
        // facePoints: [33, 263, 1, 61, 13, 291, 14]
        //              0    1   2   3   4    5   6
        val upperLip   = frame.facePoints[4]
        val leftMouth  = frame.facePoints[3]
        val rightMouth = frame.facePoints[5]
        val lowerLip   = frame.facePoints[6]

        val mouthCenterX = (leftMouth.x + rightMouth.x) / 2f
        val mouthCenterY = (upperLip.y + lowerLip.y) / 2f
        val mouthWidth   = abs(rightMouth.x - leftMouth.x)

        // ── 손 랜드마크 ──
        // handPoints: [0(wrist), 1(index_mcp), 2(index_pip), 3(middle_mcp), 4(ring_mcp), 5(pinky_mcp), 6(index_tip)]
        val wrist     = frame.handPoints[0]
        val indexPip  = frame.handPoints[2]
        val middleMcp = frame.handPoints[3]
        val indexTip  = frame.handPoints[6]

        val handX = (wrist.x + middleMcp.x) / 2f
        val handY = (wrist.y + middleMcp.y) / 2f

        // ── Z축 proxy: 손목-중지MCP 거리 (카메라 거리에 따라 변화) ──
        val handScale = dist(wrist, middleMcp)

        lastHandX = handX
        lastMouthCenterX = mouthCenterX

        // ── isFist 판별: indexTip-wrist 거리 vs indexPip-wrist 거리 ──
        val pipToWrist = dist(indexPip, wrist)
        val tipToWrist = dist(indexTip, wrist)
        lastIsFist = tipToWrist < pipToWrist * 1.1f

        if (!lastIsFist) {
            lastX = handX
            lastScale = handScale
            return null
        }

        // ── 입 근처인지 확인 (위아래 허용 범위 분리) ──
        if (!isNearMouth(handY, mouthCenterY, mouthWidth)) {
            lastX = handX
            lastScale = handScale
            return null
        }

        // ── 이전 값 저장 ──
        val previousX     = lastX
        val previousScale = lastScale
        lastX     = handX
        lastScale = handScale
        if (previousX == null || previousScale == null) return null

        val dx     = abs(handX - previousX)
        val dScale = abs(handScale - previousScale)
        lastDScale = dScale

        Log.d("BrushingAnalyzer", "dx=${"%.4f".format(dx)} dScale=${"%.4f".format(dScale)} handScale=${"%.4f".format(handScale)}")

        // ── X축, Z축 모두 임계값 미만이면 무시 ──
        if (dx < minDxToCount && dScale < minDScaleToCount) return null

        // ── cooldown 확인 ──
        if (timestampMs - lastCountedAt < cooldownMs) return null
        lastCountedAt = timestampMs

        // ── zone 판별 ──
        // Z 이동이 우세하면 handX 기반 LEFT/RIGHT, X 이동이 우세하면 앞니(CENTER)
        val weightedDScale = dScale * 3.0f
        val zone = if (weightedDScale > dx) classifyZone(handX, mouthCenterX, mouthWidth) else MouthZone.CENTER
        lastZone = zone
        Log.d("BrushingAnalyzer", "★ HIT zone=$zone axis=${if (dScale > dx) "Z(scale)" else "X"} dx=${"%.4f".format(dx)} dScale=${"%.4f".format(dScale)}")
        return zone
    }

    fun classifyZone(handX: Float, mouthCenterX: Float, mouthWidth: Float): MouthZone {
        // 입 너비 기준 상대 비율로 좌우 판별 (오른손잡이 기준)
        // handX < mouthCenterX → 손이 입 왼쪽 → 오른쪽 치아
        // handX >= mouthCenterX → 손이 입 오른쪽 → 왼쪽 치아
        val relativeX = (handX - mouthCenterX) / mouthWidth
        lastVecX = relativeX
        val result = if (relativeX < -0.1f) MouthZone.RIGHT else MouthZone.LEFT
        Log.d("BrushingAnalyzer", "classifyZone relativeX=${"%.4f".format(relativeX)} → $result")
        return result
    }

    // 위아래 허용 범위를 분리해서 적용
    // toleranceDown을 크게 잡아 손이 입보다 아래에 있어도 인식
    private fun isNearMouth(handY: Float, mouthCenterY: Float, mouthWidth: Float): Boolean {
        val belowMouth = handY - mouthCenterY   // 양수면 입보다 아래
        val aboveMouth = mouthCenterY - handY   // 양수면 입보다 위
        return belowMouth < mouthWidth * toleranceDown &&
               aboveMouth < mouthWidth * toleranceUp
    }

    fun reset() {
        lastIsFist = false
        lastX = null
        lastScale = null
        lastCountedAt = 0L
    }

    private fun dist(a: SkeletonPoint, b: SkeletonPoint): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx * dx + dy * dy)
    }
}