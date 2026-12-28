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

private const val TYPED = """<data android:mimeType="application/epub+zip"/>"""
private const val GENERIC =
    """<data android:mimeType="application/zip"/><data android:mimeType="application/octet-stream"/>"""
private const val ANY = """<data android:mimeType="*/*"/>"""
private const val FB2 = """<data android:pathPattern="/.*.fb2"/>"""
private const val ARCHIVES = """<data android:pathPattern="/.*.zip"/><data android:pathPattern="/.*..*.rar"/>"""
private const val MEDIA = """<data android:pathPattern="/external/file/.*"/>"""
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
        manifest.acceptOnlyBooksAndDocuments()

        // then
        assertEquals(listOf("/.*.fb2", "/.*.fb2.zip"), manifest.dataValues("android:pathPattern"))
        assertEquals(emptyList(), manifest.dataValues("android:host"))
    }

    @Test
    fun `removes the generic types and keeps the book types`() {
        // given
        val manifest = manifest(view(TYPED + GENERIC), view(ANY + FB2), view(ANY + ARCHIVES), view(ANY + MEDIA))

        // when
        manifest.acceptOnlyBooksAndDocuments()

        // then
        assertEquals(listOf("application/epub+zip", "*/*", "*/*"), manifest.dataValues("android:mimeType"))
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
        manifest.acceptOnlyBooksAndDocuments()

        // then
        assertEquals(
            listOf("application/zip", "application/octet-stream", "*/*", "*/*"),
            manifest.dataValues("android:mimeType"),
        )
    }

    @Test
    fun `fails without a filter that accepts every file`() {
        val manifest = manifest(view(GENERIC), view(ANY + ARCHIVES))

        assertFailsWith<PatchException> { manifest.acceptOnlyBooksAndDocuments() }
    }

    @Test
    fun `fails without a filter that names zip files`() {
        val manifest = manifest(view(GENERIC), view(ANY + FB2), view(ANY + MEDIA))

        assertFailsWith<PatchException> { manifest.acceptOnlyBooksAndDocuments() }
    }

    @Test
    fun `fails without a generic type`() {
        val manifest = manifest(view(ANY + FB2), view(ANY + ARCHIVES), view(ANY + MEDIA))

        assertFailsWith<PatchException> { manifest.acceptOnlyBooksAndDocuments() }
    }

    private fun view(data: String) = filter("VIEW", data)

    private fun filter(action: String, data: String) =
        """<intent-filter><action android:name="android.intent.action.$action"/>$data</intent-filter>"""

    private fun manifest(vararg filters: String) = parseManifest(
        """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application>""" +
            """<activity android:name="org.readera.read.ReadActivity">${filters.joinToString("")}</activity>""" +
            "</application></manifest>",
    )

    private fun Document.dataValues(attribute: String) =
        elements("data").map { it.getAttribute(attribute) }.filter { it.isNotEmpty() }
}
