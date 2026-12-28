/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.manifest

import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class ManifestComponentsTest {
    @Test
    fun `adds private activities with only the requested attributes`() {
        val manifest = parseManifest("""
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application><activity android:name="main" /></application>
            </manifest>
        """.trimIndent())

        manifest.addPrivateActivity("notes")
        manifest.addPrivateActivity("picker", "@style/Picker", excludeFromRecents = true)

        val (_, notes, picker) = manifest.elements("activity")
        assertEquals("notes", notes.getAttribute("android:name"))
        assertEquals("false", notes.getAttribute("android:exported"))
        assertEquals(false, notes.hasAttribute("android:theme"))
        assertEquals(false, notes.hasAttribute("android:excludeFromRecents"))
        assertEquals("picker", picker.getAttribute("android:name"))
        assertEquals("false", picker.getAttribute("android:exported"))
        assertEquals("@style/Picker", picker.getAttribute("android:theme"))
        assertEquals("true", picker.getAttribute("android:excludeFromRecents"))
        assertEquals("application", picker.parentNode.nodeName)
    }

    @Test
    fun `disables selected components without changing sign in or nested metadata`() {
        val manifest = parseManifest("""
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <provider android:name="tracking" android:enabled="@bool/startup" />
                    <receiver android:name="tracking" />
                    <activity android:name="signin" android:enabled="true">
                        <meta-data android:name="tracking" android:value="true" />
                    </activity>
                </application>
            </manifest>
        """.trimIndent())

        manifest.disableApplicationComponents(setOf("tracking", "missing"))

        assertEquals("false", manifest.elements("provider").single().getAttribute("android:enabled"))
        assertEquals("false", manifest.elements("receiver").single().getAttribute("android:enabled"))
        assertEquals("true", manifest.elements("activity").single().getAttribute("android:enabled"))
        assertEquals("", manifest.elements("meta-data").single().getAttribute("android:enabled"))
    }

    @Test
    fun `removes selected metadata without removing other service registrations`() {
        val manifest = parseManifest("""
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <service android:name="discovery">
                        <meta-data android:name="analytics" android:value="registrar" />
                        <meta-data android:name="messaging" android:value="registrar" />
                    </service>
                </application>
            </manifest>
        """.trimIndent())

        manifest.removeMetaData(setOf("analytics"))

        assertEquals("messaging", manifest.elements("meta-data").single().getAttribute("android:name"))
        assertEquals("discovery", manifest.elements("service").single().getAttribute("android:name"))
    }

    @Test
    fun `removes selected permission declarations without changing service requirements`() {
        val manifest = parseManifest("""
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <uses-permission android:name="notifications" />
                <uses-permission-sdk-23 android:name="notifications" />
                <uses-permission android:name="network" />
                <application><service android:name="game" android:permission="notifications" /></application>
            </manifest>
        """.trimIndent())

        manifest.removeUsesPermissions(setOf("notifications"))

        assertEquals("network", manifest.elements("uses-permission").single().getAttribute("android:name"))
        assertEquals(emptyList(), manifest.elements("uses-permission-sdk-23"))
        assertEquals("notifications", manifest.elements("service").single().getAttribute("android:permission"))
    }

}
