package com.jimin.creatorflow.ocr

import android.content.Context
import com.jimin.creatorflow.R
import java.text.NumberFormat

fun MeasurementKind.label()=when(this) {
    MeasurementKind.CUMULATIVE_SNAPSHOT->R.string.ocr_kind_cumulative
    MeasurementKind.POINT_IN_TIME->R.string.ocr_kind_point
    MeasurementKind.PERIOD_TOTAL->R.string.ocr_kind_total
    MeasurementKind.PERIOD_DELTA->R.string.ocr_kind_delta
    MeasurementKind.UNKNOWN->R.string.ocr_kind_unknown
}
fun Context.metricNumber(value: Long?, unit: MetricUnit=MetricUnit.COUNT): String {
    if(value==null)return getString(R.string.ocr_missing)
    if(unit==MetricUnit.COUNT)return NumberFormat.getIntegerInstance().format(value)
    val seconds=value/1000
    val base=String.format(java.util.Locale.getDefault(),"%d:%02d:%02d",seconds/3600,seconds/60%60,seconds%60)
    return if(value%1000==0L)base else base+String.format(java.util.Locale.getDefault(),".%03d",value%1000)
}
