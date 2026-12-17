/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.hiddensettings.misc.theme.SnapshotEdit
import app.morphe.patches.hiddensettings.misc.theme.colorEdits
import app.morphe.patches.hiddensettings.misc.theme.dimmed
import app.morphe.patches.hiddensettings.misc.theme.writeEditTable
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class SnapshotColorsTest {
    private val scaffold = 0xff1e1f25.toInt()

    private val black = 0xff000000.toInt()

    private val scaffoldRecord =
        "c0c00000407fc3c01e3c7870c1c01e3c787dc3c01f3e7c78c1c01f3e7c7dc3c013254a14b9c012250a7ec3c0".hexToByteArray()

    private val blackRecord =
        "c0c00000407fc3c000000000c0c000000000c0c000000000c0c000000000c0c000000000c0c000000000c0c0".hexToByteArray()

    private val dimmedRecord =
        "c0c00000407fc3c01e3c7870c1c01e3c387dc3c01e3c7870c1c01e3c387dc3c012244810c1c01224487dc3c0".hexToByteArray()

    private val noise = 0x2A.toByte()

    private fun libraryOf(vararg starts: Int) = ByteArray(1024) { noise }.apply {
        starts.forEach { scaffoldRecord.copyInto(this, it) }
    }

    @Test
    fun `black edits zero the red green and blue words of the stock record`() {
        val start = 300
        val library = libraryOf(start)

        library.colorEdits(scaffold, black).forEach { it.replacement.copyInto(library, it.offset) }

        assertContentEquals(blackRecord, library.copyOfRange(start, start + scaffoldRecord.size))
        assertContentEquals(ByteArray(start) { noise }, library.copyOfRange(0, start))
    }

    @Test
    fun `dim halves each channel and keeps alpha`() {
        assertEquals(0xff0f0f12.toInt(), dimmed(scaffold))
    }

    @Test
    fun `dimmed edits write the half brightness record in the stock record length`() {
        val start = 300
        val library = libraryOf(start)

        library.colorEdits(scaffold, dimmed(scaffold)).forEach { it.replacement.copyInto(library, it.offset) }

        assertContentEquals(dimmedRecord, library.copyOfRange(start, start + scaffoldRecord.size))
    }

    @Test
    fun `a missing or repeated record is rejected`() {
        assertFailsWith<PatchException> { libraryOf().colorEdits(scaffold, black) }
        assertFailsWith<PatchException> { libraryOf(100, 600).colorEdits(scaffold, black) }
    }

    @Test
    fun `edit table holds count then offset length original and replacement`() {
        val library = byteArrayOf(1, 2, 3, 4, 5)
        val output = ByteArrayOutputStream()

        listOf(SnapshotEdit(1, byteArrayOf(9, 8))).writeEditTable(output, library)

        assertEquals("00000001000000010000000202030908", output.toByteArray().toHexString())
    }
}
