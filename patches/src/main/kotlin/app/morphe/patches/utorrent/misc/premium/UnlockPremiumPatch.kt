/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.utorrent.misc.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.fillPatchNameIfPresent
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.shared.misc.torrent.ProStatusFingerprint
import app.morphe.patches.shared.misc.torrent.removeAdsPatch
import app.morphe.patches.shared.misc.extension.utorrentSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.TORRENT_SETTINGS_ACTIVITY_CLASS

@Suppress("unused")
val unlockPremiumPatch: Patch = patch(
    name = "Unlock premium",
    description = "Unlocks Pro features and removes ads.",
) {
    dependsOn(utorrentSettingsExtensionPatch, spoofCertificateHeaderPatch)
    compatibleWith(AppCompatibilities.UTORRENT)
    availability(requireArm64)
    dependsOn(removeAdsPatch)

    execute {
        fillPatchNameIfPresent(TORRENT_SETTINGS_ACTIVITY_CLASS, "premiumPatchName", unlockPremiumPatch)
        val (_, paidStatusAssignment) = ProStatusFingerprint.match().instructionMatches
        val paidStatus = paidStatusAssignment.fieldReference
        proStatusGetterFingerprint(paidStatus.type).method.addInstructions(
            0,
            """
                sget-object v0, $paidStatus
                return-object v0
            """,
        )
        val (navigationCheck, _) = ProNavigationFingerprint.match().instructionMatches
        navigationCheck.methodReference.getMutableMethod().returnEarly(true)
    }
}
