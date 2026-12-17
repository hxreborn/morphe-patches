/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.dotnet

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal const val ABC_REPEATED_THEN_X = "abcabcabcabcx"
internal val ABC_REPEATED_THEN_X_LZ4 =
    byteArrayOf(0x35, 'a'.code.toByte(), 'b'.code.toByte(), 'c'.code.toByte(), 0x03, 0x00, 0x10, 'x'.code.toByte())

class Lz4BlockTest {
    @Test
    fun decompressOverlappingMatch() {
        val block = ABC_REPEATED_THEN_X_LZ4

        val text = String(decompressLz4Block(block, 0, block.size, ABC_REPEATED_THEN_X.length))

        assertEquals(ABC_REPEATED_THEN_X, text)
    }

    @Test
    fun rejectMatchBeforeOutputStart() {
        val block = byteArrayOf(0x15, 'a'.code.toByte(), 0x02, 0x00)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 10) }
    }

    @Test
    fun rejectLiteralsPastDeclaredEnd() {
        val block = byteArrayOf(0x20, 65, 66)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, 2, 2) }
    }

    @Test
    fun rejectTruncatedLength() {
        val block = byteArrayOf(0xf0.toByte(), 0xff.toByte())

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 15) }
    }

    @Test
    fun rejectTruncatedMatchOffset() {
        val block = byteArrayOf(0x10, 65, 1)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 5) }
    }

    @Test
    fun rejectLiteralsPastOutputSize() {
        val block = byteArrayOf(0x20, 65, 66)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 1) }
    }

    @Test
    fun rejectMatchPastOutputSize() {
        val block = byteArrayOf(0x10, 65, 1, 0)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 4) }
    }

    @Test
    fun rejectTruncatedMatchLength() {
        val block = byteArrayOf(0x1f, 65, 1, 0)

        assertFailsWith<PatchException> { decompressLz4Block(block, 0, block.size, 20) }
    }

    @Test
    fun rejectInvalidBlockBounds() {
        val block = byteArrayOf(0)

        listOf(Triple(-1, 1, 0), Triple(0, 2, 0), Triple(1, 0, 0), Triple(0, 1, -1)).forEach { (start, end, size) ->
            assertFailsWith<PatchException> { decompressLz4Block(block, start, end, size) }
        }
    }
}
