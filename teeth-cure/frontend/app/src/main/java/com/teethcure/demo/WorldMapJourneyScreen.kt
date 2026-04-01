package com.teethcure.demo

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface as AndroidSurface
import android.view.TextureView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.math.PI
import com.teethcure.demo.util.LocalSoundEffectPlayer
import com.teethcure.demo.util.soundClickable
import com.teethcure.demo.util.rememberSoundClickHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun WorldMapJourneyScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
) {
    val characters = uiState.characterCatalog.characters
    var selectedRegionId by remember(uiState.selectedProfile?.id) { mutableStateOf<Long?>(null) }
    val selectedRegion = selectedRegionId?.let(GameCatalog::regionById)
    
    // Hoisted video states for BGM control
    var showIntroVideo by rememberSaveable { mutableStateOf(false) }
    var selectedCharacterIdInRegion by remember(selectedRegionId, uiState.selectedProfile?.id) { mutableStateOf<Long?>(null) }
    
    val isBgmDucked = showIntroVideo || (selectedRegionId != null && selectedCharacterIdInRegion != null)
    
    BgmPlayer(resId = R.raw.worldmap_bgm, isDucked = isBgmDucked) // 배경음악 재생 (영상 재생 시 소리 줄임)

    if (selectedRegion != null) {
        RegionDetailScreen(
            region = selectedRegion,
            characters = GameCatalog.charactersByUnveilOrder(
                characters.filter { it.regionId == selectedRegion.id },
            ),
            unlockedCharacterIds = uiState.unlockedCharacterIds,
            profileId = uiState.selectedProfile?.id ?: -1L,
            accessToken = uiState.accessToken,
            selectedCharacterId = selectedCharacterIdInRegion,
            onCharacterSelected = { selectedCharacterIdInRegion = it },
            onBack = { 
                selectedCharacterIdInRegion = null
                selectedRegionId = null 
            },
            onHome = {
                selectedCharacterIdInRegion = null
                selectedRegionId = null
                onBack()
            },
        )
        return
    }

    WorldMapOverviewScreen(
        characters = characters,
        unlockedCharacterIds = uiState.unlockedCharacterIds,
        showIntroVideo = showIntroVideo,
        onShowIntroVideoChange = { showIntroVideo = it },
        onBack = onBack,
        onOpenRegion = { selectedRegionId = it },
    )
}

@Composable
private fun WorldMapOverviewScreen(
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    showIntroVideo: Boolean,
    onShowIntroVideoChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenRegion: (Long) -> Unit,
) {
    val backgroundBitmap = rememberImageBitmap("world_map/WorldBackground.png")
    val basicPlanetBitmap = rememberImageBitmap("world_map/BasicPlanet.png")
    val regionLayers = (1..5).map { rememberImageBitmap("world_map/World${it}.png") }
    val particleLayers = (1..5).map { rememberImageBitmap("world_map/particle${it}.png") }

    var zoomingRegionIndex by remember { mutableStateOf<Int?>(null) }
    val zoomProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Absolute Figma coordinates (Based on 1080x2361 canvas)
    val worldPlacements = listOf(
        WorldMapPlacement(0, 477.88f, 1216.2f),
        WorldMapPlacement(1, 583.9f, 829f),
        WorldMapPlacement(2, 360f, 666.82f),
        WorldMapPlacement(3, 59f, 815f),
        WorldMapPlacement(4, 107f, 1070.24f),
    )

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1221))) {
        if (backgroundBitmap == null || basicPlanetBitmap == null || regionLayers.any { it == null } || particleLayers.any { it == null }) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading Map...", color = Color.White)
            }
            return
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cMaxWidth = maxWidth
            val cMaxHeight = maxHeight
            val cMaxWidthValue = maxWidth.value
            val cMaxHeightValue = maxHeight.value
            
            val ratio = cMaxWidthValue / 1080f
            // Center the entire Figma canvas vertically on the device
            val globalYOffset = (cMaxHeightValue - (2361f * ratio)) / 2f
            
            val scale = 1f + 2f * zoomProgress.value
            val targetRegion = zoomingRegionIndex?.let { worldPlacements[it] }

            val targetCenterX = targetRegion?.let { (it.figmaX + regionLayers[zoomingRegionIndex ?: 0]!!.width / 2f) * ratio } ?: 0f
            val targetCenterY = targetRegion?.let { (it.figmaY + regionLayers[zoomingRegionIndex ?: 0]!!.height / 2f) * ratio + globalYOffset } ?: 0f
            
            val targetOffsetX = if (targetRegion != null) (cMaxWidthValue / 2f - targetCenterX) else 0f
            val targetOffsetY = if (targetRegion != null) (cMaxHeightValue * 0.55f - targetCenterY) else 0f
            
            val translateX = targetOffsetX * zoomProgress.value * scale
            val translateY = targetOffsetY * zoomProgress.value * scale

            val transition = rememberInfiniteTransition()
            val floatTime by transition.animateFloat(
                initialValue = 0f,
                targetValue = 2f * PI.toFloat(),
                animationSpec = infiniteRepeatable(tween(3000))
            )

            // Container for Map (handles zooming and panning)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.translationX = translateX.dp.toPx()
                        this.translationY = translateY.dp.toPx()
                    }
            ) {
                Image(
                    bitmap = backgroundBitmap,
                    contentDescription = "World background",
                    modifier = Modifier.fillMaxWidth().height((2361f * ratio).dp).offset(y = globalYOffset.dp),
                    contentScale = ContentScale.FillWidth,
                )

                // Base Blue Planet
                val bpW = (1080f * ratio).dp
                val bpH = (1032f * ratio).dp
                Image(
                    bitmap = basicPlanetBitmap,
                    contentDescription = "Basic Planet",
                    modifier = Modifier
                        .size(bpW, bpH)
                        .offset(
                            x = 0.dp,
                            y = (669f * ratio + globalYOffset).dp
                        )
                )

                val grayMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }

                worldPlacements.forEachIndexed { index, place ->
                    val region = GameCatalog.regions[index]
                    val isRegionUnlocked = characters.any { it.regionId == region.id && it.characterId in unlockedCharacterIds }
                    val isSelected = index == zoomingRegionIndex
                    val pieceScale = if (isSelected) 1f + 0.15f * zoomProgress.value else 1f
                    
                    val pieceW = (regionLayers[index]!!.width * ratio).dp
                    val pieceH = (regionLayers[index]!!.height * ratio).dp

                    // Continent Sprite
                    Image(
                        bitmap = regionLayers[index]!!,
                        contentDescription = region.name,
                        modifier = Modifier
                            .size(pieceW, pieceH)
                            .offset(
                                x = (place.figmaX * ratio).dp,
                                y = (place.figmaY * ratio + globalYOffset).dp
                            )
                            .graphicsLayer {
                                scaleX = pieceScale
                                scaleY = pieceScale
                            }
                            .soundClickable(enabled = zoomingRegionIndex == null) {
                                zoomingRegionIndex = index
                                scope.launch {
                                    zoomProgress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                                    onOpenRegion(region.id)
                                    zoomProgress.snapTo(0f) // Reset instantly for when we return
                                    zoomingRegionIndex = null
                                }
                            },
                        colorFilter = if (isRegionUnlocked || isSelected) null else ColorFilter.colorMatrix(grayMatrix),
                    )
                    
                    // Floating Particle Sprite
                    if (isRegionUnlocked || isSelected) {
                        val pW = particleLayers[index]!!.width.toFloat()
                        val pH = particleLayers[index]!!.height.toFloat()
                        val particleSize = (1080f * ratio * 0.12f).dp
                        val particleSizeH = particleSize * (pH / pW)
                        val bounceY = sin(floatTime + index) * 5f

                        Image(
                            bitmap = particleLayers[index]!!,
                            contentDescription = null,
                            modifier = Modifier
                                .size(particleSize, particleSizeH)
                                .offset(
                                    x = (place.figmaX * ratio).dp + pieceW * 0.6f,
                                    y = (place.figmaY * ratio).dp + globalYOffset.dp + pieceH * 0.2f
                                )
                                .graphicsLayer { translationY = bounceY * density }
                        )
                    }
                }
            }
        }

        // Overlay transition fade
        if (zoomProgress.value > 0.05f) {
            val alphaFade = ((zoomProgress.value) * 1.5f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = alphaFade))
                    .zIndex(10f)
            )
        }

        // Top UI 
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .zIndex(5f)
                .graphicsLayer { alpha = 1f - zoomProgress.value },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BackDrawableButton(
                    contentDescription = "뒤로가기",
                    onClick = onBack,
                )
                Text(
                    text = "티스티스별",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = Color.White,
                )
            }
            Text(
                text = "해금된 지역을 눌러 캐릭터와 스토리를 확인해 보세요.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.padding(start = 16.dp, top = 2.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Progress: ${unlockedCharacterIds.size}/${characters.size}",
                color = Color.White,
            )
        }

        WorldMapInfoButton(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp),
            onClick = { onShowIntroVideoChange(true) },
        )

        if (showIntroVideo) {
            AssetVideoOverlay(
                assetPath = "world_map/intro.mp4",
                onFinished = { onShowIntroVideoChange(false) },
            )
        }
    }
}

@Composable
private fun WorldMapInfoButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val soundPlayer = LocalSoundEffectPlayer.current
    Surface(
        modifier = modifier.size(42.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
        onClick = {
            soundPlayer?.playClickSound()
            onClick()
        },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "World map introduction",
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun AssetVideoOverlay(
    assetPath: String,
    onFinished: () -> Unit,
) {
    val context = LocalContext.current
    var isPreparing by remember { mutableStateOf(true) }
    var videoAspectRatio by remember { mutableStateOf(16f / 9f) }
    var textureView by remember { mutableStateOf<TextureView?>(null) }

    DisposableEffect(context, assetPath, textureView) {
        val currentTextureView = textureView
        var mediaPlayer: MediaPlayer? = null
        var surface: AndroidSurface? = null

        fun releasePlayer() {
            mediaPlayer?.setSurface(null)
            mediaPlayer?.release()
            mediaPlayer = null
            surface?.release()
            surface = null
        }

        if (currentTextureView != null) {
            val listener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(
                    surfaceTexture: SurfaceTexture,
                    width: Int,
                    height: Int,
                ) {
                    runCatching {
                        val afd = context.assets.openFd(assetPath)
                        surface = AndroidSurface(surfaceTexture)
                        mediaPlayer = MediaPlayer().apply {
                            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                            setSurface(surface)
                            isLooping = false
                            setOnPreparedListener {
                                if (it.videoWidth > 0 && it.videoHeight > 0) {
                                    videoAspectRatio = it.videoWidth.toFloat() / it.videoHeight.toFloat()
                                }
                                isPreparing = false
                                it.start()
                            }
                            setOnVideoSizeChangedListener { _, width, height ->
                                if (width > 0 && height > 0) {
                                    videoAspectRatio = width.toFloat() / height.toFloat()
                                }
                            }
                            setOnCompletionListener {
                                releasePlayer()
                                onFinished()
                            }
                            setOnErrorListener { _, _, _ ->
                                releasePlayer()
                                onFinished()
                                true
                            }
                            prepareAsync()
                        }
                        afd.close()
                    }.getOrElse {
                        isPreparing = false
                        releasePlayer()
                        onFinished()
                    }
                }

                override fun onSurfaceTextureSizeChanged(
                    surface: SurfaceTexture,
                    width: Int,
                    height: Int,
                ) = Unit

                override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                    releasePlayer()
                    return true
                }

                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
            }

            currentTextureView.surfaceTextureListener = listener
            if (currentTextureView.isAvailable) {
                currentTextureView.surfaceTexture?.let { availableTexture ->
                    listener.onSurfaceTextureAvailable(
                        availableTexture,
                        currentTextureView.width,
                        currentTextureView.height,
                    )
                }
            }
        }

        onDispose {
            releasePlayer()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "티스티스 왕국의 스파키스가 도움을 청하러 왔어요",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(videoAspectRatio)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { viewContext ->
                        TextureView(viewContext).also { textureView = it }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { textureView = it },
                )

                if (isPreparing) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
            Spacer(modifier = Modifier.weight(1.2f))
        }
    }
}


@Composable
private fun RegionDetailScreen(
    region: RegionInfo,
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    profileId: Long,
    accessToken: String?,
    selectedCharacterId: Long?,
    onCharacterSelected: (Long?) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val backgroundBitmap = rememberImageBitmap("world_map/WorldBackground.png")
    val regionBitmap = rememberImageBitmap(region.assetPath)
    val selectedCharacter = selectedCharacterId?.let { id ->
        characters.firstOrNull { it.characterId == id }
    }
    val unlockedCharacters = remember(characters, unlockedCharacterIds) {
        characters.filter { it.characterId in unlockedCharacterIds }
    }
    val allUnlocked = characters.isNotEmpty() && characters.all { it.characterId in unlockedCharacterIds }
    val repository = remember { CharacterRepository() }
    var detail by remember(region.id, selectedCharacterId, profileId) {
        mutableStateOf<CharacterCollectionDetail?>(null)
    }
    var isDetailLoading by remember(region.id, selectedCharacterId, profileId) {
        mutableStateOf(false)
    }
    var detailRequestId by remember(region.id, profileId) { mutableLongStateOf(0L) }

    LaunchedEffect(profileId, unlockedCharacterIds) {
        val verifiedId = selectedCharacterId?.takeIf { it in unlockedCharacterIds }
        if (verifiedId != selectedCharacterId) {
            onCharacterSelected(verifiedId)
        }
    }

    LaunchedEffect(selectedCharacterId, profileId, accessToken) {
        val characterId = selectedCharacterId
        android.util.Log.d("StoryFlow", "worldmap selection profileId=$profileId characterId=$characterId")
        detail = null
        if (characterId == null || profileId <= 0L) {
            isDetailLoading = false
            return@LaunchedEffect
        }

        isDetailLoading = true
        repository.updateAccessToken(accessToken)
        val requestId = detailRequestId + 1L
        detailRequestId = requestId
        val loadedDetail = runCatching {
            withContext(Dispatchers.IO) {
                repository.fetchCharacterCollectionDetail(
                    profileId = profileId,
                    characterId = characterId,
                )
            }
        }.getOrNull()
        if (detailRequestId == requestId && selectedCharacterId == characterId) {
            detail = loadedDetail
            isDetailLoading = false
            android.util.Log.d(
                "StoryFlow",
                "worldmap detail applied profileId=$profileId characterId=$characterId hasVideo=${!loadedDetail?.characterStoryVideoUrl.isNullOrBlank()}",
            )
        } else {
            android.util.Log.d(
                "StoryFlow",
                "worldmap detail ignored requestId=$requestId currentRequestId=$detailRequestId selectedCharacterId=$selectedCharacterId",
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (backgroundBitmap != null) {
            Image(
                bitmap = backgroundBitmap,
                contentDescription = "World background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFEAF4FF)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DetailTopBar(
                title = region.name,
                onBack = onBack,
                onHome = onHome,
                contentColor = Color.White,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.92f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    selectedCharacter != null -> {
                        StoryVideoPanel(
                            title = detail?.characterName ?: selectedCharacter.name,
                            videoUrl = detail?.characterStoryVideoUrl,
                            isLoading = isDetailLoading,
                        )
                    }

                    !allUnlocked -> {
                        UnveiledRegionPanel()
                    }

                    else -> {
                        CelebrationRegionPanel(
                            region = region,
                            regionBitmap = regionBitmap,
                            characters = unlockedCharacters,
                        )
                    }
                }
            }

            CharacterGrid(
                characters = characters,
                unlockedCharacterIds = unlockedCharacterIds,
                selectedCharacterId = selectedCharacterId,
                onCharacterToggle = { characterId ->
                    onCharacterSelected(
                        if (selectedCharacterId == characterId) null else characterId
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun UnveiledRegionPanel() {
    val unveiledBitmap = rememberImageBitmap("world_map/unveiled.png")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (unveiledBitmap != null) {
            Image(
                bitmap = unveiledBitmap,
                contentDescription = "Unveiled region",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99303340)),
            )
        }

        Text(
            text = "아직 구하지 못한 친구들이 있어요",
            color = Color(0xFFFFD54F),
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun CelebrationRegionPanel(
    region: RegionInfo,
    regionBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    characters: List<CharacterInfo>,
) {
    val overlayCharacters = characters.take(6)
    val positions = listOf(
        0.18f to 0.55f,
        0.34f to 0.42f,
        0.50f to 0.60f,
        0.66f to 0.44f,
        0.80f to 0.58f,
        0.50f to 0.30f,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(Color.Transparent),
    ) {
        if (regionBitmap != null) {
            Image(
                bitmap = regionBitmap,
                contentDescription = region.name,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 3f
                        scaleY = 3f
                    },
                contentScale = ContentScale.Crop,
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val w = maxWidth
            val h = maxHeight
            overlayCharacters.forEachIndexed { index, character ->
                val (xFraction, yFraction) = positions.getOrElse(index) { 0.5f to 0.5f }
                BobCharacterImage(
                    character = character,
                    index = index,
                    xOffset = w * xFraction,
                    yOffset = h * yFraction,
                )
            }
        }
    }
}

@Composable
private fun BobCharacterImage(
    character: CharacterInfo,
    index: Int,
    xOffset: androidx.compose.ui.unit.Dp,
    yOffset: androidx.compose.ui.unit.Dp,
) {
    val bobTransition = rememberInfiniteTransition(label = "bob_${character.characterId}")
    val bobOffset by bobTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850 + (index * 80)),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob_offset_${character.characterId}",
    )
    AsyncImage(
        model = character.imageUrl.toWorldMapImageModel(),
        contentDescription = character.name,
        modifier = Modifier
            .fillMaxWidth(0.16f)
            .aspectRatio(1f)
            .offset(
                x = xOffset,
                y = yOffset + bobOffset.dp,
            ),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun CharacterGrid(
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    selectedCharacterId: Long?,
    onCharacterToggle: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        characters.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { character ->
                    val isUnlocked = character.characterId in unlockedCharacterIds
                    CharacterPortraitCard(
                        character = character,
                        isUnlocked = isUnlocked,
                        isSelected = selectedCharacterId == character.characterId,
                        modifier = Modifier.weight(1f),
                        onClick = onCharacterToggle,
                    )
                }
                repeat(3 - row.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CharacterPortraitCard(
    character: CharacterInfo,
    isUnlocked: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: (Long) -> Unit,
) {
    val soundPlayer = LocalSoundEffectPlayer.current
    val cardBorder = if (isSelected) BorderStroke(2.dp, Color(0xFFFFD54F)) else null

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .soundClickable(enabled = isUnlocked) { onClick(character.characterId) },
            shape = RoundedCornerShape(20.dp),
            color = if (isSelected) Color.White.copy(alpha = 0.22f) else Color.Transparent,
            border = cardBorder,
            shadowElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = character.imageUrl.toWorldMapImageModel(),
                    contentDescription = character.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (isUnlocked) {
                        null
                    } else {
                        ColorFilter.tint(Color.Black, blendMode = BlendMode.SrcIn)
                    },
                )
            }
        }

        if (isUnlocked) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) Color(0xFFFFF4B0) else Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    onHome: () -> Unit,
    contentColor: Color = Color(0xFF16324F),
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackDrawableButton(
            contentDescription = "뒤로가기",
            onClick = onBack,
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        HomeDrawableButton(
            contentDescription = "메인 화면",
            onClick = onHome,
        )
    }
}

@Composable
private fun BackDrawableButton(
    contentDescription: String,
    onClick: () -> Unit,
) {
    val soundPlayer = LocalSoundEffectPlayer.current
    Image(
        painter = painterResource(R.drawable.back),
        contentDescription = contentDescription,
        modifier = Modifier
            .height(42.dp)
            .soundClickable(onClick = onClick),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun HomeDrawableButton(
    contentDescription: String,
    onClick: () -> Unit,
) {
    val soundPlayer = LocalSoundEffectPlayer.current
    Image(
        painter = painterResource(R.drawable.home),
        contentDescription = contentDescription,
        modifier = Modifier
            .height(36.dp)
            .soundClickable(onClick = onClick),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun StoryVideoPanel(
    title: String,
    videoUrl: String?,
    isLoading: Boolean,
) {
    var videoAspectRatio by remember(videoUrl) { mutableStateOf(16f / 9f) }
    var textureView by remember(videoUrl) { mutableStateOf<TextureView?>(null) }

    DisposableEffect(videoUrl, textureView) {
        val currentTextureView = textureView
        var mediaPlayer: MediaPlayer? = null
        var surface: AndroidSurface? = null

        fun releasePlayer() {
            mediaPlayer?.setSurface(null)
            mediaPlayer?.release()
            mediaPlayer = null
            surface?.release()
            surface = null
            if (!videoUrl.isNullOrBlank()) {
                android.util.Log.d("StoryFlow", "story panel dispose url=$videoUrl")
            }
        }

        if (!videoUrl.isNullOrBlank() && currentTextureView != null) {
            val listener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(
                    surfaceTexture: SurfaceTexture,
                    width: Int,
                    height: Int,
                ) {
                    runCatching {
                        surface = AndroidSurface(surfaceTexture)
                        mediaPlayer = MediaPlayer().apply {
                            setDataSource(videoUrl)
                            setSurface(surface)
                            isLooping = true
                            setOnPreparedListener {
                                if (it.videoWidth > 0 && it.videoHeight > 0) {
                                    videoAspectRatio = it.videoWidth.toFloat() / it.videoHeight.toFloat()
                                }
                                android.util.Log.d("StoryFlow", "story panel prepared url=$videoUrl")
                                it.start()
                            }
                            setOnInfoListener { _, what, extra ->
                                android.util.Log.d(
                                    "StoryFlow",
                                    "story panel info url=$videoUrl what=$what extra=$extra",
                                )
                                false
                            }
                            setOnVideoSizeChangedListener { _, width, height ->
                                if (width > 0 && height > 0) {
                                    videoAspectRatio = width.toFloat() / height.toFloat()
                                }
                            }
                            setOnCompletionListener {
                                android.util.Log.d("StoryFlow", "story panel completion url=$videoUrl")
                            }
                            setOnErrorListener { _, what, extra ->
                                android.util.Log.d(
                                    "StoryFlow",
                                    "story panel error url=$videoUrl what=$what extra=$extra",
                                )
                                true
                            }
                            android.util.Log.d("StoryFlow", "story panel create view url=$videoUrl")
                            prepareAsync()
                        }
                    }.onFailure {
                        android.util.Log.d("StoryFlow", "story panel error url=$videoUrl what=-1 extra=-1")
                        releasePlayer()
                    }
                }

                override fun onSurfaceTextureSizeChanged(
                    surface: SurfaceTexture,
                    width: Int,
                    height: Int,
                ) = Unit

                override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                    releasePlayer()
                    return true
                }

                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
            }

            currentTextureView.surfaceTextureListener = listener
            if (currentTextureView.isAvailable) {
                currentTextureView.surfaceTexture?.let { availableTexture ->
                    listener.onSurfaceTextureAvailable(
                        availableTexture,
                        currentTextureView.width,
                        currentTextureView.height,
                    )
                }
            }
        }

        onDispose {
            releasePlayer()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF102033)),
    ) {
        if (!videoUrl.isNullOrBlank()) {
            key(videoUrl) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    AndroidView(
                        factory = { viewContext ->
                            TextureView(viewContext).also { textureView = it }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(videoAspectRatio),
                        update = { textureView = it },
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isLoading) {
                        "스토리 정보를 불러오는 중이에요."
                    } else {
                        "스토리 영상을 불러오지 못했어요."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private data class WorldMapPlacement(
    val regionIndex: Int,
    val figmaX: Float,
    val figmaY: Float,
)

private fun String.toWorldMapImageModel(): String {
    val trimmed = trim()
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "file:///android_asset/$trimmed"
    }
}
@Composable
private fun BgmPlayer(resId: Int, isDucked: Boolean) {
    val context = LocalContext.current
    
    // Remember the MediaPlayer so it persists during recomposition
    val mediaPlayer = remember(resId) {
        android.util.Log.d("BGM", "Creating MediaPlayer for resId: $resId")
        try {
            MediaPlayer.create(context, resId).apply {
                isLooping = true
                setVolume(1.0f, 1.0f)
                start() // Start immediately
            }
        } catch (e: Exception) {
            android.util.Log.e("BGM", "Error creating MediaPlayer: ${e.message}")
            null
        }
    }

    // Dynamic volume control (ducking)
    LaunchedEffect(isDucked, mediaPlayer) {
        mediaPlayer?.let {
            if (isDucked) {
                android.util.Log.d("BGM", "Ducking BGM Volume")
                it.setVolume(0.15f, 0.15f)
            } else {
                android.util.Log.d("BGM", "Restoring BGM Volume")
                it.setVolume(1.0f, 1.0f)
            }
        }
    }

    // Lifecyle management
    DisposableEffect(mediaPlayer) {
        onDispose {
            android.util.Log.d("BGM", "Releasing BGM MediaPlayer")
            runCatching {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            }
        }
    }
}
