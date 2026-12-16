/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.hiddensettings

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.hiddensettings.misc.theme.SnapshotEdit
import app.morphe.patches.hiddensettings.misc.theme.blackColorEdits
import app.morphe.patches.hiddensettings.misc.theme.writeEditTable
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class SnapshotColorsTest {
    private val scaffold = 0xff1e1f25.toInt()

    private val scaffoldRecord =
        "c0c00000407fc3c01e3c7870c1c01e3c787dc3c01f3e7c78c1c01f3e7c7dc3c013254a14b9c012250a7ec3c0".hexToByteArray()

    private val blackRecord =
        "c0c00000407fc3c000000000c0c000000000c0c000000000c0c000000000c0c000000000c0c000000000c0c0".hexToByteArray()

    private val noise = 0x2A.toByte()

    private fun libraryOf(vararg starts: Int) = ByteArray(1024) { noise }.apply {
        starts.forEach { scaffoldRecord.copyInto(this, it) }
    }

    @Test
    fun `black edits zero the red green and blue words of the stock record`() {
        val start = 300
        val library = libraryOf(start)

        library.blackColorEdits(scaffold).forEach { it.replacement.copyInto(library, it.offset) }

        assertContentEquals(blackRecord, library.copyOfRange(start, start + scaffoldRecord.size))
        assertContentEquals(ByteArray(start) { noise }, library.copyOfRange(0, start))
    }

    @Test
    fun `a missing or repeated record is rejected`() {
        assertFailsWith<PatchException> { libraryOf().blackColorEdits(scaffold) }
        assertFailsWith<PatchException> { libraryOf(100, 600).blackColorEdits(scaffold) }
    }

    @Test
    fun `edit table holds count then offset length original and replacement`() {
        val library = byteArrayOf(1, 2, 3, 4, 5)
        val output = ByteArrayOutputStream()

        listOf(SnapshotEdit(1, byteArrayOf(9, 8))).writeEditTable(output, library)

        assertEquals("00000001000000010000000202030908", output.toByteArray().toHexString())
    }
}
