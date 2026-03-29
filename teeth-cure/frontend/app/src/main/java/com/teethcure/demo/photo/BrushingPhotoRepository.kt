package com.teethcure.demo.photo

import android.content.Context
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BrushingPhotoRepository(context: Context) {

    // 양치 세션 자동 촬영 — 달력 점(dot) + 갤러리 모두 표시
    private val brushingPhotoDir = File(context.filesDir, "brushing_photos").also { it.mkdirs() }

    // 캐릭터 기념 촬영 — 갤러리에만 표시 (달력 dot 없음)
    private val characterPhotoDir = File(context.filesDir, "character_photos").also { it.mkdirs() }

    /** 특정 날짜에 찍힌 양치 사진 목록 (최신순) */
    fun getPhotosForDate(date: LocalDate): List<File> {
        val prefix = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        return brushingPhotoDir.listFiles { f -> f.name.startsWith(prefix) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    /** 양치 사진이 존재하는 날짜 집합 (달력 dot용) */
    fun getDatesWithPhotos(): Set<LocalDate> =
        brushingPhotoDir.listFiles()
            ?.mapNotNull { f ->
                runCatching {
                    LocalDate.parse(f.name.substringBefore('_'))
                }.getOrNull()
            }
            ?.toSet()
            ?: emptySet()

    /** 전체 사진 목록 — 양치 + 기념 사진 합산, 최신순 */
    fun getAllPhotos(): List<File> =
        (brushingPhotoDir.listFiles()?.toList().orEmpty() +
                characterPhotoDir.listFiles()?.toList().orEmpty())
            .sortedByDescending { it.lastModified() }
}