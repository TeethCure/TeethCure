package com.teethcure.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MouthZone { LEFT, CENTER, RIGHT }

enum class AppTab(val label: String) {
    WorldMap("World"),
    Brushing("Brush"),
    Collection("Collection"),
}

data class BrushingState(
    val targetCharacterId: Long,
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

data class CharacterCatalogState(
    val isLoading: Boolean = true,
    val characters: List<CharacterInfo> = emptyList(),
    val errorMessage: String? = null,
)

data class AppUiState(
    val selectedTab: AppTab = AppTab.WorldMap,
    val unlockedCharacterIds: Set<Long> = emptySet(),
    val brushing: BrushingState = BrushingState(targetCharacterId = -1L),
    val profileSelection: ProfileSelectionState = ProfileSelectionState(),
    val characterCatalog: CharacterCatalogState = CharacterCatalogState(),
    val selectedProfile: ProfileSummary? = null,
) {
    val targetCharacter: CharacterInfo?
        get() = characterCatalog.characters.firstOrNull { it.characterId == brushing.targetCharacterId }

    val hasCharacters: Boolean
        get() = characterCatalog.characters.isNotEmpty()

    val needsProfileSelection: Boolean
        get() = selectedProfile == null
}

class TeethCureViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val characterRepository: CharacterRepository = CharacterRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
        loadCharacters()
    }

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
                                errorMessage = throwable.message ?: "Failed to load profiles.",
                            ),
                        )
                    }
                }
        }
    }

    fun loadCharacters() {
        _uiState.update {
            it.copy(
                characterCatalog = it.characterCatalog.copy(
                    isLoading = true,
                    errorMessage = null,
                ),
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { characterRepository.fetchCharacters() }
                .onSuccess { characters ->
                    _uiState.update { state ->
                        val resolvedTargetId = resolveTargetCharacterId(
                            characters = characters,
                            currentTargetId = state.brushing.targetCharacterId,
                        )
                        state.copy(
                            characterCatalog = CharacterCatalogState(
                                isLoading = false,
                                characters = characters,
                            ),
                            brushing = state.brushing.copy(targetCharacterId = resolvedTargetId),
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            characterCatalog = it.characterCatalog.copy(
                                isLoading = false,
                                errorMessage = throwable.message ?: "Failed to load characters.",
                            ),
                        )
                    }
                }
        }
    }

    fun selectProfile(profile: ProfileSummary) {
        _uiState.update { it.copy(selectedProfile = profile) }
    }

    fun resetSelectedProfile() {
        _uiState.update { it.copy(selectedProfile = null) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun startSession() {
        _uiState.update { state ->
            if (state.selectedProfile == null || !state.hasCharacters || state.targetCharacter == null) return@update state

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
            if (next.complete) return@update onSuccess(state, next)
            if (next.elapsedSec >= GameCatalog.SESSION_DURATION_SEC) return@update onFailure(state, next)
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
        val nextTarget = nextLockedCharacter(state.characterCatalog.characters, unlocked) ?: brushing.targetCharacterId
        return state.copy(
            selectedTab = AppTab.WorldMap,
            unlockedCharacterIds = unlocked,
            brushing = brushing.copy(
                active = false,
                resultMessage = "Success! Purification ${brushing.purification}/3",
                targetCharacterId = nextTarget,
            ),
        )
    }

    private fun onFailure(state: AppUiState, brushing: BrushingState): AppUiState {
        return state.copy(
            selectedTab = AppTab.WorldMap,
            brushing = brushing.copy(
                active = false,
                resultMessage = "Time is up. Try the brushing mission again.",
            ),
        )
    }

    private fun nextLockedCharacter(characters: List<CharacterInfo>, unlocked: Set<Long>): Long? {
        return characters.firstOrNull { it.characterId !in unlocked }?.characterId
    }

    private fun currentExpectedZone(brushing: BrushingState): MouthZone {
        return when {
            !brushing.leftDone -> MouthZone.LEFT
            !brushing.centerDone -> MouthZone.CENTER
            else -> MouthZone.RIGHT
        }
    }

    private fun resolveTargetCharacterId(
        characters: List<CharacterInfo>,
        currentTargetId: Long,
    ): Long {
        if (characters.isEmpty()) return -1L
        if (characters.any { it.characterId == currentTargetId }) return currentTargetId
        return characters.firstOrNull { it.isDefault }?.characterId ?: characters.first().characterId
    }
}
