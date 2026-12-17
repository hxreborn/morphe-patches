/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val NOP = 0xd503201f.toInt()
private const val RET = 0xd65f03c0.toInt()
private const val BRANCH_LINK = 0x97ff776b.toInt()
private const val SUB_SP_0X70 = 0xd101c3ff.toInt()
private const val STORE_PAIR_PRE_INDEX = 0xa9bf7bfd.toInt()
private const val COMPARE_X8_WITH_SU_PATH_COUNT = 0xf1009d1f.toInt()
private const val COMPARE_X0_WITH_SU_PATH_COUNT = 0xf1009c1f.toInt()
private const val COMPARE_W8_WITH_SU_PATH_COUNT = 0x71009d1f
private const val COMPARE_X8_WITH_OTHER_COUNT = 0xf1009d1f.toInt() + (1 shl 10)
private const val PATCHED_MOVE = 0xd2800000.toInt()
private const val WORD = 4

private fun library(vararg words: Int): ByteArray {
    val buffer = ByteBuffer.allocate(words.size * WORD).order(ByteOrder.LITTLE_ENDIAN)
    words.forEach(buffer::putInt)
    return buffer.array()
}

private fun ByteArray.wordAt(index: Int) = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).getInt(index * WORD)

private fun function(vararg body: Int) = intArrayOf(RET, BRANCH_LINK, SUB_SP_0X70, *body)

internal class SuFileCheckLocatorTest {
    @Test
    fun `finds the entry of the function holding the loop bound`() {
        val image = library(NOP, *function(NOP, NOP, COMPARE_X8_WITH_SU_PATH_COUNT, NOP))

        val entry = locateSuFileCheckEntry(image)

        assertEquals(3 * WORD, entry)
    }

    @Test
    fun `accepts a loop bound compared in any 64-bit register`() {
        val image = library(*function(NOP, COMPARE_X0_WITH_SU_PATH_COUNT))

        assertEquals(2 * WORD, locateSuFileCheckEntry(image))
    }

    @Test
    fun `picks the nearest entry when an earlier function also opens a stack frame`() {
        val image = library(*function(NOP, NOP), *function(NOP, COMPARE_X8_WITH_SU_PATH_COUNT))

        assertEquals(7 * WORD, locateSuFileCheckEntry(image))
    }

    @Test
    fun `rewrites only the entry to a zero return`() {
        val image = library(NOP, *function(NOP, NOP, COMPARE_X8_WITH_SU_PATH_COUNT, NOP))

        val patched = image.withSuFileCheckReturningZero()

        assertEquals(PATCHED_MOVE, patched.wordAt(3))
        assertEquals(RET, patched.wordAt(4))
        val unchanged = image.indices.filter { it / WORD !in 3..4 }
        assertContentEquals(unchanged.map { image[it] }, unchanged.map { patched[it] })
    }

    @Test
    fun `leaves the input untouched`() {
        val image = library(*function(COMPARE_X8_WITH_SU_PATH_COUNT))
        val original = image.copyOf()

        image.withSuFileCheckReturningZero()

        assertContentEquals(original, image)
    }

    @Test
    fun `fails when no loop bound exists`() {
        val image = library(*function(NOP, COMPARE_X8_WITH_OTHER_COUNT, COMPARE_W8_WITH_SU_PATH_COUNT))

        assertFailsWith<PatchException> { locateSuFileCheckEntry(image) }
    }

    @Test
    fun `fails when the loop bound occurs twice`() {
        val image = library(
            *function(COMPARE_X8_WITH_SU_PATH_COUNT),
            *function(COMPARE_X0_WITH_SU_PATH_COUNT),
        )

        assertFailsWith<PatchException> { locateSuFileCheckEntry(image) }
    }

    @Test
    fun `fails when no stack frame opens before the loop bound`() {
        val image = library(*IntArray(0x200 / WORD + 2) { NOP }, COMPARE_X8_WITH_SU_PATH_COUNT)

        assertFailsWith<PatchException> { locateSuFileCheckEntry(image) }
    }

    @Test
    fun `fails when the stack frame is not preceded by a function end`() {
        val image = library(NOP, STORE_PAIR_PRE_INDEX, SUB_SP_0X70, NOP, COMPARE_X8_WITH_SU_PATH_COUNT)

        assertFailsWith<PatchException> { locateSuFileCheckEntry(image) }
    }

    @Test
    fun `fails when a return separates the stack frame from the loop bound`() {
        val image = library(RET, SUB_SP_0X70, NOP, RET, STORE_PAIR_PRE_INDEX, NOP, COMPARE_X8_WITH_SU_PATH_COUNT)

        assertFailsWith<PatchException> { locateSuFileCheckEntry(image) }
    }
}
