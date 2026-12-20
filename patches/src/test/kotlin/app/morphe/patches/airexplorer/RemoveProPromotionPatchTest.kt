/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.airexplorer

import app.morphe.patches.airexplorer.misc.ads.removeProPromotionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import kotlin.test.Test
import kotlin.test.assertEquals

internal class RemoveProPromotionPatchTest {
    @Test
    fun `depends on PairIP removal`() {
        assertEquals(setOf(removePairipProtectionPatch), removeProPromotionPatch.dependencies)
    }
}
