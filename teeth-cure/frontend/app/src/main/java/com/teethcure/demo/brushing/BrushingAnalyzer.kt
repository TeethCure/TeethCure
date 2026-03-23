package com.teethcure.demo.brushing

import com.teethcure.demo.MouthZone
import com.teethcure.demo.SkeletonFrame
import com.teethcure.demo.SkeletonPoint
import kotlin.math.abs
import kotlin.math.sqrt

class BrushingAnalyzer {

    // 디버그용 노출
    var lastIsFist: Boolean = false
        private set
    var lastZone: MouthZone = MouthZone.LEFT
        private set

    private var lastX: Float? = null
    private var lastCountedAt: Long = 0L
    private val minDxToCount: Float = 0.015f
    private val cooldownMs: Long = 110L

    // 프레임 분석 → 스트로크 hit 여부와 zone 반환
    // hit이 없으면 null 반환
    fun analyzeFrame(frame: SkeletonFrame, timestampMs: Long): MouthZone? {
        if (frame.facePoints.size < 7 || frame.handPoints.size < 7) {
            lastIsFist = false
            lastX = null
            return null
        }

        // ── 얼굴 랜드마크 ──
        // facePoints: [33, 263, 1, 61, 13, 291, 14]
        //              0    1   2   3   4    5   6
        val leftMouth  = frame.facePoints[3]
        val upperLip   = frame.facePoints[4]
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
        val indexTip  = frame.handPoints[5]

        val handX = (wrist.x + middleMcp.x) / 2f
        val handY = (wrist.y + middleMcp.y) / 2f

        // ── isFist 판별: indexTip-wrist 거리 vs indexPip-wrist 거리 ──
        val pipToWrist = dist(indexPip, wrist)
        val tipToWrist = dist(indexTip, wrist)
        lastIsFist = tipToWrist < pipToWrist * 1.1f

        if (!lastIsFist) {
            lastX = handX
            return null
        }

        // ── 입 근처인지 확인 ──
        val verticalDistance = abs(handY - mouthCenterY)
        if (verticalDistance > mouthWidth * 0.7f) {
            lastX = handX
            return null
        }

        // ── 손 이동량 확인 ──
        val previousX = lastX
        lastX = handX
        if (previousX == null) return null

        val dx = abs(handX - previousX)
        if (dx < minDxToCount) return null

        // ── cooldown 확인 ──
        if (timestampMs - lastCountedAt < cooldownMs) return null
        lastCountedAt = timestampMs

        // ── zone 판별: 손 위치 vs 입 중앙 ──
        val threshold = mouthWidth * 0.25f
        val zone = when {
            handX < mouthCenterX - threshold -> MouthZone.LEFT
            handX > mouthCenterX + threshold -> MouthZone.RIGHT
            else -> MouthZone.CENTER
        }
        lastZone = zone
        return zone
    }

    fun reset() {
        lastIsFist = false
        lastX = null
        lastCountedAt = 0L
    }

    private fun dist(a: SkeletonPoint, b: SkeletonPoint): Float {
        val dx = a.x - b.x
        val dy = a.y - b.y
        return sqrt(dx * dx + dy * dy)
    }
}