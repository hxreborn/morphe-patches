/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.clone

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.parseManifest
import app.morphe.patches.shared.misc.clone.CloneOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class CloneResourcesTest {
    private val options = CloneOptions(
        "com.example.app",
        "Example",
        stringOption(key = "packageName", default = "com.example.app.clone1"),
        stringOption(key = "appName"),
    )

    private fun strings() = readXml(
        """<resources><string name="aa">vendor.sync</string><string name="bb">Other</string></resources>""".byteInputStream(),
    )

    @Test
    fun `rename only referenced strings`() {
        val strings = strings()
        val renames = mutableMapOf<String, String>()

        strings.renameCloneStringResources(options, setOf("@string/aa"), renames)

        assertEquals("com.example.app.clone1_vendor.sync", strings.resource("aa").text)
        assertEquals("Other", strings.resource("bb").text)
        assertEquals(mapOf("vendor.sync" to "com.example.app.clone1_vendor.sync"), renames)
    }

    @Test
    fun `fail on missing string resource`() {
        assertFailsWith<PatchException> {
            strings().renameCloneStringResources(options, setOf("@string/missing"), mutableMapOf())
        }
    }

    @Test
    fun `rename package and content URI attributes`() {
        val document = parseManifest(
            """<a pkg="com.example.app" data="content://com.example.app.search/orders" target="com.example.app.Main"/>""",
        )

        document.renameCloneAttributes(
            mapOf(
                "com.example.app" to "com.example.app.clone1",
                "com.example.app.search" to "com.example.app.clone1.search",
            ),
        )

        val element = document.documentElement
        assertEquals("com.example.app.clone1", element.getAttribute("pkg"))
        assertEquals("content://com.example.app.clone1.search/orders", element.getAttribute("data"))
        assertEquals("com.example.app.Main", element.getAttribute("target"))
    }
}
