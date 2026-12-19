package com.jimin.creatorflow

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test

class ScreenStructureTest {
    private fun parse(name: String) = DocumentBuilderFactory.newInstance().apply {
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
    }.newDocumentBuilder().parse(File("src/main/res/layout/$name.xml"))
    @Test fun scrollingProductScreensUseOneRecyclerWithoutNestedScrollContainer() {
        listOf("fragment_home", "fragment_content_list", "fragment_content_detail", "fragment_channel_settings", "fragment_growth_insights").forEach {
            val doc = parse(it)
            assertEquals(it, 1, doc.getElementsByTagName("androidx.recyclerview.widget.RecyclerView").length)
            assertEquals(it, 0, doc.getElementsByTagName("androidx.core.widget.NestedScrollView").length)
        }
    }
    @Test fun editorHasLabeledMultilineFieldsAndAccessibleDateAction() {
        val doc = parse("fragment_content_add")
        val nodes = doc.getElementsByTagName("com.google.android.material.textfield.TextInputLayout")
        assertEquals(7, nodes.length)
        val fields = (0 until nodes.length).map { nodes.item(it) as org.w3c.dom.Element }
        assertTrue(fields.all { it.getAttribute("android:hint").startsWith("@string/") })
        assertEquals("@string/pick_date", fields.single { it.getAttribute("android:id") == "@+id/target_date_layout" }.getAttribute("app:endIconContentDescription"))
        val selectors = doc.getElementsByTagName("com.google.android.material.button.MaterialButtonToggleGroup")
        assertEquals(1, selectors.length)
        val channelButtons = doc.getElementsByTagName("com.google.android.material.button.MaterialButton")
        val channelIds = (0 until channelButtons.length).map { (channelButtons.item(it) as org.w3c.dom.Element).getAttribute("android:id") }
        assertTrue(listOf("channel_instagram", "channel_youtube", "channel_blog").all { "@+id/$it" in channelIds })
    }
    @Test fun newGraphCoversEveryRequiredSourceDestinationPair() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/navigation/main_navigation.xml"))
        val nodes = doc.getElementsByTagName("action")
        val pairs = (0 until nodes.length).map { nodes.item(it) as org.w3c.dom.Element }
            .map { (it.parentNode as org.w3c.dom.Element).getAttribute("android:id") to it.getAttribute("app:destination") }.toSet()
        assertEquals(setOf(
            "@+id/homeFragment" to "@id/contentAddFragment", "@+id/homeFragment" to "@id/contentDetailFragment",
            "@+id/homeFragment" to "@id/contentListFragment", "@+id/contentListFragment" to "@id/contentDetailFragment",
            "@+id/contentListFragment" to "@id/contentAddFragment", "@+id/contentDetailFragment" to "@id/contentAddFragment",
            "@+id/homeFragment" to "@id/growthInsightsFragment", "@+id/contentDetailFragment" to "@id/growthInsightsFragment",
            "@+id/channelSettingsFragment" to "@id/contentListFragment",
        ), pairs)
    }
    @Test fun navigationDoesNotUseResourceReferenceAsStringArgumentDefault() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/navigation/main_navigation.xml"))
        val nodes = doc.getElementsByTagName("argument")
        for (index in 0 until nodes.length) {
            val arg = nodes.item(index) as org.w3c.dom.Element
            if (arg.getAttribute("app:argType") == "string") {
                assertFalse(arg.getAttribute("android:defaultValue").startsWith("@"))
            }
        }
    }
}
