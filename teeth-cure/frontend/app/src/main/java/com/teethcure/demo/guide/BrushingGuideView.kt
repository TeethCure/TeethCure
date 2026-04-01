package com.teethcure.demo.guide

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.doOnLayout
import coil.load
import com.teethcure.demo.R
import java.io.IOException
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

class BrushingGuideView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "BrushingGuideView"
        private const val ARROW_DEBUG_TAG = "BrushingGuideArrow"
        private const val GERM_BASE_ALPHA = 0.6f
        private const val GERM_MIN_ALPHA = 0.18f
        private const val ARROW_SIZE_RATIO = 0.14f
        private const val ARROW_PULSE_MIN_SCALE = 0.92f
        private const val ARROW_PULSE_MAX_SCALE = 1.12f
        private const val ARROW_PULSE_DURATION_MS = 650L
        private const val LOWER_INNER_ARROW_WIDTH_RATIO = 0.15f
        private const val LOWER_INNER_ARROW_HEIGHT_RATIO = 0.12f
        private const val LOWER_INNER_ARROW_X_RATIO = 0.50f
        private const val LOWER_INNER_ARROW_DRAW_DURATION_MS = 720L
        private const val CLOSED_ARROW_POSITION_DURATION_MS = 2000L
        private const val CLOSED_ARROW_TRANSITION_GAP_MS = 180L
        private const val CLOSED_ARROW_BLINK_DURATION_MS = 320L

        private const val GERM_LAUNCH_RADIUS_RATIO = 0.20f
        private const val CLOSED_GERM_MIN_Y_RATIO = 0.85f
        private const val CLOSED_GERM_MAX_Y_RATIO = 0.95f
        private const val CLOSED_SCREEN_LEFT_MIN_X_RATIO = 0.08f
        private const val CLOSED_SCREEN_LEFT_MAX_X_RATIO = 0.46f
        private const val CLOSED_CENTER_MIN_X_RATIO = 0.34f
        private const val CLOSED_CENTER_MAX_X_RATIO = 0.66f
        private const val CLOSED_SCREEN_RIGHT_MIN_X_RATIO = 0.54f
        private const val CLOSED_SCREEN_RIGHT_MAX_X_RATIO = 0.92f
        private const val CLOSED_GERM_MIN_DISTANCE_RATIO = 0.03f
        private const val CLOSED_GERM_MAX_GENERATION_ATTEMPTS = 200
        private const val OPEN_GERM_MIN_DISTANCE_RATIO = 0.035f
    }

    private val germDrawableResIds = listOf(
        R.drawable.germ1,
        R.drawable.germ2,
    )

    private val upperToothImageView: ImageView
    private val closedToothImageView: ImageView
    private val tongueImageView: ImageView
    private val lowerToothImageView: ImageView
    private val lowerInnerArrowView: LowerInnerArrowView
    private val openToothContainer: FrameLayout
    private val closedToothContainer: FrameLayout
    private val toothBackOverlayContainer: FrameLayout
    private val toothOverlayContainer: FrameLayout
    private val characterContainer: FrameLayout
    private val characterImageView: ImageView
    private val characterFoamImageView: ImageView
    private val backPersistentGermLayer: FrameLayout
    private val backFoamLayer: FrameLayout
    private val midPersistentGermLayer: FrameLayout
    private val midFoamLayer: FrameLayout
    private val persistentGermLayer: FrameLayout
    private val foamLayer: FrameLayout
    private val temporaryGermView: ImageView
    private val arrowImageView: ImageView
    private val persistentGermViews = mutableMapOf<TargetArea, List<ImageView>>()
    private val foamViews = mutableMapOf<TargetArea, List<ImageView>>()
    private val latestStrokeSideByArea = mutableMapOf<TargetArea, BrushStrokeSide>()
    private val introducedLandingCounts = mutableMapOf<TargetArea, Int>()
    private val visibleLandingCounts = mutableMapOf<TargetArea, Int>()
    private val closedLandingCenters = mutableMapOf<TargetArea, List<Pair<Float, Float>>>()
    private val openLandingCenters = mutableMapOf<TargetArea, List<Pair<Float, Float>>>()
    private var characterFoamForeground: Drawable? = null
    private var sessionKey: String? = null
    private var cleaningMissionReported = false
    private var arrowPulseAnimator: ObjectAnimator? = null
    private var lowerInnerArrowAnimator: ValueAnimator? = null
    private var closedArrowFrameRunnable: Runnable? = null
    private var closedArrowBlinkAnimator: ObjectAnimator? = null
    private var isClosedArrowSequenceRunning = false
    private var pendingClosedArrowHideAction: (() -> Unit)? = null
    private var lastClosedArrowHintArea: TargetArea? = null
    private var closedArrowStage: ClosedArrowStage? = null
    private var lastOpenSideStrokeArea: TargetArea? = null
    private var lastClosedSideStrokeArea: TargetArea? = null
    private var boundCharacter: CharacterUiModel? = null
    private var guideSteps: List<GuideStep> = BrushingGuideDefaults.sampleSteps

    var currentStepIndex: Int = -1
        private set

    var currentTargetArea: TargetArea? = null
        private set

    var currentToothState: ToothState = ToothState.OPEN
        private set

    var isGuidePresentationFinished: Boolean = false
        private set

    var targetAreaStatusMap: Map<TargetArea, TargetAreaStatus> = BrushingGuideDefaults.createInitialStatusMap()
        private set

    var onGuidePresentationFinished: (() -> Unit)? = null
    var onCleaningMissionFinished: ((Boolean) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_brushing_guide, this, true)
        upperToothImageView = findViewById(R.id.upperToothImageView)
        closedToothImageView = findViewById(R.id.closedToothImageView)
        tongueImageView = findViewById(R.id.tongueImageView)
        lowerToothImageView = findViewById(R.id.lowerToothImageView)
        lowerInnerArrowView = findViewById(R.id.lowerInnerArrowView)
        openToothContainer = findViewById(R.id.openToothContainer)
        closedToothContainer = findViewById(R.id.closedToothContainer)
        toothBackOverlayContainer = findViewById(R.id.toothBackOverlayContainer)
        toothOverlayContainer = findViewById(R.id.toothOverlayContainer)
        characterContainer = findViewById(R.id.characterContainer)
        characterImageView = findViewById(R.id.characterImageView)
        characterFoamImageView = findViewById(R.id.characterFoamImageView)
        backPersistentGermLayer = findViewById(R.id.backPersistentGermLayer)
        backFoamLayer = findViewById(R.id.backFoamLayer)
        midPersistentGermLayer = findViewById(R.id.midPersistentGermLayer)
        midFoamLayer = findViewById(R.id.midFoamLayer)
        persistentGermLayer = findViewById(R.id.persistentGermLayer)
        foamLayer = findViewById(R.id.foamLayer)
        temporaryGermView = findViewById(R.id.temporaryGermView)
        arrowImageView = findViewById(R.id.arrowImageView)
        lowerInnerArrowView.elevation = dpToPxFloat(31f)
        lowerInnerArrowView.translationZ = dpToPxFloat(31f)
        arrowImageView.elevation = dpToPxFloat(32f)
        arrowImageView.translationZ = dpToPxFloat(32f)
        temporaryGermView.elevation = dpToPxFloat(24f)
        temporaryGermView.translationZ = dpToPxFloat(24f)
        characterFoamImageView.elevation = dpToPxFloat(18f)
        characterFoamImageView.translationZ = dpToPxFloat(18f)
        characterFoamForeground = AppCompatResources.getDrawable(context, R.drawable.foam)?.mutate()
        characterContainer.foregroundGravity = Gravity.FILL
        characterContainer.foreground = null

        initialiseOverlayViews()
        updateSceneForToothState(ToothState.OPEN)
        updateCharacterPosition(ToothState.OPEN)
        updateOverlayVisibilityForToothState(ToothState.OPEN)
    }

    fun bindCharacter(character: CharacterUiModel) {
        boundCharacter = character
        characterImageView.clearColorFilter()
        characterImageView.load(resolveCharacterImageModel(character)) {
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
        currentToothState = ToothState.OPEN
        isGuidePresentationFinished = false
        cleaningMissionReported = false
        introducedLandingCounts.clear()
        visibleLandingCounts.clear()
        latestStrokeSideByArea.clear()
        targetAreaStatusMap = BrushingGuideDefaults.createInitialStatusMap()
        temporaryGermView.animate().cancel()
        arrowImageView.animate().cancel()
        arrowPulseAnimator?.cancel()
        lowerInnerArrowAnimator?.cancel()
        stopClosedArrowBlink()
        stopClosedArrowPulse()
        arrowImageView.visibility = View.GONE
        arrowImageView.alpha = 0f
        arrowImageView.scaleX = 1f
        arrowImageView.scaleY = 1f
        lowerInnerArrowView.visibility = View.GONE
        lowerInnerArrowView.alpha = 0f
        lowerInnerArrowView.drawProgress = 0f
        characterFoamImageView.visibility = View.GONE
        characterFoamImageView.alpha = 0f
        lastOpenSideStrokeArea = null
        lastClosedSideStrokeArea = null
        lastClosedArrowHintArea = null
        closedArrowStage = null
        temporaryGermView.visibility = View.GONE
        temporaryGermView.alpha = 0f
        initialiseOverlayViews()
        updateSceneForToothState(ToothState.OPEN)
        updateCharacterPosition(ToothState.OPEN)
        updateOverlayVisibilityForToothState(ToothState.OPEN)
    }

    fun runNextStep() {
        val nextIndex = currentStepIndex + 1
        Log.d(
            TAG,
            "runNextStep currentStepIndex=$currentStepIndex nextIndex=$nextIndex currentState=$currentToothState",
        )
        if (nextIndex >= guideSteps.size) {
            currentStepIndex = guideSteps.lastIndex
            currentTargetArea = null
            isGuidePresentationFinished = true
            Log.d(TAG, "runNextStep finished guide at index=$currentStepIndex")
            onGuidePresentationFinished?.invoke()
            checkCleaningMissionCompletion()
            return
        }
        val nextStep = guideSteps[nextIndex]
        if (shouldWaitForToothStateCompletion(nextStep)) {
            currentTargetArea = null
            Log.d(
                TAG,
                "runNextStep waiting currentState=$currentToothState nextState=${nextStep.toothState} " +
                    "introducedCompleted=${areIntroducedAreasCompletedForState(currentToothState)} " +
                    "introducedCleared=${areIntroducedAreasClearedForState(currentToothState)}",
            )
            return
        }
        currentStepIndex = nextIndex
        Log.d(
            TAG,
            "runNextStep advancing to step=${nextStep.id} target=${nextStep.targetArea} toothState=${nextStep.toothState}",
        )
        runStep(nextStep)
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
        lowerInnerArrowAnimator?.cancel()
        stopClosedArrowBlink()
        stopClosedArrowPulse()
        val useLowerInnerArrow = shouldUseLowerInnerArrow(step)
        Log.d(
            ARROW_DEBUG_TAG,
            "showArrow target=${step.targetArea} state=${step.toothState} useLowerInnerArrow=$useLowerInnerArrow",
        )
        if (useLowerInnerArrow) {
            arrowImageView.visibility = View.GONE
            arrowImageView.alpha = 0f
            showLowerInnerArrow()
            return
        }
        arrowImageView.visibility = View.VISIBLE
        arrowImageView.alpha = 1f
        arrowImageView.scaleX = 1f
        arrowImageView.scaleY = 1f
        bringArrowToFront()
        logArrowState("showArrow-before", step)
        if (step.toothState == ToothState.CLOSED) {
            maybeShowClosedArrowHint()
            return
        } else {
            arrowImageView.setImageResource(R.drawable.arrow)
            arrowImageView.rotation = step.arrowRotation
            placeViewByRatio(arrowImageView, step.arrowXRatio, step.arrowYRatio, ARROW_SIZE_RATIO)
            startArrowPulse()
        }
        arrowImageView.post {
            bringArrowToFront()
            logArrowState("showArrow-after", step)
        }
    }

    fun hideArrow(onHidden: (() -> Unit)? = null) {
        if (currentToothState == ToothState.CLOSED) {
            Log.d(
                ARROW_DEBUG_TAG,
                "hideArrow skipped for CLOSED state stage=$closedArrowStage lastHint=$lastClosedArrowHintArea currentTarget=$currentTargetArea",
            )
            onHidden?.invoke()
            return
        }
        if (lowerInnerArrowView.visibility == View.VISIBLE) {
            hideLowerInnerArrow(onHidden)
            return
        }
        arrowPulseAnimator?.cancel()
        arrowImageView.animate().cancel()
        stopClosedArrowBlink()
        stopClosedArrowPulse()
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

    fun showPersistentGerm(
        targetArea: TargetArea,
        step: GuideStep? = null,
        visibleLandingCount: Int? = null,
    ) {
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
        val maxVisible = visibleLandingCount ?: Int.MAX_VALUE
        introducedLandingCounts[targetArea] = maxVisible
        visibleLandingCounts[targetArea] = maxVisible
        persistentGermViews[targetArea]?.forEachIndexed { index, view ->
            view.visibility = if (index < maxVisible) View.VISIBLE else View.INVISIBLE
        }
        bringArrowToFront()
        updateFoamOverlay(targetArea, status.foamProgress)
        updateOverlayVisibilityForToothState(currentToothState)
    }

    fun updateFoamOverlay(targetArea: TargetArea, progress: Float) {
        val clamped = progress.coerceIn(0f, BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD)
        val germViews = persistentGermViews[targetArea].orEmpty()
        val foamAreaViews = foamViews[targetArea].orEmpty()
        val introducedCount = introducedLandingCounts[targetArea] ?: germViews.size
        val effectiveVisibleCount = effectiveVisibleGermCount(introducedCount, clamped)
        val shouldShowFoam = targetArea.toToothState() != ToothState.CLOSED
        visibleLandingCounts[targetArea] = effectiveVisibleCount
        Log.d(
            TAG,
            "updateFoamOverlay area=$targetArea progress=$clamped introduced=$introducedCount " +
                "effectiveVisible=$effectiveVisibleCount totalViews=${germViews.size}",
        )
        val orderedGermViews = orderedGermViewsForVisibility(targetArea, germViews)
        val orderedFoamViews = orderedFoamViewsForVisibility(targetArea, foamAreaViews)
        logOrderedGermViews("updateFoamOverlay", targetArea, orderedGermViews, effectiveVisibleCount)
        orderedGermViews.forEachIndexed { index, germView ->
            germView.alpha = if (shouldShowFoam) {
                (GERM_BASE_ALPHA - ((GERM_BASE_ALPHA - GERM_MIN_ALPHA) * clamped))
                    .coerceAtLeast(GERM_MIN_ALPHA)
            } else {
                GERM_BASE_ALPHA
            }
            if (clamped >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD || index >= effectiveVisibleCount) {
                germView.visibility = View.INVISIBLE
            }
        }
        orderedFoamViews.forEachIndexed { index, foamView ->
            val shouldShowFoamForIndex = shouldShowFoam &&
                index < introducedCount &&
                index >= effectiveVisibleCount &&
                clamped > 0f
            foamView.visibility = if (shouldShowFoamForIndex) View.VISIBLE else View.INVISIBLE
            foamView.alpha = if (shouldShowFoamForIndex) 1f else 0f
        }
        updateOverlayVisibilityForToothState(currentToothState)
    }

    fun runRepeatedGermThrows(step: GuideStep, onComplete: () -> Unit) {
        if (step.toothState == ToothState.CLOSED) {
            showAllClosedPersistentGerms()
            temporaryGermView.animate().cancel()
            temporaryGermView.visibility = View.GONE
            temporaryGermView.alpha = 0f
            postDelayed(onComplete, maxOf(step.throwDurationMs, 450L))
            return
        }
        introduceOpenPersistentGermsFor(step, onComplete)
    }

    private fun showAllClosedPersistentGerms() {
        val closedAreas = listOf(
            TargetArea.CLOSED_LEFT,
            TargetArea.CLOSED_RIGHT,
        )
        val alreadyIntroduced = closedAreas.all { area ->
            targetAreaStatusMap.getValue(area).hasBeenIntroducedByGuide
        }
        if (alreadyIntroduced) return

        closedAreas.forEach { area ->
            val landingCount = landingCentersForArea(area).size
            val stepForArea = guideSteps.firstOrNull { it.targetArea == area }
            showPersistentGerm(
                targetArea = area,
                step = stepForArea,
                visibleLandingCount = landingCount,
            )
        }
    }

    private fun introduceOpenPersistentGermsFor(step: GuideStep, onComplete: () -> Unit) {
        temporaryGermView.animate().cancel()
        temporaryGermView.visibility = View.GONE
        temporaryGermView.alpha = 0f
        val openAreas = if (step.targetArea.isOpenCenterArea()) {
            openCenterAreas()
        } else {
            openSideAreas()
        }
        val pendingAreas = openAreas.filterNot { area ->
            targetAreaStatusMap.getValue(area).hasBeenIntroducedByGuide
        }
        if (pendingAreas.isEmpty()) {
            postDelayed(onComplete, maxOf(step.throwDurationMs, 450L))
            return
        }
        runOpenAreaThrowSequence(
            targetAreas = pendingAreas,
            index = 0,
            onComplete = onComplete,
        )
    }

    private fun runOpenAreaThrowSequence(
        targetAreas: List<TargetArea>,
        index: Int,
        onComplete: () -> Unit,
    ) {
        if (index >= targetAreas.size) {
            postDelayed(onComplete, 150L)
            return
        }
        val targetArea = targetAreas[index]
        val stepForArea = guideSteps.firstOrNull { it.targetArea == targetArea }
        if (stepForArea == null) {
            runOpenAreaThrowSequence(
                targetAreas = targetAreas,
                index = index + 1,
                onComplete = onComplete,
            )
            return
        }
        runThrowAt(stepForArea, index = 0) {
            postDelayed(
                {
                    runOpenAreaThrowSequence(
                        targetAreas = targetAreas,
                        index = index + 1,
                        onComplete = onComplete,
                    )
                },
                90L,
            )
        }
    }

    private fun openSideAreas(): List<TargetArea> = listOf(
            TargetArea.OPEN_LOWER_RIGHT_MOLAR,
            TargetArea.OPEN_LOWER_LEFT_MOLAR,
            TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            TargetArea.OPEN_UPPER_LEFT_MOLAR,
        )

    private fun openCenterAreas(): List<TargetArea> = listOf(
        TargetArea.OPEN_LOWER_CENTER_INNER,
        TargetArea.OPEN_UPPER_CENTER_INNER,
    )

    fun runSingleGermThrow(
        step: GuideStep,
        landingCenter: Pair<Float, Float>,
        launchIndex: Int,
        totalLaunchCount: Int,
        onComplete: () -> Unit,
    ) {
        val startCenter = germLaunchCenter(launchIndex, totalLaunchCount)
        val endCenterX = landingCenter.first
        val endCenterY = landingCenter.second

        temporaryGermView.setImageResource(randomGermDrawableResId())
        temporaryGermView.visibility = View.VISIBLE
        temporaryGermView.alpha = 1f
        temporaryGermView.animate().cancel()
        placeViewByPx(temporaryGermView, startCenter.first, startCenter.second, 0.14f)
        temporaryGermView.scaleX = 0.84f
        temporaryGermView.scaleY = 0.84f
        temporaryGermView.rotation = ((launchIndex * 37f) % 360f) - 180f
        val halfWidth = temporaryGermView.layoutParams.width / 2f
        val halfHeight = temporaryGermView.layoutParams.height / 2f
        val targetX = endCenterX - halfWidth
        val targetY = endCenterY - halfHeight
        temporaryGermView.animate()
            .x(targetX)
            .y(targetY)
            .scaleX(1f)
            .scaleY(1f)
            .alpha(0.18f)
            .setDuration(step.throwDurationMs)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    temporaryGermView.visibility = View.GONE
                    temporaryGermView.alpha = 0f
                    onComplete()
                }
            })
            .start()
        bringArrowToFront()
    }

    fun onBrushDetected(
        detectedArea: TargetArea,
        strokeSide: BrushStrokeSide,
        isValidMotion: Boolean,
    ) {
        if (!isValidMotion) return
        if (detectedArea.isOpenSideArea()) {
            lastOpenSideStrokeArea = detectedArea
        }
        if (detectedArea.isClosedSideArea()) {
            lastClosedSideStrokeArea = detectedArea
        }
        val resolvedTarget = resolveBrushTarget(detectedArea)
        val increment = redirectedBrushIncrement(detectedArea, resolvedTarget)
        Log.d(
            TAG,
            "onBrushDetected detected=$detectedArea strokeSide=$strokeSide resolved=$resolvedTarget increment=$increment",
        )
        latestStrokeSideByArea[resolvedTarget] = strokeSide
        increaseFoamProgress(resolvedTarget, increment)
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
        Log.d(
            TAG,
            "increaseFoamProgress area=$targetArea amount=$amount " +
                "progress=${current.foamProgress}->${nextProgress} " +
                "introduced=${introducedLandingCounts[targetArea]} visible=${visibleLandingCounts[targetArea]}",
        )
        updateFoamOverlay(targetArea, nextProgress)
        updateCharacterFoamOverlay()
        updateAreaCompletion(targetArea)
    }

    fun updateAreaCompletion(targetArea: TargetArea) {
        val status = targetAreaStatusMap.getValue(targetArea)
        val wasStage = closedArrowStage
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
        Log.d(
            TAG,
            "updateAreaCompletion area=$targetArea progress=${status.foamProgress} " +
                "visible=${visibleLandingCounts[targetArea] ?: -1} introduced=${introducedLandingCounts[targetArea] ?: -1} " +
                "stageBefore=$wasStage screenRightCleared=${isAreaClearedForRedirect(closedScreenRightArea())} " +
                "screenLeftCleared=${isAreaClearedForRedirect(closedScreenLeftArea())} " +
                "centerCleared=${isAreaClearedForRedirect(TargetArea.CLOSED_CENTER)}",
        )
        if (targetArea == closedScreenRightArea()) {
            if (isAreaClearedForRedirect(closedScreenRightArea()) && closedArrowStage == ClosedArrowStage.SCREEN_RIGHT) {
                closedArrowStage = ClosedArrowStage.SCREEN_LEFT
                lastClosedArrowHintArea = null
                Log.d(ARROW_DEBUG_TAG, "closedArrowStage advanced SCREEN_RIGHT -> SCREEN_LEFT")
            }
        } else if (targetArea == closedScreenLeftArea()) {
            if (isAreaClearedForRedirect(closedScreenLeftArea()) && closedArrowStage == ClosedArrowStage.SCREEN_LEFT) {
                closedArrowStage = ClosedArrowStage.DONE
                lastClosedArrowHintArea = null
                Log.d(ARROW_DEBUG_TAG, "closedArrowStage advanced SCREEN_LEFT -> DONE")
            }
        }
        Log.d(
            ARROW_DEBUG_TAG,
            "updateAreaCompletion end area=$targetArea stageAfter=$closedArrowStage lastHint=$lastClosedArrowHintArea",
        )
        maybeShowClosedArrowHint()
        checkCleaningMissionCompletion()
        maybeAdvanceToNextSequence()
    }

    fun updateToothState(toothState: ToothState) {
        if (currentToothState == toothState) return
        Log.d(
            TAG,
            "updateToothState from=$currentToothState to=$toothState stageBefore=$closedArrowStage lastHint=$lastClosedArrowHintArea",
        )
        currentToothState = toothState
        if (toothState == ToothState.CLOSED && closedArrowStage == null) {
            closedArrowStage = ClosedArrowStage.SCREEN_RIGHT
            Log.d(ARROW_DEBUG_TAG, "closedArrowStage initialized to SCREEN_RIGHT")
        }
        if (toothState != ToothState.CLOSED) {
            lastClosedArrowHintArea = null
            closedArrowStage = null
            stopClosedArrowBlink()
            stopClosedArrowPulse()
            arrowImageView.animate().cancel()
            arrowImageView.visibility = View.GONE
            arrowImageView.alpha = 0f
        }
        updateSceneForToothState(toothState)
        updateCharacterPosition(toothState)
        updateOverlayVisibilityForToothState(toothState)
        boundCharacter?.let(::bindCharacter)
    }

    private fun resolveCharacterImageModel(character: CharacterUiModel): Any? {
        return resolveBadCharacterAsset(character)
            ?: character.remoteImageUrl
    }

    private fun resolveBadCharacterAsset(character: CharacterUiModel): String? {
        if (currentToothState != ToothState.OPEN) return null
        // remoteImageUrl에서 영어 파일명 추출 (한글 이름 대신 에셋 파일명 기반으로 탐색)
        // ex) "file:///android_asset/characters/AquaTeeth.png" → "AquaTeeth"
        // ex) "https://.../images/AquaTeeth.png" → "AquaTeeth"
        val englishName = character.remoteImageUrl
            ?.substringAfterLast("/")
            ?.substringBeforeLast(".")
            ?.takeIf { it.isNotBlank() }
            ?: return null
        val assetPath = "Bad_characters/Bad_${englishName}.png"
        return if (assetExists(assetPath)) "file:///android_asset/$assetPath" else null
    }

    private fun assetExists(assetPath: String): Boolean {
        return try {
            context.assets.open(assetPath).close()
            true
        } catch (_: IOException) {
            false
        }
    }

    fun updateCharacterPosition(toothState: ToothState) {
        val sceneSpec = BrushingGuideDefaults.sceneSpecFor(toothState)
        characterContainer.visibility = if (sceneSpec.isCharacterVisible) View.VISIBLE else View.GONE
        characterFoamImageView.visibility = View.GONE
        characterFoamImageView.alpha = 0f
        characterContainer.foreground = null
        if (!sceneSpec.isCharacterVisible) return
        placeCharacterContainerByRatio(
            xRatio = sceneSpec.characterAnchorXRatio,
            yRatio = sceneSpec.characterAnchorYRatio,
            sizeRatio = sceneSpec.characterSizeRatio * 1.42f,
        )
        bringCharacterToFront()
        updateCharacterFoamOverlay()
    }

    fun checkCleaningMissionCompletion() {
        val activeAreas = guideSteps.map { it.targetArea }.toSet()
        val success = activeAreas.all { area -> targetAreaStatusMap.getValue(area).isCompleted }
        if (success && !cleaningMissionReported) {
            cleaningMissionReported = true
            onCleaningMissionFinished?.invoke(true)
        }
    }

    private fun maybeAdvanceToNextSequence() {
        val nextIndex = currentStepIndex + 1
        if (nextIndex !in guideSteps.indices) return
        val nextStep = guideSteps[nextIndex]
        val isStateTransition = nextStep.toothState != currentToothState
        val shouldWait = shouldWaitForStep(nextStep)
        Log.d(
            TAG,
            "maybeAdvanceToNextSequence currentStepIndex=$currentStepIndex nextStep=${nextStep.id}/${nextStep.targetArea} " +
                "currentState=$currentToothState nextState=${nextStep.toothState} " +
                "completed=${areIntroducedAreasCompletedForState(currentToothState)} " +
                "shouldWait=$shouldWait stateTransition=$isStateTransition",
        )
        if (shouldWait) return
        val isOpenCenterFollowUp =
            nextStep.toothState == ToothState.OPEN && nextStep.targetArea.isOpenCenterArea()
        if (isStateTransition || isOpenCenterFollowUp) {
            Log.d(TAG, "maybeAdvanceToNextSequence posting runNextStep")
            post { runNextStep() }
        }
    }

    private fun shouldWaitForToothStateCompletion(nextStep: GuideStep): Boolean {
        val shouldWait = shouldWaitForStep(nextStep)
        Log.d(
            TAG,
            "shouldWaitForToothStateCompletion currentStepIndex=$currentStepIndex " +
                "currentState=$currentToothState nextState=${nextStep.toothState} result=$shouldWait",
        )
        return shouldWait
    }

    private fun shouldWaitForStep(nextStep: GuideStep): Boolean {
        if (currentStepIndex < 0) return false
        if (nextStep.toothState != currentToothState) {
            return !areIntroducedAreasClearedForState(currentToothState)
        }
        return currentToothState == ToothState.OPEN &&
            nextStep.targetArea.isOpenCenterArea() &&
            !areOpenSideAreasCleared()
    }

    private fun areIntroducedAreasCompletedForState(toothState: ToothState): Boolean {
        val matchingAreas = targetAreaStatusMap.values.filter { status ->
            status.targetArea.toToothState() == toothState && status.hasBeenIntroducedByGuide
        }
        val result = matchingAreas.isNotEmpty() && matchingAreas.all { it.isCompleted }
        Log.d(
            TAG,
            "areIntroducedAreasCompletedForState toothState=$toothState result=$result " +
                "areas=${matchingAreas.joinToString { "${it.targetArea}:${it.isCompleted}" }}",
        )
        return result
    }

    private fun areIntroducedAreasClearedForState(toothState: ToothState): Boolean {
        val matchingAreas = targetAreaStatusMap.values.filter { status ->
            status.targetArea.toToothState() == toothState && status.hasBeenIntroducedByGuide
        }
        if (matchingAreas.isEmpty()) return false
        val result = matchingAreas.all { status ->
            status.isCompleted || (visibleLandingCounts[status.targetArea] ?: 0) == 0
        }
        Log.d(
            TAG,
            "areIntroducedAreasClearedForState toothState=$toothState result=$result " +
                "areas=${matchingAreas.joinToString { "${it.targetArea}:completed=${it.isCompleted},visible=${visibleLandingCounts[it.targetArea] ?: 0}" }}",
        )
        return result
    }

    private fun areOpenSideAreasCleared(): Boolean {
        return openSideAreas().all(::isAreaClearedForRedirect)
    }

    private fun updateCharacterFoamOverlay() {
        val normalizedProgress = (
            targetAreaStatusMap.getValue(TargetArea.OPEN_LOWER_CENTER_INNER).foamProgress +
                targetAreaStatusMap.getValue(TargetArea.OPEN_UPPER_CENTER_INNER).foamProgress
            ) / 2f
        val clampedProgress = normalizedProgress.coerceIn(0f, BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD)
        val shouldShow =
            currentToothState == ToothState.OPEN &&
                characterContainer.visibility == View.VISIBLE &&
                clampedProgress > 0f
        characterFoamImageView.visibility = if (shouldShow) View.VISIBLE else View.GONE
        characterFoamImageView.alpha = if (shouldShow) 0.35f + (clampedProgress * 0.65f) else 0f
        characterContainer.foreground = if (shouldShow) characterFoamForeground else null
        characterFoamForeground?.alpha = if (shouldShow) ((0.45f + (clampedProgress * 0.55f)) * 255f).roundToInt() else 0
    }

    private fun resolveBrushTarget(detectedArea: TargetArea): TargetArea {
        if (currentToothState == ToothState.OPEN) {
            resolveClosedSideOpenCenterTarget(detectedArea)?.let { redirectedTarget ->
                Log.d(
                    TAG,
                    "resolveBrushTarget closed-side redirect detected=$detectedArea -> $redirectedTarget lastOpen=$lastOpenSideStrokeArea",
                )
                return redirectedTarget
            }
        }
        if (currentToothState == ToothState.CLOSED) {
            resolveClosedCenterTarget(detectedArea)?.let { redirectedTarget ->
                Log.d(
                    TAG,
                    "resolveBrushTarget closed-center redirect detected=$detectedArea -> $redirectedTarget lastClosed=$lastClosedSideStrokeArea",
                )
                return redirectedTarget
            }
        }
        val detectedStatus = targetAreaStatusMap.getValue(detectedArea)
        if (!detectedStatus.isCompleted) {
            Log.d(TAG, "resolveBrushTarget direct=$detectedArea completed=false")
            return detectedArea
        }
        val redirectedTarget = when (detectedArea) {
            TargetArea.OPEN_LOWER_LEFT_MOLAR,
            TargetArea.OPEN_LOWER_RIGHT_MOLAR,
            -> TargetArea.OPEN_LOWER_CENTER_INNER
            TargetArea.OPEN_UPPER_LEFT_MOLAR,
            TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            -> TargetArea.OPEN_UPPER_CENTER_INNER
            else -> detectedArea
        }
        val redirectedStatus = targetAreaStatusMap.getValue(redirectedTarget)
        return if (
            redirectedTarget != detectedArea &&
            redirectedStatus.hasBeenIntroducedByGuide &&
            !redirectedStatus.isCompleted
        ) {
            Log.d(
                TAG,
                "resolveBrushTarget redirected from=$detectedArea to=$redirectedTarget " +
                    "introduced=${redirectedStatus.hasBeenIntroducedByGuide} completed=${redirectedStatus.isCompleted}",
            )
            redirectedTarget
        } else {
            Log.d(
                TAG,
                "resolveBrushTarget fallback detected=$detectedArea redirected=$redirectedTarget " +
                    "detectedCompleted=${detectedStatus.isCompleted} redirectedCompleted=${redirectedStatus.isCompleted}",
            )
            detectedArea
        }
    }

    private fun resolveClosedSideOpenCenterTarget(detectedArea: TargetArea): TargetArea? {
        if (detectedArea != TargetArea.CLOSED_LEFT && detectedArea != TargetArea.CLOSED_RIGHT) return null
        if (!areOpenSideAreasCleared()) return null
        val preferredSideArea = lastOpenSideStrokeArea?.takeIf {
            (detectedArea == TargetArea.CLOSED_LEFT && it.isLeftOpenSideArea()) ||
                (detectedArea == TargetArea.CLOSED_RIGHT && it.isRightOpenSideArea())
        }
        val preferredCenter = when (preferredSideArea) {
            TargetArea.OPEN_LOWER_LEFT_MOLAR,
            TargetArea.OPEN_LOWER_RIGHT_MOLAR,
            -> TargetArea.OPEN_LOWER_CENTER_INNER
            TargetArea.OPEN_UPPER_LEFT_MOLAR,
            TargetArea.OPEN_UPPER_RIGHT_MOLAR,
            -> TargetArea.OPEN_UPPER_CENTER_INNER
            else -> null
        }
        if (preferredCenter != null && canRedirectToCenter(preferredCenter)) {
            return preferredCenter
        }

        val fallbackCenters = listOf(
            TargetArea.OPEN_LOWER_CENTER_INNER,
            TargetArea.OPEN_UPPER_CENTER_INNER,
        )
        return fallbackCenters.firstOrNull(::canRedirectToCenter)
    }

    private fun canRedirectToCenter(centerArea: TargetArea): Boolean {
        val centerStatus = targetAreaStatusMap.getValue(centerArea)
        return centerStatus.hasBeenIntroducedByGuide && !centerStatus.isCompleted
    }

    private fun canRedirectToClosedCenter(): Boolean {
        val leftCleared = isAreaClearedForRedirect(TargetArea.CLOSED_LEFT)
        val rightCleared = isAreaClearedForRedirect(TargetArea.CLOSED_RIGHT)
        return leftCleared && rightCleared && canRedirectToCenter(TargetArea.CLOSED_CENTER)
    }

    private fun resolveClosedCenterTarget(detectedArea: TargetArea): TargetArea? {
        if (!detectedArea.isClosedSideArea()) return null
        if (!isAreaClearedForRedirect(detectedArea)) return null
        return if (canRedirectToClosedCenter()) {
            TargetArea.CLOSED_CENTER
        } else {
            null
        }
    }

    private fun isAreaClearedForRedirect(targetArea: TargetArea): Boolean {
        val status = targetAreaStatusMap.getValue(targetArea)
        return status.hasBeenIntroducedByGuide &&
            (status.isCompleted || (visibleLandingCounts[targetArea] ?: 0) == 0)
    }

    private fun redirectedBrushIncrement(detectedArea: TargetArea, resolvedTarget: TargetArea): Float {
        if (
            resolvedTarget == TargetArea.OPEN_LOWER_CENTER_INNER ||
            resolvedTarget == TargetArea.OPEN_UPPER_CENTER_INNER ||
            resolvedTarget == TargetArea.CLOSED_CENTER
        ) {
            val germCount = landingCentersForArea(resolvedTarget).size.coerceAtLeast(1)
            return BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD / germCount
        }
        if (detectedArea == resolvedTarget) {
            return BrushingGuideDefaults.DEFAULT_FOAM_INCREMENT
        }
        val germCount = landingCentersForArea(resolvedTarget).size.coerceAtLeast(1)
        return BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD / germCount
    }

    private fun effectiveVisibleGermCount(introducedCount: Int, progress: Float): Int {
        if (introducedCount <= 0) return 0
        if (progress >= BrushingGuideDefaults.FOAM_COMPLETE_THRESHOLD) return 0
        val hiddenCount = floor((progress * introducedCount) + 0.001f).toInt().coerceIn(0, introducedCount)
        return (introducedCount - hiddenCount).coerceAtLeast(1)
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
        onComplete: () -> Unit,
    ) {
        val landingCenters = landingCentersForArea(step)
        val requiredThrowCount = maxOf(step.germRepeatCount, landingCenters.size)
        if (index >= requiredThrowCount) {
            onComplete()
            return
        }
        val landingCenter = landingCenters[index % landingCenters.size]
        runSingleGermThrow(step, landingCenter, index, requiredThrowCount) {
            maybeUpdateClosedArrowForProgress(step, completedThrowCount = index + 1, totalThrowCount = requiredThrowCount)
            showPersistentGerm(
                targetArea = step.targetArea,
                step = step,
                visibleLandingCount = minOf(index + 1, landingCenters.size),
            )
            postDelayed(
                { runThrowAt(step, index + 1, onComplete) },
                70L,
            )
        }
    }

    private fun initialiseOverlayViews() {
        closedLandingCenters.clear()
        openLandingCenters.clear()
        introducedLandingCounts.clear()
        backPersistentGermLayer.removeAllViews()
        backFoamLayer.removeAllViews()
        midPersistentGermLayer.removeAllViews()
        midFoamLayer.removeAllViews()
        persistentGermLayer.removeAllViews()
        foamLayer.removeAllViews()
        persistentGermViews.clear()
        foamViews.clear()

        TargetArea.entries.forEach { area ->
            val spec = BrushingGuideDefaults.areaVisualSpecs[area] ?: return@forEach
            val landingCount = landingCentersForArea(area).size
            val germParent = germLayerForArea(area)
            val foamParent = foamLayerForArea(area)
            val germViews = List(landingCount) {
                ImageView(context).apply {
                    setImageResource(randomGermDrawableResId())
                    visibility = View.INVISIBLE
                    alpha = GERM_BASE_ALPHA
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
            }
            germViews.forEach { germView ->
                germParent.addView(germView)
                placeViewByRatio(germView, spec.xRatio, spec.yRatio, spec.sizeRatio)
            }
            persistentGermViews[area] = germViews

            val foamAreaViews = List(landingCount) {
                ImageView(context).apply {
                    setImageResource(R.drawable.foam)
                    visibility = View.INVISIBLE
                    alpha = 0f
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
            }
            foamAreaViews.forEach { foamView ->
                foamParent.addView(foamView)
                placeViewByRatio(foamView, spec.xRatio, spec.yRatio, spec.sizeRatio)
            }
            foamViews[area] = foamAreaViews
        }
    }

    private fun germLayerForArea(targetArea: TargetArea): FrameLayout {
        return when (targetArea) {
            TargetArea.OPEN_LOWER_CENTER_INNER -> midPersistentGermLayer
            else -> persistentGermLayer
        }
    }

    private fun foamLayerForArea(targetArea: TargetArea): FrameLayout {
        return when (targetArea) {
            TargetArea.OPEN_LOWER_CENTER_INNER -> midFoamLayer
            else -> foamLayer
        }
    }

    private fun updateSceneForToothState(toothState: ToothState) {
        val sceneSpec = BrushingGuideDefaults.sceneSpecFor(toothState)
        val isOpen = toothState == ToothState.OPEN
        openToothContainer.visibility = if (isOpen) View.VISIBLE else View.INVISIBLE
        closedToothContainer.visibility = if (isOpen) View.INVISIBLE else View.VISIBLE

        if (isOpen) {
            applyOpenLayerOrder()
        }

        if (!isOpen) {
            closedToothContainer.bringToFront()
            closedToothImageView.bringToFront()
            closedToothContainer.post {
                Log.d(
                    TAG,
                    "closed scene " +
                        "containerVis=${closedToothContainer.visibility} " +
                        "containerSize=${closedToothContainer.width}x${closedToothContainer.height} " +
                        "imageVis=${closedToothImageView.visibility} " +
                        "imageSize=${closedToothImageView.width}x${closedToothImageView.height} " +
                        "imageXY=${closedToothImageView.x},${closedToothImageView.y} " +
                        "imageAlpha=${closedToothImageView.alpha}",
                )
            }
        }

        upperToothImageView.translationY = dpToPxFloat(sceneSpec.upperToothTranslationYDp)
        upperToothImageView.alpha = sceneSpec.upperToothAlpha
        tongueImageView.translationY = dpToPxFloat(sceneSpec.tongueTranslationYDp)
        tongueImageView.scaleX = sceneSpec.tongueScaleX
        tongueImageView.scaleY = sceneSpec.tongueScaleY
        tongueImageView.alpha = sceneSpec.tongueAlpha
        lowerToothImageView.translationY = dpToPxFloat(sceneSpec.lowerToothTranslationYDp)
        lowerToothImageView.alpha = sceneSpec.lowerToothAlpha
        closedToothImageView.translationY = dpToPxFloat(sceneSpec.closedToothTranslationYDp)
        closedToothImageView.alpha = sceneSpec.closedToothAlpha
    }

    private fun applyOpenLayerOrder() {
        tongueImageView.elevation = dpToPxFloat(8f)
        tongueImageView.translationZ = dpToPxFloat(8f)

        characterImageView.elevation = dpToPxFloat(16f)
        characterImageView.translationZ = dpToPxFloat(16f)

        midPersistentGermLayer.elevation = dpToPxFloat(24f)
        midPersistentGermLayer.translationZ = dpToPxFloat(24f)
        midFoamLayer.elevation = dpToPxFloat(24f)
        midFoamLayer.translationZ = dpToPxFloat(24f)

        persistentGermLayer.elevation = dpToPxFloat(28f)
        persistentGermLayer.translationZ = dpToPxFloat(28f)
        temporaryGermView.elevation = dpToPxFloat(28f)
        temporaryGermView.translationZ = dpToPxFloat(28f)

        lowerToothImageView.elevation = dpToPxFloat(32f)
        lowerToothImageView.translationZ = dpToPxFloat(32f)
    }

    private fun updateOverlayVisibilityForToothState(toothState: ToothState) {
        TargetArea.entries.forEach { area ->
            val status = targetAreaStatusMap.getValue(area)
            val isMatchingState = area.toToothState() == toothState
            val visibleLandingCount = visibleLandingCounts[area] ?: 0
            val germViews = persistentGermViews[area].orEmpty()
            val orderedGermViews = orderedGermViewsForVisibility(area, germViews)
            logOrderedGermViews("updateOverlayVisibility", area, orderedGermViews, visibleLandingCount)
            germViews.forEach { germView ->
                germView.visibility = View.INVISIBLE
            }
            orderedGermViews
                .take(visibleLandingCount)
                .forEach { germView ->
                    germView.visibility = if (
                        isMatchingState &&
                        status.isPersistentGermVisible &&
                        !status.isCompleted
                    ) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }
            orderedGermViews
                .drop(visibleLandingCount)
                .forEach { germView ->
                    germView.visibility = View.INVISIBLE
            }
            val orderedFoamViews = orderedFoamViewsForVisibility(area, foamViews[area].orEmpty())
            orderedFoamViews.forEachIndexed { index, foamView ->
                val shouldShowFoam = area.toToothState() != ToothState.CLOSED &&
                    isMatchingState &&
                    status.foamProgress > 0f &&
                    index < (introducedLandingCounts[area] ?: 0) &&
                    index >= visibleLandingCount
                foamView.visibility = if (shouldShowFoam) View.VISIBLE else View.INVISIBLE
                foamView.alpha = if (shouldShowFoam) 1f else 0f
            }
        }
    }

    private fun updateAreaOverlayPosition(targetArea: TargetArea, step: GuideStep) {
        val spec = BrushingGuideDefaults.areaVisualSpecs[targetArea] ?: return
        val landingCenters = landingCentersForArea(step)
        persistentGermViews[targetArea]
            ?.zip(landingCenters)
            ?.forEach { (germView, center) ->
                placeViewByCenter(
                    view = germView,
                    centerX = center.first,
                    centerY = center.second,
                    sizeRatio = spec.sizeRatio,
                )
            }
        foamViews[targetArea]
            ?.zip(landingCenters)
            ?.forEach { (foamView, center) ->
                placeViewByCenter(
                    view = foamView,
                    centerX = center.first,
                    centerY = center.second,
                    sizeRatio = spec.sizeRatio,
                )
            }
    }

    private fun landingCentersForArea(step: GuideStep): List<Pair<Float, Float>> {
        return landingCentersForArea(step.targetArea).map { (xRatio, yRatio) ->
            ratioToX(xRatio) to ratioToY(yRatio)
        }
    }

    private fun landingCentersForArea(targetArea: TargetArea): List<Pair<Float, Float>> {
        return when (targetArea) {
            TargetArea.CLOSED_RIGHT -> closedLandingCenters.getOrPut(targetArea) {
                generateRandomClosedLandingCenters(
                    count = 15,
                    minXRatio = CLOSED_SCREEN_LEFT_MIN_X_RATIO,
                    maxXRatio = CLOSED_SCREEN_LEFT_MAX_X_RATIO,
                )
            }
            TargetArea.CLOSED_CENTER -> closedLandingCenters.getOrPut(targetArea) {
                generateRandomClosedLandingCenters(
                    count = 15,
                    minXRatio = CLOSED_CENTER_MIN_X_RATIO,
                    maxXRatio = CLOSED_CENTER_MAX_X_RATIO,
                )
            }
            TargetArea.CLOSED_LEFT -> closedLandingCenters.getOrPut(targetArea) {
                generateRandomClosedLandingCenters(
                    count = 15,
                    minXRatio = CLOSED_SCREEN_RIGHT_MIN_X_RATIO,
                    maxXRatio = CLOSED_SCREEN_RIGHT_MAX_X_RATIO,
                )
            }
            TargetArea.OPEN_LOWER_RIGHT_MOLAR -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.12f,
                    maxXRatio = 0.30f,
                    minYRatio = 0.78f,
                    maxYRatio = 0.88f,
                )
            }
            TargetArea.OPEN_LOWER_CENTER_INNER -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.34f,
                    maxXRatio = 0.66f,
                    minYRatio = 0.85f,
                    maxYRatio = 0.90f,
                )
            }
            TargetArea.OPEN_LOWER_LEFT_MOLAR -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.70f,
                    maxXRatio = 0.88f,
                    minYRatio = 0.78f,
                    maxYRatio = 0.88f,
                )
            }
            TargetArea.OPEN_UPPER_RIGHT_MOLAR -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.09f,
                    maxXRatio = 0.28f,
                    minYRatio = 0.10f,
                    maxYRatio = 0.22f,
                )
            }
            TargetArea.OPEN_UPPER_CENTER_INNER -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.34f,
                    maxXRatio = 0.66f,
                    minYRatio = 0.07f,
                    maxYRatio = 0.12f,
                )
            }
            TargetArea.OPEN_UPPER_LEFT_MOLAR -> openLandingCenters.getOrPut(targetArea) {
                generateRandomOpenLandingCenters(
                    count = 10,
                    minXRatio = 0.71f,
                    maxXRatio = 0.88f,
                    minYRatio = 0.10f,
                    maxYRatio = 0.22f,
                )
            }
        }
    }

    private fun orderedGermViewsForVisibility(
        targetArea: TargetArea,
        germViews: List<ImageView>,
    ): List<ImageView> {
        val landingCenters = landingCentersForArea(targetArea)
        return germViews.withIndex()
            .sortedWith { a, b ->
                val aCenter = landingCenters.getOrNull(a.index) ?: (0f to 0f)
                val bCenter = landingCenters.getOrNull(b.index) ?: (0f to 0f)
                compareLandingCenters(targetArea, aCenter, bCenter)
            }
            .map { it.value }
    }

    private fun orderedFoamViewsForVisibility(
        targetArea: TargetArea,
        foamViews: List<ImageView>,
    ): List<ImageView> {
        val landingCenters = landingCentersForArea(targetArea)
        return foamViews.withIndex()
            .sortedWith { a, b ->
                val aCenter = landingCenters.getOrNull(a.index) ?: (0f to 0f)
                val bCenter = landingCenters.getOrNull(b.index) ?: (0f to 0f)
                compareLandingCenters(targetArea, aCenter, bCenter)
            }
            .map { it.value }
    }

    private fun logOrderedGermViews(
        phase: String,
        targetArea: TargetArea,
        orderedGermViews: List<ImageView>,
        visibleLandingCount: Int,
    ) {
        if (
            targetArea != TargetArea.CLOSED_LEFT &&
            targetArea != TargetArea.CLOSED_CENTER &&
            targetArea != TargetArea.CLOSED_RIGHT
        ) {
            return
        }
        val landingCenters = landingCentersForArea(targetArea)
        val viewIndexMap = persistentGermViews[targetArea]
            .orEmpty()
            .withIndex()
            .associate { it.value to it.index }
        val summary = orderedGermViews.mapIndexed { index, germView ->
            val landingIndex = viewIndexMap[germView] ?: -1
            val landingCenter = landingCenters.getOrNull(landingIndex) ?: (0f to 0f)
            val centerX = ratioToX(landingCenter.first).roundToInt()
            val centerY = ratioToY(landingCenter.second).roundToInt()
            "${index}:${centerX},${centerY}"
        }.joinToString(" | ")
        Log.d(
            TAG,
            "$phase orderedGerms area=$targetArea visible=$visibleLandingCount total=${orderedGermViews.size} $summary",
        )
    }

    private fun compareLandingCenters(
        targetArea: TargetArea,
        first: Pair<Float, Float>,
        second: Pair<Float, Float>,
    ): Int {
        val strokeFillOrder = strokeFillOrderFor(targetArea)
        if (strokeFillOrder != null) {
            return when (strokeFillOrder) {
                FoamFillOrder.LEFT_TO_RIGHT -> compareValuesBy(first, second, { it.first }, { it.second })
                FoamFillOrder.RIGHT_TO_LEFT -> compareValuesBy(first, second, { -it.first }, { it.second })
                else -> 0
            }
        }
        return when (BrushingGuideDefaults.foamFillOrderFor(targetArea)) {
            FoamFillOrder.LEFT_TO_RIGHT -> compareValuesBy(first, second, { it.first }, { it.second })
            FoamFillOrder.RIGHT_TO_LEFT -> compareValuesBy(first, second, { -it.first }, { it.second })
            FoamFillOrder.OUTER_TO_CENTER -> compareValuesBy(
                first,
                second,
                { -kotlin.math.abs(it.first - 0.5f) },
                { it.second },
            )
            FoamFillOrder.TOP_TO_BOTTOM -> compareValuesBy(
                first,
                second,
                { it.second },
                { kotlin.math.abs(it.first - 0.5f) },
            )
            FoamFillOrder.BOTTOM_TO_TOP -> compareValuesBy(
                first,
                second,
                { -it.second },
                { kotlin.math.abs(it.first - 0.5f) },
            )
        }
    }

    private fun strokeFillOrderFor(targetArea: TargetArea): FoamFillOrder? {
        if (!targetArea.isSideArea()) return null
        return when (latestStrokeSideByArea[targetArea]) {
            BrushStrokeSide.LEFT -> FoamFillOrder.RIGHT_TO_LEFT
            BrushStrokeSide.RIGHT -> FoamFillOrder.LEFT_TO_RIGHT
            null -> null
        }
    }

    private fun germLaunchCenter(launchIndex: Int, totalLaunchCount: Int): Pair<Float, Float> {
        val characterCenterX = characterContainer.x + (characterContainer.width / 2f)
        val characterCenterY = characterContainer.y + (characterContainer.height / 2f)
        val radius = characterContainer.width * GERM_LAUNCH_RADIUS_RATIO
        val angle = ((launchIndex.toFloat() / totalLaunchCount.coerceAtLeast(1)) * 2f * PI).toFloat() - (PI.toFloat() / 2f)
        return (characterCenterX + cos(angle) * radius) to (characterCenterY + sin(angle) * radius)
    }

    private fun startArrowPulse() {
        arrowImageView.setImageResource(R.drawable.arrow)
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

    private fun showLowerInnerArrow() {
        if (toothOverlayContainer.width == 0 || toothOverlayContainer.height == 0) {
            toothOverlayContainer.doOnLayout { showLowerInnerArrow() }
            return
        }
        lowerInnerArrowAnimator?.cancel()
        lowerInnerArrowView.animate().cancel()
        placeLowerInnerArrow(
            LOWER_INNER_ARROW_X_RATIO,
            LOWER_INNER_ARROW_WIDTH_RATIO,
            LOWER_INNER_ARROW_HEIGHT_RATIO,
        )
        lowerInnerArrowView.visibility = View.VISIBLE
        lowerInnerArrowView.alpha = 1f
        lowerInnerArrowView.drawProgress = 0f
        lowerInnerArrowView.bringToFront()
        logLowerInnerArrowState("showLowerInnerArrow-beforeAnim")
        lowerInnerArrowView.post {
            logLowerInnerArrowState("showLowerInnerArrow-afterLayout")
        }
        lowerInnerArrowAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = LOWER_INNER_ARROW_DRAW_DURATION_MS
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animator ->
                lowerInnerArrowView.drawProgress = animator.animatedValue as Float
            }
            start()
        }
    }

    private fun hideLowerInnerArrow(onHidden: (() -> Unit)? = null) {
        lowerInnerArrowAnimator?.cancel()
        lowerInnerArrowView.animate().cancel()
        lowerInnerArrowView.animate()
            .alpha(0f)
            .setDuration(120L)
            .withEndAction {
                lowerInnerArrowView.visibility = View.GONE
                lowerInnerArrowView.alpha = 0f
                lowerInnerArrowView.drawProgress = 0f
                logLowerInnerArrowState("hideLowerInnerArrow-end")
                onHidden?.invoke()
            }
            .start()
    }

    private fun showClosedArrowForStep(
        step: GuideStep,
        completedThrowCount: Int,
        totalThrowCount: Int?,
    ) {
        val frame = closedArrowFrameFor(step.targetArea, completedThrowCount, totalThrowCount) ?: return
        Log.d(
            ARROW_DEBUG_TAG,
            "showClosedArrowForStep step=${step.id} target=${step.targetArea} completed=$completedThrowCount total=$totalThrowCount overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height}",
        )
        arrowImageView.visibility = View.VISIBLE
        arrowImageView.setImageResource(frame.drawableResId)
        placeClosedArrowFrame(
            view = arrowImageView,
            xRatio = frame.xRatio,
            yRatio = frame.yRatio,
            widthRatio = frame.widthRatio,
        )
        bringArrowToFront()
        startClosedArrowPulse()
        logArrowState("closed-step-arrow", currentStep = step, drawableResId = frame.drawableResId)
    }

    private fun maybeShowClosedArrowHint() {
        if (currentToothState != ToothState.CLOSED) return
        val nextHintArea = when (closedArrowStage) {
            ClosedArrowStage.SCREEN_RIGHT -> closedScreenRightArea()
            ClosedArrowStage.SCREEN_LEFT -> closedScreenLeftArea()
            else -> null
        }
        Log.d(
            ARROW_DEBUG_TAG,
            "maybeShowClosedArrowHint stage=$closedArrowStage nextHint=$nextHintArea lastHint=$lastClosedArrowHintArea " +
                "screenRightCleared=${isAreaClearedForRedirect(closedScreenRightArea())} " +
                "screenLeftCleared=${isAreaClearedForRedirect(closedScreenLeftArea())} " +
                "centerCleared=${isAreaClearedForRedirect(TargetArea.CLOSED_CENTER)}",
        )
        if (nextHintArea == null || nextHintArea == lastClosedArrowHintArea) return
        lastClosedArrowHintArea = nextHintArea
        Log.d(ARROW_DEBUG_TAG, "maybeShowClosedArrowHint showing area=$nextHintArea")
        showTimedClosedArrowHint(nextHintArea)
    }

    private fun showTimedClosedArrowHint(targetArea: TargetArea) {
        val frames = closedArrowHintFramesFor(targetArea)
        if (frames.isEmpty()) return
        Log.d(
            ARROW_DEBUG_TAG,
            "showTimedClosedArrowHint area=$targetArea frameCount=${frames.size} overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height}",
        )
        stopClosedArrowBlink()
        stopClosedArrowPulse()
        arrowImageView.animate().cancel()
        arrowImageView.rotation = 0f
        arrowImageView.alpha = 1f
        if (toothOverlayContainer.width > 0 && toothOverlayContainer.height > 0) {
            showClosedArrowHintFrameSequence(targetArea, frames, index = 0)
        } else {
            Log.d(ARROW_DEBUG_TAG, "showTimedClosedArrowHint waiting for layout area=$targetArea")
            toothOverlayContainer.post {
                Log.d(ARROW_DEBUG_TAG, "showTimedClosedArrowHint showAfterLayout area=$targetArea")
                showClosedArrowHintFrameSequence(targetArea, frames, index = 0)
            }
        }
    }

    private fun showClosedArrowHintFrameSequence(
        targetArea: TargetArea,
        frames: List<ClosedArrowFrame>,
        index: Int,
    ) {
        val frame = frames.getOrNull(index) ?: return
        Log.d(
            ARROW_DEBUG_TAG,
            "showClosedArrowHintFrameSequence area=$targetArea index=$index drawable=${frame.drawableResId}",
        )
        arrowImageView.visibility = View.VISIBLE
        arrowImageView.alpha = 1f
        arrowImageView.setImageResource(frame.drawableResId)
        placeClosedArrowFrame(
            view = arrowImageView,
            xRatio = frame.xRatio,
            yRatio = frame.yRatio,
            widthRatio = frame.widthRatio,
        )
        bringArrowToFront()
        startClosedArrowPulse()
        closedArrowFrameRunnable?.let { arrowImageView.removeCallbacks(it) }
        closedArrowFrameRunnable = Runnable {
            Log.d(ARROW_DEBUG_TAG, "showClosedArrowHintFrameSequence hide area=$targetArea index=$index")
            stopClosedArrowPulse()
            arrowImageView.animate()
                .alpha(0f)
                .setDuration(120L)
                .withEndAction {
                    arrowImageView.visibility = View.GONE
                    arrowImageView.alpha = 0f
                    if (index + 1 < frames.size) {
                        arrowImageView.postDelayed(
                            { showClosedArrowHintFrameSequence(targetArea, frames, index + 1) },
                            CLOSED_ARROW_TRANSITION_GAP_MS,
                        )
                    }
                }
                .start()
        }
        arrowImageView.postDelayed(closedArrowFrameRunnable, CLOSED_ARROW_POSITION_DURATION_MS)
    }

    private fun closedArrowHintFramesFor(targetArea: TargetArea): List<ClosedArrowFrame> {
        return when {
            targetArea == closedScreenRightArea() -> listOf(
                ClosedArrowFrame(
                    drawableResId = R.drawable.arrow_closed_extreme_side,
                    xRatio = 0.89f,
                    yRatio = 0.90f,
                    widthRatio = 0.18f,
                ),
                ClosedArrowFrame(
                    drawableResId = R.drawable.arrow_closed_side,
                    xRatio = 0.70f,
                    yRatio = 0.90f,
                    widthRatio = 0.30f,
                ),
            )
            targetArea == closedScreenLeftArea() -> listOf(
                ClosedArrowFrame(
                    drawableResId = R.drawable.arrow_closed_extreme_side,
                    xRatio = 0.11f,
                    yRatio = 0.90f,
                    widthRatio = 0.18f,
                ),
                ClosedArrowFrame(
                    drawableResId = R.drawable.arrow_closed_side,
                    xRatio = 0.30f,
                    yRatio = 0.90f,
                    widthRatio = 0.30f,
                ),
            )
            targetArea == TargetArea.CLOSED_CENTER -> listOf(
                ClosedArrowFrame(
                    drawableResId = R.drawable.arrow_closed_center,
                    xRatio = 0.50f,
                    yRatio = 0.90f,
                    widthRatio = 0.42f,
                ),
            )
            else -> emptyList()
        }
    }

    private fun stopClosedArrowBlink() {
        closedArrowFrameRunnable?.let { arrowImageView.removeCallbacks(it) }
        closedArrowFrameRunnable = null
        isClosedArrowSequenceRunning = false
        pendingClosedArrowHideAction = null
    }

    private fun startClosedArrowPulse() {
        stopClosedArrowPulse()
        arrowImageView.alpha = 1f
        closedArrowBlinkAnimator = ObjectAnimator.ofFloat(
            arrowImageView,
            View.ALPHA,
            0.22f,
            1f,
        ).apply {
            duration = CLOSED_ARROW_BLINK_DURATION_MS
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun stopClosedArrowPulse() {
        closedArrowBlinkAnimator?.cancel()
        closedArrowBlinkAnimator = null
        if (arrowImageView.visibility == View.VISIBLE) {
            arrowImageView.alpha = 1f
        }
    }

    private fun shouldUseLowerInnerArrow(step: GuideStep): Boolean {
        return step.toothState == ToothState.OPEN &&
            (
                step.targetArea == TargetArea.OPEN_LOWER_CENTER_INNER ||
                    step.targetArea.name == "OPEN_LOWER_CENTER_INNER" ||
                    step.id == 2
                )
    }

    private fun logLowerInnerArrowState(phase: String) {
        Log.d(
            ARROW_DEBUG_TAG,
            "$phase lowerInner vis=${lowerInnerArrowView.visibility} alpha=${lowerInnerArrowView.alpha} " +
                "progress=${lowerInnerArrowView.drawProgress} x=${lowerInnerArrowView.x} y=${lowerInnerArrowView.y} " +
                "w=${lowerInnerArrowView.width} h=${lowerInnerArrowView.height} " +
                "measured=${lowerInnerArrowView.measuredWidth}x${lowerInnerArrowView.measuredHeight} " +
                "layoutParams=${lowerInnerArrowView.layoutParams?.width}x${lowerInnerArrowView.layoutParams?.height} " +
                "overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height}",
        )
    }

    private fun placeLowerInnerArrow(
        xRatio: Float,
        widthRatio: Float,
        heightRatio: Float,
    ) {
        val width = (toothOverlayContainer.width * widthRatio).roundToInt().coerceAtLeast(dpToPx(18))
        val height = (toothOverlayContainer.height * heightRatio).roundToInt().coerceAtLeast(dpToPx(36))
        val landingCenters = landingCentersForArea(TargetArea.OPEN_LOWER_CENTER_INNER)
        val averageLandingCenter = landingCenters.averageCenter()
        val maxLeft = (toothOverlayContainer.width - width).coerceAtLeast(0)
        val left = (ratioToX(xRatio) - (width / 2f)).roundToInt().coerceIn(0, maxLeft)
        val lowerToothBottom = (lowerToothImageView.y + lowerToothImageView.height).roundToInt()
        val maxTop = (toothOverlayContainer.height - height).coerceAtLeast(0)
        val visibleLift = dpToPx(20)
        val top = (lowerToothBottom - height - visibleLift).coerceIn(0, maxTop)
        lowerInnerArrowView.layoutParams = FrameLayout.LayoutParams(width, height).apply {
            gravity = Gravity.TOP or Gravity.START
            leftMargin = left
            topMargin = top
        }
        lowerInnerArrowView.measure(
            MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
        )
        lowerInnerArrowView.layout(left, top, left + width, top + height)
        lowerInnerArrowView.x = left.toFloat()
        lowerInnerArrowView.y = top.toFloat()
        Log.d(
            ARROW_DEBUG_TAG,
            "placeLowerInnerArrow left=$left top=$top width=$width height=$height " +
                "landingCenter=${averageLandingCenter.first.roundToInt()}x${averageLandingCenter.second.roundToInt()} " +
                "lowerTooth(y=${lowerToothImageView.y}, h=${lowerToothImageView.height}, ty=${lowerToothImageView.translationY}) " +
                "overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height}",
        )
    }

    private fun maybeUpdateClosedArrowForProgress(
        step: GuideStep,
        completedThrowCount: Int,
        totalThrowCount: Int,
    ) {
        if (step.toothState != ToothState.CLOSED) return
        if (toothOverlayContainer.width > 0 && toothOverlayContainer.height > 0) {
            showClosedArrowForStep(step, completedThrowCount, totalThrowCount)
        } else {
            toothOverlayContainer.post {
                showClosedArrowForStep(step, completedThrowCount, totalThrowCount)
            }
        }
    }

    private fun closedArrowFrameFor(
        targetArea: TargetArea,
        completedThrowCount: Int,
        totalThrowCount: Int?,
    ): ClosedArrowFrame? {
        val isHalfOrMore = totalThrowCount != null &&
            completedThrowCount >= (totalThrowCount / 2f).roundToInt().coerceAtLeast(1)
        return when (targetArea) {
            TargetArea.CLOSED_RIGHT -> ClosedArrowFrame(
                drawableResId = if (isHalfOrMore) R.drawable.arrow_closed_side else R.drawable.arrow_closed_extreme_side,
                xRatio = if (isHalfOrMore) 0.70f else 0.89f,
                yRatio = 0.90f,
                widthRatio = if (isHalfOrMore) 0.30f else 0.18f,
            )
            TargetArea.CLOSED_CENTER -> ClosedArrowFrame(
                drawableResId = R.drawable.arrow_closed_center,
                xRatio = 0.50f,
                yRatio = 0.90f,
                widthRatio = 0.42f,
            )
            TargetArea.CLOSED_LEFT -> ClosedArrowFrame(
                drawableResId = if (isHalfOrMore) R.drawable.arrow_closed_extreme_side else R.drawable.arrow_closed_side,
                xRatio = if (isHalfOrMore) 0.11f else 0.30f,
                yRatio = 0.90f,
                widthRatio = if (isHalfOrMore) 0.18f else 0.30f,
            )
            else -> null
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
        applyViewBounds(
            view = view,
            width = size,
            height = size,
            left = (ratioToX(xRatio) - (size / 2f)).roundToInt(),
            top = (ratioToY(yRatio) - (size / 2f)).roundToInt(),
        )
    }

    private fun placeCharacterContainerByRatio(xRatio: Float, yRatio: Float, sizeRatio: Float) {
        if (toothOverlayContainer.width == 0 || toothOverlayContainer.height == 0) {
            toothOverlayContainer.doOnLayout {
                placeCharacterContainerByRatio(xRatio, yRatio, sizeRatio)
            }
            return
        }
        val size = (toothOverlayContainer.width * sizeRatio).roundToInt().coerceAtLeast(dpToPx(18))
        val left = (ratioToX(xRatio) - (size / 2f)).roundToInt().coerceAtLeast(0)
        val top = (ratioToY(yRatio) - (size / 2f)).roundToInt().coerceAtLeast(0)
        characterContainer.layoutParams = LayoutParams(size, size).apply {
            gravity = Gravity.TOP or Gravity.START
            leftMargin = left
            topMargin = top
        }
        characterContainer.translationX = 0f
        characterContainer.translationY = 0f
        characterContainer.requestLayout()
    }

    private fun placeClosedArrowFrame(view: ImageView, xRatio: Float, yRatio: Float, widthRatio: Float) {
        if (toothOverlayContainer.width == 0 || toothOverlayContainer.height == 0) {
            toothOverlayContainer.doOnLayout {
                placeClosedArrowFrame(view, xRatio, yRatio, widthRatio)
            }
            return
        }
        val drawable = view.drawable ?: return
        val width = (toothOverlayContainer.width * widthRatio).roundToInt().coerceAtLeast(dpToPx(18))
        val aspectRatio = drawable.intrinsicWidth.toFloat() / drawable.intrinsicHeight.coerceAtLeast(1)
        val height = (width / aspectRatio).roundToInt().coerceAtLeast(dpToPx(18))
        applyViewBounds(
            view = view,
            width = width,
            height = height,
            left = (ratioToX(xRatio) - (width / 2f)).roundToInt(),
            top = (ratioToY(yRatio) - (height / 2f)).roundToInt(),
        )
        Log.d(
            ARROW_DEBUG_TAG,
            "placeClosedArrowFrame width=$width height=$height overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height} x=${view.x} y=${view.y} actual=${view.width}x${view.height}",
        )
    }

    private fun placeViewByPx(view: View, centerX: Float, centerY: Float, sizeRatio: Float) {
        val size = (toothOverlayContainer.width * sizeRatio).roundToInt().coerceAtLeast(dpToPx(18))
        applyViewBounds(
            view = view,
            width = size,
            height = size,
            left = (centerX - (size / 2f)).roundToInt(),
            top = (centerY - (size / 2f)).roundToInt(),
        )
    }

    private fun placeViewByCenter(view: View, centerX: Float, centerY: Float, sizeRatio: Float) {
        placeViewByPx(view, centerX, centerY, sizeRatio)
    }

    private fun ratioToX(xRatio: Float): Float = toothOverlayContainer.width * xRatio

    private fun ratioToY(yRatio: Float): Float = toothOverlayContainer.height * yRatio

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).roundToInt()

    private fun dpToPxFloat(dp: Float): Float = dp * resources.displayMetrics.density

    private fun generateRandomClosedLandingCenters(
        count: Int,
        minXRatio: Float,
        maxXRatio: Float,
    ): List<Pair<Float, Float>> {
        val points = mutableListOf<Pair<Float, Float>>()
        repeat(count) {
            var selectedPoint: Pair<Float, Float>? = null
            repeat(CLOSED_GERM_MAX_GENERATION_ATTEMPTS) {
                val candidate = randomRatioBetween(minXRatio, maxXRatio) to
                    randomRatioBetween(CLOSED_GERM_MIN_Y_RATIO, CLOSED_GERM_MAX_Y_RATIO)
                if (points.none { existing -> existing.isCloseTo(candidate, CLOSED_GERM_MIN_DISTANCE_RATIO) }) {
                    selectedPoint = candidate
                    return@repeat
                }
            }

            points += selectedPoint ?: (
                randomRatioBetween(minXRatio, maxXRatio) to
                    randomRatioBetween(CLOSED_GERM_MIN_Y_RATIO, CLOSED_GERM_MAX_Y_RATIO)
                )
        }
        return points
    }

    private fun generateRandomOpenLandingCenters(
        count: Int,
        minXRatio: Float,
        maxXRatio: Float,
        minYRatio: Float,
        maxYRatio: Float,
    ): List<Pair<Float, Float>> {
        val points = mutableListOf<Pair<Float, Float>>()
        repeat(count) {
            var selectedPoint: Pair<Float, Float>? = null
            repeat(CLOSED_GERM_MAX_GENERATION_ATTEMPTS) {
                val candidate = randomRatioBetween(minXRatio, maxXRatio) to
                    randomRatioBetween(minYRatio, maxYRatio)
                if (points.none { existing -> existing.isCloseTo(candidate, OPEN_GERM_MIN_DISTANCE_RATIO) }) {
                    selectedPoint = candidate
                    return@repeat
                }
            }
            points += selectedPoint ?: (
                randomRatioBetween(minXRatio, maxXRatio) to
                    randomRatioBetween(minYRatio, maxYRatio)
                )
        }
        return points
    }

    private fun randomRatioBetween(min: Float, max: Float): Float {
        return min + ((max - min) * Random.nextFloat())
    }

    private fun randomGermDrawableResId(): Int {
        return germDrawableResIds[Random.nextInt(germDrawableResIds.size)]
    }

    private fun bringArrowToFront() {
        arrowImageView.bringToFront()
        toothOverlayContainer.bringChildToFront(arrowImageView)
        arrowImageView.elevation = dpToPxFloat(48f)
        arrowImageView.translationZ = dpToPxFloat(48f)
        arrowImageView.invalidate()
    }

    private fun bringCharacterToFront() {
        if (currentToothState == ToothState.OPEN) {
            characterContainer.elevation = dpToPxFloat(18f)
            characterContainer.translationZ = dpToPxFloat(18f)
        } else {
            characterContainer.bringToFront()
            openToothContainer.bringChildToFront(characterContainer)
            characterContainer.elevation = dpToPxFloat(20f)
            characterContainer.translationZ = dpToPxFloat(20f)
            characterFoamImageView.visibility = View.GONE
            characterFoamImageView.alpha = 0f
        }
        characterContainer.bringToFront()
        openToothContainer.bringChildToFront(characterContainer)
        characterContainer.invalidate()
        characterImageView.invalidate()
        characterFoamImageView.invalidate()
    }

    private fun applyViewBounds(
        view: View,
        width: Int,
        height: Int,
        left: Int,
        top: Int,
    ) {
        view.layoutParams = LayoutParams(width, height)
        val resolvedLeft = max(0, left)
        val resolvedTop = max(0, top)
        val widthSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY)
        val heightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        view.measure(widthSpec, heightSpec)
        view.layout(
            resolvedLeft,
            resolvedTop,
            resolvedLeft + width,
            resolvedTop + height,
        )
        view.x = resolvedLeft.toFloat()
        view.y = resolvedTop.toFloat()
    }

    private fun logArrowState(
        phase: String,
        currentStep: GuideStep?,
        drawableResId: Int? = null,
    ) {
        val drawable = arrowImageView.drawable
        Log.d(
            ARROW_DEBUG_TAG,
            "$phase step=${currentStep?.id} state=${currentStep?.toothState} target=${currentStep?.targetArea} " +
                "vis=${arrowImageView.visibility} alpha=${arrowImageView.alpha} rot=${arrowImageView.rotation} " +
                "x=${arrowImageView.x} y=${arrowImageView.y} w=${arrowImageView.width} h=${arrowImageView.height} " +
                "elev=${arrowImageView.elevation} tz=${arrowImageView.translationZ} " +
                "overlay=${toothOverlayContainer.width}x${toothOverlayContainer.height} " +
                "closedContainer=${closedToothContainer.visibility}/${closedToothContainer.width}x${closedToothContainer.height} " +
                "drawableRes=$drawableResId drawable=${drawable?.intrinsicWidth}x${drawable?.intrinsicHeight}",
        )
    }
}

private data class ClosedArrowFrame(
    val drawableResId: Int,
    val xRatio: Float,
    val yRatio: Float,
    val widthRatio: Float,
)

private enum class ClosedArrowStage {
    SCREEN_RIGHT,
    SCREEN_LEFT,
    CENTER,
    DONE,
}

private fun closedScreenLeftArea(): TargetArea = TargetArea.CLOSED_RIGHT

private fun closedScreenRightArea(): TargetArea = TargetArea.CLOSED_LEFT

private fun TargetArea.isOpenSideArea(): Boolean {
    return isLeftOpenSideArea() || isRightOpenSideArea()
}

private fun TargetArea.isOpenCenterArea(): Boolean {
    return this == TargetArea.OPEN_LOWER_CENTER_INNER || this == TargetArea.OPEN_UPPER_CENTER_INNER
}

private fun TargetArea.isLeftOpenSideArea(): Boolean {
    return this == TargetArea.OPEN_LOWER_LEFT_MOLAR || this == TargetArea.OPEN_UPPER_LEFT_MOLAR
}

private fun TargetArea.isRightOpenSideArea(): Boolean {
    return this == TargetArea.OPEN_LOWER_RIGHT_MOLAR || this == TargetArea.OPEN_UPPER_RIGHT_MOLAR
}

private fun TargetArea.isClosedSideArea(): Boolean {
    return this == TargetArea.CLOSED_LEFT || this == TargetArea.CLOSED_RIGHT
}

private fun TargetArea.isSideArea(): Boolean {
    return isOpenSideArea() || isClosedSideArea()
}

private fun Pair<Float, Float>.isCloseTo(other: Pair<Float, Float>, minDistance: Float): Boolean {
    val dx = first - other.first
    val dy = second - other.second
    return (dx * dx) + (dy * dy) < (minDistance * minDistance)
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

private fun List<Pair<Float, Float>>.averageCenter(): Pair<Float, Float> {
    if (isEmpty()) return 0f to 0f
    return (sumOf { it.first.toDouble() } / size).toFloat() to
        (sumOf { it.second.toDouble() } / size).toFloat()
}

enum class LegacyBrushZone {
    LEFT,
    CENTER,
    RIGHT,
}
