/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.albo

import app.morphe.patcher.patch.Patch
import app.morphe.patches.albo.misc.gms.gmsCoreSupportPatch
import app.morphe.patches.albo.misc.guest.enableGuestSignInPatch
import app.morphe.patches.albo.misc.imports.removeBulkImportLimitPatch
import app.morphe.patches.albo.misc.premium.unlockPremiumPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import kotlin.test.Test
import kotlin.test.assertEquals

internal class CertificateHeaderDependencyTest {
    @Test
    fun `every patch depends on the stock certificate header`() {
        val patches = listOf(enableGuestSignInPatch, removeBulkImportLimitPatch, unlockPremiumPatch, gmsCoreSupportPatch)

        assertEquals(emptyList(), patches.filterNot { it.reaches(spoofCertificateHeaderPatch) }.map { it.name })
    }

    private fun Patch.reaches(target: Patch): Boolean =
        this == target || dependencies.any { it.reaches(target) }
}
