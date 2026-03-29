package com.teethcure.demo.guide

import com.teethcure.demo.R

enum class ToothState {
    CLOSED,
    OPEN,
}

enum class TargetArea {
    CLOSED_RIGHT,
    CLOSED_CENTER,
    CLOSED_LEFT,
    OPEN_LOWER_RIGHT_MOLAR,
    OPEN_LOWER_CENTER_INNER,
    OPEN_LOWER_LEFT_MOLAR,
    OPEN_UPPER_RIGHT_MOLAR,
    OPEN_UPPER_CENTER_INNER,
    OPEN_UPPER_LEFT_MOLAR,
}

enum class AreaCleanState {
    DIRTY,
    BRUSHING,
    CLEANED,
}

data class CharacterUiModel(
    val characterId: String,
    val characterName: String? = null,
    val remoteImageUrl: String?,
    val fallbackDrawableResId: Int,
    val isSilhouette: Boolean = false,
)

data class GuideStep(
    val id: Int,
    val toothState: ToothState,
    val targetArea: TargetArea,
    val germRepeatCount: Int,
    val germTargetXRatio: Float,
    val germTargetYRatio: Float,
    val arrowXRatio: Float,
    val arrowYRatio: Float,
    val arrowRotation: Float,
    val throwDurationMs: Long,
)

enum class BrushStrokeSide {
    LEFT,
    RIGHT,
}

enum class FoamFillOrder {
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT,
    OUTER_TO_CENTER,
    TOP_TO_BOTTOM,
    BOTTOM_TO_TOP,
}

data class TargetAreaStatus(
    val targetArea: TargetArea,
    val cleanState: AreaCleanState = AreaCleanState.DIRTY,
    val foamProgress: Float = 0f,
    val isPersistentGermVisible: Boolean = false,
    val isCompleted: Boolean = false,
    val hasBeenIntroducedByGuide: Boolean = false,
)

data class TargetAreaVisualSpec(
    val xRatio: Float,
    val yRatio: Float,
    val sizeRatio: Float,
)

data class ToothSceneSpec(
    val isCharacterVisible: Boolean = true,
    val characterAnchorXRatio: Float,
    val characterAnchorYRatio: Float,
    val characterSizeRatio: Float,
    val upperToothTranslationYDp: Float = 0f,
    val upperToothAlpha: Float = 1f,
    val tongueTranslationYDp: Float = 0f,
    val tongueScaleX: Float = 1f,
    val tongueScaleY: Float = 1f,
    val tongueAlpha: Float = 1f,
    val lowerToothTranslationYDp: Float = 0f,
    val lowerToothAlpha: Float = 1f,
    val closedToothTranslationYDp: Float = 0f,
    val closedToothAlpha: Float = 1f,
)

object BrushingGuideDefaults {
    const val DEFAULT_GERM_REPEAT_COUNT = 10
    const val DEFAULT_THROW_DURATION_MS = 360L
    const val DEFAULT_FOAM_INCREMENT = 0.14f
    const val FOAM_COMPLETE_THRESHOLD = 1.0f

    val toothSceneSpecs: Map<ToothState, ToothSceneSpec> = mapOf(
        ToothState.OPEN to ToothSceneSpec(
            isCharacterVisible = true,
            characterAnchorXRatio = 0.5f,
            characterAnchorYRatio = 0.80f,
            characterSizeRatio = 0.392f,
            upperToothTranslationYDp = -30f,
            upperToothAlpha = 0.9f,
            tongueTranslationYDp = -40f,
            tongueScaleX = 0.78f,
            tongueScaleY = 1f,
            tongueAlpha = 0.7f,
            lowerToothTranslationYDp = 60f,
            lowerToothAlpha = 0.9f,
            closedToothTranslationYDp = 0f,
            closedToothAlpha = 0f,
        ),
        ToothState.CLOSED to ToothSceneSpec(
            isCharacterVisible = false,
            characterAnchorXRatio = 0.5f,
            characterAnchorYRatio = 0.80f,
            characterSizeRatio = 0.60f,
            closedToothTranslationYDp = 50f,
            closedToothAlpha = 1f,
            tongueTranslationYDp = 0f,
            tongueScaleX = 1f,
            tongueScaleY = 1f,
        ),
    )

    val areaVisualSpecs: Map<TargetArea, TargetAreaVisualSpec> = mapOf(
        TargetArea.CLOSED_RIGHT to TargetAreaVisualSpec(0.18f, 0.86f, 0.16f),
        TargetArea.CLOSED_CENTER to TargetAreaVisualSpec(0.50f, 0.86f, 0.17f),
        TargetArea.CLOSED_LEFT to TargetAreaVisualSpec(0.82f, 0.86f, 0.16f),
        TargetArea.OPEN_LOWER_RIGHT_MOLAR to TargetAreaVisualSpec(0.20f, 0.78f, 0.17f),
        TargetArea.OPEN_LOWER_CENTER_INNER to TargetAreaVisualSpec(0.50f, 0.77f, 0.17f),
        TargetArea.OPEN_LOWER_LEFT_MOLAR to TargetAreaVisualSpec(0.80f, 0.78f, 0.17f),
        TargetArea.OPEN_UPPER_RIGHT_MOLAR to TargetAreaVisualSpec(0.20f, 0.23f, 0.16f),
        TargetArea.OPEN_UPPER_CENTER_INNER to TargetAreaVisualSpec(0.50f, 0.21f, 0.16f),
        TargetArea.OPEN_UPPER_LEFT_MOLAR to TargetAreaVisualSpec(0.80f, 0.23f, 0.16f),
    )

    val sampleSteps: List<GuideStep> = listOf(
        GuideStep(
            id = 1,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_RIGHT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.20f,
            germTargetYRatio = 0.78f,
            arrowXRatio = 0.10f,
            arrowYRatio = 0.80f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 2,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_CENTER_INNER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.75f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.84f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 3,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_LEFT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.80f,
            germTargetYRatio = 0.78f,
            arrowXRatio = 0.90f,
            arrowYRatio = 0.80f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 4,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.20f,
            germTargetYRatio = 0.23f,
            arrowXRatio = 0.10f,
            arrowYRatio = 0.18f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 5,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_CENTER_INNER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.24f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.16f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 6,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_LEFT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.80f,
            germTargetYRatio = 0.23f,
            arrowXRatio = 0.90f,
            arrowYRatio = 0.18f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 7,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_RIGHT,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.24f,
            germTargetYRatio = 0.62f,
            arrowXRatio = 0.10f,
            arrowYRatio = 0.68f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 8,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_CENTER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.60f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.67f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 9,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_LEFT,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.76f,
            germTargetYRatio = 0.62f,
            arrowXRatio = 0.89f,
            arrowYRatio = 0.68f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
    )

    fun createInitialStatusMap(): MutableMap<TargetArea, TargetAreaStatus> {
        return TargetArea.entries.associateWith { area ->
            TargetAreaStatus(targetArea = area)
        }.toMutableMap()
    }

    fun sceneSpecFor(toothState: ToothState): ToothSceneSpec {
        return requireNotNull(toothSceneSpecs[toothState]) {
            "Missing ToothSceneSpec for $toothState"
        }
    }

    fun foamFillOrderFor(targetArea: TargetArea): FoamFillOrder {
        return when (targetArea) {
            TargetArea.CLOSED_CENTER -> FoamFillOrder.OUTER_TO_CENTER
            TargetArea.OPEN_LOWER_CENTER_INNER -> FoamFillOrder.TOP_TO_BOTTOM
            TargetArea.OPEN_UPPER_CENTER_INNER -> FoamFillOrder.BOTTOM_TO_TOP
            else -> {
                val visualSpec = requireNotNull(areaVisualSpecs[targetArea]) {
                    "Missing TargetAreaVisualSpec for $targetArea"
                }
                if (visualSpec.xRatio < 0.5f) {
                    FoamFillOrder.LEFT_TO_RIGHT
                } else {
                    FoamFillOrder.RIGHT_TO_LEFT
                }
            }
        }
    }

    fun defaultCharacterFallback(): Int = R.drawable.guide_character_fallback
}
