package com.teethcure.demo

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import com.teethcure.demo.photo.BrushingPhotoCapture
import com.teethcure.demo.photo.PhotoApiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.concurrent.Executors
import kotlinx.coroutines.delay
import android.annotation.SuppressLint
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.withFrameNanos
import com.teethcure.demo.util.LocalSoundEffectPlayer
import com.teethcure.demo.util.soundClickable
import com.teethcure.demo.util.rememberSoundClickHandler
import com.teethcure.demo.brushing.BrushingAnalyzer
import com.teethcure.demo.brushing.BrushingFailureScreen
import com.teethcure.demo.brushing.BrushingSuccessScreen
import com.teethcure.demo.gargle.GargleScreen
import com.teethcure.demo.photo.CharacterPhotoScreen
import com.teethcure.demo.photo.CharacterStoryScreen
import com.teethcure.demo.filter.PngFilterOverlay
import com.teethcure.demo.filter.config.FilterAnimConfigs
import com.teethcure.demo.guide.BrushingGuideDefaults
import com.teethcure.demo.guide.BrushStrokeSide
import com.teethcure.demo.guide.BrushingGuideView
import com.teethcure.demo.guide.CharacterUiModel
import com.teethcure.demo.guide.LegacyBrushZone
import com.teethcure.demo.util.LocalSoundEffectPlayer
import com.teethcure.demo.util.soundClickable

@Composable
fun TeethCureApp(viewModel: TeethCureViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isInitialLoading = uiState.profileSelection.isLoading || uiState.characterCatalog.isLoading
    var hasMetMinimumSplashDuration by remember { mutableStateOf(false) }
    var hasCompletedInitialLoad by remember { mutableStateOf(false) }
    var myPageDestination by rememberSaveable { mutableStateOf(MyPageDestination.Overview) }

    LaunchedEffect(uiState.mainCharacterUpdateMessage) {
        uiState.mainCharacterUpdateMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.resetMainCharacterUpdateMessage()
        }
    }

    LaunchedEffect(Unit) {
        delay(2000)
        hasMetMinimumSplashDuration = true
    }

    LaunchedEffect(isInitialLoading, hasMetMinimumSplashDuration) {
        if (!isInitialLoading && hasMetMinimumSplashDuration) {
            hasCompletedInitialLoad = true
        }
    }

    if (!hasCompletedInitialLoad) {
        SplashScreen()
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFEAF4FF)),
        ) {
            when {
                uiState.isGargling -> {
                    GargleScreen(onFinished = viewModel::finishGargle)
                }

                uiState.photoFlow is PhotoFlowState.Story -> {
                    val story = uiState.photoFlow as PhotoFlowState.Story
                    CharacterStoryScreen(
                        character = story.character,
                        videoUrl = story.videoUrl,
                        onNext = viewModel::proceedToPhotoCamera,
                    )
                }

                uiState.photoFlow is PhotoFlowState.Camera -> {
                    val camera = uiState.photoFlow as PhotoFlowState.Camera
                    CharacterPhotoScreen(
                        character = camera.character,
                        mainCharacterId = uiState.selectedMainCharacterId,
                        onPhotoCaptured = { file -> viewModel.uploadCharacterPhoto(file) },
                        onFinished = {
                            myPageDestination = MyPageDestination.Gallery
                            viewModel.finishPhotoFlow()
                        },
                    )
                }

                uiState.brushingResult is BrushingResult.Success -> {
                    val result = uiState.brushingResult as BrushingResult.Success
                    val unlockedCharacter = uiState.characterCatalog.characters
                        .firstOrNull { it.characterId == result.unlockedCharacterId }
                    BrushingSuccessScreen(
                        unlockedCharacter = unlockedCharacter,
                        onGoHome = viewModel::dismissBrushingResult,
                        onNext = { character -> viewModel.startPhotoFlow(character) },
                    )
                }

                uiState.brushingResult is BrushingResult.Failure -> {
                    BrushingFailureScreen(
                        onRetry = viewModel::startSession,
                        onGoHome = viewModel::dismissBrushingResult,
                    )
                }

                !uiState.isLoggedIn -> {
                    AuthScreen(
                        authMode = uiState.authMode,
                        userId = uiState.loginUserId,
                        password = uiState.loginPassword,
                        signupUserId = uiState.signupUserId,
                        signupPassword = uiState.signupPassword,
                        signupPasswordConfirm = uiState.signupPasswordConfirm,
                        isLoading = uiState.isLoggingIn,
                        isSigningUp = uiState.isSigningUp,
                        errorMessage = uiState.loginErrorMessage,
                        signupErrorMessage = uiState.signupErrorMessage,
                        signupSuccessMessage = uiState.signupSuccessMessage,
                        onUserIdChange = viewModel::updateLoginUserId,
                        onPasswordChange = viewModel::updateLoginPassword,
                        onSignupUserIdChange = viewModel::updateSignupUserId,
                        onSignupPasswordChange = viewModel::updateSignupPassword,
                        onSignupPasswordConfirmChange = viewModel::updateSignupPasswordConfirm,
                        onShowLogin = viewModel::showLogin,
                        onShowSignup = viewModel::showSignup,
                        onLogin = viewModel::login,
                        onSignup = viewModel::signup,
                    )
                }
                uiState.needsProfileSelection -> {
                    ProfileSelectionScreen(
                        uiState = uiState,
                        onRetry = viewModel::loadProfiles,
                        onLogout = viewModel::logout,
                        onSelectProfile = viewModel::selectProfile,
                        onOpenCreateProfile = viewModel::openCreateProfileDialog,
                        onDismissCreateProfile = viewModel::dismissCreateProfileDialog,
                        onClearCreateError = viewModel::clearCreateProfileError,
                        onCreateProfile = viewModel::createProfile,
                    )
                }

                uiState.isShowingInstructions -> {
                    InstructionPagerScreen(
                        pageIndex = uiState.instructionPage ?: 0,
                        onNext = viewModel::advanceInstruction,
                    )
                }

                else -> {
                    CreateProfileDialog(
                        profileState = uiState.profileSelection,
                        onDismiss = viewModel::dismissCreateProfileDialog,
                        onClearCreateError = viewModel::clearCreateProfileError,
                        onCreateProfile = viewModel::createProfile,
                    )
                    when (uiState.selectedTab) {
                        AppTab.Main -> MainScreen(
                            uiState = uiState,
                            onStartBrushing = viewModel::startSession,
                            onOpenWorldMap = { viewModel.selectTab(AppTab.WorldMap) },
                            onOpenCollection = { viewModel.selectTab(AppTab.Collection) },
                            onOpenMyPage = {
                                myPageDestination = MyPageDestination.Overview
                                viewModel.selectTab(AppTab.MyPage)
                            },
                            onOpenInstructions = viewModel::openInstructions,
                            onLogout = viewModel::logout,
                        )

                        AppTab.MyPage -> {
                            val profileId = uiState.selectedProfile?.id ?: -1L
                            val token = uiState.accessToken
                            val photoApiRepo = remember(profileId, token) {
                                PhotoApiRepository(BuildConfig.PROFILE_API_BASE_URL, token)
                            }
                            // Map<LocalDate, List<photoUrl>>
                            var photosByDate by remember { mutableStateOf<Map<java.time.LocalDate, List<String>>>(emptyMap()) }
                            LaunchedEffect(profileId, uiState.photoRefreshKey) {
                                if (profileId > 0) {
                                    val grouped = withContext(Dispatchers.IO) {
                                        val photos = photoApiRepo.getPhotos(profileId)
                                        android.util.Log.d("Gallery", "loaded ${photos.size} photos")
                                        photos.groupBy(
                                            keySelector = { it.createdAt.toLocalDate() },
                                            valueTransform = { it.photoUrl },
                                        )
                                    }
                                    android.util.Log.d("Gallery", "grouped dates: ${grouped.keys}")
                                    photosByDate = grouped
                                }
                            }
                            val datesWithPhotos = photosByDate.keys

                            when (myPageDestination) {
                                MyPageDestination.Gallery -> {
                                    val allPhotos = photosByDate.values.flatten()
                                    android.util.Log.d("Gallery", "GalleryScreen photos=${allPhotos.size}")
                                    GalleryScreen(
                                        onBack = { myPageDestination = MyPageDestination.Overview },
                                        photos = allPhotos,
                                    )
                                }
                                MyPageDestination.Settings -> {
                                    SettingsScreen(
                                        onBack = { myPageDestination = MyPageDestination.Overview },
                                        onLogout = viewModel::logout,
                                        currentName = uiState.selectedProfile?.name.orEmpty(),
                                        currentBirthDate = uiState.selectedProfile?.birthDate,
                                        onSaveProfile = viewModel::updateProfile,
                                    )
                                }
                                else -> {
                                    val profiles = uiState.profileSelection.profiles
                                    val profileIdx = profiles
                                        .indexOfFirst { it.id == uiState.selectedProfile?.id }
                                        .takeIf { it >= 0 } ?: 0
                                    MyPageScreen(
                                        profileName = uiState.selectedProfile?.name.orEmpty(),
                                        birthDate = uiState.selectedProfile?.birthDate,
                                        profileIndex = profileIdx + 1,
                                        profiles = profiles,
                                        currentProfileId = uiState.selectedProfile?.id ?: -1L,
                                        onBack = { viewModel.selectTab(AppTab.Main) },
                                        onSelectProfile = viewModel::selectProfile,
                                        onOpenGallery = { myPageDestination = MyPageDestination.Gallery },
                                        onOpenSettings = { myPageDestination = MyPageDestination.Settings },
                                        onOpenCreateProfile = viewModel::openCreateProfileDialog,
                                        canCreateMore = uiState.profileSelection.canCreateMore,
                                        datesWithPhotos = datesWithPhotos,
                                        getPhotosForDate = { date -> photosByDate[date].orEmpty() },
                                    )
                                }
                            }
                        }

                        AppTab.WorldMap -> WorldMapJourneyScreen(
                            uiState = uiState,
                            onBack = { viewModel.selectTab(AppTab.Main) },
                        )

                        AppTab.Brushing -> BrushingScreen(viewModel = viewModel, uiState = uiState)
                        AppTab.Collection -> CollectionScreen(
                            uiState = uiState,
                            onRetryCharacters = viewModel::loadCharacters,
                            onBack = { viewModel.selectTab(AppTab.Main) },
                            onSelectCharacter = viewModel::selectMainCharacter,
                        )
                    }
                }
            }
        }
    }
}

class SpeechBubbleShape(
    private val cornerRadius: androidx.compose.ui.unit.Dp = 20.dp,
    private val tailWidth: androidx.compose.ui.unit.Dp = 16.dp,
    private val tailHeight: androidx.compose.ui.unit.Dp = 12.dp
) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        val tw = with(density) { tailWidth.toPx() }
        val th = with(density) { tailHeight.toPx() }

        val ovalPath = androidx.compose.ui.graphics.Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height - th))
        }

        val tailPath = androidx.compose.ui.graphics.Path().apply {
            val tailStartX = (size.width - tw) / 2f
            moveTo(tailStartX, size.height - th - 5f)
            lineTo(tailStartX + tw / 2f, size.height)
            lineTo(tailStartX + tw, size.height - th - 5f)
            close()
        }

        val finalPath = androidx.compose.ui.graphics.Path()
        finalPath.op(ovalPath, tailPath, androidx.compose.ui.graphics.PathOperation.Union)
        
        return androidx.compose.ui.graphics.Outline.Generic(finalPath)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    uiState: AppUiState,
    onStartBrushing: () -> Unit,
    onOpenWorldMap: () -> Unit,
    onOpenCollection: () -> Unit,
    onOpenMyPage: () -> Unit,
    onOpenInstructions: () -> Unit,
    onLogout: () -> Unit,
) {
    val mainCharacter = uiState.mainCharacter
    val remainingBrushingMinutes = rememberRemainingBrushingMinutes(uiState.lastBrushingAt)
    val infiniteTransition = rememberInfiniteTransition(label = "bounce_transition")
    val soundPlayer = LocalSoundEffectPlayer.current
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce_offset"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.main_bg),
            contentDescription = "메인 배경",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .offset(y = (-12).dp),
        ) {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip {
                        Text("사용 시 유의사항")
                    }
                },
                state = rememberTooltipState(),
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                    Button(
                        onClick = {
                            soundPlayer?.playClickSound()
                            onOpenInstructions()
                        },
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFF4DE),
                        contentColor = Color(0xFF16324F)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text("i", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }

            val profiles = uiState.profileSelection.profiles
            val profileIdx = profiles
                .indexOfFirst { it.id == uiState.selectedProfile?.id }
                .takeIf { it >= 0 } ?: 0
            val profileRes = when (profileIdx + 1) {
                2 -> R.drawable.profile_2
                3 -> R.drawable.profile_3
                else -> R.drawable.profile_1
            }

            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = profileRes),
                contentDescription = "마이페이지",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color(0xFFFFF4DE), CircleShape)
                    .soundClickable(onClick = onOpenMyPage)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .clip(SpeechBubbleShape(cornerRadius = 80.dp, tailWidth = 28.dp, tailHeight = 22.dp))
                    .background(Color.White)
                    .border(3.dp, Color(0xFFFFF4DE), SpeechBubbleShape(cornerRadius = 80.dp, tailWidth = 28.dp, tailHeight = 22.dp))
                    .padding(start = 50.dp, end = 50.dp, top = 45.dp, bottom = 68.dp),
                contentAlignment = Alignment.Center
            ) {
                val userName = uiState.selectedProfile?.name ?: "친구"
                Text(
                    text = "${userName}, 안녕?",
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF16324F),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (mainCharacter != null) {
                    AsyncImage(
                        model = mainCharacter.imageUrl.toImageModel(),
                        contentDescription = mainCharacter.name,
                        modifier = Modifier
                            .fillMaxWidth(0.80f)
                            .aspectRatio(1f)
                            .offset(y = bounceOffset.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(
                        text = "캐릭터를 불러오는 중이에요",
                        color = Color(0xFF5C7792),
                    )
                }
            }


            if (uiState.isUpdatingMainCharacter) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "메인 캐릭터를 저장하고 있어요...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5C7792),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            remainingBrushingMinutes?.takeIf { it > 0L }?.let { remainingMinutes ->
                Text(
                    text = "${formatRemainingBrushingTime(remainingMinutes)} 후에 티스를 구할 수 있어요",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF16324F),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onStartBrushing()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4FD3FF),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Text(
                    text = "양치하기",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        soundPlayer?.playClickSound()
                        onOpenWorldMap()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFA1DB),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = "월드맵",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        soundPlayer?.playClickSound()
                        onOpenCollection()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFA1DB),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(
                        text = "캐릭터",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun rememberRemainingBrushingMinutes(lastBrushingAt: String?): Long? {
    var remainingMinutes by remember(lastBrushingAt) { mutableStateOf(calculateRemainingBrushingMinutes(lastBrushingAt)) }

    LaunchedEffect(lastBrushingAt) {
        while (true) {
            remainingMinutes = calculateRemainingBrushingMinutes(lastBrushingAt)
            delay(60_000)
        }
    }

    return remainingMinutes
}

private fun calculateRemainingBrushingMinutes(lastBrushingAt: String?): Long? {
    if (lastBrushingAt.isNullOrBlank()) return null

    return try {
        val brushedAt = LocalDateTime.parse(lastBrushingAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val availableAt = brushedAt.plusHours(3)
        val remaining = Duration.between(LocalDateTime.now(), availableAt).toMinutes()
        remaining.coerceAtLeast(0L)
    } catch (_: DateTimeParseException) {
        null
    }
}
private fun formatRemainingBrushingTime(remainingMinutes: Long): String {
    val hours = remainingMinutes / 60
    val minutes = remainingMinutes % 60
    return String.format(Locale.getDefault(), "%d시간 %d분", hours, minutes)
}

@Composable
private fun MyPagePlaceholderScreen(
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            TextButton(onClick = onBack) {
                Text("뒤로")
            }
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "마이페이지",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16324F),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegacyBasicLoginScreenUnused(
    userId: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "로그인",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = userId,
            onValueChange = onUserIdChange,
            label = { Text("아이디") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("비밀번호") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )
        errorMessage?.let {
            Text(
                text = it,
                color = Color(0xFFB00020),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onLogin,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (isLoading) "로그인 중..." else "로그인")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginScreen(
    authMode: AuthMode,
    userId: String,
    password: String,
    signupUserId: String,
    signupPassword: String,
    signupPasswordConfirm: String,
    isLoading: Boolean,
    isSigningUp: Boolean,
    errorMessage: String?,
    signupErrorMessage: String?,
    signupSuccessMessage: String?,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignupUserIdChange: (String) -> Unit,
    onSignupPasswordChange: (String) -> Unit,
    onSignupPasswordConfirmChange: (String) -> Unit,
    onShowLogin: () -> Unit,
    onShowSignup: () -> Unit,
    onLogin: () -> Unit,
    onSignup: () -> Unit,
) {
    val isLoginMode = authMode == AuthMode.LOGIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onShowLogin,
                modifier = Modifier.weight(1f),
                enabled = !isLoginMode,
            ) {
                Text("로그인")
            }
            Button(
                onClick = onShowSignup,
                modifier = Modifier.weight(1f),
                enabled = isLoginMode,
            ) {
                Text("회원가입")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (isLoginMode) "로그인" else "회원가입",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = if (isLoginMode) userId else signupUserId,
            onValueChange = if (isLoginMode) onUserIdChange else onSignupUserIdChange,
            label = { Text("아이디") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = if (isLoginMode) password else signupPassword,
            onValueChange = if (isLoginMode) onPasswordChange else onSignupPasswordChange,
            label = { Text("비밀번호") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )
        if (!isLoginMode) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = signupPasswordConfirm,
                onValueChange = onSignupPasswordConfirmChange,
                label = { Text("비밀번호 확인") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val currentErrorMessage = if (isLoginMode) errorMessage else signupErrorMessage
        currentErrorMessage?.let {
            Text(
                text = it,
                color = Color(0xFFB00020),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        if (isLoginMode) {
            signupSuccessMessage?.let {
                Text(
                    text = it,
                    color = Color(0xFF1B7F4A),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = if (isLoginMode) onLogin else onSignup,
            enabled = if (isLoginMode) !isLoading else !isSigningUp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                when {
                    isLoginMode && isLoading -> "로그인 중..."
                    !isLoginMode && isSigningUp -> "회원가입 중..."
                    isLoginMode -> "로그인"
                    else -> "회원가입"
                },
            )
        }
        if (isLoginMode) {
            TextButton(onClick = onShowSignup) {
                Text("계정이 없으면 회원가입")
            }
        } else {
            TextButton(onClick = onShowLogin) {
                Text("이미 계정이 있으면 로그인")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthScreen(
    authMode: AuthMode,
    userId: String,
    password: String,
    signupUserId: String,
    signupPassword: String,
    signupPasswordConfirm: String,
    isLoading: Boolean,
    isSigningUp: Boolean,
    errorMessage: String?,
    signupErrorMessage: String?,
    signupSuccessMessage: String?,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignupUserIdChange: (String) -> Unit,
    onSignupPasswordChange: (String) -> Unit,
    onSignupPasswordConfirmChange: (String) -> Unit,
    onShowLogin: () -> Unit,
    onShowSignup: () -> Unit,
    onLogin: () -> Unit,
    onSignup: () -> Unit,
) {
    val isLoginMode = authMode == AuthMode.LOGIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val soundPlayer = LocalSoundEffectPlayer.current
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onShowLogin()
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoginMode,
            ) {
                Text("로그인")
            }
            Button(
                onClick = {
                    soundPlayer?.playClickSound()
                    onShowSignup()
                },
                modifier = Modifier.weight(1f),
                enabled = isLoginMode,
            ) {
                Text("회원가입")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (isLoginMode) "로그인" else "회원가입",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (isLoginMode) {
            LoginForm(
                userId = userId,
                password = password,
                isLoading = isLoading,
                errorMessage = errorMessage,
                successMessage = signupSuccessMessage,
                onUserIdChange = onUserIdChange,
                onPasswordChange = onPasswordChange,
                onSubmit = onLogin,
                onSwitchMode = onShowSignup,
            )
        } else {
            SignupForm(
                userId = signupUserId,
                password = signupPassword,
                passwordConfirm = signupPasswordConfirm,
                isLoading = isSigningUp,
                errorMessage = signupErrorMessage,
                onUserIdChange = onSignupUserIdChange,
                onPasswordChange = onSignupPasswordChange,
                onPasswordConfirmChange = onSignupPasswordConfirmChange,
                onSubmit = onSignup,
                onSwitchMode = onShowLogin,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginForm(
    userId: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitchMode: () -> Unit,
) {
    OutlinedTextField(
        value = userId,
        onValueChange = onUserIdChange,
        label = { Text("아이디") },
        supportingText = { Text("아이디는 영문자와 숫자 4자리 이상 15자리 이하") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("비밀번호") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
    errorMessage?.let {
        Text(
            text = it,
            color = Color(0xFFB00020),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    successMessage?.let {
        Text(
            text = it,
            color = Color(0xFF1B7F4A),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    val soundPlayer = LocalSoundEffectPlayer.current
    Button(
        onClick = {
            soundPlayer?.playClickSound()
            onSubmit()
        },
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(if (isLoading) "로그인 중..." else "로그인")
    }
    TextButton(onClick = {
        soundPlayer?.playClickSound()
        onSwitchMode()
    }) {
        Text("계정이 없으면 회원가입")
    }
    Text(
        text = "*비밀번호는 영문자, 숫자, 특수문자를 모두 포함해야 합니다.",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        text = "*비밀번호는 8자리 이상 20자리 이하여야 합니다.",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignupForm(
    userId: String,
    password: String,
    passwordConfirm: String,
    isLoading: Boolean,
    errorMessage: String?,
    onUserIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitchMode: () -> Unit,
) {
    OutlinedTextField(
        value = userId,
        onValueChange = onUserIdChange,
        label = { Text("아이디") },
        supportingText = { Text("아이디는 영문자와 숫자 4자리 이상 15자리 이하") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("비밀번호") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = passwordConfirm,
        onValueChange = onPasswordConfirmChange,
        label = { Text("비밀번호 확인") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
    errorMessage?.let {
        Text(
            text = it,
            color = Color(0xFFB00020),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    Spacer(modifier = Modifier.height(12.dp))
    val soundPlayer = LocalSoundEffectPlayer.current
    Button(
        onClick = {
            soundPlayer?.playClickSound()
            onSubmit()
        },
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(if (isLoading) "회원가입 중..." else "회원가입")
    }
    TextButton(onClick = {
        soundPlayer?.playClickSound()
        onSwitchMode()
    }) {
        Text("이미 계정이 있으면 로그인")
    }
    Text(
        text = "*비밀번호는 영문자, 숫자, 특수문자를 모두 포함해야 합니다.",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        text = "*비밀번호는 8자리 이상 20자리 이하여야 합니다.",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSelectionScreen(
    uiState: AppUiState,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    onSelectProfile: (ProfileSummary) -> Unit,
    onOpenCreateProfile: () -> Unit,
    onDismissCreateProfile: () -> Unit,
    onClearCreateError: () -> Unit,
    onCreateProfile: (String, String) -> Unit,
) {
    val profileState = uiState.profileSelection
    var isBirthDatePickerVisible by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    var profileNameInput by rememberSaveable(
        profileState.isCreateDialogVisible,
        stateSaver = TextFieldValue.Saver,
    ) { mutableStateOf(TextFieldValue()) }
    var profileBirthDateInput by rememberSaveable(profileState.isCreateDialogVisible) {
        mutableStateOf("")
    }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = profileBirthDateInput
            .takeIf { it.isNotBlank() }
            ?.let(::birthDateToEpochMillis),
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        },
    )

    LaunchedEffect(profileState.isCreateDialogVisible) {
        if (profileState.isCreateDialogVisible) {
            focusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "프로필 선택",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            val soundPlayer = LocalSoundEffectPlayer.current
            TextButton(onClick = {
                soundPlayer?.playClickSound()
                onLogout()
            }) {
                Text(
                    text = "로그아웃",
                    color = Color(0xFFFF7A7A),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Text(
            text = "등록된 프로필을 선택해 주세요. 처음 접속하는 프로필은 사용 시 유의사항 안내가 먼저 표시됩니다.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFF486277),
        )

        when {
            profileState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            profileState.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = profileState.errorMessage,
                            textAlign = TextAlign.Center,
                            color = Color(0xFF8B1E3F),
                        )
                        val soundPlayer = LocalSoundEffectPlayer.current
                        Button(onClick = {
                            soundPlayer?.playClickSound()
                            onRetry()
                        }) {
                            Text("다시 시도")
                        }
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    profileState.profiles.forEach { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .soundClickable { onSelectProfile(profile) },
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = profile.birthDate?.let { "Birth date $it" } ?: "Birth date unavailable",
                                    color = Color(0xFF5C7286),
                                )
                                Text(
                                    text = "이 프로필로 시작하기",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3E5E7A),
                                )
                            }
                        }
                    }

                    repeat(ProfileSelectionState.MAX_PROFILE_COUNT - profileState.profiles.size) { index ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .soundClickable { onOpenCreateProfile() }
                                .border(1.dp, Color(0xFFC9DCEC), RoundedCornerShape(12.dp)),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "프로필 추가",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "새 프로필을 추가하려면 여기를 클릭하세요.",
                                    color = Color(0xFF5C7286),
                                )
                            }
                        }
                    }

                    if (!profileState.canCreateMore) {
                        Text(
                            text = "프로필은 최대 3개까지 표시됩니다.",
                            color = Color(0xFF3E5E7A),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    if (profileState.isCreateDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissCreateProfile,
            title = {
                Text("\uC0C8 \uD504\uB85C\uD544 \uB9CC\uB4E4\uAE30")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = profileNameInput,
                        onValueChange = {
                            profileNameInput = it
                            onClearCreateError()
                        },
                        label = { Text("\uC774\uB984") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        singleLine = true,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .soundClickable(enabled = !profileState.isCreating) {
                                isBirthDatePickerVisible = true
                            },
                    ) {
                        OutlinedTextField(
                            value = profileBirthDateInput,
                            onValueChange = {},
                            label = { Text("\uC0DD\uB144\uC6D4\uC77C (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            singleLine = true,
                        )
                    }
                    profileState.createErrorMessage?.let { message ->
                        Text(
                            text = message,
                            color = Color(0xFF8B1E3F),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                val soundPlayer = LocalSoundEffectPlayer.current
                Button(
                    onClick = {
                        soundPlayer?.playClickSound()
                        onCreateProfile(profileNameInput.text, profileBirthDateInput)
                    },
                    enabled = !profileState.isCreating,
                ) {
                    Text(
                        if (profileState.isCreating) {
                            "\uC0DD\uC131 \uC911..."
                        } else {
                            "\uC0DD\uC131"
                        },
                    )
                }
            },
            dismissButton = {
                val soundPlayer = LocalSoundEffectPlayer.current
                TextButton(
                    onClick = {
                        soundPlayer?.playClickSound()
                        onDismissCreateProfile()
                    },
                    enabled = !profileState.isCreating,
                ) {
                    Text("\uCDE8\uC18C")
                }
            },
        )
    }

    if (isBirthDatePickerVisible) {
        DatePickerDialog(
            onDismissRequest = { isBirthDatePickerVisible = false },
            confirmButton = {
                val soundPlayer = LocalSoundEffectPlayer.current
                TextButton(
                    onClick = {
                        soundPlayer?.playClickSound()
                        datePickerState.selectedDateMillis?.let { selected ->
                            profileBirthDateInput = epochMillisToBirthDate(selected)
                            onClearCreateError()
                        }
                        isBirthDatePickerVisible = false
                    },
                ) {
                    Text("\uD655\uC778")
                }
            },
            dismissButton = {
                val soundPlayer = LocalSoundEffectPlayer.current
                TextButton(
                    onClick = {
                        soundPlayer?.playClickSound()
                        isBirthDatePickerVisible = false
                    },
                ) {
                    Text("\uCDE8\uC18C")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun WorldMapScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
) {
    val characters = uiState.characterCatalog.characters
    val backgroundBitmap = rememberImageBitmap("world_map/WorldBackground.png")
    val toothBitmap = rememberImageBitmap("world_map/tooth.png")
    val regionBitmaps = GameCatalog.regions.map { region ->
        region to rememberImageBitmap(region.assetPath)
    }
    val worldPlacements = listOf(
        WorldPlacement(regionIndex = 0, widthFraction = 0.36f, xFraction = 0.08f, yFraction = 0.64f),
        WorldPlacement(regionIndex = 1, widthFraction = 0.39f, xFraction = 0.03f, yFraction = 0.30f),
        WorldPlacement(regionIndex = 2, widthFraction = 0.42f, xFraction = 0.28f, yFraction = 0.05f),
        WorldPlacement(regionIndex = 3, widthFraction = 0.39f, xFraction = 0.56f, yFraction = 0.30f),
        WorldPlacement(regionIndex = 4, widthFraction = 0.40f, xFraction = 0.56f, yFraction = 0.60f),
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (backgroundBitmap == null || toothBitmap == null || regionBitmaps.any { (_, bitmap) -> bitmap == null }) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading map...")
            }
        } else {
            Image(
                bitmap = backgroundBitmap,
                contentDescription = "World background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 20.dp),
            ) {
                val scope = this
                val grayMatrix = ColorMatrix().apply { setToSaturation(0f) }
                val verticalShift = scope.maxHeight * 0.08f

                worldPlacements.forEach { placement ->
                    val region = GameCatalog.regions[placement.regionIndex]
                    val bitmap = regionBitmaps[placement.regionIndex].second!!
                    val regionCharacters = characters.filter { it.regionId == region.id }
                    val isRegionUnlocked = regionCharacters.isNotEmpty() &&
                        regionCharacters.all { it.characterId in uiState.unlockedCharacterIds }

                    Image(
                        bitmap = bitmap,
                        contentDescription = region.name,
                        modifier = Modifier
                            .fillMaxWidth(placement.widthFraction)
                            .offset(
                                x = scope.maxWidth * placement.xFraction,
                                y = (scope.maxHeight * placement.yFraction) + verticalShift,
                            ),
                        colorFilter = if (isRegionUnlocked) null else ColorFilter.colorMatrix(grayMatrix),
                    )
                }

                Image(
                    bitmap = toothBitmap,
                    contentDescription = "Center tooth",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = verticalShift)
                        .fillMaxWidth(0.11f),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.back),
                    contentDescription = "뒤로가기",
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "티스티스별",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = "월드맵 설명",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Progress: ${uiState.unlockedCharacterIds.size}/${characters.size}",
                color = Color.White,
            )
        }
    }
}

private data class WorldPlacement(
    val regionIndex: Int,
    val widthFraction: Float,
    val xFraction: Float,
    val yFraction: Float,
)

@Composable
private fun BrushingScreen(
    viewModel: TeethCureViewModel,
    uiState: AppUiState,
) {
    val brushing = uiState.brushing

    // BrushingAnalyzer를 연결하고 onStrokeDetected 대신 onSkeletonDetected 사용
    val analyzer = remember { BrushingAnalyzer() }

    val target = uiState.targetCharacter ?: run {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("Character data is still loading.")
        }
        return
    }
    var cameraGranted by rememberCameraPermissionState()
    var guideViewRef by remember { mutableStateOf<BrushingGuideView?>(null) }
    val context = LocalContext.current
    val guideCharacter = remember(
        brushing.guideCharacterId,
        brushing.guideCharacterImageUrl,
        brushing.guideCharacterSilhouette,
        target.characterId,
        target.imageUrl,
    ) {
        CharacterUiModel(
            characterId = brushing.guideCharacterId
                .takeIf { it > 0L }
                ?.toString()
                ?: target.characterId.toString(),
            characterName = target.name,
            remoteImageUrl = (brushing.guideCharacterImageUrl ?: target.imageUrl).toGuideImageModel(),
            fallbackDrawableResId = BrushingGuideDefaults.defaultCharacterFallback(),
            isSilhouette = brushing.guideCharacterSilhouette,
        )
    }

    val tracker = remember(context) { MediaPipeHandMouthTracker(context) }
    var faceOverlay by remember { mutableStateOf(FaceOverlayState()) }
    val faceTracker = remember(context) { MediaPipeFaceTracker(context) }

    val photoCapture = remember(context) { BrushingPhotoCapture(context) }
    var photoTakenThisSession by remember(brushing.sessionId) { mutableStateOf(false) }
    var cameraPreviewBounds by remember { mutableStateOf(android.graphics.Rect()) }
    val activity = context as? android.app.Activity


    var lastLeftStrokeCount by remember { mutableIntStateOf(0) }
    var lastRightStrokeCount by remember { mutableIntStateOf(0) }

    DisposableEffect(brushing.active, tracker) {
        if (brushing.active) {
            tracker.start(
                onStrokeDetected = { },
                onSkeletonDetected = { frame ->
                    val zone = analyzer.analyzeFrame(frame, System.currentTimeMillis())
                    if (zone != null) viewModel.applyStroke(zone)
                },
            )
            // MediaPipe FaceLandmarker를 초기화하고, 얼굴 좌표를 받을 콜백을 등록
            faceTracker.start(
                onFaceDetected = { state -> faceOverlay = state },
            )
        } else {
            analyzer.reset()
            tracker.stop()
            faceTracker.stop()
            faceOverlay = FaceOverlayState()
        }
        onDispose {
            analyzer.reset()
            tracker.stop()
            faceTracker.stop()
            faceOverlay = FaceOverlayState()
        }
    }

    LaunchedEffect(brushing.active) {
        while (brushing.active) {
            delay(1000L)
            viewModel.tickSession()
        }
    }

    // 세션 50% 시점(60초)에 얼굴이 감지된 경우 화면(필터 포함) 사진 1장 자동 촬영
    val photoTriggerSec = GameCatalog.SESSION_DURATION_SEC / 2
    LaunchedEffect(brushing.elapsedSec) {
        if (brushing.active
            && brushing.elapsedSec == photoTriggerSec
            && faceOverlay.isDetected
            && !photoTakenThisSession
            && activity != null
            && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            photoCapture.captureScreen(
                window = activity.window,
                bounds = cameraPreviewBounds,
                onSuccess = { file ->
                    photoTakenThisSession = true
                    viewModel.onPhotoCaptured(file)
                },
            )
        }
    }

    LaunchedEffect(brushing.sessionId, guideViewRef) {
        if (brushing.active) {
            guideViewRef?.startGuide(newSessionKey = brushing.sessionId.toString())
        } else {
            guideViewRef?.resetGuide()
        }
        lastLeftStrokeCount = brushing.leftStrokes
        lastRightStrokeCount = brushing.rightStrokes
    }

    LaunchedEffect(brushing.leftStrokes, guideViewRef) {
        val delta = brushing.leftStrokes - lastLeftStrokeCount
        repeat(delta.coerceAtLeast(0)) {
            guideViewRef
                ?.getSuggestedTargetAreaForZone(LegacyBrushZone.RIGHT)
                ?.let { area ->
                    guideViewRef?.onBrushDetected(
                        detectedArea = area,
                        strokeSide = BrushStrokeSide.LEFT,
                        isValidMotion = true,
                    )
                }
        }
        lastLeftStrokeCount = brushing.leftStrokes
    }


    LaunchedEffect(brushing.rightStrokes, guideViewRef) {
        val delta = brushing.rightStrokes - lastRightStrokeCount
        repeat(delta.coerceAtLeast(0)) {
            guideViewRef
                ?.getSuggestedTargetAreaForZone(LegacyBrushZone.LEFT)
                ?.let { area ->
                    guideViewRef?.onBrushDetected(
                        detectedArea = area,
                        strokeSide = BrushStrokeSide.RIGHT,
                        isValidMotion = true,
                    )
                }
        }
        lastRightStrokeCount = brushing.rightStrokes
    }

    val elapsed = brushing.elapsedSec
    val total = GameCatalog.SESSION_DURATION_SEC

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF102033))
            .onGloballyPositioned { coords ->
                val pos = coords.positionInWindow()
                val size = coords.size
                cameraPreviewBounds = android.graphics.Rect(
                    pos.x.toInt(), pos.y.toInt(),
                    (pos.x + size.width).toInt(), (pos.y + size.height).toInt(),
                )
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFFF4DE))
                            .border(2.dp, Color(0xFFE2F6FF), RoundedCornerShape(16.dp))
                            .padding(4.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { elapsed / total.toFloat() },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp)),
                            color = Color(0xFF4FD3FF),
                            trackColor = Color(0xFFEAF4FF),
                        )
                        Text(
                            text = "${formatSec(elapsed)} / ${formatSec(total)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16324F),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 10.dp),
                        )

                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Transparent),
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            BrushingGuideView(context).apply {
                                guideViewRef = this
                                bindCharacter(guideCharacter)
                                onGuidePresentationFinished = {}
                                onCleaningMissionFinished = {}
                            }
                        },
                        update = { guideView ->
                            guideViewRef = guideView
                            guideView.bindCharacter(guideCharacter)
                            if (brushing.active) {
                                guideView.startGuide(newSessionKey = brushing.sessionId.toString())
                            } else {
                                guideView.resetGuide()
                            }
                        },
                    )

                    if (!brushing.active) {
                        Button(
                            onClick = { viewModel.startSession() },
                            enabled = !brushing.isPreparing,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                        ) {
                            if (brushing.isPreparing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text("Restart")
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF102033))
                .zIndex(0f),
        ) {
            if (cameraGranted) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onFrame = { imageProxy ->
                        try {
                            faceTracker.processFrame(imageProxy, isFrontCamera = true)
                            tracker.processFrame(imageProxy, isFrontCamera = true)
                        } finally {
                            imageProxy.close()
                        }
                    },
                    onImageCaptureReady = {},
                )


                val filterId = FilterAnimConfigs.getConfigByDbId(uiState.selectedMainCharacterId)?.characterId
                if (filterId != null) {
                    PngFilterOverlay(
                        faceOverlay = faceOverlay,
                        characterId = filterId,
                        modifier    = Modifier.fillMaxSize(),
                    )
                }


                if (!faceOverlay.isDetected) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "😊",
                                fontSize = 64.sp,
                            )
                            Text(
                                text = "카메라에 얼굴을 비춰주세요",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(
                                        Color.Black.copy(alpha = 0.5f),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Camera permission required.", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SkeletonOverlay(
    frame: SkeletonFrame,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        // 카메라가 인식한 원본 해상도(값이 없으면 기본값 480x640 사용)
        val imgW = if (frame.imageWidth > 0) frame.imageWidth.toFloat() else 480f
        val imgH = if (frame.imageHeight > 0) frame.imageHeight.toFloat() else 640f

        val canvasW = size.width
        val canvasH = size.height

        // 안드로이드 PreviewView의 기본 렌더링 방식(FILL_CENTER - 화면 꽉 채우기)에 맞춘 비율 계산
        val scaleFactor = maxOf(canvasW / imgW, canvasH / imgH)

        val scaledImgW = imgW * scaleFactor
        val scaledImgH = imgH * scaleFactor

        // 화면을 꽉 채우느라 잘려나간 바깥 여백(Offset) 계산
        val offsetX = (canvasW - scaledImgW) / 2f
        val offsetY = (canvasH - scaledImgH) / 2f

        // 기존 단순 곱하기 -> 비율, 여백 반영 공식으로 교체
        fun toOffset(p: SkeletonPoint): Offset {
            val mappedX = p.x * scaledImgW + offsetX
            val mappedY = p.y * scaledImgH + offsetY
            return Offset(mappedX, mappedY)
        }

        val face = frame.facePoints
        val hand = frame.handPoints
        val lineColor = Color(0xFF74FFCC)
        val pointColor = Color(0xFF1BE2FF)

        if (face.size >= 7) {
            val facePairs = listOf(
                0 to 2,
                1 to 2,
                3 to 4,
                4 to 5,
                4 to 6,
            )
            facePairs.forEach { (a, b) ->
                drawLine(
                    color = lineColor,
                    start = toOffset(face[a]),
                    end = toOffset(face[b]),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round,
                )
            }
        }

        if (hand.size >= 2) {
            (0 until hand.lastIndex).forEach { i ->
                drawLine(
                    color = lineColor,
                    start = toOffset(hand[i]),
                    end = toOffset(hand[i + 1]),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round,
                )
            }
        }

        face.forEach { point ->
            drawCircle(color = pointColor, radius = 6f, center = toOffset(point))
        }
        hand.forEach { point ->
            drawCircle(color = pointColor, radius = 6f, center = toOffset(point))
        }
    }
}

private fun formatSec(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

private fun String.toGuideImageModel(): String? {
    val trimmed = trim()
    if (trimmed.isEmpty()) return null
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "file:///android_asset/$trimmed"
    }
}

private fun String.toImageModel(): String {
    val trimmed = trim()
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "file:///android_asset/$trimmed"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateProfileDialog(
    profileState: ProfileSelectionState,
    onDismiss: () -> Unit,
    onClearCreateError: () -> Unit,
    onCreateProfile: (String, String) -> Unit,
) {
    var isBirthDatePickerVisible by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    var profileNameInput by rememberSaveable(
        profileState.isCreateDialogVisible,
        stateSaver = TextFieldValue.Saver,
    ) { mutableStateOf(TextFieldValue()) }
    var profileBirthDateInput by rememberSaveable(profileState.isCreateDialogVisible) {
        mutableStateOf("")
    }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = profileBirthDateInput
            .takeIf { it.isNotBlank() }
            ?.let(::birthDateToEpochMillis),
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        },
    )

    LaunchedEffect(profileState.isCreateDialogVisible) {
        if (profileState.isCreateDialogVisible) {
            focusRequester.requestFocus()
        }
    }

    if (profileState.isCreateDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("\uC0C8 \uD504\uB85C\uD544 \uB9CC\uB4E4\uAE30") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = profileNameInput,
                        onValueChange = { profileNameInput = it; onClearCreateError() },
                        label = { Text("\uC774\uB984") },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                        singleLine = true,
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clickable(enabled = !profileState.isCreating) { isBirthDatePickerVisible = true },
                    ) {
                        OutlinedTextField(
                            value = profileBirthDateInput,
                            onValueChange = {},
                            label = { Text("\uC0DD\uB144\uC6D4\uC77C (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            singleLine = true,
                        )
                    }
                    profileState.createErrorMessage?.let { message ->
                        Text(text = message, color = Color(0xFF8B1E3F), style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onCreateProfile(profileNameInput.text, profileBirthDateInput) },
                    enabled = !profileState.isCreating,
                ) {
                    Text(if (profileState.isCreating) "\uC0DD\uC131 \uC911..." else "\uC0DD\uC131")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss, enabled = !profileState.isCreating) { Text("\uCDE8\uC18C") }
            },
        )
    }

    if (isBirthDatePickerVisible) {
        DatePickerDialog(
            onDismissRequest = { isBirthDatePickerVisible = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selected ->
                        profileBirthDateInput = epochMillisToBirthDate(selected)
                        onClearCreateError()
                    }
                    isBirthDatePickerVisible = false
                }) { Text("\uD655\uC778") }
            },
            dismissButton = {
                TextButton(onClick = { isBirthDatePickerVisible = false }) { Text("\uCDE8\uC18C") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun birthDateToEpochMillis(birthDate: String): Long {
    return LocalDate.parse(birthDate, DateTimeFormatter.ISO_LOCAL_DATE)
        .atStartOfDay()
        .toInstant(ZoneOffset.UTC)
        .toEpochMilli()
}

private fun epochMillisToBirthDate(epochMillis: Long): String {
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .format(DateTimeFormatter.ISO_LOCAL_DATE)
}

@Composable
private fun rememberCameraPermissionState(): androidx.compose.runtime.MutableState<Boolean> {
    val context = LocalContext.current
    val granted = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted.value = it
    }
    LaunchedEffect(Unit) {
        if (!granted.value) launcher.launch(Manifest.permission.CAMERA)
    }
    return granted
}

@Composable
private fun ZonePill(text: String, done: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (done) Color(0xFFB5F5C8) else Color(0xFFE5ECF3))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(text)
    }
}

@Composable
private fun FoamOverlay(
    leftProgress: Float,
    centerProgress: Float,
    rightProgress: Float,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val maxRadius = size.minDimension * 0.28f
        val alphaBase = 0.18f
        if (leftProgress > 0f) {
            drawCircle(
                color = Color.White.copy(alpha = alphaBase + leftProgress * 0.55f),
                radius = maxRadius * leftProgress.coerceIn(0f, 1f),
                center = Offset(size.width * 0.23f, size.height * 0.56f),
            )
        }
        if (centerProgress > 0f) {
            drawCircle(
                color = Color.White.copy(alpha = alphaBase + centerProgress * 0.55f),
                radius = maxRadius * centerProgress.coerceIn(0f, 1f),
                center = Offset(size.width * 0.5f, size.height * 0.58f),
            )
        }
        if (rightProgress > 0f) {
            drawCircle(
                color = Color.White.copy(alpha = alphaBase + rightProgress * 0.55f),
                radius = maxRadius * rightProgress.coerceIn(0f, 1f),
                center = Offset(size.width * 0.76f, size.height * 0.56f),
            )
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    onFrame: (ImageProxy) -> Unit,
    onImageCaptureReady: (ImageCapture) -> Unit = {},
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { analyzerExecutor.shutdown() }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE  // TextureView 사용 → PixelCopy 캡처 가능
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener(
                {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build()
                    preview.surfaceProvider = previewView.surfaceProvider

                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setTargetResolution(android.util.Size(480, 640))
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()
                    analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                        runCatching { onFrame(imageProxy) }.onFailure { imageProxy.close() }
                    }

                    val imageCapture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    runCatching {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            analysis,
                            imageCapture,
                        )
                        onImageCaptureReady(imageCapture)
                    }
                },
                ContextCompat.getMainExecutor(ctx),
            )
            previewView
        },
        update = {},
    )
}

@Composable
private fun CollectionScreen(
    uiState: AppUiState,
    onRetryCharacters: () -> Unit,
    onBack: () -> Unit,
    onSelectCharacter: (Long) -> Unit,
) {
    val characters = uiState.characterCatalog.characters
    val unlockedCharacters = remember(characters, uiState.unlockedCharacterIds) {
        GameCatalog.charactersByUnveilOrder(
            characters.filter { it.characterId in uiState.unlockedCharacterIds },
        )
    }
    val unlockedRegionIds = remember(unlockedCharacters) {
        unlockedCharacters.mapTo(linkedSetOf()) { it.regionId }
    }
    val initialRegionId = remember(unlockedRegionIds) {
        GameCatalog.regions.firstOrNull { it.id in unlockedRegionIds }?.id
            ?: GameCatalog.regions.firstOrNull()?.id
            ?: -1L
    }
    var selectedRegionId by rememberSaveable(uiState.selectedProfile?.id) {
        mutableStateOf(initialRegionId)
    }
    val safeSelectedRegionId = selectedRegionId
    val selectedRegion = GameCatalog.regionById(safeSelectedRegionId) ?: GameCatalog.regions.firstOrNull()
    val selectedRegionCharacters = remember(selectedRegion?.id, characters, uiState.unlockedCharacterIds) {
        characters.filter { it.regionId == selectedRegion?.id }
            .sortedWith(
                Comparator { a, b ->
                    val aUnlocked = a.characterId in uiState.unlockedCharacterIds
                    val bUnlocked = b.characterId in uiState.unlockedCharacterIds
                    if (aUnlocked != bUnlocked) {
                        if (aUnlocked) -1 else 1
                    } else {
                        a.characterId.compareTo(b.characterId)
                    }
                }
            )
    }
    var pendingSelectedCharacterId by rememberSaveable(uiState.selectedProfile?.id, unlockedCharacters) {
        mutableStateOf(
            uiState.selectedMainCharacterId.takeIf { it in uiState.unlockedCharacterIds }
                ?: unlockedCharacters.firstOrNull()?.characterId
                ?: -1L,
        )
    }
    val previewCharacter = unlockedCharacters.firstOrNull { it.characterId == pendingSelectedCharacterId }
        ?: uiState.mainCharacter?.takeIf { it.characterId in uiState.unlockedCharacterIds }
        ?: selectedRegionCharacters.firstOrNull()
    val hasPendingSelection = pendingSelectedCharacterId > 0L
    var cameraGranted by rememberCameraPermissionState()
    val context = LocalContext.current
    var faceOverlay by remember { mutableStateOf(FaceOverlayState()) }
    val faceTracker = remember(context) { MediaPipeFaceTracker(context) }

    DisposableEffect(faceTracker) {
        faceTracker.start(onFaceDetected = { state -> faceOverlay = state })
        onDispose {
            faceTracker.stop()
            faceOverlay = FaceOverlayState()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp)
                .offset(y = (-16).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val soundPlayer = LocalSoundEffectPlayer.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = R.drawable.btn_back_pink),
                    contentDescription = "뒤로가기",
                    modifier = Modifier
                        .size(68.dp)
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                soundPlayer?.playClickSound()
                                onBack()
                            }
                        )
                )
            Text(
                text = "구한 캐릭터 ${unlockedCharacters.size}/${characters.size}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                color = Color(0xFF5C6B7A),
            )
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(id = R.drawable.btn_check_pink),
                contentDescription = "선택 완료",
                modifier = Modifier
                    .size(68.dp)
                    .alpha(if (hasPendingSelection) 1f else 0.5f)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        enabled = hasPendingSelection,
                        onClick = {
                            soundPlayer?.playClickSound()
                            onSelectCharacter(pendingSelectedCharacterId)
                        }
                    )
            )
        }

        when {
            uiState.characterCatalog.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.characterCatalog.errorMessage != null -> {
                CatalogErrorState(
                    message = uiState.characterCatalog.errorMessage,
                    onRetry = onRetryCharacters,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFFFF4DE)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1.3f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF102033)),
                        ) {
                            if (cameraGranted) {
                                CameraPreview(
                                    modifier = Modifier.fillMaxSize(),
                                    onFrame = { imageProxy ->
                                        try {
                                            faceTracker.processFrame(imageProxy, isFrontCamera = true)
                                        } finally {
                                            imageProxy.close()
                                        }
                                    },
                                )
                                previewCharacter
                                    ?.let { FilterAnimConfigs.getConfigByDbId(it.characterId) }
                                    ?.let { config ->
                                        PngFilterOverlay(
                                            faceOverlay = faceOverlay,
                                            characterId = config.characterId,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }

                                if (!faceOverlay.isDetected) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "카메라에 얼굴을 비춰주세요",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(
                                                    Color.Black.copy(alpha = 0.45f),
                                                    RoundedCornerShape(12.dp),
                                                )
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Camera permission required.", color = Color.White)
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(0.7f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {


                            if (selectedRegionCharacters.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "해금한 캐릭터가 아직 없어요.",
                                        color = Color(0xFF5C6B7A),
                                    )
                                }
                            } else {
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                ) {
                                    val cardWidth = this.maxWidth * 0.32f
                                    val listState = androidx.compose.foundation.lazy.rememberLazyListState(
                                        initialFirstVisibleItemIndex = 0
                                    )
                                    // Reset scroll position when region changes
                                    LaunchedEffect(selectedRegion?.id) {
                                        listState.scrollToItem(0)
                                    }
                                    
                                    val scrollRatio by remember {
                                        androidx.compose.runtime.derivedStateOf {
                                            val layoutInfo = listState.layoutInfo
                                            val visibleItems = layoutInfo.visibleItemsInfo
                                            if (visibleItems.isEmpty()) return@derivedStateOf 0f
                                            
                                            val itemSize = visibleItems.first().size.toFloat()
                                            if (itemSize <= 0f) return@derivedStateOf 0f

                                            val itemsThatFit = layoutInfo.viewportSize.width.toFloat() / itemSize
                                            val maxScroll = layoutInfo.totalItemsCount.toFloat() - itemsThatFit
                                            if (maxScroll <= 0f) return@derivedStateOf 0f
                                            
                                            val offset = listState.firstVisibleItemScrollOffset.toFloat() / itemSize
                                            val current = listState.firstVisibleItemIndex.toFloat() + offset
                                            (current / maxScroll).coerceIn(0f, 1f)
                                        }
                                    }

                                    Column(modifier = Modifier.fillMaxSize()) {
                                        LazyRow(
                                            state = listState,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.fillMaxWidth().weight(1f),
                                        ) {
                                            lazyItems(items = selectedRegionCharacters, key = { it.characterId }) { character ->
                                                val isUnlocked = character.characterId in uiState.unlockedCharacterIds
                                                CharacterCollectionCard(
                                                    character = character,
                                                    isSelected = character.characterId == pendingSelectedCharacterId && isUnlocked,
                                                    isUnlocked = isUnlocked,
                                                    cardWidth = cardWidth,
                                                    onClick = { 
                                                        if (isUnlocked) {
                                                            pendingSelectedCharacterId = character.characterId 
                                                        }
                                                    },
                                                )
                                            }
                                        }

                                        if (selectedRegionCharacters.isNotEmpty()) {
                                            // Read in composable scope so Compose subscribes to state changes
                                            val currentScrollRatio = scrollRatio
                                            Spacer(modifier = Modifier.height(10.dp))
                                            androidx.compose.foundation.Canvas(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .align(Alignment.CenterHorizontally)
                                            ) {
                                                val trackColor = Color(0xFFD3DCE6)
                                                val thumbColor = Color(0xFF4FD3FF)
                                                val cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
                                                
                                                drawRoundRect(
                                                    color = trackColor,
                                                    cornerRadius = cornerRadius
                                                )
                                                
                                                val handleWidth = size.width * 0.5f
                                                val maxScrollX = size.width - handleWidth
                                                val handleX = maxScrollX * currentScrollRatio
                                                
                                                drawRoundRect(
                                                    color = thumbColor,
                                                    topLeft = androidx.compose.ui.geometry.Offset(handleX, 0f),
                                                    size = androidx.compose.ui.geometry.Size(handleWidth, size.height),
                                                    cornerRadius = cornerRadius
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                GameCatalog.regions.forEach { region ->
                                    val isUnlocked = region.id in unlockedRegionIds
                                    RegionIconButton(
                                        region = region,
                                        isUnlocked = isUnlocked,
                                        isSelected = region.id == safeSelectedRegionId,
                                        onClick = { selectedRegionId = region.id },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
    ) {
        Text(
            text = "Character Collection",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text("Unlocked: ${uiState.unlockedCharacterIds.size}/${characters.size}")
        Spacer(modifier = Modifier.height(10.dp))

        when {
            uiState.characterCatalog.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.characterCatalog.errorMessage != null -> {
                CatalogErrorState(
                    message = uiState.characterCatalog.errorMessage,
                    onRetry = onRetryCharacters,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(characters, key = { it.characterId }) { character ->
                        val bitmap = rememberImageBitmap(character.imageUrl)
                        val unlocked = character.characterId in uiState.unlockedCharacterIds
                        val isSelected = character.characterId == uiState.selectedMainCharacterId
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.8f)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) Color(0xFF1C6DD0) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .soundClickable(enabled = unlocked) { onSelectCharacter(character.characterId) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = character.name,
                                            colorFilter = if (unlocked) null else ColorFilter.colorMatrix(
                                                ColorMatrix().apply { setToSaturation(0f) },
                                            ),
                                        )
                                    } else {
                                        Text("...")
                                    }
                                }
                                Text(
                                    text = when {
                                        !unlocked -> "Locked"
                                        isSelected -> "${character.name}\n선택됨"
                                        else -> character.name
                                    },
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF1C6DD0) else Color.Unspecified,
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun CharacterCollectionCard(
    character: CharacterInfo,
    isSelected: Boolean,
    isUnlocked: Boolean,
    cardWidth: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val bitmap = rememberImageBitmap(character.imageUrl)

    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .width(cardWidth)
            .fillMaxSize()
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) Color(0xFF4FD3FF) else Color.Transparent,
                shape = RoundedCornerShape(18.dp),
            )
            .soundClickable(enabled = isUnlocked, onClick = onClick),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFE2F6FF) else Color.Transparent),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = character.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = if (isUnlocked) null else ColorFilter.tint(Color.Black)
                    )
                } else {
                    Text("...")
                }
            }
        }
    }
}

@Composable
private fun RowScope.RegionIconButton(
    region: RegionInfo,
    isUnlocked: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val bitmap = rememberImageBitmap(region.iconAssetPath)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .weight(1f)
            .soundClickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 68.dp else 60.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFFE2EEFF) else Color.Transparent)
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = region.name,
                    modifier = Modifier.fillMaxSize(),
                    colorFilter = if (isUnlocked) null else ColorFilter.colorMatrix(
                        ColorMatrix().apply { setToSaturation(0f) },
                    ),
                )
            }
        }

        Box(
            modifier = Modifier
                .height(4.dp)
                .fillMaxWidth(0.7f)
                .background(
                    if (isSelected) Color(0xFF4FD3FF) else Color(0xFFD3DCE6),
                    RoundedCornerShape(999.dp),
                ),
        )
    }
}

@Composable
private fun CatalogErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = message,
                textAlign = TextAlign.Center,
                color = Color(0xFF8B1E3F),
            )
            val soundPlayer = LocalSoundEffectPlayer.current
            Button(onClick = {
                soundPlayer?.playClickSound()
                onRetry()
            }) {
                Text("Retry")
            }
        }
    }
}
