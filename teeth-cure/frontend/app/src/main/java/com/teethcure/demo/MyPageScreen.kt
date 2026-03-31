package com.teethcure.demo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.delay

enum class MyPageDestination {
    Overview,
    Gallery,
    Settings,
}

private data class CalendarDayUiModel(
    val dayOfMonth: Int?,
    val photoUrl: String?,
    val isBrushed: Boolean = false,
)

private data class MyPageColors(
    val pageBackground: Color,
    val card: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val subtleBorder: Color,
    val calendarCell: Color,
    val calendarCellBorder: Color,
    val calendarPhotoPlaceholder: Color,
)

@Composable
private fun rememberMyPageColors(): MyPageColors {
    return remember {
        MyPageColors(
            pageBackground = Color(0xFFEAF4FF),
            card = Color.White.copy(alpha = 0.9f),
            primaryText = Color(0xFF16324F),
            secondaryText = Color(0xFF5C7792),
            subtleBorder = Color(0xFFE2F6FF),
            calendarCell = Color(0xFFEAF4FF),
            calendarCellBorder = Color.Transparent,
            calendarPhotoPlaceholder = Color(0xFFD7E6F7),
        )
    }
}

private fun profileImageRes(profileIndex: Int): Int = when (profileIndex) {
    2 -> R.drawable.profile_2
    3 -> R.drawable.profile_3
    else -> R.drawable.profile_1
}

@Composable
fun MyPageScreen(
    profileName: String,
    birthDate: String?,
    profileIndex: Int = 1,
    profiles: List<ProfileSummary> = emptyList(),
    currentProfileId: Long = -1L,
    onBack: () -> Unit,
    onSelectProfile: (ProfileSummary) -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCreateProfile: () -> Unit = {},
    canCreateMore: Boolean = true,
    datesWithPhotos: Set<LocalDate> = emptySet(),
    brushingLogDates: Set<LocalDate> = emptySet(),
    getPhotosForDate: (LocalDate) -> List<String> = { emptyList() },
) {
    val currentMonth = remember { YearMonth.now() }
    val calendarDays = remember(currentMonth, datesWithPhotos, brushingLogDates) {
        buildCalendarDays(currentMonth, datesWithPhotos, brushingLogDates, getPhotosForDate)
    }
    val colors = rememberMyPageColors()
    val otherProfiles = remember(profiles, currentProfileId) {
        profiles.filter { it.id != currentProfileId }
    }
    var showProfilePicker by remember { mutableStateOf(false) }
    var pickerAnchorX by remember { mutableStateOf(0) }
    var pickerAnchorY by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            BackArrowButton(onClick = onBack, colors = colors)
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.card)
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 프로필 이미지 + SyncAlt 버튼
                Box(
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        val pos = coordinates.positionInRoot()
                        pickerAnchorX = pos.x.roundToInt()
                        pickerAnchorY = pos.y.roundToInt() + coordinates.size.height
                    },
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    Image(
                        painter = painterResource(id = profileImageRes(profileIndex)),
                        contentDescription = profileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.subtleBorder, CircleShape),
                    )
                    if (otherProfiles.isNotEmpty() || canCreateMore) {
                        Box(
                            modifier = Modifier
                                .offset(x = 6.dp, y = 6.dp)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(colors.card)
                                .border(1.5.dp, colors.subtleBorder, CircleShape)
                                .clickable { showProfilePicker = !showProfilePicker },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SyncAlt,
                                contentDescription = "프로필 전환",
                                tint = colors.primaryText,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // 이름 | 생년월일 + 아이콘 버튼
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = profileName.ifBlank { "이름 없음" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText,
                        )
                        Text(
                            text = formatBirthDateLabel(birthDate),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallIconButton(colors = colors, onClick = onOpenGallery) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "갤러리",
                                tint = colors.primaryText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        SmallIconButton(colors = colors, onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "설정",
                                tint = colors.primaryText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.card)
                    .padding(horizontal = 4.dp, vertical = 20.dp),
            ) {
                Text(
                    text = "${currentMonth.year}.${currentMonth.monthValue.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primaryText,
                    fontSize = 28.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Spacer(modifier = Modifier.height(16.dp))
                CalendarGrid(days = calendarDays, colors = colors)
            }
        }

        // 프로필 피커 열릴 때 나머지 화면 dimming
        AnimatedVisibility(
            visible = showProfilePicker,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { showProfilePicker = false },
            )
        }

        // 다른 프로필 선택 — 달력 위에 오버레이로 등장
        if (otherProfiles.isNotEmpty() || canCreateMore) {
            Column(
                modifier = Modifier
                    .offset { IntOffset(pickerAnchorX, pickerAnchorY + with(density) { 8.dp.roundToPx() }) },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                otherProfiles.forEachIndexed { index, profile ->
                    val profileIdx = profiles.indexOf(profile) + 1
                    var visible by remember(showProfilePicker) { mutableStateOf(false) }

                    LaunchedEffect(showProfilePicker) {
                        if (showProfilePicker) {
                            delay(index * 80L)
                            visible = true
                        } else {
                            visible = false
                        }
                    }

                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(150)) + slideInVertically(
                            animationSpec = tween(200),
                            initialOffsetY = { -it / 2 },
                        ),
                        exit = fadeOut(tween(100)) + slideOutVertically(
                            animationSpec = tween(150),
                            targetOffsetY = { -it / 2 },
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(40.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable {
                                    onSelectProfile(profile)
                                    showProfilePicker = false
                                }
                                .padding(end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Image(
                                painter = painterResource(id = profileImageRes(profileIdx)),
                                contentDescription = profile.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, colors.subtleBorder, CircleShape),
                            )
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // 프로필 추가 버튼
                if (canCreateMore) {
                    var addVisible by remember(showProfilePicker) { mutableStateOf(false) }
                    LaunchedEffect(showProfilePicker) {
                        if (showProfilePicker) {
                            delay(otherProfiles.size * 80L)
                            addVisible = true
                        } else {
                            addVisible = false
                        }
                    }
                    AnimatedVisibility(
                        visible = addVisible,
                        enter = fadeIn(tween(150)) + slideInVertically(
                            animationSpec = tween(200),
                            initialOffsetY = { -it / 2 },
                        ),
                        exit = fadeOut(tween(100)) + slideOutVertically(
                            animationSpec = tween(150),
                            targetOffsetY = { -it / 2 },
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(40.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable {
                                    showProfilePicker = false
                                    onOpenCreateProfile()
                                }
                                .padding(end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(colors.card)
                                    .border(2.5.dp, colors.subtleBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "프로필 추가",
                                    tint = colors.primaryText,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Text(
                                text = "프로필 추가",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    currentName: String = "",
    currentBirthDate: String? = null,
    onSaveProfile: (name: String, birthDate: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, _, _ -> },
) {
    val colors = rememberMyPageColors()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var name by remember(currentName) { mutableStateOf(currentName) }
    var showDatePicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Parse initial birthDate to millis for DatePicker
    val initialMillis = remember(currentBirthDate) {
        if (currentBirthDate.isNullOrBlank()) null
        else runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(currentBirthDate)?.time
        }.getOrNull()
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
        },
    )
    val selectedBirthDate = remember(datePickerState.selectedDateMillis) {
        datePickerState.selectedDateMillis?.let {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(it))
        } ?: currentBirthDate.orEmpty()
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("확인") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("취소") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Column {
                BackArrowButton(onClick = onBack, colors = colors)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "프로필 수정",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.primaryText,
                    fontSize = 32.sp,
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Form Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.card)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 이름 필드
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("이름") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF5CC8FF),
                            focusedLabelColor = Color(0xFF5CC8FF),
                            cursorColor = Color(0xFF5CC8FF),
                            unfocusedBorderColor = colors.subtleBorder,
                            unfocusedLabelColor = colors.secondaryText,
                        ),
                        shape = RoundedCornerShape(14.dp),
                    )

                    // 생년월일 필드 (DatePicker 트리거)
                    OutlinedTextField(
                        value = selectedBirthDate,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("생년월일") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "날짜 선택",
                                tint = Color(0xFF5CC8FF),
                                modifier = Modifier.clickable { showDatePicker = true },
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF5CC8FF),
                            focusedLabelColor = Color(0xFF5CC8FF),
                            unfocusedBorderColor = colors.subtleBorder,
                            unfocusedLabelColor = colors.secondaryText,
                            disabledBorderColor = colors.subtleBorder,
                            disabledLabelColor = colors.secondaryText,
                            disabledTextColor = colors.primaryText,
                        ),
                        textStyle = TextStyle(fontSize = 13.sp),
                        shape = RoundedCornerShape(14.dp),
                        enabled = false,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 확인 버튼
                Button(
                    onClick = {
                        if (!isSaving && name.isNotBlank() && selectedBirthDate.isNotBlank()) {
                            isSaving = true
                            onSaveProfile(name, selectedBirthDate) { success, message ->
                                isSaving = false
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5CC8FF),
                    ),
                    shape = RoundedCornerShape(28.dp),
                ) {
                    Text(
                        text = if (isSaving) "저장 중..." else "확인",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 로그아웃 버튼 (확인 버튼 바로 아래)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "로그아웃",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    color = Color(0xFFFF7A7A),
                    modifier = Modifier.clickable(onClick = onLogout),
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
fun GalleryScreen(
    onBack: () -> Unit,
    photos: List<String> = emptyList(),
) {
    val colors = rememberMyPageColors()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.main_bg),
            contentDescription = "배경",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
        BackArrowButton(onClick = onBack, colors = colors)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "갤러리",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.primaryText,
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.card)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📷", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "아직 저장된 양치 사진이 없어요.\n열심히 양치하면 사진이 찍혀요!",
                        color = colors.secondaryText,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        } else {
            var selectedPhoto by remember { mutableStateOf<String?>(null) }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(photos) { url ->
                    GalleryPhotoItem(url = url, onClick = { selectedPhoto = url })
                }
            }

            selectedPhoto?.let { url ->
                PhotoViewerDialog(
                    url = url,
                    onDismiss = { selectedPhoto = null },
                )
            }
        }
    }
    }
}

@Composable
private fun GalleryPhotoItem(url: String, onClick: () -> Unit) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context).data(url).crossfade(true).build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        onError = { android.util.Log.e("Gallery", "image load error: url=$url, err=${it.result.throwable}") },
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    )
}

@Composable
private fun PhotoViewerDialog(url: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(url).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "✕", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun SmallIconButton(
    colors: MyPageColors,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .border(2.5.dp, colors.subtleBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun BackArrowButton(onClick: () -> Unit, colors: MyPageColors) {
    Image(
        painter = painterResource(id = R.drawable.back),
        contentDescription = "뒤로가기",
        modifier = Modifier
            .size(36.dp)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun CalendarGrid(days: List<CalendarDayUiModel>, colors: MyPageColors) {
    val dayLabels = listOf("일", "월", "화", "수", "목", "금", "토")
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            dayLabels.forEach { label ->
                Box(modifier = Modifier.weight(1f).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.secondaryText,
                        fontSize = 15.sp,
                    )
                }
            }
        }
        days.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                week.forEach { day ->
                    CalendarDayCell(day = day, colors = colors, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(day: CalendarDayUiModel, colors: MyPageColors, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Box(
        modifier = modifier.aspectRatio(0.65f),
        contentAlignment = Alignment.Center,
    ) {
        if (day.dayOfMonth == null) return@Box

        val dayNumber = day.dayOfMonth

        if (day.photoUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(day.photoUrl).crossfade(true).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Text(
                    text = dayNumber.toString(),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.calendarCell),
                contentAlignment = Alignment.Center,
            ) {
                if (day.isBrushed) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .background(Color(0xFF4FD3FF).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.5.dp, Color(0xFF4FD3FF).copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✨",
                            fontSize = 14.sp,
                            modifier = Modifier.offset(y = (-4).dp)
                        )
                    }
                }
                
                Text(
                    text = dayNumber.toString(),
                    color = if (day.isBrushed) Color(0xFF16324F) else colors.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = if (day.isBrushed) FontWeight.Bold else FontWeight.Medium,
                    modifier = if (day.isBrushed) Modifier.offset(y = 8.dp) else Modifier
                )
            }
        }
    }
}

private fun formatBirthDateLabel(birthDate: String?): String {
    if (birthDate.isNullOrBlank()) return ""
    return birthDate.replace('-', '.')
}

private fun buildCalendarDays(
    month: YearMonth,
    datesWithPhotos: Set<LocalDate>,
    brushingLogDates: Set<LocalDate>,
    getPhotosForDate: (LocalDate) -> List<String>,
): List<CalendarDayUiModel> {
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val totalDays = month.lengthOfMonth()
    val days = mutableListOf<CalendarDayUiModel>()

    repeat(firstDayOffset) { days += CalendarDayUiModel(dayOfMonth = null, photoUrl = null, isBrushed = false) }

    for (day in 1..totalDays) {
        val date = month.atDay(day)
        val photoUrl = if (date in datesWithPhotos) getPhotosForDate(date).firstOrNull() else null
        val isBrushed = date in brushingLogDates
        days += CalendarDayUiModel(dayOfMonth = day, photoUrl = photoUrl, isBrushed = isBrushed)
    }

    while (days.size % 7 != 0) { days += CalendarDayUiModel(dayOfMonth = null, photoUrl = null, isBrushed = false) }

    return days
}