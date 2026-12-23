/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.fpsoverlay.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.replaceMasked
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class ProStatusPatternTest {
    private val noise: Byte = 0x2A
    private val branchOpcode = 0x14000000
    private val callOpcode = 0x94000000.toInt()
    private val callImmediateMask = 0x03ffffff
    private val callToStatusRead = STORE_VERIFIED_STATUS_ENTRY.size - Int.SIZE_BYTES

    private fun givenLibraryWith(vararg sites: Pair<Int, ByteArray>): File {
        val bytes = ByteArray(8192) { noise }
        sites.forEach { (at, site) -> site.copyInto(bytes, at) }
        return File.createTempFile("libapp", ".so").apply { deleteOnExit(); writeBytes(bytes) }
    }

    private fun wordAt(bytes: ByteArray, offset: Int) =
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt(offset)

    private fun patchTier(library: File) =
        library.replaceMasked(STORED_TIER_READ, STORED_TIER_READ_MASK, mapOf(0 to RETURN_ULTRA_TIER))

    private fun patchVerification(library: File) =
        library.replaceMasked(
            STORE_VERIFIED_STATUS_ENTRY,
            STORE_VERIFIED_STATUS_ENTRY_MASK,
            mapOf(0 to JUMP_TO_STORED_STATUS),
        )

    @Test
    fun `returns the ultra tier from the start of the stored tier read`() {
        // given
        val library = givenLibraryWith(256 to STORED_TIER_READ)

        // when
        val patched = patchTier(library)

        // then
        assertTrue(patched)
        val bytes = library.readBytes()
        assertContentEquals(RETURN_ULTRA_TIER, bytes.copyOfRange(256, 256 + RETURN_ULTRA_TIER.size))
        assertContentEquals(
            STORED_TIER_READ.copyOfRange(RETURN_ULTRA_TIER.size, STORED_TIER_READ.size),
            bytes.copyOfRange(256 + RETURN_ULTRA_TIER.size, 256 + STORED_TIER_READ.size),
        )
    }

    @Test
    fun `jumps from the store verification to the stored status read`() {
        // given
        val library = givenLibraryWith(1024 to STORE_VERIFIED_STATUS_ENTRY)

        // when
        val patched = patchVerification(library)

        // then
        assertTrue(patched)
        assertContentEquals(JUMP_TO_STORED_STATUS, library.readBytes().copyOfRange(1024, 1024 + JUMP_TO_STORED_STATUS.size))
    }

    @Test
    fun `jump lands where the verification calls the stored status read`() {
        // given
        val call = wordAt(STORE_VERIFIED_STATUS_ENTRY, callToStatusRead)
        val jump = wordAt(JUMP_TO_STORED_STATUS, 0)

        // when
        val callTarget = callToStatusRead / Int.SIZE_BYTES + (call and callImmediateMask)
        val jumpTarget = jump and callImmediateMask

        // then
        assertEquals(callOpcode, call and callImmediateMask.inv())
        assertEquals(branchOpcode, jump and callImmediateMask.inv())
        assertEquals(callTarget, jumpTarget)
    }

    @Test
    fun `reports a library without the stored tier read`() {
        // given
        val library = givenLibraryWith()

        // when
        val patched = patchTier(library)

        // then
        assertFalse(patched)
        assertTrue(library.readBytes().all { it == noise })
    }

    @Test
    fun `refuses a library that holds the stored tier read twice`() {
        // given
        val library = givenLibraryWith(256 to STORED_TIER_READ, 4096 to STORED_TIER_READ)

        // when
        val failure = assertFailsWith<PatchException> { patchTier(library) }

        // then
        assertTrue(failure.message.orEmpty().contains("more than once"))
    }
}
