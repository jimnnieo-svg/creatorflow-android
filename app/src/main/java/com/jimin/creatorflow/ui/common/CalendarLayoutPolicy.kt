package com.jimin.creatorflow.ui.common

object CalendarLayoutPolicy {
    fun columns(widthDp: Float, fontScale: Float): Int = when {
        widthDp >= 7 * 48 * fontScale.coerceAtLeast(1f) -> 7
        widthDp >= 4 * 48 * fontScale.coerceAtLeast(1f) -> 4
        widthDp >= 3 * 48 * fontScale.coerceAtLeast(1f) -> 3
        else -> 2
    }
    fun rows(columns: Int): Int = (7 + columns - 1) / columns
}
