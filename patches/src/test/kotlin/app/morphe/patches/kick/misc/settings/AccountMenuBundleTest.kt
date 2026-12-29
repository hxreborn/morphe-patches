/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.misc.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.util.byteArrayOf
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val HEADER_LENGTH = 128
private const val FUNCTION_COUNT_OFFSET = 40
private const val STORAGE = "Kick$STAFF_ROW_TEST_ID$STAFF_ROW_LINK"
private const val TEST_ID = 1
private const val LINK_ID = 2
private const val STRING_COUNT = 3
private const val CODE_START = HEADER_LENGTH + STRING_COUNT * Int.SIZE_BYTES + STORAGE.length

private fun rows(positions: List<String>, staffCheck: String, label: String) = byteArrayOf(
    "5A 09 11 ${positions[0]} 44 14 0B 0D A5 45 12 13 16 48 E5 02 11 60 14 00 00 4E 56 04 00 90 17 86 DF 6E 17 0E " +
        "00 17 52 11 17 02 45 17 15 1C AA B0 52 11 17 04 6F 11 14 00 12 11 " +
        "5A 09 11 ${positions[1]} 44 14 0B 0D A5 45 12 13 16 48 E5 02 11 60 14 00 00 48 B1 04 00 90 17 3C AE 6E 17 " +
        "0E 00 17 52 11 17 02 45 17 15 1F 12 B4 52 11 17 04 6F 11 14 00 12 11 " +
        "5A 09 11 ${positions[2]} $staffCheck 44 12 0B 0D A5 44 11 10 20 17 02 10 3D 0B 00 00 23 A5 01 00 " +
        "44 17 0B 0D A5 45 14 13 16 48 E5 02 13 60 14 00 00 E9 B1 04 00 $label " +
        "6F 13 17 00 14 13 52 10 13 00 6F 0C 12 00 11 10 5A 09 0C ${positions[3]}",
)

private fun stockRows() = rows(
    positions = listOf("0B", "0C", "0D", "0E"),
    staffCheck = "B3 53 0C",
    label = "90 19 AE B9 6E 19 0E 00 19 52 13 19 02 45 19 15 1C AA B0 52 13 19 04",
)

private fun stockBundle() = ByteBuffer.allocate(CODE_START).order(ByteOrder.LITTLE_ENDIAN).apply {
    putInt(FUNCTION_COUNT_OFFSET + 3 * Int.SIZE_BYTES, STRING_COUNT)
    position(HEADER_LENGTH)
    listOf(0 to 4, 4 to STAFF_ROW_TEST_ID.length, 4 + STAFF_ROW_TEST_ID.length to STAFF_ROW_LINK.length)
        .forEach { (offset, length) -> putInt((length shl 24) or (offset shl 1)) }
    put(STORAGE.toByteArray())
}.array() + stockRows()

private fun string(bundle: ByteArray, id: Int): String {
    val entry = ByteBuffer.wrap(bundle).order(ByteOrder.LITTLE_ENDIAN).getInt(HEADER_LENGTH + id * Int.SIZE_BYTES)
    val start = HEADER_LENGTH + STRING_COUNT * Int.SIZE_BYTES + (entry ushr 1 and 0x7FFFFF)
    return String(bundle, start, entry ushr 24)
}

class AccountMenuBundleTest {
    @Test
    fun `turns the staff row into the last preferences row`() {
        val bundle = stockBundle()

        addPatchesRow(bundle)

        assertEquals(PATCHES_ROW_TITLE, string(bundle, TEST_ID))
        assertEquals(PATCHES_ROW_LINK, string(bundle, LINK_ID))
        assertEquals("Kick", string(bundle, 0))
        assertContentEquals(
            rows(
                positions = listOf("0C", "0D", "0E", "0B"),
                staffCheck = "10 0C 0C",
                label = "91 19 01 00 00 00 52 13 19 02 10 19 19 10 19 19 10 19 19 52 13 19 02",
            ),
            bundle.copyOfRange(CODE_START, bundle.size),
        )
    }

    @Test
    fun `leaves the bundle unchanged when the staff row is missing`() {
        val bundle = stockBundle().apply { this[lastIndex] = 0 }
        val original = bundle.copyOf()

        assertFailsWith<PatchException> { addPatchesRow(bundle) }

        assertContentEquals(original, bundle)
    }
}
