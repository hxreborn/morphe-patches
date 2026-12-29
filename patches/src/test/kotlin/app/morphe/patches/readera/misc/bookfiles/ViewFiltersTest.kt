/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.bookfiles

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.elements
import app.morphe.patches.parseManifest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val TYPED = """<data android:mimeType="application/epub+zip"/>"""
private const val GENERIC =
    """<data android:mimeType="application/zip"/><data android:mimeType="application/octet-stream"/>"""
private const val ANY = """<data android:mimeType="*/*"/>"""
private const val FB2 = """<data android:pathPattern="/.*.fb2"/>"""
private const val ARCHIVES = """<data android:pathPattern="/.*.zip"/><data android:pathPattern="/.*..*.rar"/>"""
private const val MEDIA = """<data android:pathPattern="/external/file/.*"/>"""
private const val LINK = """<data android:scheme="app"/>"""
private const val BOOKS = ".OpenBooks"
private const val ALL_FILES = ".OpenAllFiles"
private const val CHAT_APP = """<data android:host="com.whatsapp.provider.media"/>"""

internal class ViewFiltersTest {
    @Test
    fun `keeps only the filters that name a file ending`() {
        // given
        val manifest = manifest(
            view(TYPED + GENERIC),
            view(ANY + FB2),
            view(ANY + ARCHIVES),
            view(ANY + MEDIA),
            view(ANY + CHAT_APP),
        )

        // when
        manifest.addOpenWithEntries()

        // then
        assertEquals(listOf("/.*.fb2", "/.*.fb2.zip"), manifest.entry(BOOKS).dataValues("android:pathPattern"))
        assertEquals(emptyList(), manifest.entry(BOOKS).dataValues("android:host"))
    }

    @Test
    fun `removes the generic types and keeps the book types`() {
        // given
        val manifest = manifest(view(TYPED + GENERIC), view(ANY + FB2), view(ANY + ARCHIVES), view(ANY + MEDIA))

        // when
        manifest.addOpenWithEntries()

        // then
        assertEquals(listOf("application/epub+zip", "*/*", "*/*"), manifest.entry(BOOKS).dataValues("android:mimeType"))
    }

    @Test
    fun `keeps the types of the share filter`() {
        // given
        val manifest = manifest(
            filter("SEND", GENERIC),
            view(GENERIC),
            view(ANY + FB2),
            view(ANY + ARCHIVES),
            view(ANY + MEDIA),
        )

        // when
        manifest.addOpenWithEntries()

        // then
        assertEquals(
            listOf("application/zip", "application/octet-stream"),
            manifest.elements("activity").single().dataValues("android:mimeType"),
        )
    }

    @Test
    fun `keeps the stock filters in a second entry that starts disabled`() {
        // given
        val filters = arrayOf(view(TYPED + GENERIC), view(ANY + FB2), view(ANY + ARCHIVES), view(ANY + MEDIA))
        val stock = manifest(*filters).elements("activity").single()
        val manifest = manifest(*filters)

        // when
        manifest.addOpenWithEntries()

        // then
        val allFiles = manifest.entry(ALL_FILES)
        assertEquals("false", allFiles.getAttribute("android:enabled"))
        assertEquals("true", manifest.entry(BOOKS).getAttribute("android:enabled"))
        for (attribute in listOf("android:mimeType", "android:pathPattern")) {
            assertEquals(stock.dataValues(attribute), allFiles.dataValues(attribute))
        }
    }

    @Test
    fun `keeps link filters on the activity`() {
        val manifest = manifest(view(LINK), view(GENERIC), view(ANY + ARCHIVES), view(ANY + MEDIA))

        manifest.addOpenWithEntries()

        assertEquals(listOf("app"), manifest.elements("activity").single().dataValues("android:scheme"))
        assertEquals(emptyList(), manifest.entry(ALL_FILES).dataValues("android:scheme"))
    }

    @Test
    fun `fails without a filter that accepts every file`() {
        val manifest = manifest(view(GENERIC), view(ANY + ARCHIVES))

        assertFailsWith<PatchException> { manifest.addOpenWithEntries() }
    }

    @Test
    fun `fails without a filter that names zip files`() {
        val manifest = manifest(view(GENERIC), view(ANY + FB2), view(ANY + MEDIA))

        assertFailsWith<PatchException> { manifest.addOpenWithEntries() }
    }

    @Test
    fun `fails without a generic type`() {
        val manifest = manifest(view(ANY + FB2), view(ANY + ARCHIVES), view(ANY + MEDIA))

        assertFailsWith<PatchException> { manifest.addOpenWithEntries() }
    }

    private fun view(data: String) = filter("VIEW", data)

    private fun filter(action: String, data: String) =
        """<intent-filter><action android:name="android.intent.action.$action"/>$data</intent-filter>"""

    private fun manifest(vararg filters: String) = parseManifest(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>""" +
            """<activity android:name="org.readera.read.ReadActivity">${filters.joinToString("")}</activity>""" +
            "</application></manifest>",
    )

    private fun Document.entry(name: String) =
        elements("activity-alias").single { it.getAttribute("android:name").endsWith(name) }

    private fun Element.dataValues(attribute: String) = getElementsByTagName("data").let { data ->
        (0 until data.length).map { (data.item(it) as Element).getAttribute(attribute) }.filter { it.isNotEmpty() }
    }
}
