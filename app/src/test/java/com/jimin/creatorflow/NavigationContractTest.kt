package com.jimin.creatorflow

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

/** Checks the XML graph/menu contract without claiming device UI execution. */
class NavigationContractTest {
    private fun elements(file: String, tag: String): List<Element> {
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        }
        val document = factory.newDocumentBuilder().parse(File("src/main/res/$file"))
        val nodes = document.getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    @Test fun graphDeclaresAllSixExpectedFragmentsAndHomeStart() {
        val fragments = elements("navigation/main_navigation.xml", "fragment")
        assertEquals(
            setOf("HomeFragment", "ContentListFragment", "ContentAddFragment", "ContentDetailFragment", "GrowthInsightsFragment", "ChannelSettingsFragment"),
            fragments.map { it.getAttribute("android:name").substringAfterLast('.') }.toSet(),
        )
        assertEquals(6, fragments.size)
        val graph = elements("navigation/main_navigation.xml", "navigation").single()
        assertEquals("@id/homeFragment", graph.getAttribute("app:startDestination"))
    }

    @Test fun bottomMenuHasFourDestinationsAndOneIndependentAddAction() {
        val items = elements("menu/bottom_navigation.xml", "item")
        assertEquals(
            setOf("@id/homeFragment", "@id/contentListFragment", "@+id/action_add_tab", "@id/growthInsightsFragment", "@id/channelSettingsFragment"),
            items.map { it.getAttribute("android:id") }.toSet(),
        )
        assertEquals(5, items.size)
        val destinationIds = elements("navigation/main_navigation.xml", "fragment")
            .map { it.getAttribute("android:id").replace("@+id/", "@id/") }.toSet()
        val destinationItems = items.filter { it.getAttribute("android:id") in destinationIds }
        assertEquals(4, destinationItems.size)
        assertEquals("@+id/action_add_tab", items.single { it.getAttribute("android:id").endsWith("action_add_tab") }.getAttribute("android:id"))
    }

    @Test fun addAndDetailHaveRealIncomingNavigationActions() {
        val actions = elements("navigation/main_navigation.xml", "action")
        assertEquals(
            setOf("@id/contentAddFragment", "@id/contentDetailFragment", "@id/contentListFragment", "@id/growthInsightsFragment"),
            actions.map { it.getAttribute("app:destination") }.toSet(),
        )
        val graphIds = elements("navigation/main_navigation.xml", "fragment")
            .map { it.getAttribute("android:id").replace("@+id/", "@id/") }.toSet()
        assertTrue(actions.all { it.getAttribute("app:destination") in graphIds })
    }
}
