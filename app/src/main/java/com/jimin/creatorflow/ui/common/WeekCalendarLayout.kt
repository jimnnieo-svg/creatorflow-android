package com.jimin.creatorflow.ui.common

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import kotlin.math.max

/** Seven visible days; never a hidden horizontally scrolling Sunday. */
class WeekCalendarLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ViewGroup(context, attrs) {
    private var columns = 7
    private var cellHeight = 0
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val available = (width - paddingLeft - paddingRight).coerceAtLeast(0)
        columns = CalendarLayoutPolicy.columns(available / resources.displayMetrics.density, if (resources.configuration.fontScale > 2f) resources.configuration.fontScale else 1f)
        cellHeight = 0
        for (index in 0 until childCount) {
            val cellWidth = (index % columns + 1) * available / columns - (index % columns) * available / columns
            getChildAt(index).measure(MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            cellHeight = max(cellHeight, getChildAt(index).measuredHeight)
        }
        setMeasuredDimension(width, resolveSize(paddingTop + paddingBottom + ((childCount + columns - 1) / columns) * cellHeight, heightMeasureSpec))
    }
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val available = width - paddingLeft - paddingRight
        for (index in 0 until childCount) {
            val column = index % columns
            val x1 = column * available / columns
            val x2 = (column + 1) * available / columns
            val start = paddingLeft + if (layoutDirection == View.LAYOUT_DIRECTION_RTL) available - x2 else x1
            val y = paddingTop + index / columns * cellHeight
            getChildAt(index).layout(start, y, start + x2 - x1, y + cellHeight)
        }
    }
    override fun generateDefaultLayoutParams() = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
}
