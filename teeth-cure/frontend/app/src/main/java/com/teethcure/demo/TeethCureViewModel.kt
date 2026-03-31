package com.teethcure.demo

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

enum class MouthZone { LEFT, CENTER, RIGHT }

sealed class BrushingResult {
    data class Success(val unlockedCharacterId: Long? = null) : BrushingResult()
    object Failure : BrushingResult()
}

sealed class PhotoFlowState {
    object Idle : PhotoFlowState()
    data class Story(val character: CharacterInfo, val videoUrl: String?) : PhotoFlowState()
    data class Camera(val character: CharacterInfo) : PhotoFlowState()
}

enum class AppTab(val label: String) {
    Main("메인"),
    MyPage("마이페이지"),
    WorldMap("\uC6D4\uB4DC\uB9F5"),
    Brushing("\uC591\uCE58"),
    Collection("\uB3C4\uAC10"),
}

enum class AuthMode {
    LOGIN,
    SIGNUP,
}

data class BrushingState(
    val targetCharacterId: Long,
    val sessionId: Long = 0L,
    val leftStrokes: Int = 0,
    val rightStrokes: Int = 0,
    val elapsedSec: Int = 0,
    val active: Boolean = false,
    val isPreparing: Boolean = false,
    val guideCharacterId: Long = -1L,
    val guideCharacterImageUrl: String? = null,
    val guideCharacterSilhouette: Boolean = false,
    val resultMessage: String? = null,
) {
    val leftDone: Boolean get() = leftStrokes >= GameCatalog.STROKES_PER_ZONE
    val rightDone: Boolean get() = rightStrokes >= GameCatalog.STROKES_PER_ZONE
    val purification: Int get() = listOf(leftDone, rightDone).count { it }
    val complete: Boolean get() = purification == 2
}

data class ProfileSelectionState(
    val isLoading: Boolean = true,
    val profiles: List<ProfileSummary> = emptyList(),
    val errorMessage: String? = null,
    val isCreateDialogVisible: Boolean = false,
    val isCreating: Boolean = false,
    val createErrorMessage: String? = null,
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
    val selectedTab: AppTab = AppTab.Main,
    val unlockedCharacterIds: Set<Long> = emptySet(),
    val availableRegionIds: Set<Long> = emptySet(),
    val selectedMainCharacterId: Long = -1L,
    val isUpdatingMainCharacter: Boolean = false,
    val brushing: BrushingState = BrushingState(targetCharacterId = -1L),
    val brushingResult: BrushingResult? = null,
    val pendingBrushingResult: BrushingResult? = null,
    val isGargling: Boolean = false,
    val profileSelection: ProfileSelectionState = ProfileSelectionState(),
    val characterCatalog: CharacterCatalogState = CharacterCatalogState(),
    val selectedProfile: ProfileSummary? = null,
    val instructionPage: Int? = null,
    val isLoggedIn: Boolean = false,
    val authMode: AuthMode = AuthMode.LOGIN,
    val loginUserId: String = "",
    val loginPassword: String = "",
    val isLoggingIn: Boolean = false,
    val loginErrorMessage: String? = null,
    val signupUserId: String = "",
    val signupPassword: String = "",
    val signupPasswordConfirm: String = "",
    val isSigningUp: Boolean = false,
    val signupErrorMessage: String? = null,
    val signupSuccessMessage: String? = null,
    val accessToken: String? = null,
    val mainCharacterUpdateMessage: String? = null,
    val photoFlow: PhotoFlowState = PhotoFlowState.Idle,
    val brushingLogDates: Set<java.time.LocalDate> = emptySet(),
) {
    val mainCharacter: CharacterInfo?
        get() = characterCatalog.characters.firstOrNull { it.characterId == selectedMainCharacterId }

    val targetCharacter: CharacterInfo?
        get() = characterCatalog.characters.firstOrNull { it.characterId == brushing.targetCharacterId }

    val hasCharacters: Boolean
        get() = characterCatalog.characters.isNotEmpty()

    val needsProfileSelection: Boolean
        get() = selectedProfile == null && isLoggedIn

    val isShowingInstructions: Boolean
        get() = instructionPage != null
}

private class InstructionPreferenceRepository(context: Context) {
    private val preferences =
        context.getSharedPreferences("instruction_preferences", Context.MODE_PRIVATE)

    fun shouldShowInstructions(profileId: Long): Boolean {
        return !preferences.getBoolean(seenKey(profileId), false)
    }

    fun markInstructionsSeen(profileId: Long) {
        preferences.edit().putBoolean(seenKey(profileId), true).apply()
    }

    private fun seenKey(profileId: Long): String = "profile_${profileId}_instructions_seen"
}

private class AccessTokenRepository(context: Context) {
    private val preferences =
        context.getSharedPreferences("auth_preferences", Context.MODE_PRIVATE)

    fun getAccessToken(): String? = preferences.getString(ACCESS_TOKEN_KEY, null)

    fun saveAccessToken(token: String) {
        preferences.edit().putString(ACCESS_TOKEN_KEY, token).apply()
    }

    fun clearAccessToken() {
        preferences.edit().remove(ACCESS_TOKEN_KEY).apply()
    }

    private companion object {
        const val ACCESS_TOKEN_KEY = "access_token"
    }
}

private class ProfileBirthDateCache(context: Context) {
    private val preferences =
        context.getSharedPreferences("profile_birthdate_cache", Context.MODE_PRIVATE)

    fun save(profileId: Long, birthDate: String) {
        preferences.edit().putString(key(profileId), birthDate).apply()
    }

    fun get(profileId: Long): String? = preferences.getString(key(profileId), null)

    private fun key(profileId: Long): String = "profile_${profileId}_birthdate"
}

private class SelectedCharacterRepository(context: Context) {
    private val preferences =
        context.getSharedPreferences("selected_character_preferences", Context.MODE_PRIVATE)

    fun getSelectedCharacterId(profileId: Long): Long? {
        if (!preferences.contains(key(profileId))) return null
        return preferences.getLong(key(profileId), -1L).takeIf { it > 0L }
    }

    fun saveSelectedCharacterId(
        profileId: Long,
        characterId: Long,
    ) {
        preferences.edit().putLong(key(profileId), characterId).apply()
    }

    private fun key(profileId: Long): String = "profile_${profileId}_selected_character_id"
}

class TeethCureViewModel(
    application: Application,
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val characterRepository: CharacterRepository = CharacterRepository(),
) : AndroidViewModel(application) {
    private val instructionPreferenceRepository =
        InstructionPreferenceRepository(application.applicationContext)
    private val accessTokenRepository =
        AccessTokenRepository(application.applicationContext)
    private val selectedCharacterRepository =
        SelectedCharacterRepository(application.applicationContext)
    private val profileBirthDateCache =
        ProfileBirthDateCache(application.applicationContext)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var pendingPhotoFile: java.io.File? = null
    private val characterLoadGeneration = AtomicLong(0L)

    fun onPhotoCaptured(file: java.io.File) {
        pendingPhotoFile = file
    }

    init {
        val savedAccessToken = accessTokenRepository.getAccessToken()
        profileRepository.updateAccessToken(savedAccessToken)
        characterRepository.updateAccessToken(savedAccessToken)

        if (!savedAccessToken.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    accessToken = savedAccessToken,
                )
            }
            loadProfiles()
            loadCharacters()
        } else {
            _uiState.update {
                it.copy(
                    profileSelection = it.profileSelection.copy(isLoading = false),
                )
            }
            loadCharacters()
        }
    }

    constructor(application: Application) : this(
        application = application,
        profileRepository = ProfileRepository(),
        characterRepository = CharacterRepository(),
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
                    val mergedProfiles = profiles.map { profile ->
                        if (profile.birthDate.isNullOrBlank()) {
                            val cached = profileBirthDateCache.get(profile.id)
                            if (cached != null) profile.copy(birthDate = cached) else profile
                        } else {
                            profileBirthDateCache.save(profile.id, profile.birthDate)
                            profile
                        }
                    }
                    _uiState.update {
                        it.copy(
                            profileSelection = ProfileSelectionState(
                                isLoading = false,
                                profiles = mergedProfiles.take(ProfileSelectionState.MAX_PROFILE_COUNT),
                            ),
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            profileSelection = it.profileSelection.copy(
                                isLoading = false,
                                errorMessage = throwable.message ?: "프로필을 불러오지 못했습니다.",
                            ),
                        )
                    }
                }
        }
    }

    fun loadCharacters() {
        val requestGeneration = characterLoadGeneration.incrementAndGet()
        val profileSnapshot = _uiState.value.selectedProfile
        val accessTokenSnapshot = _uiState.value.accessToken
        _uiState.update {
            it.copy(
                characterCatalog = it.characterCatalog.copy(
                    isLoading = true,
                    errorMessage = null,
                ),
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val characters = characterRepository.fetchCharacters()
                val selectedProfile = _uiState.value.selectedProfile
                val isDebugAllProfile = BuildConfig.DEBUG && _uiState.value.accessToken == "debug-all-token"
                val unlockedCharacterIds = if (isDebugAllProfile) {
                    characters.map { it.characterId }.toSet()
                } else {
                    selectedProfile
                        ?.let { profile -> characterRepository.fetchUnlockedCharacterIds(profile.id) }
                        ?: setOf(GameCatalog.DEFAULT_MAIN_CHARACTER_ID)
                }
                val availableRegionIds = if (isDebugAllProfile) {
                    GameCatalog.regions.mapTo(linkedSetOf()) { it.id }
                } else {
                    selectedProfile
                        ?.let { profile -> characterRepository.fetchAvailableRegionIds(profile.id) }
                        ?: linkedSetOf(GameCatalog.regions.firstOrNull()?.id ?: 1L)
                }
                val serverSelectedMainCharacterId = selectedProfile
                    ?.let { profile -> characterRepository.fetchSelectedMainCharacterId(profile.id) }
                Triple(
                    characters,
                    unlockedCharacterIds,
                    serverSelectedMainCharacterId to availableRegionIds,
                )
            }
                .onSuccess { (characters, unlockedCharacterIds, selectionAndRegions) ->
                    _uiState.update { state ->
                        val (serverSelectedMainCharacterId, availableRegionIds) = selectionAndRegions
                        val resolvedUnlockedCharacterIds = (unlockedCharacterIds + GameCatalog.DEFAULT_MAIN_CHARACTER_ID)
                            .map { it.toLong() }
                            .filter { unlockedId -> characters.any { it.characterId == unlockedId } }
                            .toSet()
                        val unlockedRegionIds = characters
                            .asSequence()
                            .filter { it.characterId in resolvedUnlockedCharacterIds }
                            .map { it.regionId }
                            .toCollection(linkedSetOf())
                        val resolvedAvailableRegionIds = (
                            availableRegionIds +
                                unlockedRegionIds +
                                setOf(GameCatalog.regions.firstOrNull()?.id ?: 1L)
                            )
                            .filter { regionId -> GameCatalog.regionById(regionId) != null }
                            .toCollection(linkedSetOf())
                        val resolvedMainCharacterId = resolveMainCharacterId(
                            characters = characters,
                            unlockedCharacterIds = resolvedUnlockedCharacterIds,
                            serverMainCharacterId = serverSelectedMainCharacterId,
                            currentMainCharacterId = state.selectedMainCharacterId,
                            selectedProfile = state.selectedProfile,
                        )
                        state.selectedProfile
                            ?.takeIf { resolvedMainCharacterId > 0L }
                            ?.let { selectedCharacterRepository.saveSelectedCharacterId(it.id, resolvedMainCharacterId) }
                        state.copy(
                            characterCatalog = CharacterCatalogState(
                                isLoading = false,
                                characters = characters,
                            ),
                            unlockedCharacterIds = resolvedUnlockedCharacterIds,
                            availableRegionIds = resolvedAvailableRegionIds,
                            selectedMainCharacterId = resolvedMainCharacterId,
                            brushing = state.brushing.copy(
                                targetCharacterId = resolveBrushingCharacterId(
                                    characters = characters,
                                    currentTargetId = state.brushing.targetCharacterId,
                                    selectedMainCharacterId = resolvedMainCharacterId,
                                ),
                            ),
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        if (characterLoadGeneration.get() != requestGeneration ||
                            it.selectedProfile?.id != profileSnapshot?.id
                        ) {
                            return@update it
                        }
                        it.copy(
                            characterCatalog = it.characterCatalog.copy(
                                isLoading = false,
                                errorMessage = throwable.message
                                    ?: "\uD504\uB85C\uD544\uC744 \uBD88\uB7EC\uC624\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4.",
                            ),
                        )
                    }
                }
        }
    }

    fun updateLoginUserId(value: String) {
        _uiState.update {
            it.copy(
                loginUserId = value,
                loginErrorMessage = null,
                signupSuccessMessage = null,
            )
        }
    }

    fun updateLoginPassword(value: String) {
        _uiState.update { it.copy(loginPassword = value, loginErrorMessage = null) }
    }

    fun showLogin() {
        _uiState.update {
            it.copy(
                authMode = AuthMode.LOGIN,
                loginErrorMessage = null,
                signupErrorMessage = null,
            )
        }
    }

    fun showSignup() {
        _uiState.update {
            it.copy(
                authMode = AuthMode.SIGNUP,
                loginErrorMessage = null,
                signupErrorMessage = null,
                signupSuccessMessage = null,
            )
        }
    }

    fun updateSignupUserId(value: String) {
        _uiState.update {
            it.copy(
                signupUserId = value,
                signupErrorMessage = null,
                signupSuccessMessage = null,
            )
        }
    }

    fun updateSignupPassword(value: String) {
        _uiState.update {
            it.copy(
                signupPassword = value,
                signupErrorMessage = null,
                signupSuccessMessage = null,
            )
        }
    }

    fun updateSignupPasswordConfirm(value: String) {
        _uiState.update {
            it.copy(
                signupPasswordConfirm = value,
                signupErrorMessage = null,
                signupSuccessMessage = null,
            )
        }
    }

    fun login() {
        val userId = _uiState.value.loginUserId.trim()
        val password = _uiState.value.loginPassword
        if (userId.isEmpty() || password.isEmpty()) {
            _uiState.update {
                it.copy(
                    loginErrorMessage = "아이디와 비밀번호를 모두 입력해 주세요.",
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoggingIn = true,
                loginErrorMessage = null,
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            // 개발 중 백엔드가 없을 때 임시로 로그인 우회 코드
            if (BuildConfig.DEBUG && userId == "dev" && password == "dev") {
                profileRepository.updateAccessToken("debug-token")
                characterRepository.updateAccessToken("debug-token")
                accessTokenRepository.saveAccessToken("debug-token")
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isLoggingIn = false,
                        accessToken = "debug-token",
                    )
                }
                loadProfiles()
                loadCharacters()
                return@launch
            }
            if (BuildConfig.DEBUG && userId == "all" && password == "all") {
                profileRepository.updateAccessToken("debug-all-token")
                characterRepository.updateAccessToken("debug-all-token")
                accessTokenRepository.saveAccessToken("debug-all-token")
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isLoggingIn = false,
                        accessToken = "debug-all-token",
                    )
                }
                loadProfiles()
                loadCharacters()
                return@launch
            }

            runCatching { profileRepository.login(userId = userId, password = password) }
                .onSuccess { loginResponse ->
                    profileRepository.updateAccessToken(loginResponse.accessToken)
                    characterRepository.updateAccessToken(loginResponse.accessToken)
                    accessTokenRepository.saveAccessToken(loginResponse.accessToken)
                    _uiState.update {
                        it.copy(
                            isLoggedIn = true,
                            isLoggingIn = false,
                            accessToken = loginResponse.accessToken,
                        )
                    }
                    loadProfiles()
                    loadCharacters()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginErrorMessage = throwable.message ?: "로그인에 실패했습니다.",
                        )
                    }
                }
        }
    }

    fun signup() {
        val state = _uiState.value
        val userId = state.signupUserId.trim()
        val password = state.signupPassword
        val passwordConfirm = state.signupPasswordConfirm

        when {
            userId.isEmpty() || password.isEmpty() || passwordConfirm.isEmpty() -> {
                _uiState.update {
                    it.copy(signupErrorMessage = "아이디, 비밀번호, 비밀번호 확인을 모두 입력해 주세요.")
                }
                return
            }

            password != passwordConfirm -> {
                _uiState.update {
                    it.copy(signupErrorMessage = "비밀번호와 비밀번호 확인이 일치하지 않습니다.")
                }
                return
            }
        }

        _uiState.update {
            it.copy(
                isSigningUp = true,
                signupErrorMessage = null,
                signupSuccessMessage = null,
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { profileRepository.signup(userId = userId, password = password) }
                .onSuccess { signupResponse ->
                    _uiState.update {
                        it.copy(
                            authMode = AuthMode.LOGIN,
                            loginUserId = userId,
                            loginPassword = "",
                            isSigningUp = false,
                            signupUserId = "",
                            signupPassword = "",
                            signupPasswordConfirm = "",
                            signupErrorMessage = null,
                            signupSuccessMessage = "회원가입이 완료되었습니다. 계정 ID: ${signupResponse.accountId}",
                        )
                    }
                    _uiState.update {
                        it.copy(signupSuccessMessage = "회원가입이 완료되었습니다. 로그인해 주세요.")
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSigningUp = false,
                            signupErrorMessage = throwable.message ?: "회원가입에 실패했습니다.",
                        )
                    }
                }
        }
    }

    fun logout() {
        profileRepository.updateAccessToken(null)
        accessTokenRepository.clearAccessToken()
        _uiState.update {
            AppUiState(
                authMode = AuthMode.LOGIN,
            )
        }
    }

    fun updateProfile(name: String, birthDate: String, onResult: (Boolean, String) -> Unit) {
        val profileId = _uiState.value.selectedProfile?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updated = profileRepository.updateProfile(profileId, name, birthDate)
                val resolvedBirthDate = updated.birthDate?.takeIf { it.isNotBlank() } ?: birthDate
                profileBirthDateCache.save(profileId, resolvedBirthDate)
                _uiState.update { state ->
                    state.copy(
                        selectedProfile = state.selectedProfile?.copy(
                            name = updated.name,
                            birthDate = resolvedBirthDate,
                        ),
                    )
                }
                onResult(true, "프로필이 수정되었습니다.")
            } catch (e: Exception) {
                onResult(false, e.message ?: "프로필 수정에 실패했습니다.")
            }
        }
    }

    fun selectProfile(profile: ProfileSummary) {
        profile.birthDate?.takeIf { it.isNotBlank() }?.let { profileBirthDateCache.save(profile.id, it) }
        val initialInstructionPage =
            if (instructionPreferenceRepository.shouldShowInstructions(profile.id)) 0 else null

        _uiState.update {
            val isSwitch = it.selectedProfile != null
            it.copy(
                selectedTab = if (isSwitch) it.selectedTab else AppTab.Main,
                selectedMainCharacterId = -1L,
                selectedProfile = profile,
                instructionPage = initialInstructionPage,
                brushing = BrushingState(targetCharacterId = -1L),
            )
        }

        loadCharacters()
        syncSelectedCharacterForProfile(profile)
    }

    fun openCreateProfileDialog() {
        _uiState.update { state ->
            if (!state.profileSelection.canCreateMore) {
                state
            } else {
                state.copy(
                    profileSelection = state.profileSelection.copy(
                        isCreateDialogVisible = true,
                        createErrorMessage = null,
                    ),
                )
            }
        }
    }

    fun dismissCreateProfileDialog() {
        _uiState.update { state ->
            state.copy(
                profileSelection = state.profileSelection.copy(
                    isCreateDialogVisible = false,
                    isCreating = false,
                    createErrorMessage = null,
                ),
            )
        }
    }

    fun clearCreateProfileError() {
        _uiState.update { state ->
            state.copy(
                profileSelection = state.profileSelection.copy(
                    createErrorMessage = null,
                ),
            )
        }
    }

    fun createProfile(
        name: String,
        birthDate: String,
    ) {
        val trimmedName = name.trim()
        val trimmedBirthDate = birthDate.trim()

        when {
            trimmedName.isBlank() -> {
                updateCreateError("\uC774\uB984\uC744 \uC785\uB825\uD574 \uC8FC\uC138\uC694.")
                return
            }

            !trimmedBirthDate.matches(Regex("""\d{4}-\d{2}-\d{2}""")) -> {
                updateCreateError("\uC0DD\uB144\uC6D4\uC77C\uC740 YYYY-MM-DD \uD615\uC2DD\uC73C\uB85C \uC785\uB825\uD574 \uC8FC\uC138\uC694.")
                return
            }
        }

        _uiState.update { state ->
            state.copy(
                profileSelection = state.profileSelection.copy(
                    isCreating = true,
                    createErrorMessage = null,
                ),
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { profileRepository.createProfile(name = trimmedName, birthDate = trimmedBirthDate) }
                .onSuccess { createdProfile ->
                    createdProfile.birthDate?.let { profileBirthDateCache.save(createdProfile.id, it) }
                    val initialInstructionPage =
                        if (instructionPreferenceRepository.shouldShowInstructions(createdProfile.id)) 0 else null

                    _uiState.update { state ->
                        val updatedProfiles = (state.profileSelection.profiles + createdProfile)
                            .distinctBy { it.id }
                            .take(ProfileSelectionState.MAX_PROFILE_COUNT)

                        state.copy(
                            selectedTab = AppTab.Main,
                            selectedMainCharacterId = -1L,
                            selectedProfile = createdProfile,
                            instructionPage = initialInstructionPage,
                            brushing = BrushingState(targetCharacterId = -1L),
                            profileSelection = state.profileSelection.copy(
                                profiles = updatedProfiles,
                                isCreateDialogVisible = false,
                                isCreating = false,
                                createErrorMessage = null,
                            ),
                        )
                    }
                    loadCharacters()
                    syncSelectedCharacterForProfile(createdProfile)
                }
                .onFailure { throwable ->
                    updateCreateError(
                        throwable.message
                            ?: "\uD504\uB85C\uD544 \uC0DD\uC131\uC5D0 \uC2E4\uD328\uD588\uC2B5\uB2C8\uB2E4.",
                    )
                }
        }
    }

    fun resetSelectedProfile() {
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Main,
                selectedMainCharacterId = -1L,
                selectedProfile = null,
                instructionPage = null,
                brushing = BrushingState(targetCharacterId = -1L),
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
        _uiState.update { state ->
            val currentPage = state.instructionPage ?: return@update state
            val selectedProfile = state.selectedProfile

            if (currentPage >= INSTRUCTION_PAGE_COUNT - 1) {
                if (selectedProfile != null) {
                    instructionPreferenceRepository.markInstructionsSeen(selectedProfile.id)
                }
                state.copy(instructionPage = null)
            } else {
                state.copy(instructionPage = currentPage + 1)
            }
        }
    }

    fun startSession() {
        val state = _uiState.value
        val profile = state.selectedProfile ?: return
        val mainCharacter = state.mainCharacter ?: return
        if (state.isShowingInstructions || !state.hasCharacters) return

        _uiState.update {
            it.copy(
                selectedTab = AppTab.Brushing,
                brushing = it.brushing.copy(
                    targetCharacterId = state.selectedMainCharacterId,
                    isPreparing = true,
                    active = false,
                    resultMessage = null,
                ),
                brushingResult = null,
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            val readyInfo = runCatching {
                characterRepository.fetchBrushingReady(profile.id)
            }.getOrNull()

            // TODO: canRescue 검증 완료 후 조건 복구 -> readyInfo?.canRescue == true && ...
            val guideCharacterId = readyInfo?.rescueCharacterId ?: mainCharacter.characterId
            val guideCharacterImageUrl = readyInfo?.rescueCharacterMainImageUrl
                ?: readyInfo?.mainCharacterMainImageUrl
                ?: mainCharacter.imageUrl
            val isSilhouette = readyInfo?.rescueCharacterId != null

            val targetCharacterId = readyInfo?.rescueCharacterId ?: state.selectedMainCharacterId

            _uiState.update {
                it.copy(
                    selectedTab = AppTab.Brushing,
                    brushing = BrushingState(
                        targetCharacterId = targetCharacterId,
                        sessionId = System.currentTimeMillis(),
                        active = true,
                        isPreparing = false,
                        guideCharacterId = guideCharacterId,
                        guideCharacterImageUrl = guideCharacterImageUrl,
                        guideCharacterSilhouette = isSilhouette,
                    ),
                )
            }
        }
    }

    fun tickSession() {
        _uiState.update { state ->
            val brushing = state.brushing
            if (!brushing.active) return@update state

            val next = brushing.copy(
                elapsedSec = (brushing.elapsedSec + 1).coerceAtMost(GameCatalog.SESSION_DURATION_SEC),
            )
            if (next.elapsedSec >= GameCatalog.SESSION_DURATION_SEC) {
                val resultState = if (next.complete) onSuccess(state, next) else onFailure(state, next)
                submitBrushingResult(state, next)
                // 결과 화면 진입 전, 공통으로 가글 애니메이션 화면을 먼저 표시
                return@update resultState.copy(
                    brushingResult = null,
                    pendingBrushingResult = resultState.brushingResult,
                    isGargling = true,
                )
            }
            state.copy(brushing = next)
        }
    }

    private fun submitBrushingResult(state: AppUiState, brushing: BrushingState) {
        val profileId = state.selectedProfile?.id ?: return
        android.util.Log.d("BrushingSubmit", "profileId=$profileId, characterId=${brushing.targetCharacterId}")
        val photoFile = pendingPhotoFile.also { pendingPhotoFile = null }
        val token = state.accessToken
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = characterRepository.submitBrushingResult(
                    profileId = profileId,
                    characterId = brushing.targetCharacterId,
                    durationSec = brushing.elapsedSec,
                    purificationPercent = (brushing.purification * 100 / 2).coerceAtLeast(1),
                )
                android.util.Log.d("BrushingSubmit", "rewardAvailable=${response.rewardAvailable}, targetCharacterId=${brushing.targetCharacterId}")
                // TODO: rewardAvailable 검증 완료 후 아래 조건 복구 -> if (response.rewardAvailable)
                run {
                    _uiState.update { state ->
                        val pending = (state.pendingBrushingResult as? BrushingResult.Success)
                            ?.copy(unlockedCharacterId = brushing.targetCharacterId)
                        val result = (state.brushingResult as? BrushingResult.Success)
                            ?.copy(unlockedCharacterId = brushing.targetCharacterId)
                        state.copy(
                            unlockedCharacterIds = state.unlockedCharacterIds + brushing.targetCharacterId,
                            pendingBrushingResult = pending ?: state.pendingBrushingResult,
                            brushingResult = result ?: state.brushingResult,
                        )
                    }
                }
                val logId = response.brushingLogId
                android.util.Log.d("PhotoUpload", "brushingLogId=$logId, photoFile=${photoFile?.path}")
                if (photoFile != null && logId != null) {
                    val repo = com.teethcure.demo.photo.PhotoApiRepository(BuildConfig.PROFILE_API_BASE_URL, token)
                    val result = repo.uploadPhoto(photoFile, profileId, logId)
                    android.util.Log.d("PhotoUpload", "uploadPhoto result=$result")
                }
            } catch (e: Exception) {
                android.util.Log.e("PhotoUpload", "submitBrushingResult failed: ${e.message}", e)
            }
        }
    }

    fun applyStroke(zone: MouthZone) {
        _uiState.update { state ->
            val brushing = state.brushing
            if (!brushing.active) return@update state

            val updated = when (zone) {
                MouthZone.LEFT -> brushing.copy(leftStrokes = (brushing.leftStrokes + 1).coerceAtMost(50))
                MouthZone.CENTER -> brushing
                MouthZone.RIGHT -> brushing.copy(rightStrokes = (brushing.rightStrokes + 1).coerceAtMost(50))
            }
            // applyStroke 에서는 onSuccess를 호출하지 않음 - tickSession에서만 호출해 분기 시점 변경
            state.copy(brushing = updated)
        }
    }

    // 가글 애니메이션 완료 → 성공/실패 결과 화면으로 전환
    fun finishGargle() {
        _uiState.update {
            it.copy(
                isGargling = false,
                brushingResult = it.pendingBrushingResult,
                pendingBrushingResult = null,
            )
        }
    }

    // 결과 모두 본 다음, Main 화면으로 돌아가기
    fun dismissBrushingResult() {
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Main,
                brushingResult = null,
            )
        }
    }

    // 포토 플로우: 성공 화면 → 스토리 → 카메라
    fun startPhotoFlow(character: CharacterInfo) {
        val profileId = _uiState.value.selectedProfile?.id ?: return
        _uiState.update { it.copy(brushingResult = null) }
        viewModelScope.launch(Dispatchers.IO) {
            val videoUrl = runCatching {
                characterRepository.fetchCharacterCollectionDetail(profileId, character.characterId)
                    .characterStoryVideoUrl
            }.getOrNull()
            _uiState.update {
                it.copy(photoFlow = PhotoFlowState.Story(character = character, videoUrl = videoUrl))
            }
        }
    }

    fun proceedToPhotoCamera() {
        val story = _uiState.value.photoFlow as? PhotoFlowState.Story ?: return
        _uiState.update { it.copy(photoFlow = PhotoFlowState.Camera(story.character)) }
    }

    fun finishPhotoFlow() {
        _uiState.update { it.copy(photoFlow = PhotoFlowState.Idle, selectedTab = AppTab.MyPage) }
    }

    fun uploadCharacterPhoto(file: java.io.File) {
        val state = _uiState.value
        val profileId = state.selectedProfile?.id ?: return
        val token = state.accessToken
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val repo = com.teethcure.demo.photo.PhotoApiRepository(BuildConfig.PROFILE_API_BASE_URL, token)
                repo.uploadPhoto(file, profileId, brushingLogId = 0L)
            }.onSuccess {
                android.util.Log.d("CharacterPhoto", "기념 사진 업로드 완료: ${it?.photoId}")
            }.onFailure {
                android.util.Log.e("CharacterPhoto", "기념 사진 업로드 실패: ${it.message}", it)
            }
        }
    }

    fun resetMainCharacterUpdateMessage() {
        _uiState.update { it.copy(mainCharacterUpdateMessage = null) }
    }

    private fun onSuccess(state: AppUiState, brushing: BrushingState): AppUiState {
        return state.copy(
            brushing = brushing.copy(
                active = false,
                isPreparing = false,
                resultMessage = "\uC591\uCE58 \uC131\uACF5! \uC815\uD654 \uB2E8\uACC4 ${brushing.purification}/3",
                targetCharacterId = state.selectedMainCharacterId,
            ),
            brushingResult = BrushingResult.Success(unlockedCharacterId = null),
        )
    }

    private fun onFailure(state: AppUiState, brushing: BrushingState): AppUiState {
        return state.copy(
            brushingResult = BrushingResult.Failure,
            selectedTab = AppTab.Main,
            brushing = brushing.copy(
                active = false,
                isPreparing = false,
                resultMessage = "\uC591\uCE58\uAC00 \uC885\uB8CC\uB410\uC5B4\uC694. \uD654\uBA74 \uC18D \uC548\uB0B4\uB97C \uB2E4\uC2DC \uD655\uC778\uD558\uACE0 \uC7AC\uB3C4\uC804\uD574 \uBCF4\uC138\uC694.",
            ),
        )
    }

    fun selectMainCharacter(characterId: Long) {
        val state = _uiState.value
        val profile = state.selectedProfile ?: return
        val character = state.characterCatalog.characters.firstOrNull { it.characterId == characterId } ?: return
        val previousCharacterId = state.selectedMainCharacterId
        if (character.characterId !in state.unlockedCharacterIds || previousCharacterId == characterId) return

        _uiState.update {
            it.copy(
                selectedMainCharacterId = characterId,
                selectedTab = AppTab.Main,
                isUpdatingMainCharacter = true,
                mainCharacterUpdateMessage = null,
            )
        }
        selectedCharacterRepository.saveSelectedCharacterId(profile.id, characterId)

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                characterRepository.selectCharacter(
                    profileId = profile.id,
                    characterId = characterId,
                )
            }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isUpdatingMainCharacter = false,
                            mainCharacterUpdateMessage = "메인 캐릭터가 변경되었어요.",
                        )
                    }
                }
                .onFailure { throwable ->
                    selectedCharacterRepository.saveSelectedCharacterId(profile.id, previousCharacterId)
                    _uiState.update {
                        it.copy(
                            selectedMainCharacterId = previousCharacterId,
                            isUpdatingMainCharacter = false,
                            mainCharacterUpdateMessage = throwable.message
                                ?: "메인 캐릭터 변경에 실패했어요. 다시 시도해 주세요.",
                        )
                    }
                }
        }
    }

    private fun resolveMainCharacterId(
        characters: List<CharacterInfo>,
        unlockedCharacterIds: Set<Long>,
        serverMainCharacterId: Long?,
        currentMainCharacterId: Long,
        selectedProfile: ProfileSummary?,
    ): Long {
        if (characters.isEmpty()) return -1L
        if (serverMainCharacterId != null &&
            serverMainCharacterId in unlockedCharacterIds &&
            characters.any { it.characterId == serverMainCharacterId }
        ) {
            return serverMainCharacterId
        }
        if (currentMainCharacterId in unlockedCharacterIds &&
            characters.any { it.characterId == currentMainCharacterId }
        ) {
            return currentMainCharacterId
        }

        val savedCharacterId = selectedProfile
            ?.let { selectedCharacterRepository.getSelectedCharacterId(it.id) }
            ?.takeIf { savedId ->
                savedId in unlockedCharacterIds && characters.any { it.characterId == savedId }
            }
        if (savedCharacterId != null) return savedCharacterId

        return characters.firstOrNull { it.characterId == GameCatalog.DEFAULT_MAIN_CHARACTER_ID }?.characterId
            ?.takeIf { it in unlockedCharacterIds }
            ?: characters.firstOrNull { it.isDefault && it.characterId in unlockedCharacterIds }?.characterId
            ?: characters.firstOrNull { it.characterId in unlockedCharacterIds }?.characterId
            ?: -1L
    }

    private fun resolveBrushingCharacterId(
        characters: List<CharacterInfo>,
        currentTargetId: Long,
        selectedMainCharacterId: Long,
    ): Long {
        if (characters.any { it.characterId == currentTargetId }) return currentTargetId
        if (characters.any { it.characterId == selectedMainCharacterId }) return selectedMainCharacterId
        return characters.firstOrNull()?.characterId ?: -1L
    }

    private fun syncSelectedCharacterForProfile(profile: ProfileSummary) {
        _uiState.update { state ->
            state.copy(
                selectedMainCharacterId = resolveMainCharacterId(
                    characters = state.characterCatalog.characters,
                    unlockedCharacterIds = state.unlockedCharacterIds,
                    serverMainCharacterId = null,
                    currentMainCharacterId = state.selectedMainCharacterId,
                    selectedProfile = profile,
                ),
            )
        }
    }

    private fun updateCreateError(message: String) {
        _uiState.update { state ->
            state.copy(
                profileSelection = state.profileSelection.copy(
                    isCreating = false,
                    createErrorMessage = message,
                ),
            )
        }
    }

    private companion object {
        const val INSTRUCTION_PAGE_COUNT = 5
    }
}
