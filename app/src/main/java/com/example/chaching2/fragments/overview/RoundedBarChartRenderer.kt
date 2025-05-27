package com.example.chaching2.fragments.overview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.renderer.BarChartRenderer
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import com.github.mikephil.charting.utils.ViewPortHandler

class RoundedBarChartRenderer(
    chart: BarChart,
    animator: com.github.mikephil.charting.animation.ChartAnimator,
    viewPortHandler: ViewPortHandler
) : BarChartRenderer(chart, animator, viewPortHandler) {

    private val radius = 50f  // corner radius in pixels

    override fun drawDataSet(c: Canvas, dataSet: IBarDataSet, index: Int) {
        val trans = mChart.getTransformer(dataSet.axisDependency)

        mBarBorderPaint.color = dataSet.barBorderColor
        mBarBorderPaint.strokeWidth =
            com.github.mikephil.charting.utils.Utils.convertDpToPixel(dataSet.barBorderWidth)

        val drawBorder = dataSet.barBorderWidth > 10f

        val phaseX = mAnimator.phaseX
        val phaseY = mAnimator.phaseY

        val barBuffer = mBarBuffers[index]
        barBuffer.setPhases(phaseX, phaseY)
        barBuffer.setDataSet(index)
        barBuffer.setInverted(mChart.isInverted(dataSet.axisDependency))
        barBuffer.setBarWidth(mChart.barData.barWidth)
        barBuffer.feed(dataSet)

        trans.pointValuesToPixel(barBuffer.buffer)

        val paint = mRenderPaint

        for (j in barBuffer.buffer.indices step 4) {
            if (!mViewPortHandler.isInBoundsLeft(barBuffer.buffer[j + 2]))
                continue
            if (!mViewPortHandler.isInBoundsRight(barBuffer.buffer[j]))
                break

            val left = barBuffer.buffer[j]
            val top = barBuffer.buffer[j + 1]
            val right = barBuffer.buffer[j + 2]
            val bottom = barBuffer.buffer[j + 3]

            paint.color = dataSet.getColor(j / 4)

            val path = android.graphics.Path().apply {
                moveTo(left, bottom)
                lineTo(left, top + radius)
                quadTo(left, top, left + radius, top)
                lineTo(right - radius, top)
                quadTo(right, top, right, top + radius)
                lineTo(right, bottom)
                close()
            }

            c.drawPath(path, paint)

            if (drawBorder) {
                c.drawPath(path, mBarBorderPaint)
            }
        }
    }
}