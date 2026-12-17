/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.settings

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val ICON_PREFIX = "hx_deepseek_ic_"

internal class PatchesSettingsResourcesTest {
    private val copiedIcons = Regex("\"($ICON_PREFIX[a-z_]+)\\.xml\"")
        .findAll(File("src/main/kotlin/app/morphe/patches/deepseek/misc/settings/PatchesSettingsPatch.kt").readText())
        .map { it.groupValues[1] }.toList()

    @Test
    fun `copy a 24dp vector for every settings icon`() {
        assertTrue(copiedIcons.isNotEmpty())
        for (icon in copiedIcons) {
            val resource = checkNotNull(javaClass.getResourceAsStream("/deepseek/drawable/$icon.xml")) { icon }
            val vector = resource.use { DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it) }
            assertEquals("vector", vector.documentElement.tagName, icon)
            assertEquals("24dp", vector.documentElement.getAttribute("android:width"), icon)
            assertEquals("24dp", vector.documentElement.getAttribute("android:height"), icon)
        }
    }

    @Test
    fun `read every icon the extension asks for from the copied vectors`() {
        val requested = File("../extensions/deepseek/src/main/java").walkTopDown().filter { it.extension == "java" }
            .flatMap { Regex("\"($ICON_PREFIX[a-z_]+)\"").findAll(it.readText()).map { match -> match.groupValues[1] } }
            .toSet()

        assertTrue(requested.isNotEmpty())
        assertEquals(emptySet(), requested - copiedIcons.toSet())
    }
}
