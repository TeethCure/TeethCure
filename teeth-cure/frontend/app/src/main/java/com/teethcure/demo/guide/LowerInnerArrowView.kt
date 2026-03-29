package com.teethcure.demo.guide

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.teethcure.demo.R
import kotlin.math.min

class LowerInnerArrowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.lower_inner_arrow_color)
    }

    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.lower_inner_arrow_color)
    }

    var drawProgress: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val progress = drawProgress
        if (progress <= 0f) return

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val centerX = w / 2f
        val headHeight = h * 0.24f
        // Push the visible start of the arrow noticeably upward.
        val startInset = h * 0.50f
        val bodyWidth = w * 0.22f
        val bodyRadius = bodyWidth / 2f
        val bodyBottom = h - startInset
        val bodyTopLimit = headHeight
        val bodyMaxHeight = bodyBottom - bodyTopLimit

        val bodyProgress = min(progress / 0.8f, 1f)
        val currentBodyTop = bodyBottom - (bodyMaxHeight * bodyProgress)
        val bodyRect = RectF(
            centerX - (bodyWidth / 2f),
            currentBodyTop,
            centerX + (bodyWidth / 2f),
            bodyBottom,
        )
        canvas.drawRoundRect(bodyRect, bodyRadius, bodyRadius, bodyPaint)

        val headProgress = ((progress - 0.8f) / 0.2f).coerceIn(0f, 1f)
        if (headProgress <= 0f) return

        val halfHeadWidth = (w * 0.24f) * headProgress
        val headBottom = bodyTopLimit + (headHeight * (1f - headProgress))
        val path = Path().apply {
            moveTo(centerX, 0f)
            lineTo(centerX + halfHeadWidth, headBottom)
            lineTo(centerX - halfHeadWidth, headBottom)
            close()
        }
        canvas.drawPath(path, headPaint)
    }
}
