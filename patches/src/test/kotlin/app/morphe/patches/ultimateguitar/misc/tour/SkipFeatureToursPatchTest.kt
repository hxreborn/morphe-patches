/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.tour

import app.morphe.patcher.patch.PatchException
import app.morphe.util.byteArrayOf
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

private fun bundle(branchStart: String) =
    byteArrayOf("91 07 3A 46 01 00 10 06 08 D6 00 01 00 00 07 0A $branchStart 6E 07 0C 03 07")

private fun stockBundle() = bundle("5E 07 09 05")

class SkipFeatureToursPatchTest {
    @Test
    fun `returns null at the start of the tour update branch`() {
        val bundle = stockBundle()

        skipTourUpdates(bundle)

        assertContentEquals(bundle("94 06 76 06"), bundle)
    }

    @Test
    fun `fails when two places match`() {
        assertFailsWith<PatchException> { skipTourUpdates(stockBundle() + stockBundle()) }
    }
}
