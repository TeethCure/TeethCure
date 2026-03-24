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

object BrushingGuideDefaults {
    const val DEFAULT_GERM_REPEAT_COUNT = 10
    const val DEFAULT_THROW_DURATION_MS = 360L
    const val DEFAULT_FOAM_INCREMENT = 0.14f
    const val FOAM_COMPLETE_THRESHOLD = 1.0f

    val areaVisualSpecs: Map<TargetArea, TargetAreaVisualSpec> = mapOf(
        // Placeholder ratio values. Fine-tune these against the real tooth artwork.
        TargetArea.CLOSED_RIGHT to TargetAreaVisualSpec(0.76f, 0.55f, 0.25f),
        TargetArea.CLOSED_CENTER to TargetAreaVisualSpec(0.50f, 0.57f, 0.25f),
        TargetArea.CLOSED_LEFT to TargetAreaVisualSpec(0.24f, 0.55f, 0.25f),
        TargetArea.OPEN_LOWER_RIGHT_MOLAR to TargetAreaVisualSpec(0.78f, 0.71f, 0.25f),
        TargetArea.OPEN_LOWER_CENTER_INNER to TargetAreaVisualSpec(0.50f, 0.72f, 0.25f),
        TargetArea.OPEN_LOWER_LEFT_MOLAR to TargetAreaVisualSpec(0.22f, 0.71f, 0.25f),
        TargetArea.OPEN_UPPER_RIGHT_MOLAR to TargetAreaVisualSpec(0.78f, 0.31f, 0.25f),
        TargetArea.OPEN_UPPER_CENTER_INNER to TargetAreaVisualSpec(0.50f, 0.30f, 0.25f),
        TargetArea.OPEN_UPPER_LEFT_MOLAR to TargetAreaVisualSpec(0.22f, 0.31f, 0.25f),
    )

    val sampleSteps: List<GuideStep> = listOf(
        GuideStep(
            id = 1,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_RIGHT,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.76f,
            germTargetYRatio = 0.70f,
            arrowXRatio = 0.86f,
            arrowYRatio = 0.80f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 2,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_CENTER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.70f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.85f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 3,
            toothState = ToothState.CLOSED,
            targetArea = TargetArea.CLOSED_LEFT,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.24f,
            germTargetYRatio = 0.70f,
            arrowXRatio = 0.14f,
            arrowYRatio = 0.80f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 4,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_RIGHT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.78f,
            germTargetYRatio = 0.71f,
            arrowXRatio = 0.84f,
            arrowYRatio = 0.70f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 5,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_CENTER_INNER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.80f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.90f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 6,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_LOWER_LEFT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.22f,
            germTargetYRatio = 0.71f,
            arrowXRatio = 0.16f,
            arrowYRatio = 0.70f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 7,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.78f,
            germTargetYRatio = 0.31f,
            arrowXRatio = 0.84f,
            arrowYRatio = 0.26f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 8,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_CENTER_INNER,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.50f,
            germTargetYRatio = 0.30f,
            arrowXRatio = 0.50f,
            arrowYRatio = 0.24f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
        GuideStep(
            id = 9,
            toothState = ToothState.OPEN,
            targetArea = TargetArea.OPEN_UPPER_LEFT_MOLAR,
            germRepeatCount = DEFAULT_GERM_REPEAT_COUNT,
            germTargetXRatio = 0.22f,
            germTargetYRatio = 0.31f,
            arrowXRatio = 0.16f,
            arrowYRatio = 0.26f,
            arrowRotation = 180f,
            throwDurationMs = DEFAULT_THROW_DURATION_MS,
        ),
    )

    fun createInitialStatusMap(): MutableMap<TargetArea, TargetAreaStatus> {
        return TargetArea.entries.associateWith { area ->
            TargetAreaStatus(targetArea = area)
        }.toMutableMap()
    }

    fun defaultCharacterFallback(): Int = R.drawable.guide_character_fallback
}
