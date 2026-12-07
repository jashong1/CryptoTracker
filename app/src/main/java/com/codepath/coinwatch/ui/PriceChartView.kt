package com.codepath.coinwatch.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.codepath.coinwatch.R

/**
 * A lightweight line chart (no chart library needed).
 * Green if the price went up over the range, red if it went down.
 */
class PriceChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private var prices: List<Double> = emptyList()
    private val density = resources.displayMetrics.density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.divider)
        strokeWidth = 1f * density
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textSize = 11f * resources.displayMetrics.scaledDensity
    }

    fun setPrices(values: List<Double>) {
        prices = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pad = 8f * density
        val labelSpace = labelPaint.textSize + pad
        val left = pad
        val right = width - pad
        val top = labelSpace
        val bottom = height - labelSpace

        // grid lines
        for (i in 0..3) {
            val y = top + (bottom - top) * i / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }
        if (prices.size < 2) return

        val min = prices.min()
        val max = prices.max()
        val span = (max - min).takeIf { it > 0 } ?: 1.0
        val stepX = (right - left) / (prices.size - 1)
        fun yFor(p: Double) = (bottom - (p - min) / span * (bottom - top)).toFloat()

        val line = Path()
        prices.forEachIndexed { i, p ->
            val x = left + i * stepX
            if (i == 0) line.moveTo(x, yFor(p)) else line.lineTo(x, yFor(p))
        }

        val color = ContextCompat.getColor(
            context, if (prices.last() >= prices.first()) R.color.gain_green else R.color.loss_red
        )
        linePaint.color = color
        fillPaint.shader = LinearGradient(
            0f, top, 0f, bottom,
            ColorUtils.setAlphaComponent(color, 90), ColorUtils.setAlphaComponent(color, 0),
            Shader.TileMode.CLAMP,
        )
        val fill = Path(line).apply {
            lineTo(right, bottom)
            lineTo(left, bottom)
            close()
        }
        canvas.drawPath(fill, fillPaint)
        canvas.drawPath(line, linePaint)

        // high / low labels
        canvas.drawText("High ${Format.price(max)}", left, top - pad / 2, labelPaint)
        canvas.drawText("Low ${Format.price(min)}", left, bottom + labelPaint.textSize + pad / 2, labelPaint)
    }
}
