package com.teethcure.demo.photo

import android.content.Context
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BrushingPhotoRepository(context: Context) {

    private val photoDir = File(context.filesDir, "brushing_photos").also { it.mkdirs() }

    /** 특정 날짜에 찍힌 사진 목록 (최신순) */
    fun getPhotosForDate(date: LocalDate): List<File> {
        val prefix = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        return photoDir.listFiles { f -> f.name.startsWith(prefix) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    /** 사진이 존재하는 날짜 집합 */
    fun getDatesWithPhotos(): Set<LocalDate> =
        photoDir.listFiles()
            ?.mapNotNull { f ->
                runCatching {
                    LocalDate.parse(f.name.substringBefore('_'))
                }.getOrNull()
            }
            ?.toSet()
            ?: emptySet()

    /** 전체 사진 목록 (최신순) */
    fun getAllPhotos(): List<File> =
        photoDir.listFiles()
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
}