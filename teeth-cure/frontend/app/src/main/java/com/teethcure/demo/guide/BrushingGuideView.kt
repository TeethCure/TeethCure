package com.teethcure.demo.guide

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.view.doOnLayout
import coil.load
import com.teethcure.demo.R
import kotlin.math.roundToInt

class BrushingGuideView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    companion object {
        // Character size tuning points.
        private const val CLOSED_CHARACTER_SIZE_RATIO = 0.50f
        private const val OPEN_CHARACTER_SIZE_RATIO = 0.45f

        // Tooth artwork vertical offsets inside the guide view.
        private const val CLOSED_TOOTH_TRANSLATION_DP = 80f
        private const val OPEN_TOOTH_TRANSLATION_DP = 10f

        // Arrow visibility tuning points.
        private const val ARROW_SIZE_RATIO = 0.18f
        private const val ARROW_PULSE_MIN_SCALE = 0.92f
        private const val ARROW_PULSE_MAX_SCALE = 1.12f
        private const val ARROW_PULSE_DURATION_MS = 650L
    }

    private val toothImageView: ImageView
    private val toothOverlayContainer: FrameLayout
    private val characterImageView: ImageView
    private val persistentGermLayer: FrameLayout
    private val foamLayer: FrameLayout
    private val temporaryGermView: ImageView
    private val arrowImageView: ImageView
    private val persistentGermViews = mutableMapOf<TargetArea, ImageView>()
    private val foamViews = mutableMapOf<TargetArea, View>()
    private var sessionKey: String? = null
    private var cleaningMissionReported = false
    private var arrowPulseAnimator: ObjectAnimator? = null
    private var guideSteps: List<GuideStep> = BrushingGuideDefaults.sampleSteps

    var currentStepIndex: Int = -1
        private set

    var currentTargetArea: TargetArea? = null
        private set

    var currentToothState: ToothState = ToothState.CLOSED
        private set

    var isGuidePresentationFinished: Boolean = false
        private set

    var targetAreaStatusMap: Map<TargetArea, TargetAreaStatus> = BrushingGuideDefaults.createInitialStatusMap()
        private set

    var onGuidePresentationFinished: (() -> Unit)? = null
    var onCleaningMissionFinished: ((Boolean) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_brushing_guide, this, true)
        toothImageView = findViewById(R.id.toothImageView)
        toothOverlayContainer = findViewById(R.id.toothOverlayContainer)
        characterImageView = findViewById(R.id.characterImageView)
        persistentGermLayer = findViewById(R.id.persistentGermLayer)
        foamLayer = findViewById(R.id.foamLayer)
        temporaryGermView = findViewById(R.id.temporaryGermView)
        arrowImageView = findViewById(R.id.arrowImageView)

        toothImageView.setImageResource(R.drawable.teeth_closed)
        updateToothArtworkPosition(ToothState.CLOSED)
        initialiseOverlayViews()
        updateCharacterPosition(ToothState.CLOSED)
        updateOverlayVisibilityForToothState(ToothState.CLOSED)
    }

    fun bindCharacter(character: CharacterUiModel) {
        characterImageView.load(character.remoteImageUrl) {
            crossfade(true)
            fallback(character.fallbackDrawableResId)
            error(character.fallbackDrawableResId)
            placeholder(character.fallbackDrawableResId)
        }
    }

    fun setGuideSteps(steps: List<GuideStep>) {
        guideSteps = steps
    }

    fun startGuide(newSessionKey: String) {
        if (sessionKey == newSessionKey) return
        sessionKey = newSessionKey
        resetGuide()
        doOnLayout { runNextStep() }
    }

    fun resetGuide() {
        currentStepIndex = -1
        currentTargetArea = null
        currentToothState = ToothState.CLOSED
        isGuidePresentationFinished = false
        cleaningMissionReported = false
        targetAreaStatusMap = BrushingGuideDefaults.createInitialStatusMap()
        temporaryGermView.animate().cancel()
        arrowImageView.animate().cancel()
        arrowPulseAnimator?.cancel()
        arrowImageView.visibility = View.GONE
        arrowImageView.alpha = 0f
        arrowImageView.scaleX = 1f
        arrowImageView.scaleY = 1f
        temporaryGermView.visibility = View.GONE
        temporaryGermView.alpha = 0f
        toothImageView.setImageResource(R.drawable.teeth_closed)
        updateToothArtworkPosition(ToothState.CLOSED)
        initialiseOverlayViews()
        updateCharacterPosition(ToothState.CLOSED)
        updateOverlayVisibilityForToothState(ToothState.CLOSED)
    }

    fun runNextStep() {
        val nextIndex = currentStepIndex + 1
        if (nextIndex >= guideSteps.size) {
            currentStepIndex = guideSteps.lastIndex
            currentTargetArea = null
            isGuidePresentationFinished = true
            onGuidePresentationFinished?.invoke()
            checkCleaningMissionCompletion()
            return
        }
        currentStepIndex = nextIndex
        runStep(guideSteps[nextIndex])
    }

    fun runStep(step: GuideStep) {
        currentTargetArea = step.targetArea
        updateToothState(step.toothState)
        showArrow(step)
        runRepeatedGermThrows(step) {
            hideArrow {
                runNextStep()
            }
        }
    }

    fun showArrow(step: GuideStep) {
        arrowPulseAnimator?.cancel()
        arrowImageView.animate().cancel()
        arrowImageView.visibility = View.VISIBLE
        arrowImageView.alpha = 1f
        arrowImageView.scaleX = 1f
        arrowImageView.scaleY = 1f
        arrowImageView.rotation = step.arrowRotation
        placeViewByRatio(arrowImageView, step.arrowXRatio, step.arrowYRatio, ARROW_SIZE_RATIO)
        arrowImageView.bringToFront()
        temporaryGermView.bringToFront()
        startArrowPulse()
    }

    fun hideArrow(onHidden: (() -> Unit)? = null) {
        arrowPulseAnimator?.cancel()
        arrowImageView.animate()
            .cancel()
        arrowImageView.animate()
            .alpha(0f)
            .setDuration(120L)
            .withEndAction {
                arrowImageView.visibility = View.GONE
                arrowImageView.scaleX = 1f
                arrowImageView.scaleY = 1f
                onHidden?.invoke()
            }
            .start()
    }

    fun showPersistentGerm(targetArea: TargetArea, step: GuideStep? = null) {
        val status = targetAreaStatusMap.getValue(targetArea)
        targetAreaStatusMap = targetAreaStatusMap.toMutableMap().apply {
            put(
                targetArea,
                status.copy(
                    isPersistentGermVisible = true,
                    hasBeenIntroducedByGuide = true,
                ),
            )
        }
        step?.let { updateAreaOverlayPosition(targetArea, it) }
        persistentGermViews[targetArea]?.visibility = View.VISIBLE
        updateFoamOverlay(targetArea, status.foamProgress)
        updateOverlayVisibilityForToothState(currentToothState)
    }

    fun updateFoamOverlay(targetArea: TargetArea, progress: Float) {
        val clamped = progress.coerceIn(0f, BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD)
        val foamView = foamViews[targetArea] ?: return
        val germView = persistentGermViews[targetArea] ?: return
        foamView.visibility = if (clamped > 0f) View.VISIBLE else View.INVISIBLE
        foamView.alpha = 0.18f + (0.72f * clamped)
        foamView.scaleX = 0.65f + (0.55f * clamped)
        foamView.scaleY = 0.65f + (0.55f * clamped)
        germView.alpha = (1f - clamped).coerceAtLeast(0.18f)
        if (clamped >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD) {
            germView.visibility = View.INVISIBLE
        }
        updateOverlayVisibilityForToothState(currentToothState)
    }

    fun runRepeatedGermThrows(step: GuideStep, onComplete: () -> Unit) {
        runThrowAt(step = step, index = 0, onFirstThrowComplete = {
            showPersistentGerm(step.targetArea, step)
        }, onComplete = onComplete)
    }

    fun runSingleGermThrow(step: GuideStep, onComplete: () -> Unit) {
        val startCenterX = characterImageView.x + (characterImageView.width / 2f)
        val startCenterY = characterImageView.y + (characterImageView.height * 0.72f)
        val endCenterX = ratioToX(step.germTargetXRatio)
        val endCenterY = ratioToY(step.germTargetYRatio)

        temporaryGermView.visibility = View.VISIBLE
        temporaryGermView.alpha = 1f
        temporaryGermView.animate().cancel()
        placeViewByPx(temporaryGermView, startCenterX, startCenterY, 0.08f)
        temporaryGermView.scaleX = 0.8f
        temporaryGermView.scaleY = 0.8f
        val halfWidth = temporaryGermView.layoutParams.width / 2f
        val halfHeight = temporaryGermView.layoutParams.height / 2f
        val targetX = endCenterX - halfWidth
        val targetY = endCenterY - halfHeight
        temporaryGermView.animate()
            .x(targetX)
            .y(targetY)
            .scaleX(1f)
            .scaleY(1f)
            .alpha(0.15f)
            .setDuration(step.throwDurationMs)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    temporaryGermView.visibility = View.GONE
                    temporaryGermView.alpha = 0f
                    onComplete()
                }
            })
            .start()
    }

    fun onBrushDetected(detectedArea: TargetArea, isValidMotion: Boolean) {
        if (!isValidMotion) return
        increaseFoamProgress(detectedArea, BrushingGuideDefaults.DEFAULT_FOAM_INCREMENT)
    }

    fun increaseFoamProgress(targetArea: TargetArea, amount: Float) {
        val current = targetAreaStatusMap.getValue(targetArea)
        val nextProgress = (current.foamProgress + amount).coerceIn(0f, BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD)
        val nextState = when {
            nextProgress >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD -> AreaCleanState.CLEANED
            nextProgress > 0f -> AreaCleanState.BRUSHING
            else -> AreaCleanState.DIRTY
        }
        targetAreaStatusMap = targetAreaStatusMap.toMutableMap().apply {
            put(
                targetArea,
                current.copy(
                    foamProgress = nextProgress,
                    cleanState = nextState,
                    isCompleted = nextProgress >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD,
                ),
            )
        }
        updateFoamOverlay(targetArea, nextProgress)
        updateAreaCompletion(targetArea)
    }

    fun updateAreaCompletion(targetArea: TargetArea) {
        val status = targetAreaStatusMap.getValue(targetArea)
        if (status.foamProgress >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD && !status.isCompleted) {
            targetAreaStatusMap = targetAreaStatusMap.toMutableMap().apply {
                put(
                    targetArea,
                    status.copy(
                        cleanState = AreaCleanState.CLEANED,
                        isCompleted = true,
                    ),
                )
            }
        }
        checkCleaningMissionCompletion()
    }

    fun updateToothState(toothState: ToothState) {
        if (currentToothState == toothState) return
        currentToothState = toothState
        toothImageView.setImageResource(
            when (toothState) {
                ToothState.CLOSED -> R.drawable.teeth_closed
                ToothState.OPEN -> R.drawable.teeth_open
            },
        )
        updateToothArtworkPosition(toothState)
        updateCharacterPosition(toothState)
        updateOverlayVisibilityForToothState(toothState)
    }

    fun updateCharacterPosition(toothState: ToothState) {
        val anchor = characterAnchorFor(toothState)
        val sizeRatio = when (toothState) {
            ToothState.CLOSED -> CLOSED_CHARACTER_SIZE_RATIO
            ToothState.OPEN -> OPEN_CHARACTER_SIZE_RATIO
        }
        placeViewByRatio(characterImageView, anchor.first, anchor.second, sizeRatio)
    }

    fun checkCleaningMissionCompletion() {
        val success = targetAreaStatusMap.values.all { it.isCompleted }
        if (success && !cleaningMissionReported) {
            cleaningMissionReported = true
            onCleaningMissionFinished?.invoke(true)
        }
    }

    fun getSuggestedTargetAreaForZone(zone: LegacyBrushZone): TargetArea? {
        val candidates = when (zone) {
            LegacyBrushZone.LEFT -> listOf(
                TargetArea.CLOSED_LEFT,
                TargetArea.OPEN_LOWER_LEFT_MOLAR,
                TargetArea.OPEN_UPPER_LEFT_MOLAR,
            )
            LegacyBrushZone.CENTER -> listOf(
                TargetArea.CLOSED_CENTER,
                TargetArea.OPEN_LOWER_CENTER_INNER,
                TargetArea.OPEN_UPPER_CENTER_INNER,
            )
            LegacyBrushZone.RIGHT -> listOf(
                TargetArea.CLOSED_RIGHT,
                TargetArea.OPEN_LOWER_RIGHT_MOLAR,
                TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            )
        }

        return candidates
            .filter { area ->
                val status = targetAreaStatusMap.getValue(area)
                status.hasBeenIntroducedByGuide && !status.isCompleted
            }
            .minByOrNull { area ->
                val stepIndex = guideSteps.indexOfFirst { it.targetArea == area }
                if (stepIndex == -1) Int.MAX_VALUE else stepIndex
            }
            ?: candidates.firstOrNull()
    }

    private fun runThrowAt(
        step: GuideStep,
        index: Int,
        onFirstThrowComplete: () -> Unit,
        onComplete: () -> Unit,
    ) {
        if (index >= step.germRepeatCount) {
            onComplete()
            return
        }
        runSingleGermThrow(step) {
            if (index == 0) {
                onFirstThrowComplete()
            }
            postDelayed(
                { runThrowAt(step, index + 1, onFirstThrowComplete, onComplete) },
                70L,
            )
        }
    }

    private fun initialiseOverlayViews() {
        persistentGermLayer.removeAllViews()
        foamLayer.removeAllViews()
        persistentGermViews.clear()
        foamViews.clear()

        BrushingGuideDefaults.areaVisualSpecs.forEach { (area, spec) ->
            val germView = ImageView(context).apply {
                setImageResource(R.drawable.germ)
                visibility = View.INVISIBLE
                alpha = 1f
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            persistentGermLayer.addView(germView)
            persistentGermViews[area] = germView
            placeViewByRatio(germView, spec.xRatio, spec.yRatio, spec.sizeRatio)

            val foamView = View(context).apply {
                visibility = View.INVISIBLE
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.argb(185, 255, 255, 255))
                    setStroke(dpToPx(1), Color.argb(120, 214, 244, 255))
                }
                alpha = 0f
            }
            foamLayer.addView(foamView)
            foamViews[area] = foamView
            placeViewByRatio(foamView, spec.xRatio, spec.yRatio, spec.sizeRatio * 1.2f)
        }
    }

    private fun characterAnchorFor(toothState: ToothState): Pair<Float, Float> {
        return when (toothState) {
            ToothState.CLOSED -> 0.5f to 0.28f
            ToothState.OPEN -> 0.5f to 0.58f
        }
    }

    private fun updateToothArtworkPosition(toothState: ToothState) {
        toothImageView.translationY = when (toothState) {
            ToothState.CLOSED -> dpToPxFloat(CLOSED_TOOTH_TRANSLATION_DP)
            ToothState.OPEN -> dpToPxFloat(OPEN_TOOTH_TRANSLATION_DP)
        }
    }

    private fun updateOverlayVisibilityForToothState(toothState: ToothState) {
        TargetArea.entries.forEach { area ->
            val status = targetAreaStatusMap.getValue(area)
            val isMatchingState = area.toToothState() == toothState
            persistentGermViews[area]?.apply {
                visibility = when {
                    !isMatchingState -> View.INVISIBLE
                    status.isPersistentGermVisible && !status.isCompleted -> View.VISIBLE
                    else -> View.INVISIBLE
                }
            }
            foamViews[area]?.apply {
                visibility = when {
                    !isMatchingState -> View.INVISIBLE
                    status.foamProgress > 0f -> View.VISIBLE
                    else -> View.INVISIBLE
                }
            }
        }
    }

    private fun updateAreaOverlayPosition(targetArea: TargetArea, step: GuideStep) {
        val startCenterX = characterImageView.x + (characterImageView.width / 2f)
        val startCenterY = characterImageView.y + (characterImageView.height * 0.72f)
        val targetCenterX = ratioToX(step.germTargetXRatio)
        val targetCenterY = ratioToY(step.germTargetYRatio)

        val pushedTarget = pushPointAwayFromStart(
            startX = startCenterX,
            startY = startCenterY,
            targetX = targetCenterX,
            targetY = targetCenterY,
            extraDistancePx = toothOverlayContainer.width * 0.08f,
        )

        val spec = BrushingGuideDefaults.areaVisualSpecs[targetArea] ?: return
        placeViewByCenter(
            view = persistentGermViews[targetArea] ?: return,
            centerX = pushedTarget.first,
            centerY = pushedTarget.second,
            sizeRatio = spec.sizeRatio,
        )
        placeViewByCenter(
            view = foamViews[targetArea] ?: return,
            centerX = pushedTarget.first,
            centerY = pushedTarget.second,
            sizeRatio = spec.sizeRatio * 1.2f,
        )
    }

    private fun pushPointAwayFromStart(
        startX: Float,
        startY: Float,
        targetX: Float,
        targetY: Float,
        extraDistancePx: Float,
    ): Pair<Float, Float> {
        val dx = targetX - startX
        val dy = targetY - startY
        val distance = kotlin.math.sqrt((dx * dx) + (dy * dy))
        if (distance <= 0f) return targetX to targetY

        val pushedX = targetX + (dx / distance) * extraDistancePx
        val pushedY = targetY + (dy / distance) * extraDistancePx
        val clampedX = pushedX.coerceIn(0f, toothOverlayContainer.width.toFloat())
        val clampedY = pushedY.coerceIn(0f, toothOverlayContainer.height.toFloat())
        return clampedX to clampedY
    }

    private fun startArrowPulse() {
        arrowImageView.scaleX = ARROW_PULSE_MIN_SCALE
        arrowImageView.scaleY = ARROW_PULSE_MIN_SCALE
        arrowPulseAnimator = ObjectAnimator.ofPropertyValuesHolder(
            arrowImageView,
            PropertyValuesHolder.ofFloat(View.SCALE_X, ARROW_PULSE_MIN_SCALE, ARROW_PULSE_MAX_SCALE),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, ARROW_PULSE_MIN_SCALE, ARROW_PULSE_MAX_SCALE),
        ).apply {
            duration = ARROW_PULSE_DURATION_MS
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun placeViewByRatio(view: View, xRatio: Float, yRatio: Float, sizeRatio: Float) {
        if (toothOverlayContainer.width == 0 || toothOverlayContainer.height == 0) {
            toothOverlayContainer.doOnLayout {
                placeViewByRatio(view, xRatio, yRatio, sizeRatio)
            }
            return
        }
        val size = (toothOverlayContainer.width * sizeRatio).roundToInt().coerceAtLeast(dpToPx(18))
        val params = LayoutParams(size, size)
        view.layoutParams = params
        view.x = ratioToX(xRatio) - (size / 2f)
        view.y = ratioToY(yRatio) - (size / 2f)
    }

    private fun placeViewByPx(view: View, centerX: Float, centerY: Float, sizeRatio: Float) {
        val size = (toothOverlayContainer.width * sizeRatio).roundToInt().coerceAtLeast(dpToPx(18))
        val params = LayoutParams(size, size)
        view.layoutParams = params
        view.x = centerX - (size / 2f)
        view.y = centerY - (size / 2f)
    }

    private fun placeViewByCenter(view: View, centerX: Float, centerY: Float, sizeRatio: Float) {
        placeViewByPx(view, centerX, centerY, sizeRatio)
    }

    private fun ratioToX(xRatio: Float): Float = toothOverlayContainer.width * xRatio

    private fun ratioToY(yRatio: Float): Float = toothOverlayContainer.height * yRatio

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).roundToInt()

    private fun dpToPxFloat(dp: Float): Float = dp * resources.displayMetrics.density
}

private fun TargetArea.toToothState(): ToothState {
    return when (this) {
        TargetArea.CLOSED_RIGHT,
        TargetArea.CLOSED_CENTER,
        TargetArea.CLOSED_LEFT,
        -> ToothState.CLOSED

        TargetArea.OPEN_LOWER_RIGHT_MOLAR,
        TargetArea.OPEN_LOWER_CENTER_INNER,
        TargetArea.OPEN_LOWER_LEFT_MOLAR,
        TargetArea.OPEN_UPPER_RIGHT_MOLAR,
        TargetArea.OPEN_UPPER_CENTER_INNER,
        TargetArea.OPEN_UPPER_LEFT_MOLAR,
        -> ToothState.OPEN
    }
}

enum class LegacyBrushZone {
    LEFT,
    CENTER,
    RIGHT,
}
