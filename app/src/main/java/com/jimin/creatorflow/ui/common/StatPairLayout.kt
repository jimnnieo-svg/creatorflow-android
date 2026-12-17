package com.jimin.creatorflow.ui.common

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import com.jimin.creatorflow.R

class StatPairLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val stacked = MeasureSpec.getSize(widthMeasureSpec) / resources.displayMetrics.density < 320 || resources.configuration.fontScale >= 1.3f
        orientation = if (stacked) VERTICAL else HORIZONTAL
        val gap = resources.getDimensionPixelSize(R.dimen.space_8)
        for (index in 0 until childCount) {
            val params = getChildAt(index).layoutParams as LayoutParams
            params.width = if (stacked) LayoutParams.MATCH_PARENT else 0
            params.height = if (stacked) LayoutParams.WRAP_CONTENT else LayoutParams.MATCH_PARENT
            params.weight = if (stacked) 0f else 1f
            params.marginEnd = if (!stacked && index == 0) gap else 0
            params.topMargin = if (stacked && index > 0) gap else 0
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
