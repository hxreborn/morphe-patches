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
import kotlin.test.assertTrue

internal class EncryptedStringsTest {
    @Test
    fun `finds a string under whatever key encrypts it`() {
        val image = libraryOf(encrypted("ro.secure", 0x19), encrypted("ro.secure", 0xf5))

        val found = image.encryptedStrings("ro.secure")

        assertEquals(listOf(0x19, 0xf5), found.map { it.key })
    }

    @Test
    fun `ignores a copy whose terminator is not its key`() {
        val image = libraryOf(encrypted("ro.secure", 0x19).also { it[it.lastIndex] = 0x01 })

        assertTrue(image.encryptedStrings("ro.secure").isEmpty())
    }

    @Test
    fun `ignores a longer string that only starts with the name`() {
        val image = libraryOf(encrypted("ro.secure.extra", 0x19))

        assertTrue(image.encryptedStrings("ro.secure").isEmpty())
    }

    @Test
    fun `ignores a name that ends the image without a terminator`() {
        val image = libraryOf(encrypted("ro.secure", 0x19)).let { it.copyOf(it.size - GAP_BYTES - 1) }

        assertTrue(image.encryptedStrings("ro.secure").isEmpty())
    }

    @Test
    fun `overwrites with a shorter string and encrypted padding`() {
        val image = libraryOf(encrypted("/proc/mounts", 0x9d))
        val copy = image.encryptedStrings("/proc/mounts").single()
        val patched = image.copyOf().also { it.overwrite(copy, "/dev/null") }

        val expected = encrypted("/dev/null", 0x9d) + ByteArray(3) { 0x9d.toByte() }
        assertContentEquals(expected, patched.copyOfRange(copy.start, copy.start + "/proc/mounts".length + 1))
    }

    @Test
    fun `refuses a replacement longer than the original`() {
        val image = libraryOf(encrypted("ro.secure", 0x19))
        val copy = image.encryptedStrings("ro.secure").single()

        assertFailsWith<IllegalArgumentException> { image.copyOf().overwrite(copy, "ro.secure.longer") }
    }

    @Test
    fun `fails when the number of copies differs`() {
        val image = libraryOf(encrypted("ro.secure", 0x19))

        assertFailsWith<PatchException> { image.requireEncryptedStrings("ro.secure", 2) }
        assertFailsWith<PatchException> { image.requireEncryptedStrings("ro.debuggable", 1) }
    }
}
