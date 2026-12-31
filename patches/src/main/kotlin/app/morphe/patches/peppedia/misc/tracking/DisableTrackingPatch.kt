/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.peppedia.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.peppediaDisableTrackingExtensionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/peppedia/tracking/TrackingRequests;"

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops PostHog and Google Analytics from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.PEPPEDIA)
    dependsOn(peppediaDisableTrackingExtensionPatch, removePairipProtectionPatch)

    execute {
        SendRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $EXTENSION_CLASS->rejectTracking(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """,
        )
    }
}
