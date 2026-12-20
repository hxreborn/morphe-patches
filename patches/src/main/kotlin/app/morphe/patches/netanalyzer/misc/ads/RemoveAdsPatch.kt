/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.ads

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.netanalyzer.shared.ClickableRowFingerprint
import app.morphe.patches.netanalyzer.shared.HeaderRowFingerprint
import app.morphe.patches.netanalyzer.shared.disableTamperDetectionPatch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.netanalyzer.shared.removeComposableCall
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private const val PRO_VERSION_HEADER = "Pro Version"
private val ABOUT_ROWS_TO_REMOVE = listOf("Full Feature List", "Configure Ad Consent")

@Suppress("unused")
val removeAdsPatch: Patch = patch(
    name = "Remove ads",
    description = "Removes the banner ads, the ad consent prompt and the Pro upgrade prompts.",
) {
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(disableTamperDetectionPatch, patchesMenuPatch, spoofCertificateHeaderPatch)

    execute {
        addAppliedPatch(removeAdsPatch)
        AdsHostFingerprint.method.returnEarly()
        AdSlotFingerprint.method.returnEarly()
        ProUpsellRowFingerprint.method.returnEarly()

        removeComposableCall(PRO_VERSION_HEADER, HeaderRowFingerprint.originalMethod)
        val clickableRow = ClickableRowFingerprint.originalMethod
        ABOUT_ROWS_TO_REMOVE.forEach { label -> removeComposableCall(label, clickableRow) }
    }
}
