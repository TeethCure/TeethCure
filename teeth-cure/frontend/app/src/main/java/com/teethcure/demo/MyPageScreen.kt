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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.YearMonth

enum class MyPageDestination {
    Overview,
    Gallery,
}

private data class CalendarDayUiModel(
    val dayOfMonth: Int?,
    val hasPhoto: Boolean,
)

private data class MyPageColors(
    val pageBackground: Color,
    val card: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val subtleBorder: Color,
    val profileButtonBackground: Color,
    val profileButtonText: Color,
    val profileButtonBorder: Color,
    val galleryButtonBackground: Color,
    val galleryButtonText: Color,
    val galleryButtonBorder: Color,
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
            profileButtonBackground = Color(0xFFFFE6E2),
            profileButtonText = Color(0xFFC84E4E),
            profileButtonBorder = Color(0xFFFFC7BF),
            galleryButtonBackground = Color(0xFFE4F3FF),
            galleryButtonText = Color(0xFF2D7FB8),
            galleryButtonBorder = Color(0xFFC4E3F8),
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
) {
    val currentMonth = remember { YearMonth.now() }
    val calendarDays = remember(currentMonth) { buildCalendarDays(currentMonth) }
    val colors = rememberMyPageColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        BackArrowButton(
            onClick = onBack,
            colors = colors,
        )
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
                        containerColor = colors.profileButtonBackground,
                        contentColor = colors.profileButtonText,
                        borderColor = colors.profileButtonBorder,
                        onClick = onChangeProfile,
                    )
                    MyPageActionButton(
                        modifier = Modifier.weight(1f),
                        label = "갤러리",
                        containerColor = colors.galleryButtonBackground,
                        contentColor = colors.galleryButtonText,
                        borderColor = colors.galleryButtonBorder,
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
                .padding(horizontal = 10.dp, vertical = 20.dp),
        ) {
            Text(
                text = "${currentMonth.year}.${currentMonth.monthValue.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primaryText,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(16.dp))
            CalendarGrid(
                days = calendarDays,
                colors = colors,
            )
        }
    }
}

@Composable
fun GalleryPlaceholderScreen(
    onBack: () -> Unit,
) {
    val colors = rememberMyPageColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBackground)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        BackArrowButton(
            onClick = onBack,
            colors = colors,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
                .background(colors.card)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "갤러리",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.primaryText,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "추후 저장한 양치 사진이 이곳에 표시됩니다.",
                color = colors.secondaryText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun BackArrowButton(
    onClick: () -> Unit,
    colors: MyPageColors,
) {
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
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CalendarGrid(
    days: List<CalendarDayUiModel>,
    colors: MyPageColors,
) {
    val dayLabels = listOf("일", "월", "화", "수", "목", "금", "토")

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            dayLabels.forEach { dayLabel ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.secondaryText,
                    )
                }
            }
        }
        days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                week.forEach { day ->
                    CalendarDayCell(
                        day = day,
                        colors = colors,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: CalendarDayUiModel,
    colors: MyPageColors,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(20.dp))
            .background(if (day.dayOfMonth == null) Color.Transparent else colors.calendarCell)
            .border(
                width = if (day.dayOfMonth == null) 0.dp else 1.dp,
                color = if (day.dayOfMonth == null) Color.Transparent else colors.calendarCellBorder,
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        day.dayOfMonth?.let { dayNumber ->
            if (day.hasPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.calendarPhotoPlaceholder),
                )
            }
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.card)
                    .border(1.dp, colors.subtleBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = dayNumber.toString(),
                    color = colors.primaryText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun formatBirthDateLabel(birthDate: String?): String {
    if (birthDate.isNullOrBlank()) return "생년월일 정보 없음"
    return "생년월일 ${birthDate.replace('-', '.')}"
}

private fun buildCalendarDays(month: YearMonth): List<CalendarDayUiModel> {
    val firstDayOffset = month.atDay(1).dayOfWeek.value % 7
    val totalDays = month.lengthOfMonth()
    val days = mutableListOf<CalendarDayUiModel>()

    repeat(firstDayOffset) {
        days += CalendarDayUiModel(dayOfMonth = null, hasPhoto = false)
    }

    for (day in 1..totalDays) {
        days += CalendarDayUiModel(dayOfMonth = day, hasPhoto = false)
    }

    while (days.size % 7 != 0) {
        days += CalendarDayUiModel(dayOfMonth = null, hasPhoto = false)
    }

    return days
}
