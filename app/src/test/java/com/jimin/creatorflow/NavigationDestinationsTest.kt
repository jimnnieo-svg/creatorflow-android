package com.jimin.creatorflow

import com.jimin.creatorflow.ui.common.NavigationDestinations
import org.junit.Assert.*
import org.junit.Test

class NavigationDestinationsTest {
    @Test fun homeShowsBottomNavigation() = assertTrue(NavigationDestinations.isTopLevel(R.id.homeFragment))
    @Test fun libraryShowsBottomNavigation() = assertTrue(NavigationDestinations.isTopLevel(R.id.contentListFragment))
    @Test fun settingsShowsBottomNavigation() = assertTrue(NavigationDestinations.isTopLevel(R.id.channelSettingsFragment))
    @Test fun addHidesBottomNavigation() = assertFalse(NavigationDestinations.isTopLevel(R.id.contentAddFragment))
    @Test fun detailHidesBottomNavigation() = assertFalse(NavigationDestinations.isTopLevel(R.id.contentDetailFragment))
    @Test fun unknownDestinationHidesBottomNavigation() = assertFalse(NavigationDestinations.isTopLevel(-1))
    @Test fun growthShowsBottomNavigation() = assertTrue(NavigationDestinations.isTopLevel(R.id.growthInsightsFragment))
}
