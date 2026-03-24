package com.teethcure.demo.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.Window
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BrushingPhotoCapture(context: Context) {

    private val photoDir = File(context.filesDir, "brushing_photos").also { it.mkdirs() }

    /**
     * 카메라 프리뷰 영역(bounds)만 PixelCopy로 캡처 — 필터 포함
     * bounds: window 좌표계 기준 Rect (onGloballyPositioned로 얻은 값)
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun captureScreen(
        window: Window,
        bounds: Rect,
        onSuccess: (File) -> Unit = {},
        onError: (Exception) -> Unit = {},
    ) {
        if (bounds.isEmpty) { onError(Exception("bounds is empty")); return }

        val bitmap = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888)
        PixelCopy.request(window, bounds, bitmap, { result ->
            if (result == PixelCopy.SUCCESS) {
                saveToFile(bitmap, onSuccess, onError)
            } else {
                onError(Exception("PixelCopy failed: $result"))
            }
        }, Handler(Looper.getMainLooper()))
    }

    private fun saveToFile(
        bitmap: Bitmap,
        onSuccess: (File) -> Unit,
        onError: (Exception) -> Unit,
    ) {
        val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val file = File(photoDir, "${date}_${System.currentTimeMillis()}.jpg")
        runCatching {
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            onSuccess(file)
        }.onFailure { onError(it as Exception) }
    }
}
