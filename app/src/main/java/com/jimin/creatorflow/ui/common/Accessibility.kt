package com.jimin.creatorflow.ui.common

import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat

fun markHeadings(view: View) {
    if (view.tag == "heading") ViewCompat.setAccessibilityHeading(view, true)
    if (view is ViewGroup) {
        for (index in 0 until view.childCount) markHeadings(view.getChildAt(index))
    }
}
