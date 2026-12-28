/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.header

import app.morphe.patcher.patch.PatchException
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val UNDERLINE = "M20,58H70L30,70L20,58Z"
private const val FIRST_WORD_START = "M0,10H40V50H0Z"
private const val FIRST_WORD_END = "M44,10C60,10 80,20 80,30L44,50Z"
private const val LAST_WORD_START = "M94.5,0H120V50H94.5Z"
private const val LAST_WORD_END = "M200,13C190,12 126,11 125,50H200Z"

internal class WordmarkTest {
    @Test
    fun `keep only the last word and move it to the left edge`() {
        val vector = vectorOf(LAST_WORD_END, UNDERLINE, FIRST_WORD_START, LAST_WORD_START, FIRST_WORD_END)

        vector.cropToLastWord(heightDp = 14)

        val paths = vector.getElementsByTagName("path")
        assertEquals(
            listOf(LAST_WORD_END, LAST_WORD_START),
            List(paths.length) { paths.item(it).attributes.getNamedItem("android:pathData").nodeValue },
        )
        assertEquals("-94.5", vector.getElementsByTagName("group").item(0).attributes.getNamedItem("android:translateX").nodeValue)
        assertEquals("105.5", vector.getAttribute("android:viewportWidth"))
        assertEquals("70", vector.getAttribute("android:viewportHeight"))
        assertEquals("21.1dp", vector.getAttribute("android:width"))
        assertEquals("14dp", vector.getAttribute("android:height"))
    }

    @Test
    fun `refuse a path with relative commands`() {
        assertFailsWith<PatchException> { horizontalExtent("M10,10h20v5z") }
    }

    private fun vectorOf(vararg paths: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
        """
            <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="200dp"
                android:height="70dp" android:viewportWidth="200" android:viewportHeight="70">
                ${paths.joinToString("\n") { "<path android:fillColor=\"#afafaf\" android:pathData=\"$it\" />" }}
            </vector>
        """.trimIndent().byteInputStream(),
    ).documentElement
}
