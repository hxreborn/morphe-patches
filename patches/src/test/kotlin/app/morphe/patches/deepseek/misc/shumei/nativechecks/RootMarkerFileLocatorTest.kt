/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val LIST_KEY = 0xbf

private val ROOT_ENTRY_PATHS = mapOf(
    "mgsk2" to "/sbin/magiskinit",
    "su" to "/sbin_orig/su",
    "su-backup" to "/system/usr/we-need-root/su-backup",
    "Superuser.apk" to "/system/app/Superuser.apk",
    "su2" to "/system/bin/su",
    "root" to "/data/local/tmp/root",
    "com.topjohnwu.magisk" to "/data/data/com.topjohnwu.magisk",
    "dltm" to "/data/local/tmp/dltm",
    "dlts" to "/data/local/tmp/dlts",
)

private val SU_DIRECTORY_ENTRY_PATHS = mapOf(
    "suDirectoryOne" to "/su/one",
    "suDirectoryTwo" to "/su/two",
    "suDirectoryThree" to "/su/three",
)

private val OTHER_ENTRY_PATHS = mapOf(
    "wlan0" to "/sys/class/net/wlan0",
    "mgsk1" to "/sbin/.magisk/modules/riru_edxposed",
)

private fun entryText(key: String, path: String) =
    "{\"path\":\"file://$path\",\"type\":\"file\",\"key\":\"$key\",\"option\":\"exists\"}"

private fun listText(
    roots: Map<String, String> = ROOT_ENTRY_PATHS + SU_DIRECTORY_ENTRY_PATHS,
    others: Map<String, String> = OTHER_ENTRY_PATHS,
) = (listOf(RISK_LIST_ANCHOR + "],\"type\":\"file\",\"key\":\"maps2\",\"option\":\"regex\"}") +
    (others + roots).map { (key, path) -> entryText(key, path) }).joinToString(",", postfix = "]")

private fun listImage(text: String = listText(), vararg extra: ByteArray) =
    libraryOf(encrypted(text, LIST_KEY), *extra)

private fun ByteArray.listTextAt(original: ByteArray, text: String): String {
    val start = original.encryptedPrefixes(RISK_LIST_ANCHOR).single().start
    return decrypted(start, text.length, LIST_KEY)
}

internal class RootMarkerFileLocatorTest {
    @Test
    fun `replaces the second path character of every root marker entry`() {
        val text = listText()
        val image = listImage(text)

        val patched = image.withRootMarkerPathsUnresolvable().listTextAt(image, text)

        (ROOT_ENTRY_PATHS + SU_DIRECTORY_ENTRY_PATHS).forEach { (key, path) ->
            assertEquals(true, entryText(key, "/~" + path.drop(2)) in patched, key)
        }
    }

    @Test
    fun `leaves the other entries and the rest of the list alone`() {
        val text = listText()
        val image = listImage(text)

        val patched = image.withRootMarkerPathsUnresolvable().listTextAt(image, text)

        OTHER_ENTRY_PATHS.forEach { (key, path) -> assertEquals(true, entryText(key, path) in patched, key) }
        assertEquals(text.length, patched.length)
        assertEquals(ROOT_ENTRY_PATHS.size + SU_DIRECTORY_ENTRY_PATHS.size, text.indices.count { text[it] != patched[it] })
    }

    @Test
    fun `changes exactly one byte per entry`() {
        val image = listImage()

        val changed = changedOffsets(image, image.withRootMarkerPathsUnresolvable())

        assertEquals(ROOT_ENTRY_PATHS.size + SU_DIRECTORY_ENTRY_PATHS.size, changed.size)
    }

    @Test
    fun `leaves the input untouched`() {
        val image = listImage()
        val original = image.copyOf()

        image.withRootMarkerPathsUnresolvable()

        assertContentEquals(original, image)
    }

    @Test
    fun `fails when the list anchor is missing`() {
        val image = libraryOf(encrypted("unrelated", 0x9e))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when the list occurs twice`() {
        val image = listImage(extra = arrayOf(encrypted(listText(), LIST_KEY)))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when the list has no terminator`() {
        val text = listText()
        val image = libraryOf(encrypted(text, LIST_KEY).copyOf(text.length))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when a root entry is missing`() {
        val image = listImage(listText(roots = ROOT_ENTRY_PATHS - "dltm"))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when a root entry is duplicated`() {
        val duplicated = listText().removeSuffix("]") + "," + entryText("su", "/sbin/su") + "]"

        assertFailsWith<PatchException> { listImage(duplicated).withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when an entry path is not absolute`() {
        val relative = listText(roots = ROOT_ENTRY_PATHS + ("su" to "sbin_orig/su"))

        assertFailsWith<PatchException> { listImage(relative).withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails on a list that was already patched`() {
        val once = listImage().withRootMarkerPathsUnresolvable()

        assertFailsWith<PatchException> { once.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when fewer paths than expected sit under the su directory`() {
        val image = listImage(listText(roots = ROOT_ENTRY_PATHS + SU_DIRECTORY_ENTRY_PATHS.entries.drop(1).associate { it.toPair() }))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }

    @Test
    fun `fails when more paths than expected sit under the su directory`() {
        val image = listImage(listText(roots = ROOT_ENTRY_PATHS + SU_DIRECTORY_ENTRY_PATHS + ("suDirectoryFour" to "/su/four")))

        assertFailsWith<PatchException> { image.withRootMarkerPathsUnresolvable() }
    }
}
