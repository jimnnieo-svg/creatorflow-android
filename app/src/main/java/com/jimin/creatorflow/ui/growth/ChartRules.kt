package com.jimin.creatorflow.ui.growth

import com.jimin.creatorflow.ui.preview.ChartPoint

object ChartRules {
    fun fraction(points: List<ChartPoint>, index: Int): Float = if (points.size <= 1) 0.5f else
        ((points[index].date.toEpochDay() - points.first().date.toEpochDay()).toDouble() /
            (points.last().date.toEpochDay() - points.first().date.toEpochDay()).coerceAtLeast(1)).toFloat()
    fun segments(points: List<ChartPoint>): List<IntRange> {
        if (points.isEmpty()) return emptyList()
        var start = 0
        val result = mutableListOf<IntRange>()
        for (index in 1 until points.size) if (points[index].date.toEpochDay() - points[index-1].date.toEpochDay() != 1L) {
            result += start until index; start = index
        }
        result += start..points.lastIndex
        return result
    }
}
