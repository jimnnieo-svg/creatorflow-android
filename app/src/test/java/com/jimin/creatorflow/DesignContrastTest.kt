package com.jimin.creatorflow

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

/** Static WCAG token checks, independent from device rendering or screenshots. */
class DesignContrastTest {
    private val colors: Map<String, String> = run {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/res/values/colors.xml"))
        val nodes = doc.getElementsByTagName("color")
        (0 until nodes.length).associate {
            val element = nodes.item(it) as org.w3c.dom.Element
            element.getAttribute("name") to element.textContent
        }
    }
    private fun luminance(name: String): Double {
        val hex = colors.getValue(name).removePrefix("#")
        val channels = listOf(0, 2, 4).map { index ->
            val srgb = hex.substring(index, index + 2).toInt(16) / 255.0
            if (srgb <= 0.04045) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        return channels[0] * 0.2126 + channels[1] * 0.7152 + channels[2] * 0.0722
    }
    private fun contrast(a: String, b: String): Double {
        val first = luminance(a); val second = luminance(b)
        return (max(first, second) + 0.05) / (min(first, second) + 0.05)
    }
    @Test fun smallTextTokenPairsMeetFourPointFiveToOne() {
        val pairs = listOf(
            "cf_text_primary" to "cf_background", "cf_text_primary" to "cf_surface",
            "cf_text_muted" to "cf_background", "cf_text_secondary" to "cf_surface",
            "cf_primary_text" to "cf_primary_soft", "cf_text_primary" to "cf_primary", "cf_surface" to "cf_primary_dark", "cf_text_primary" to "cf_olive_soft",
            "cf_secondary" to "cf_surface",
            "cf_planning" to "cf_planning_background",
            "cf_producing" to "cf_producing_background",
            "cf_published" to "cf_published_background",
        )
        pairs.forEach { (a, b) -> assertTrue("$a / $b = "+contrast(a, b), contrast(a, b) >= 4.5) }
    }
    @Test fun channelIconsMeetThreeToOneAgainstSurface() {
        listOf("cf_instagram", "cf_youtube", "cf_blog").forEach {
            assertTrue(it, contrast(it, "cf_background") >= 3.0)
        }
    }
}
