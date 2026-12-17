/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.launchericon

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import org.w3c.dom.Document
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class LauncherIconManifestTest {
    @Test
    fun `moves the launcher filter from the activity to four aliases`() {
        // given
        val manifest = hostManifest()

        // when
        moveLauncherEntryToAliases(manifest)

        // then
        val activity = manifest.elements("activity").first()
        assertEquals(listOf("android.intent.action.VIEW"), activity.filterActions())
        assertEquals(launcherIconAliases.map { it.name }, manifest.elements("activity-alias").map { it.getAttribute("android:name") })
    }

    @Test
    fun `enables only the default alias`() {
        // given
        val manifest = hostManifest()

        // when
        moveLauncherEntryToAliases(manifest)

        // then
        val enabled = manifest.elements("activity-alias")
            .filter { it.getAttribute("android:enabled") == "true" }
            .map { it.getAttribute("android:name") }
        assertEquals(listOf("com.deepseek.chat.HxIconDefault"), enabled)
    }

    @Test
    fun `points every alias at the launcher activity with the launcher filter and the shortcuts`() {
        // given
        val manifest = hostManifest()

        // when
        moveLauncherEntryToAliases(manifest)

        // then
        manifest.elements("activity-alias").forEach { alias ->
            assertEquals("com.deepseek.chat.MainActivity", alias.getAttribute("android:targetActivity"))
            assertEquals("true", alias.getAttribute("android:exported"))
            assertEquals(listOf("android.intent.action.MAIN"), alias.filterActions())
            assertEquals(
                listOf("android.app.shortcuts"),
                alias.getElementsByTagName("meta-data").let { list ->
                    (0 until list.getLength()).map { (list.item(it) as org.w3c.dom.Element).getAttribute("android:name") }
                },
            )
        }
    }

    @Test
    fun `keeps the default alias on the stock icons`() {
        // given
        val manifest = hostManifest()

        // when
        moveLauncherEntryToAliases(manifest)

        // then
        val default = manifest.elements("activity-alias").first()
        assertEquals("@mipmap/ic_launcher", default.getAttribute("android:icon"))
        assertEquals("@mipmap/ic_launcher_round", default.getAttribute("android:roundIcon"))
    }

    @Test
    fun `rejects a manifest with no launcher filter`() {
        // given
        val manifest = parseManifest(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>
            <activity android:name="com.deepseek.chat.MainActivity"/></application></manifest>""",
        )

        // when
        val failure = assertFailsWith<PatchException> { moveLauncherEntryToAliases(manifest) }

        // then
        assertTrue(failure.message!!.contains("0 launcher intent filters"))
    }

    @Test
    fun `rejects a manifest with two launcher filters`() {
        // given
        val manifest = parseManifest(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>
            <activity android:name="a.One">${launcherFilter()}</activity>
            <activity android:name="a.Two">${launcherFilter()}</activity></application></manifest>""",
        )

        // when
        val failure = assertFailsWith<PatchException> { moveLauncherEntryToAliases(manifest) }

        // then
        assertTrue(failure.message!!.contains("2 launcher intent filters"))
    }

    @Test
    fun `rejects a launcher filter on an existing alias`() {
        // given
        val manifest = parseManifest(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>
            <activity-alias android:name="a.One" android:targetActivity="a.Main">${launcherFilter()}</activity-alias>
            </application></manifest>""",
        )

        // when
        val failure = assertFailsWith<PatchException> { moveLauncherEntryToAliases(manifest) }

        // then
        assertTrue(failure.message!!.contains("expected <activity>"))
    }

    @Test
    fun `fills the single foreground path with white`() {
        // given
        val vector = """<vector><group><path android:fillColor="@drawable/${'$'}ic_launcher_foreground__0" android:pathData="M0,0"/></group></vector>"""

        // when
        val white = withWhiteFill(vector)

        // then
        assertEquals("""<vector><group><path android:fillColor="#ffffffff" android:pathData="M0,0"/></group></vector>""", white)
    }

    @Test
    fun `rejects a foreground with two fills`() {
        // given
        val vector = """<vector><path android:fillColor="#1"/><path android:fillColor="#2"/></vector>"""

        // when
        val failure = assertFailsWith<PatchException> { withWhiteFill(vector) }

        // then
        assertTrue(failure.message!!.contains("2 paths and 2 fill colors"))
    }

    @Test
    fun `matches the alias names the extension enables`() {
        // given
        val extension = File("../extensions/deepseek/src/main/java/app/hxreborn/extension/deepseek/launchericon/LauncherIcon.java")
            .readText()

        // when
        val declared = Regex("\"(com\\.deepseek\\.chat\\.HxIcon\\w+)\"").findAll(extension).map { it.groupValues[1] }.toList()

        // then
        assertEquals(launcherIconAliases.map { it.name }, declared)
    }

    private fun org.w3c.dom.Element.filterActions(): List<String> {
        val actions = getElementsByTagName("action")
        return (0 until actions.length).map { (actions.item(it) as org.w3c.dom.Element).getAttribute("android:name") }
    }

    private fun launcherFilter() = """<intent-filter><action android:name="android.intent.action.MAIN"/>
        <category android:name="android.intent.category.LAUNCHER"/></intent-filter>"""

    private fun hostManifest(): Document = parseManifest(
        """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">
            <application>
                <activity android:name="com.deepseek.chat.MainActivity">
                    <intent-filter>
                        <action android:name="android.intent.action.MAIN"/>
                        <category android:name="android.intent.category.LAUNCHER"/>
                    </intent-filter>
                    <intent-filter>
                        <action android:name="android.intent.action.VIEW"/>
                        <category android:name="android.intent.category.DEFAULT"/>
                    </intent-filter>
                    <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts"/>
                </activity>
                <activity android:name="com.deepseek.chat.Other"/>
            </application>
        </manifest>
        """.trimIndent(),
    )
}
