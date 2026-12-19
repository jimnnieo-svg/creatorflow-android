package com.jimin.creatorflow.ui.growth

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.jimin.creatorflow.R
import com.jimin.creatorflow.ocr.MetricUnit
import com.jimin.creatorflow.ocr.metricNumber
import com.jimin.creatorflow.ui.preview.GrowthComparisonMode
import com.jimin.creatorflow.ui.preview.PreviewChannel
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

class ComparisonLineChartView @JvmOverloads constructor(context: Context,attrs: AttributeSet?=null) : View(context,attrs) {
    private var series: List<GrowthDashboardSeries> = emptyList()
    private var rangeStart=LocalDate.now().minusDays(6)
    private var rangeEnd=LocalDate.now()
    private var selected: LocalDate?=null
    private var mode=GrowthComparisonMode.ACTUAL
    private var unit=MetricUnit.COUNT
    private val density=resources.displayMetrics.density
    private val linePatterns=mapOf(
        PreviewChannel.INSTAGRAM to DashPathEffect(floatArrayOf(8*density,4*density),0f),
        PreviewChannel.BLOG to DashPathEffect(floatArrayOf(2*density,4*density),0f),
    )
    private val line=Paint(Paint.ANTI_ALIAS_FLAG).apply { style=Paint.Style.STROKE;strokeWidth=2.5f*density;strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND }
    private val point=Paint(Paint.ANTI_ALIAS_FLAG).apply { style=Paint.Style.FILL }
    private val grid=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=ContextCompat.getColor(context,R.color.cf_border);strokeWidth=density }
    private val label=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=ContextCompat.getColor(context,R.color.cf_text_secondary);textSize=resources.getDimension(R.dimen.chart_label_size) }
    private val focus=Paint(Paint.ANTI_ALIAS_FLAG).apply { color=ContextCompat.getColor(context,R.color.cf_secondary);strokeWidth=density;style=Paint.Style.STROKE }
    private val path=Path()
    var onDateSelected: ((LocalDate)->Unit)?=null

    fun submit(
        values: List<GrowthDashboardSeries>, start: LocalDate, end: LocalDate,
        selectedDate: LocalDate?, comparison: GrowthComparisonMode, metricUnit: MetricUnit,
    ) {
        series=values.toList();rangeStart=start;rangeEnd=end;selected=selectedDate;mode=comparison;unit=metricUnit
        contentDescription=if(values.none { it.points.isNotEmpty() }) context.getString(R.string.growth_no_records_for_range) else
            values.joinToString(". ") { value ->
                val last=value.points.lastOrNull()
                context.getString(R.string.chart_accessibility,getString(value.channel),value.points.firstOrNull()?.date?.toString().orEmpty(),
                    last?.date?.toString().orEmpty(),last?.let(::formatValue).orEmpty(),
                    value.points.joinToString { "${it.date}: ${formatValue(it)}" })
            }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val visible=series.filter { it.points.isNotEmpty() }
        if(visible.isEmpty()) return
        val left=70*density;val right=(width-10*density).coerceAtLeast(left+1)
        val top=16*density;val bottom=(height-34*density).coerceAtLeast(top+1)
        val values=visible.flatMap { it.points }.map { it.value }
        var minValue=if(mode==GrowthComparisonMode.ACTUAL) 0.0 else min(0.0,values.minOrNull()?:0.0)
        var maxValue=values.maxOrNull()?:1.0
        if(maxValue<=minValue) maxValue=minValue+1.0
        if(mode==GrowthComparisonMode.RATE) {
            val margin=(maxValue-minValue)*0.08
            minValue-=margin;maxValue+=margin
        } else maxValue*=1.06
        val span=(maxValue-minValue).coerceAtLeast(1.0)
        fun x(date: LocalDate): Float = left+(right-left)*((date.toEpochDay()-rangeStart.toEpochDay()).toDouble()/
            (rangeEnd.toEpochDay()-rangeStart.toEpochDay()).coerceAtLeast(1)).toFloat()
        fun y(value: Double): Float = bottom-((value-minValue)/span).toFloat()*(bottom-top)
        for(step in 0..3) {
            val yy=top+(bottom-top)*step/3
            canvas.drawLine(left,yy,right,yy,grid)
            val tick=maxValue-(maxValue-minValue)*step/3
            val text=formatAxis(tick)
            canvas.drawText(text,0f,yy+label.textSize/3,label)
        }
        val dateFmt=DateTimeFormatter.ofPattern("M/d")
        listOf(rangeStart,rangeStart.plusDays((rangeEnd.toEpochDay()-rangeStart.toEpochDay())/2),rangeEnd).distinct().forEach { date ->
            val text=date.format(dateFmt)
            canvas.drawText(text,(x(date)-label.measureText(text)/2).coerceIn(left,max(left,right-label.measureText(text))),height-8*density,label)
        }
        selected?.takeIf { it in rangeStart..rangeEnd }?.let { date ->
            val xx=x(date);canvas.drawLine(xx,top,xx,bottom,focus)
        }
        visible.forEach { value ->
            val color=ContextCompat.getColor(context,channelColor(value.channel))
            line.color=color;line.pathEffect=linePatterns[value.channel]
            path.reset()
            value.points.forEachIndexed { index,item -> if(index==0) path.moveTo(x(item.date),y(item.value)) else path.lineTo(x(item.date),y(item.value)) }
            if(value.points.size>1) canvas.drawPath(path,line)
            line.pathEffect=null
            value.points.forEach { item ->
                val xx=x(item.date);val yy=y(item.value);point.color=color
                when(value.channel) {
                    PreviewChannel.YOUTUBE -> canvas.drawCircle(xx,yy,4*density,point)
                    PreviewChannel.INSTAGRAM -> canvas.drawRect(xx-3.5f*density,yy-3.5f*density,xx+3.5f*density,yy+3.5f*density,point)
                    PreviewChannel.BLOG -> { path.reset();path.moveTo(xx,yy-4.5f*density);path.lineTo(xx+4.5f*density,yy);path.lineTo(xx,yy+4.5f*density);path.lineTo(xx-4.5f*density,yy);path.close();canvas.drawPath(path,point) }
                }
                if(selected==item.date) {
                    point.color=ContextCompat.getColor(context,R.color.cf_surface)
                    canvas.drawCircle(xx,yy,6.5f*density,point)
                    point.color=color;canvas.drawCircle(xx,yy,4*density,point)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if(!isEnabled || series.none { it.points.isNotEmpty() }) return false
        when(event.action) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                val left=70*density;val right=(width-10*density).coerceAtLeast(left+1)
                val best=series.flatMap { s -> s.points.map { p ->
                    val xx=left+(right-left)*((p.date.toEpochDay()-rangeStart.toEpochDay()).toDouble()/
                        (rangeEnd.toEpochDay()-rangeStart.toEpochDay()).coerceAtLeast(1)).toFloat()
                    val yy=height-34*density
                    Triple(p.date,xx,yy)
                } }.minByOrNull { (_,x,y)->hypot((event.x-x).toDouble(),(event.y-y).toDouble()) }
                if(best!=null) { selected=best.first;onDateSelected?.invoke(best.first);invalidate();performClick() }
                return true
            }
            MotionEvent.ACTION_CANCEL -> return true
        }
        return true
    }

    override fun performClick(): Boolean { super.performClick();return true }

    private fun formatValue(value: GrowthDashboardPoint): String = if(mode==GrowthComparisonMode.RATE)
        "${DecimalFormat("+#,##0.0;-#,##0.0").format(value.value)}%" else context.metricNumber(value.actualValue,unit)
    private fun formatAxis(value: Double): String = if(mode==GrowthComparisonMode.RATE)
        "${DecimalFormat("0.#").format(value)}%" else context.metricNumber(value.toLong(),unit)
    private fun getString(channel: PreviewChannel)=context.getString(channel.label)
    private fun channelColor(channel: PreviewChannel)=when(channel) {
        PreviewChannel.YOUTUBE -> R.color.cf_youtube
        PreviewChannel.INSTAGRAM -> R.color.cf_instagram
        PreviewChannel.BLOG -> R.color.cf_blog
    }
}
