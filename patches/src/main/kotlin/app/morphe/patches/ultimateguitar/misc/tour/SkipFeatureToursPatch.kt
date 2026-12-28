/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.tour

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.MaskedPattern
import app.morphe.patches.shared.misc.hermes.editHermesBundle
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.util.byteArrayOf

private val tourUpdateBranch = MaskedPattern(
    "tour update branch",
    "91 07 ?? ?? ?? ?? 10 06 08 D6 00 01 00 00 07 0A 5E 07 09 05",
)
private const val BRANCH_START_OFFSET = 16
private val returnNull = byteArrayOf("94 06 76 06")

@Suppress("unused")
val skipFeatureToursPatch = patch(
    name = "Skip feature tours",
    description = "Skips the feature tours with skill questions and offers that open with the app. " +
        "The first start keeps its tour.",
) {
    compatibleWith(AppCompatibilities.ULTIMATE_GUITAR)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        editHermesBundle(::skipTourUpdates)
    }
}

internal fun skipTourUpdates(bundle: ByteArray) {
    returnNull.copyInto(bundle, tourUpdateBranch.singleIn(bundle) + BRANCH_START_OFFSET)
}
