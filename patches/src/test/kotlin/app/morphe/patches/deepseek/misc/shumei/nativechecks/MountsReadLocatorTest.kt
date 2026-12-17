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

private const val SHIM_KEY = 0x9d
private const val SCAN_KEY = 0xb1
private const val PROC_MOUNTS = "/proc/mounts"

private fun mountsImage(vararg extra: ByteArray) =
    libraryOf(encrypted(PROC_MOUNTS, SHIM_KEY), encrypted("magisk", 0x10), encrypted(PROC_MOUNTS, SCAN_KEY), *extra)

internal class MountsReadLocatorTest {
    @Test
    fun `points both copies at the empty file under their own keys`() {
        val image = mountsImage()

        val patched = image.withMountsReadFromEmptyFile()

        image.encryptedStrings(PROC_MOUNTS).forEach { copy ->
            val expected = encrypted("/dev/null", copy.key) + ByteArray(3) { copy.key.toByte() }
            assertContentEquals(expected, patched.copyOfRange(copy.start, copy.start + PROC_MOUNTS.length + 1))
        }
    }

    @Test
    fun `changes nothing outside the two copies`() {
        val image = mountsImage()
        val copies = image.encryptedStrings(PROC_MOUNTS)

        val changed = changedOffsets(image, image.withMountsReadFromEmptyFile())

        assertEquals(2 * "dev/null".length + 2 * 3, changed.size)
        assertEquals(true, changed.all { offset -> copies.any { offset in it.start..it.start + PROC_MOUNTS.length } })
    }

    @Test
    fun `leaves the input untouched`() {
        val image = mountsImage()
        val original = image.copyOf()

        image.withMountsReadFromEmptyFile()

        assertContentEquals(original, image)
    }

    @Test
    fun `fails when a copy is missing`() {
        val image = libraryOf(encrypted(PROC_MOUNTS, SHIM_KEY))

        assertFailsWith<PatchException> { image.withMountsReadFromEmptyFile() }
    }

    @Test
    fun `fails when a third copy appears`() {
        val image = mountsImage(encrypted(PROC_MOUNTS, 0x42))

        assertFailsWith<PatchException> { image.withMountsReadFromEmptyFile() }
    }
}
