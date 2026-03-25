package com.teethcure.demo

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
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

enum class MyPageDestination {
    Overview,
    Gallery,
}

private data class CalendarDayUiModel(
    val dayOfMonth: Int?,
    val photoFile: File?,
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
    val scheme = MaterialTheme.colorScheme
    return remember(scheme) {
        MyPageColors(
            pageBackground = scheme.background,
            card = scheme.surface,
            primaryText = scheme.onSurface,
            secondaryText = scheme.onSurfaceVariant,
            subtleBorder = scheme.outline.copy(alpha = 0.22f),
            calendarCell = Color(0xFFF1F3F8),
            calendarCellBorder = Color(0xFFD7DCEA),
            calendarPhotoPlaceholder = Color(0xFFD7E6F7),
        )
    }
}

@Composable
fun MyPageScreen(
    profileName: String,
    birthDate: String?,
    onBack: () -> Unit,
    onChangeProfile: () -> Unit,
    onOpenGallery: () -> Unit,
    datesWithPhotos: Set<LocalDate> = emptySet(),
    getPhotosForDate: (LocalDate) -> List<File> = { emptyList() },
) {
    val currentMonth = remember { YearMonth.now() }
    val calendarDays = remember(currentMonth, datesWithPhotos) {
        buildCalendarDays(currentMonth, datesWithPhotos, getPhotosForDate)
    }
    val colors = rememberMyPageColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        BackArrowButton(onClick = onBack, colors = colors)
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(102.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .border(1.dp, colors.subtleBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profileName.takeIf { it.isNotBlank() } ?: "PROFILE",
                    color = colors.primaryText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = profileName.ifBlank { "이름 없음" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText,
                )
                Text(
                    text = formatBirthDateLabel(birthDate),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.secondaryText,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MyPageActionButton(
                        modifier = Modifier.weight(1f),
                        label = "프로필 변경",
                        icon = Icons.Rounded.Person,
                        gradientColors = listOf(Color(0xFFFF8A80), Color(0xFFFF5252)),
                        onClick = onChangeProfile,
                    )
                    MyPageActionButton(
                        modifier = Modifier.weight(1f),
                        label = "갤러리",
                        icon = Icons.Rounded.Star,
                        gradientColors = listOf(Color(0xFF64B5F6), Color(0xFF1976D2)),
                        onClick = onOpenGallery,
                    )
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
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primaryText,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(16.dp))
            CalendarGrid(days = calendarDays, colors = colors)
        }
    }
}

@Composable
fun GalleryScreen(
    onBack: () -> Unit,
    photos: List<File> = emptyList(),
) {
    val colors = rememberMyPageColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBackground)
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
            var selectedPhoto by remember { mutableStateOf<File?>(null) }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(photos) { file ->
                    GalleryPhotoItem(file = file, onClick = { selectedPhoto = file })
                }
            }

            selectedPhoto?.let { photo ->
                PhotoViewerDialog(
                    file = photo,
                    onDismiss = { selectedPhoto = null },
                )
            }
        }
    }
}

@Composable
private fun GalleryPhotoItem(file: File, onClick: () -> Unit) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context).data(file).crossfade(true).build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    )
}

@Composable
private fun PhotoViewerDialog(file: File, onDismiss: () -> Unit) {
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
                model = ImageRequest.Builder(context).data(file).crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            // 닫기 버튼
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
private fun BackArrowButton(onClick: () -> Unit, colors: MyPageColors) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(colors.card)
            .border(1.dp, colors.subtleBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "←",
            style = MaterialTheme.typography.titleLarge,
            color = colors.primaryText,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun MyPageActionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(62.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = gradientColors.last().copy(alpha = 0.4f),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(gradientColors))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Text(text = label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.3.sp)
        }
    }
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
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.secondaryText,
                        fontSize = 11.sp,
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

        if (day.photoFile != null) {
            // 사진 있는 날 — 사진이 셀을 꽉 채움
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(day.photoFile).crossfade(true).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // 날짜 배지 — 좌하단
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
            // 사진 없는 날 — 연한 배경에 날짜만
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.calendarCell),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = dayNumber.toString(),
                    color = colors.secondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

private fun formatBirthDateLabel(birthDate: String?): String {
    if (birthDate.isNullOrBlank()) return "생년월일 정보 없음"
    return "생년월일 ${birthDate.replace('-', '.')}"
}

private fun buildCalendarDays(
    month: YearMonth,
    datesWithPhotos: Set<LocalDate>,
    getPhotosForDate: (LocalDate) -> List<File>,
): List<CalendarDayUiModel> {
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val totalDays = month.lengthOfMonth()
    val days = mutableListOf<CalendarDayUiModel>()

    repeat(firstDayOffset) { days += CalendarDayUiModel(dayOfMonth = null, photoFile = null) }

    for (day in 1..totalDays) {
        val date = month.atDay(day)
        val photoFile = if (date in datesWithPhotos) getPhotosForDate(date).firstOrNull() else null
        days += CalendarDayUiModel(dayOfMonth = day, photoFile = photoFile)
    }

    while (days.size % 7 != 0) { days += CalendarDayUiModel(dayOfMonth = null, photoFile = null) }

    return days
}
