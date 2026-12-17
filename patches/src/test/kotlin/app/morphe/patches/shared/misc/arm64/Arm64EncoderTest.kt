/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.arm64

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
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

    @Test
    fun `encodes loads, register moves and conditional branches`() {
        assertEquals(0x39438668, Arm64.loadByte(8, 19, 0xe1))
        assertEquals(0xf9401274.toInt(), Arm64.load64(20, 19, 0x20))
        assertEquals(0xaa0003f3.toInt(), Arm64.moveRegister(19, 0))
        assertEquals(0x34000268, Arm64.branchIfZeroW(8, 19))
        assertEquals(0xb4000234.toInt(), Arm64.branchIfZeroX(20, 17))
        assertEquals(0x360001a0, Arm64.branchIfBitZero(0, 0, 13))
        assertEquals(0x540000ec, Arm64.branchIfGreater(7))
        assertTrue(Arm64.isBranch(Arm64.branch(5)))
    }
}
