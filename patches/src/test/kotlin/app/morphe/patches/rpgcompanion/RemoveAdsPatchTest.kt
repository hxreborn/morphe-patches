/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rpgcompanion

import app.morphe.patches.rpgcompanion.misc.ads.removeAdsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class RemoveAdsPatchTest {
    @Test
    fun `runs on PairIP-free RPG Companion`() {
        assertEquals(setOf(removePairipProtectionPatch), removeAdsPatch.dependencies)
        val covered = removePairipProtectionPatch.compatibility.orEmpty().map { it.packageName }
        assertTrue(AppCompatibilities.RPG_COMPANION.packageName in covered)
    }
}
