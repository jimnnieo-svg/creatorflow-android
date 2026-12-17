package com.jimin.creatorflow.ui.growth

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ui.preview.ChartPoint
import java.time.format.DateTimeFormatter
import kotlin.math.max
import com.jimin.creatorflow.ocr.*

class AreaChartView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private var points: List<ChartPoint> = emptyList()
    private var segments: List<IntRange> = emptyList()
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.cf_primary)
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 2
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.cf_border) }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.cf_text_secondary)
        textSize = resources.getDimension(R.dimen.chart_label_size)
    }
    private val marker = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.cf_primary) }
    private val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.cf_surface) }
    private val linePath = Path()
    private val areaPath = Path()
    private var unit=MetricUnit.COUNT
    private fun formatted(value: Long)=context.metricNumber(value,unit)
    private val dateFormat = DateTimeFormatter.ofPattern("M/d")

    fun submit(values: List<ChartPoint>, metricLabel: String, discrete: Boolean = false, metricUnit: MetricUnit = MetricUnit.COUNT) {
        unit=metricUnit
        points = values.toList()
        segments = if(discrete)points.indices.map { it..it }else ChartRules.segments(points)
        contentDescription = if (values.isEmpty()) context.getString(R.string.growth_empty_body) else
            context.getString(R.string.chart_accessibility, metricLabel, values.first().date.toString(),
                values.last().date.toString(), formatted(values.last().value),
                values.joinToString { it.date.format(dateFormat) + " " + formatted(it.value) })
        invalidate()
    }
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val density = resources.displayMetrics.density
        fill.shader = LinearGradient(0f, 28 * density, 0f, (h - 32 * density).coerceAtLeast(28 * density + 1),
            intArrayOf(ContextCompat.getColor(context, R.color.cf_chart_top), ContextCompat.getColor(context, R.color.cf_chart_bottom)),
            null, Shader.TileMode.CLAMP)
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val axisValue = formatted(points.maxOfOrNull { it.value } ?: 0)
        val left = max(48 * density, label.measureText(axisValue) + 8 * density)
        val right = max(left + 1, width - 12 * density)
        val top = max(28 * density, label.textSize + 12 * density)
        val bottom = max(top + 1, height - max(32 * density, label.textSize + 12 * density))
        if (points.isEmpty()) {
            val text = context.getString(R.string.growth_empty_title)
            canvas.drawText(text, (width - label.measureText(text)) / 2, height / 2f, label)
            return
        }
        val maximum = max(1L, points.maxOf { it.value }).toDouble()
        val minimum = minOf(0L,points.minOf { it.value }).toDouble()
        fun x(index: Int) = left + (right - left) * ChartRules.fraction(points, index)
        fun y(value: Long) = bottom - ((bottom - top) * (value-minimum) / (maximum-minimum)).toFloat()
        for (step in 0..2) {
            val yy = top + (bottom - top) * step / 2
            canvas.drawLine(left, yy, right, yy, grid)
            canvas.drawText(formatted((minimum+(maximum-minimum)*(2-step)/2).toLong()), 0f, yy + label.textSize / 3, label)
        }
        for (segment in segments) {
            val start = segment.first
            val end = segment.last
            linePath.reset(); linePath.moveTo(x(start), y(points[start].value))
            for (index in start + 1..end) {
                val mid = (x(index - 1) + x(index)) / 2
                linePath.cubicTo(mid, y(points[index - 1].value), mid, y(points[index].value), x(index), y(points[index].value))
            }
            if (end > start) {
                areaPath.set(linePath); areaPath.lineTo(x(end), y(0)); areaPath.lineTo(x(start), y(0)); areaPath.close()
                canvas.drawPath(areaPath, fill); canvas.drawPath(linePath, line)
            }
        }
        points.forEachIndexed { index, point ->
            canvas.drawCircle(x(index), y(point.value), 3.5f * density, marker)
            canvas.drawCircle(x(index), y(point.value), 1.7f * density, white)
        }
        listOf(0, points.lastIndex / 2, points.lastIndex).distinct().forEach { index ->
            val text = points[index].date.format(dateFormat)
            canvas.drawText(text, (x(index) - label.measureText(text) / 2).coerceIn(left, max(left, right - label.measureText(text))), height - 8 * density, label)
        }
        val last = if(points.last().estimated)context.getString(R.string.ocr_estimated_value,formatted(points.last().value))else formatted(points.last().value)
        canvas.drawText(last, (right - label.measureText(last)).coerceAtLeast(left), top - 8 * density, label)
    }
}
