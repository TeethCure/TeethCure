package com.teethcure.demo

import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage

@Composable
fun WorldMapJourneyScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
) {
    val characters = uiState.characterCatalog.characters
    var selectedRegionId by rememberSaveable(uiState.selectedProfile?.id) { mutableStateOf<Long?>(null) }
    var selectedCharacterId by rememberSaveable(uiState.selectedProfile?.id) { mutableStateOf<Long?>(null) }
    val selectedRegion = selectedRegionId?.let(GameCatalog::regionById)
    val selectedCharacter = selectedCharacterId?.let { id ->
        characters.firstOrNull { it.characterId == id }
    }

    when {
        selectedRegion != null && selectedCharacter != null -> {
            CharacterStoryScreen(
                character = selectedCharacter,
                region = selectedRegion,
                profileId = uiState.selectedProfile?.id ?: -1L,
                accessToken = uiState.accessToken,
                onBack = { selectedCharacterId = null },
                onHome = {
                    selectedCharacterId = null
                    selectedRegionId = null
                    onBack()
                },
            )
        }

        selectedRegion != null -> {
            RegionDetailScreen(
                region = selectedRegion,
                characters = GameCatalog.charactersByUnveilOrder(
                    characters.filter { it.regionId == selectedRegion.id },
                ),
                unlockedCharacterIds = uiState.unlockedCharacterIds,
                onBack = { selectedRegionId = null },
                onHome = {
                    selectedCharacterId = null
                    selectedRegionId = null
                    onBack()
                },
                onCharacterClick = { characterId ->
                    if (characterId in uiState.unlockedCharacterIds) {
                        selectedCharacterId = characterId
                    }
                },
            )
        }

        else -> {
            WorldMapOverviewScreen(
                characters = characters,
                unlockedCharacterIds = uiState.unlockedCharacterIds,
                onBack = onBack,
                onOpenRegion = { selectedRegionId = it },
            )
        }
    }
}

@Composable
private fun WorldMapOverviewScreen(
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    onBack: () -> Unit,
    onOpenRegion: (Long) -> Unit,
) {
    val backgroundBitmap = rememberImageBitmap("world_map/WorldBackground.png")
    val toothBitmap = rememberImageBitmap("world_map/tooth.png")
    val regionBitmaps = GameCatalog.regions.map { region ->
        region to rememberImageBitmap(region.assetPath)
    }
    val worldPlacements = listOf(
        WorldMapPlacement(0, 0.36f, 0.08f, 0.64f),
        WorldMapPlacement(1, 0.39f, 0.03f, 0.30f),
        WorldMapPlacement(2, 0.42f, 0.28f, 0.05f),
        WorldMapPlacement(3, 0.39f, 0.56f, 0.30f),
        WorldMapPlacement(4, 0.40f, 0.56f, 0.60f),
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (backgroundBitmap == null || toothBitmap == null || regionBitmaps.any { it.second == null }) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                val grayMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }
                val verticalShift = maxHeight * 0.08f

                worldPlacements.forEach { placement ->
                    val region = GameCatalog.regions[placement.regionIndex]
                    val bitmap = regionBitmaps[placement.regionIndex].second ?: return@forEach
                    val isUnlocked = characters.any {
                        it.regionId == region.id && it.characterId in unlockedCharacterIds
                    }

                    Image(
                        bitmap = bitmap,
                        contentDescription = region.name,
                        modifier = Modifier
                            .fillMaxWidth(placement.widthFraction)
                            .offset(
                                x = maxWidth * placement.xFraction,
                                y = (maxHeight * placement.yFraction) + verticalShift,
                            )
                            .clickable(enabled = isUnlocked) { onOpenRegion(region.id) },
                        colorFilter = if (isUnlocked) null else ColorFilter.colorMatrix(grayMatrix),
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
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.back_arrow),
                        contentDescription = "뒤로가기",
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = "TeethTeeth Kingdom",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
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
    }
}

@Composable
private fun RegionDetailScreen(
    region: RegionInfo,
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onCharacterClick: (Long) -> Unit,
) {
    val backgroundBitmap = rememberImageBitmap("world_map/WorldBackground.png")
    val regionBitmap = rememberImageBitmap(region.assetPath)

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
                if (regionBitmap != null) {
                    Image(
                        bitmap = regionBitmap,
                        contentDescription = region.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.28f),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text("지역 이미지를 불러오는 중이에요.", color = Color.White)
                }
            }

            CharacterGrid(
                characters = characters,
                unlockedCharacterIds = unlockedCharacterIds,
                onCharacterClick = onCharacterClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CharacterGrid(
    characters: List<CharacterInfo>,
    unlockedCharacterIds: Set<Long>,
    onCharacterClick: (Long) -> Unit,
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
                    CharacterPortraitCard(
                        character = character,
                        isUnlocked = character.characterId in unlockedCharacterIds,
                        modifier = Modifier.weight(1f),
                        onClick = onCharacterClick,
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
    modifier: Modifier = Modifier,
    onClick: (Long) -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(if (isUnlocked) Color.White else Color.Transparent)
                .clickable(enabled = isUnlocked) { onClick(character.characterId) },
            contentAlignment = Alignment.Center,
        ) {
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

        if (isUnlocked) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF16324F),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CharacterStoryScreen(
    character: CharacterInfo,
    region: RegionInfo,
    profileId: Long,
    accessToken: String?,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val storyMeta = remember(character.characterId, region.id) {
        CharacterStoryCatalog.metaFor(character, region)
    }
    val repository = remember { CharacterRepository() }
    var detail by remember(character.characterId, profileId) {
        mutableStateOf<CharacterCollectionDetail?>(null)
    }
    var isDetailLoading by remember(character.characterId, profileId) {
        mutableStateOf(profileId > 0L)
    }

    LaunchedEffect(character.characterId, profileId, accessToken) {
        detail = null
        if (profileId <= 0L) {
            isDetailLoading = false
            return@LaunchedEffect
        }

        isDetailLoading = true
        repository.updateAccessToken(accessToken)
        detail = runCatching {
            repository.fetchCharacterCollectionDetail(
                profileId = profileId,
                characterId = character.characterId,
            )
        }.getOrNull()
        isDetailLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF4FF))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        DetailTopBar(
            title = character.name,
            onBack = onBack,
            onHome = onHome,
        )

        StoryVideoPanel(
            title = detail?.characterName?.let { name -> "$name 의 스토리" } ?: storyMeta.storyTitle,
            videoUrl = detail?.characterStoryVideoUrl,
            isLoading = isDetailLoading,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AsyncImage(
                model = (detail?.characterMainImageUrl ?: character.imageUrl).toWorldMapImageModel(),
                contentDescription = character.name,
                modifier = Modifier
                    .fillMaxWidth(0.46f)
                    .aspectRatio(1f),
                contentScale = ContentScale.Fit,
            )
            Text(
                text = detail?.characterDescription
                    ?.takeIf { it.isNotBlank() }
                    ?: storyMeta.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF35506B),
                textAlign = TextAlign.Center,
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
        Box(
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.back_arrow),
                contentDescription = "뒤로가기",
                modifier = Modifier.size(24.dp),
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        IconButton(onClick = onHome) {
            Icon(
                painter = painterResource(R.drawable.home),
                contentDescription = "메인 화면",
                tint = contentColor,
            )
        }
    }
}

@Composable
private fun StoryVideoPanel(
    title: String,
    videoUrl: String?,
    isLoading: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF102033))
            .aspectRatio(16f / 9f),
    ) {
        if (!videoUrl.isNullOrBlank()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    VideoView(context).apply {
                        setVideoURI(Uri.parse(videoUrl))
                        setOnPreparedListener { mediaPlayer ->
                            mediaPlayer.isLooping = true
                            start()
                        }
                    }
                },
                update = { videoView ->
                    if (!videoView.isPlaying) {
                        videoView.start()
                    }
                },
            )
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
    val widthFraction: Float,
    val xFraction: Float,
    val yFraction: Float,
)

private data class CharacterStoryMeta(
    val storyTitle: String,
    val description: String,
)

private object CharacterStoryCatalog {
    fun metaFor(character: CharacterInfo, region: RegionInfo): CharacterStoryMeta {
        return CharacterStoryMeta(
            storyTitle = "${character.name}의 스토리",
            description = "${character.name}은(는) ${region.name}에서 만날 수 있는 캐릭터예요. " +
                "양치 모험을 통해 친구들을 돕고, 치아 왕국을 건강하게 지키는 역할을 맡고 있어요.",
        )
    }
}

private fun String.toWorldMapImageModel(): String {
    val trimmed = trim()
    return when {
        trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
        else -> "file:///android_asset/$trimmed"
    }
}
