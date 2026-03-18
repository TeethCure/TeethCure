package com.teethcure.demo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MouthZone { LEFT, CENTER, RIGHT }

enum class AppTab(val label: String) {
    WorldMap("\uC6D4\uB4DC\uB9F5"),
    Brushing("\uC591\uCE58"),
    Collection("\uB3C4\uAC10"),
}

data class BrushingState(
    val targetCharacterId: String,
    val leftStrokes: Int = 0,
    val centerStrokes: Int = 0,
    val rightStrokes: Int = 0,
    val elapsedSec: Int = 0,
    val active: Boolean = false,
    val resultMessage: String? = null,
) {
    val leftDone: Boolean get() = leftStrokes >= GameCatalog.STROKES_PER_ZONE
    val centerDone: Boolean get() = centerStrokes >= GameCatalog.STROKES_PER_ZONE
    val rightDone: Boolean get() = rightStrokes >= GameCatalog.STROKES_PER_ZONE
    val purification: Int get() = listOf(leftDone, centerDone, rightDone).count { it }
    val complete: Boolean get() = purification == 3
}

data class ProfileSelectionState(
    val isLoading: Boolean = true,
    val profiles: List<ProfileSummary> = emptyList(),
    val errorMessage: String? = null,
) {
    val canCreateMore: Boolean get() = profiles.size < MAX_PROFILE_COUNT

    companion object {
        const val MAX_PROFILE_COUNT = 3
    }
}

data class AppUiState(
    val selectedTab: AppTab = AppTab.WorldMap,
    val unlockedCharacterIds: Set<String> = emptySet(),
    val brushing: BrushingState = BrushingState(targetCharacterId = GameCatalog.characters.first().id),
    val profileSelection: ProfileSelectionState = ProfileSelectionState(),
    val selectedProfile: ProfileSummary? = null,
    val instructionPage: Int? = null,
) {
    val targetCharacter: CharacterInfo =
        GameCatalog.characters.first { it.id == brushing.targetCharacterId }

    val needsProfileSelection: Boolean
        get() = selectedProfile == null

    val isShowingInstructions: Boolean
        get() = instructionPage != null
}

class TeethCureViewModel(
    application: Application,
    private val profileRepository: ProfileRepository,
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    constructor(application: Application) : this(
        application = application,
        profileRepository = ProfileRepository(),
    )

    fun loadProfiles() {
        _uiState.update {
            it.copy(
                profileSelection = it.profileSelection.copy(
                    isLoading = true,
                    errorMessage = null,
                ),
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { profileRepository.fetchProfiles() }
                .onSuccess { profiles ->
                    _uiState.update {
                        it.copy(
                            profileSelection = ProfileSelectionState(
                                isLoading = false,
                                profiles = profiles.take(ProfileSelectionState.MAX_PROFILE_COUNT),
                            ),
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            profileSelection = it.profileSelection.copy(
                                isLoading = false,
                                errorMessage = throwable.message
                                    ?: "\uD504\uB85C\uD544\uC744 \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4.",
                            ),
                        )
                    }
                }
        }
    }

    fun selectProfile(profile: ProfileSummary) {
        val initialInstructionPage = if (profile.isTutorialDone) null else 0

        _uiState.update {
            it.copy(
                selectedProfile = profile,
                instructionPage = initialInstructionPage,
            )
        }
    }

    fun resetSelectedProfile() {
        _uiState.update {
            it.copy(
                selectedProfile = null,
                instructionPage = null,
            )
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openInstructions() {
        _uiState.update { state ->
            if (state.selectedProfile == null) state else state.copy(instructionPage = 0)
        }
    }

    fun advanceInstruction() {
        val currentState = _uiState.value
        val currentPage = currentState.instructionPage ?: return

        if (currentPage < INSTRUCTION_PAGE_COUNT - 1) {
            _uiState.update { it.copy(instructionPage = currentPage + 1) }
            return
        }

        val selectedProfile = currentState.selectedProfile
        _uiState.update { it.copy(instructionPage = null) }

        if (selectedProfile == null || selectedProfile.isTutorialDone) return

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { profileRepository.completeTutorial(selectedProfile.id) }
                .onSuccess {
                    _uiState.update { state ->
                        val updatedProfile = state.selectedProfile?.takeIf { it.id == selectedProfile.id }?.copy(
                            isTutorialDone = true,
                        )

                        state.copy(
                            selectedProfile = updatedProfile ?: state.selectedProfile,
                            profileSelection = state.profileSelection.copy(
                                profiles = state.profileSelection.profiles.map { profile ->
                                    if (profile.id == selectedProfile.id) {
                                        profile.copy(isTutorialDone = true)
                                    } else {
                                        profile
                                    }
                                },
                            ),
                        )
                    }
                }
                .onFailure {
                    _uiState.update { state ->
                        state.copy(
                            brushing = state.brushing.copy(
                                resultMessage = "\uD29C\uD1A0\uB9AC\uC5BC \uC644\uB8CC \uC0C1\uD0DC\uB97C \uC11C\uBC84\uC5D0 \uC800\uC7A5\uD558\uC9C0 \uBABB\uD588\uC5B4\uC694.",
                            ),
                        )
                    }
                }
        }
    }

    fun startSession() {
        _uiState.update { state ->
            if (state.selectedProfile == null || state.isShowingInstructions) return@update state

            state.copy(
                selectedTab = AppTab.Brushing,
                brushing = BrushingState(
                    targetCharacterId = state.brushing.targetCharacterId,
                    active = true,
                ),
            )
        }
    }

    fun tickSession() {
        _uiState.update { state ->
            val brushing = state.brushing
            if (!brushing.active) return@update state

            val next = brushing.copy(
                elapsedSec = (brushing.elapsedSec + 1).coerceAtMost(GameCatalog.SESSION_DURATION_SEC),
            )
            if (next.complete) {
                return@update onSuccess(state, next)
            }
            if (next.elapsedSec >= GameCatalog.SESSION_DURATION_SEC) {
                return@update onFailure(state, next)
            }
            state.copy(brushing = next)
        }
    }

    fun applyStroke(zone: MouthZone) {
        _uiState.update { state ->
            val brushing = state.brushing
            if (!brushing.active) return@update state
            val expectedZone = currentExpectedZone(brushing)
            if (zone != expectedZone) return@update state

            val updated = when (zone) {
                MouthZone.LEFT -> brushing.copy(leftStrokes = (brushing.leftStrokes + 1).coerceAtMost(50))
                MouthZone.CENTER -> brushing.copy(centerStrokes = (brushing.centerStrokes + 1).coerceAtMost(50))
                MouthZone.RIGHT -> brushing.copy(rightStrokes = (brushing.rightStrokes + 1).coerceAtMost(50))
            }

            if (updated.complete) onSuccess(state, updated) else state.copy(brushing = updated)
        }
    }

    fun resetResultMessage() {
        _uiState.update { it.copy(brushing = it.brushing.copy(resultMessage = null)) }
    }

    private fun onSuccess(state: AppUiState, brushing: BrushingState): AppUiState {
        val unlocked = state.unlockedCharacterIds + brushing.targetCharacterId
        val nextTarget = nextLockedCharacter(unlocked) ?: brushing.targetCharacterId
        return state.copy(
            selectedTab = AppTab.WorldMap,
            unlockedCharacterIds = unlocked,
            brushing = brushing.copy(
                active = false,
                resultMessage = "\uC591\uCE58 \uC131\uACF5! \uC815\uD654 \uB2E8\uACC4 ${brushing.purification}/3",
                targetCharacterId = nextTarget,
            ),
        )
    }

    private fun onFailure(state: AppUiState, brushing: BrushingState): AppUiState {
        return state.copy(
            selectedTab = AppTab.WorldMap,
            brushing = brushing.copy(
                active = false,
                resultMessage = "\uC591\uCE58\uAC00 \uC885\uB8CC\uB410\uC5B4\uC694. \uD654\uBA74 \uC18D \uC548\uB0B4\uB97C \uB2E4\uC2DC \uD655\uC778\uD558\uACE0 \uC7AC\uB3C4\uC804\uD574 \uBCF4\uC138\uC694.",
            ),
        )
    }

    private fun nextLockedCharacter(unlocked: Set<String>): String? {
        return GameCatalog.characters.firstOrNull { it.id !in unlocked }?.id
    }

    private fun currentExpectedZone(brushing: BrushingState): MouthZone {
        return when {
            !brushing.leftDone -> MouthZone.LEFT
            !brushing.centerDone -> MouthZone.CENTER
            else -> MouthZone.RIGHT
        }
    }

    private companion object {
        const val INSTRUCTION_PAGE_COUNT = 5
    }
}
