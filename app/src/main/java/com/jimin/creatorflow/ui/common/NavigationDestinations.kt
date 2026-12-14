package com.jimin.creatorflow.ui.common

import com.jimin.creatorflow.R

object NavigationDestinations {
    val topLevel: Set<Int> = setOf(R.id.homeFragment, R.id.contentListFragment, R.id.growthInsightsFragment, R.id.channelSettingsFragment)
    fun isTopLevel(destinationId: Int): Boolean = destinationId in topLevel
}
