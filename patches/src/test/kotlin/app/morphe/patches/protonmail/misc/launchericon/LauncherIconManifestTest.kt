/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import org.w3c.dom.Element
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val NAME = "android:name"
private const val EXTENSION = "../extensions/proton/src/main/java/app/hxreborn/extension/protonmail/launchericon"

internal class LauncherIconManifestTest {
    private val launcherFilter = """<intent-filter><action android:name="android.intent.action.MAIN"/>
        <category android:name="android.intent.category.LAUNCHER"/></intent-filter>"""

    private fun alias(name: String, filters: String) =
        """<activity-alias android:name="ch.protonmail.android.$name" android:icon="@mipmap/$name"
        android:enabled="${name == "RoutingActivity"}" android:targetActivity="ch.protonmail.android.MainActivity">
        $filters<intent-filter><action android:name="android.intent.action.SENDTO"/></intent-filter></activity-alias>"""

    private fun manifest(hostFilters: String = launcherFilter) = parseManifest(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>
        ${alias("RoutingWeather", launcherFilter)}${alias("RoutingActivity", hostFilters)}
        </application></manifest>""",
    )

    private fun Element.actions() = getElementsByTagName("action").let { actions ->
        (0 until actions.length).map { (actions.item(it) as Element).getAttribute(NAME) }
    }

    @Test
    fun `host entry keeps its other filters and loses the launcher filter`() {
        // given
        val manifest = manifest()

        // when
        moveLauncherFilterToIconAliases(manifest)

        // then
        val aliases = manifest.elements("activity-alias").associateBy { it.getAttribute(NAME).substringAfterLast('.') }
        assertEquals(listOf("android.intent.action.SENDTO"), aliases.getValue("RoutingActivity").actions())
        assertEquals("true", aliases.getValue("RoutingActivity").getAttribute("android:enabled"))
        assertEquals(2, aliases.getValue("RoutingWeather").actions().size)
    }

    @Test
    fun `icon aliases carry only the launcher filter and only the default starts enabled`() {
        // given
        val manifest = manifest()

        // when
        moveLauncherFilterToIconAliases(manifest)

        // then
        val added = manifest.elements("activity-alias").filter { it.getAttribute(NAME).contains(".HxIcon") }
        assertEquals(listOf(DEFAULT_ALIAS) + recoloredIconAliases.keys, added.map { it.getAttribute(NAME) })
        assertTrue(added.all { it.actions() == listOf("android.intent.action.MAIN") })
        assertEquals(listOf("true", "false", "false", "false"), added.map { it.getAttribute("android:enabled") })
        assertEquals(
            listOf("@mipmap/RoutingActivity") + recoloredIconAliases.values,
            added.map { it.getAttribute("android:icon") },
        )
    }

    @Test
    fun `rejects a host entry without a launcher filter`() {
        // when
        val failure = assertFailsWith<PatchException> { moveLauncherFilterToIconAliases(manifest(hostFilters = "")) }

        // then
        assertTrue(failure.message!!.contains("0 launcher intent filters"))
    }

    @Test
    fun `declares the aliases the extension switches`() {
        // given
        val source = File("$EXTENSION/LauncherIcon.java").readText()

        // when
        val switched = Regex("\"(ch\\.protonmail\\.android\\.HxIcon\\w+)\"").findAll(source).map { it.groupValues[1] }

        // then
        assertEquals(listOf(DEFAULT_ALIAS) + recoloredIconAliases.keys, switched.toList())
    }
}
