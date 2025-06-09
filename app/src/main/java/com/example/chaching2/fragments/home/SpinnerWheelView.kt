package com.example.chaching2.fragments.home

import android.R.attr.height
import android.R.attr.width
import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.animation.doOnEnd
import kotlin.math.cos
import kotlin.math.sin

class SpinnerWheelView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 40f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val segments = listOf(
        Pair("10", Color.parseColor("#d1bbff")),
        Pair("25", Color.parseColor("#c4e3ff")),
        Pair("15", Color.parseColor("#ffcbe5")),
        Pair("5", Color.parseColor("#9ced9c")),
        Pair("15", Color.parseColor("#ffb149")),
        Pair("0", Color.parseColor("#ffffc1"))
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
        val sweepAngle = 360f / segments.size

        for ((i, segment) in segments.withIndex()) {
            paint.color = segment.second
            canvas.drawArc(rect, rotationAngle + (i * sweepAngle), sweepAngle, true, paint)

            // Draw text
            val angle = Math.toRadians((rotationAngle + i * sweepAngle + sweepAngle / 2).toDouble())
            val radius = width / 2.5
            val x = (width / 2 + radius * cos(angle)).toFloat()
            val y = (height / 2 + radius * sin(angle)).toFloat()
            canvas.drawText(segment.first, x, y, textPaint)

            val centerRadius = width / 10f
            paint.color = Color.WHITE
            canvas.drawCircle(width / 2f, height / 2f, centerRadius, paint)

            val pointerPath = android.graphics.Path().apply {
                moveTo(width / 2f, 0f)
                lineTo((width / 2f) - 20f, 60f)
                lineTo((width / 2f) + 20f, 60f)
                close()
            }
            paint.color = Color.BLACK
            canvas.drawPath(pointerPath, paint)
        }
    }

    var rotationAngle = 0f
        set(value) {
            field = value
            invalidate()
        }

    fun spinWheel(onResult: (reward: Int) -> Unit) {
        val randomTurns = (5..10).random()
        val segmentAngle = 360f / segments.size
        val randomExtraDegrees = (0 until 360).random()
        val finalAngle = 360 * randomTurns + randomExtraDegrees

        val animator = ObjectAnimator.ofFloat(this, "rotationAngle", rotationAngle, rotationAngle + finalAngle)
        animator.duration = 3000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener {
            rotationAngle = it.animatedValue as Float % 360
            invalidate()
        }
        animator.doOnEnd {
            val finalAngleNormalized = rotationAngle % 360
            val landedSegmentIndex = ((segments.size - (finalAngleNormalized / segmentAngle).toInt()) % segments.size)
            val reward = segments[landedSegmentIndex].first.toInt()
            onResult(reward)
        }
        animator.start()
    }
}