/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.clone

import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

internal class CloneManifestTest {
    private val originalPackageName = "com.example.app"
    private val clonePackageName = "$originalPackageName.hx"

    private fun options(appName: String? = null) = CloneOptions(
        originalPackageName,
        stringOption(key = "packageName", default = clonePackageName),
        stringOption(key = "appName", default = appName),
    )

    private val manifest = """
        <manifest package="$originalPackageName">
            <uses-permission android:name="android.permission.INTERNET"/>
            <uses-permission android:name="$originalPackageName.DYNAMIC_PERMISSION"/>
            <permission android:name="$originalPackageName.DYNAMIC_PERMISSION"/>
            <queries>
                <provider android:authorities="com.facebook.katana.provider.PlatformProvider"/>
            </queries>
            <application android:label="Example">
                <activity android:name="$originalPackageName.MainActivity" android:label="Example"/>
                <activity android:name="$originalPackageName.OtherActivity" android:label="Other"/>
                <provider android:authorities="$originalPackageName.share"/>
                <provider android:authorities="vendor.sync"/>
                <provider android:authorities="$originalPackageName:channel"/>
                <provider android:authorities="@string/authority"/>
            </application>
        </manifest>
    """.trimIndent()

    private fun clonedManifest(appName: String? = null): Pair<Document, Map<String, String>> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest.byteInputStream())
        val renames = mutableMapOf<String, String>()
        document.renameCloneManifest(options(appName), setOf("Example"), renames)
        return document to renames
    }

    private fun Document.attributes(tag: String, attribute: String) =
        (0 until getElementsByTagName(tag).length).map { (getElementsByTagName(tag).item(it) as Element).getAttribute(attribute) }

    @Test
    fun `rename package authorities and own permissions`() {
        val (document, renames) = clonedManifest()

        assertEquals(clonePackageName, document.documentElement.getAttribute("package"))
        assertEquals(
            listOf("android.permission.INTERNET", "$clonePackageName.DYNAMIC_PERMISSION"),
            document.attributes("uses-permission", "android:name"),
        )
        assertEquals(listOf("$clonePackageName.DYNAMIC_PERMISSION"), document.attributes("permission", "android:name"))
        assertEquals("$clonePackageName.share", renames["$originalPackageName.share"])
        assertEquals("${clonePackageName}_vendor.sync", renames["vendor.sync"])
        assertEquals("$clonePackageName:channel", renames["$originalPackageName:channel"])
    }

    @Test
    fun `leave package visibility providers untouched`() {
        val (document, renames) = clonedManifest()

        assertEquals(
            listOf(
                "com.facebook.katana.provider.PlatformProvider",
                "$clonePackageName.share",
                "${clonePackageName}_vendor.sync",
                "$clonePackageName:channel",
                "@string/authority",
            ),
            document.attributes("provider", "android:authorities"),
        )
        assertFalse(renames.containsKey("com.facebook.katana.provider.PlatformProvider"))
    }

    @Test
    fun `keep original labels without an app name`() {
        val (document, _) = clonedManifest()

        assertEquals(listOf("Example"), document.attributes("application", "android:label"))
        assertEquals(listOf("Example", "Other"), document.attributes("activity", "android:label"))
    }

    @Test
    fun `relabel only original labels with an app name`() {
        val (document, _) = clonedManifest("Work")

        assertEquals(listOf("Work"), document.attributes("application", "android:label"))
        assertEquals(listOf("Work", "Other"), document.attributes("activity", "android:label"))
    }
}
