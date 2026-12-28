/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.flipaclip.drawing

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

private const val LEADING_BYTES = 16
private const val BRANCH_OFFSET = LEADING_BYTES + 40

class DisableLongPressEyedropperPatchTest {
    private val toolManagerInputHandler = (
        "280040b9e8010035003040f9f40301aa080040f9086540f900013fd6e10314aa" +
            "e803002ae00313aac800003600b040f9e10314aa15151c94e10314aae00313aa281040391f050071"
        ).hexToByteArray()
    private val library = ByteArray(LEADING_BYTES) + toolManagerInputHandler + ByteArray(LEADING_BYTES)

    @Test
    fun `every touch takes the branch of a tool without the long press`() {
        val expected = library.copyOf()
        "06000014".hexToByteArray().copyInto(expected, BRANCH_OFFSET)

        skipEyedropperLongPress(library)

        assertContentEquals(expected, library)
    }

    @Test
    fun `a changed input handler is rejected`() {
        library[BRANCH_OFFSET]++

        assertFailsWith<PatchException> { skipEyedropperLongPress(library) }
    }

    @Test
    fun `a second input handler is rejected`() {
        assertFailsWith<PatchException> { skipEyedropperLongPress(library + library) }
    }
}
