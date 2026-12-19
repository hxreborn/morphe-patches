/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

private const val FAIL_BRANCH_REQUEST = """
    const/16 v0, -0x75
    const-string v1, "Branch requests are disabled"
    invoke-virtual { p1, v0, v1 }, Lio/branch/referral/ServerRequest;->c(ILjava/lang/String;)V
    return-void
"""

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Branch and Firebase Crashlytics from sending data.",
) {
    compatibleWith(AppCompatibilities.TRAINLINE)

    execute {
        listOf(BranchHandleNewRequestFingerprint, BranchInsertRequestFingerprint).forEach {
            it.method.addInstructions(0, FAIL_BRANCH_REQUEST)
        }

        CrashlyticsCollectionEnabledFingerprint.method.returnEarly(false)
    }
}
