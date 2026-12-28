/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.quality

import app.morphe.patcher.patch.PatchException
import app.morphe.util.byteArrayOf
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

private const val SET_DEFAULT_START =
    "34 03 00 3B 04 03 01 93 00 6C 04 04 00 45 05 04 00 F6 A1 B1 05 05 76 00 45 09 05 01 BB CF 94 01 " +
        "16 02 09 01 93 04 B1 20 02 44 08 09 02 82 02 07 20 00 00 00 E0 C7 01 00 34 06 02 84 06 06 14 B8 " +
        "6F 04 08 09 06 07 16 02 04 01 93 06 B1 08 02 44 06 04 03 94 B3 14 06 "
private const val SET_DEFAULT_END = " 44 06 04 04 21 B1 05 06 76 00 4B 05 04 00 0E C9 "
private const val SET_USER_SELECTED =
    "34 01 00 3B 02 01 01 93 00 6C 03 02 00 45 02 03 00 F6 A1 45 04 03 01 5C C4 B1 05 02 76 00 89 03 01 " +
        "B3 13 03 44 05 03 02 21 B3 0B 05 44 05 03 03 94 B1 09 05 6C 04 04 00 AF 08 4B 02 03 00 0E C9 "
private const val SETTERS = "56 01 03 11 5C C4 84 03 02 9C B1 56 01 03 12 78 D9 "
private const val LISTENER_START =
    "34 02 00 3B 03 02 0C 95 00 93 01 6E 03 03 01 00 3B 03 02 09 6E 03 03 01 00 3B 03 02 00 45 04 03 00 " +
        "0E C9 94 00 16 00 04 00 93 03 B1 08 00 44 03 04 01 94 "

private fun bundle(clear: String, selectedSetterId: String, listenerEnd: String) = byteArrayOf(
    SET_DEFAULT_START + clear + SET_DEFAULT_END + SET_USER_SELECTED + SETTERS +
        "89 00 01 45 00 00 00 $selectedSetterId 76 00 " + LISTENER_START + listenerEnd,
)

private fun stockBundle() = bundle(
    clear = "16 01 04 01 93 06 B1 08 01",
    selectedSetterId = "5C C4",
    listenerEnd = "B1 0B 03 3B 02 02 0A 6C 02 02 01 76 01",
)

class QualityMenuBundleTest {
    @Test
    fun `passes the restored resolution to the quality setter when a source loads`() {
        val bundle = stockBundle()

        restoreQualityOnSourceLoad(bundle)

        assertContentEquals(
            bundle(
                clear = "4B 05 01 00 0E C9 10 06 04",
                selectedSetterId = "78 D9",
                listenerEnd = "3B 02 02 0A 6E 02 02 01 04 76 01 76 01",
            ),
            bundle,
        )
    }

    @Test
    fun `leaves the bundle unchanged when a function is missing`() {
        val bundle = stockBundle().apply { this[lastIndex] = 0 }
        val original = bundle.copyOf()

        assertFailsWith<PatchException> { restoreQualityOnSourceLoad(bundle) }

        assertContentEquals(original, bundle)
    }
}
