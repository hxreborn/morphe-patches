/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.afterlight

import app.morphe.patches.afterlight.misc.premium.unlockProPatch
import app.morphe.patches.shared.misc.extension.sharedRevenuecatExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class UnlockProPatchTest {
    @Test
    fun `depends on RevenueCat extension and PairIP removal`() {
        assertEquals(setOf(sharedRevenuecatExtensionPatch, removePairipProtectionPatch, spoofCertificateHeaderPatch), unlockProPatch.dependencies)
    }

    @Test
    fun `offers Pro on every architecture`() {
        assertNull(unlockProPatch.availability)
    }
}
