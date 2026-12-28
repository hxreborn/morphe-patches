/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.quicksettings

import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class QuickSettingsTilePatchTest {
    @Test
    fun `lets only the system bind the tile service`() {
        val manifest = parseManifest("""
            <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application><activity android:name="scanner" /></application>
            </manifest>
        """.trimIndent())

        manifest.declareScannerTile()

        val service = manifest.elements("service").single()
        assertEquals("application", service.parentNode.nodeName)
        assertEquals("true", service.getAttribute("android:exported"))
        assertEquals("android.permission.BIND_QUICK_SETTINGS_TILE", service.getAttribute("android:permission"))
        assertEquals(
            "android.service.quicksettings.action.QS_TILE",
            manifest.elements("action").single().getAttribute("android:name"),
        )
    }
}
