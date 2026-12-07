/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.arm64

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Arm64EncoderTest {
    @Test
    fun `encodes stores and register clears as the assembler does`() {
        assertEquals(0xf9002c02.toInt(), Arm64.store64(2, 0, 0x58))
        assertEquals(0x39018008, Arm64.storeByte(8, 0, 0x60))
        assertEquals(0x2a1f03e2, Arm64.clearW(2))
    }

    @Test
    fun `rejects a 64-bit store offset that is not a multiple of eight`() {
        assertFailsWith<IllegalArgumentException> { Arm64.store64(2, 0, 0x5c) }
    }

    @Test
    fun `encodes a 32-bit immediate as a zeroing move and a keeping move`() {
        assertEquals(listOf(0xd28847e0.toInt(), 0xf2a001e0.toInt()), Arm64.moveImmediate32(0, 999_999).toList())
        assertEquals(listOf(0xd2800020.toInt()), Arm64.moveImmediate32(0, 1).toList())
    }

    @Test
    fun `decodes the field offsets of byte and pre-indexed loads`() {
        assertEquals(0x60, Arm64.loadByteOffset(0x39418008))
        assertEquals(0x58, Arm64.load64PreIndexOffset(0xf8458c17.toInt()))
    }
}
