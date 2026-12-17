/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.vllo.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.vllo.misc.pairip.restoreStartupPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops AppsFlyer, Firebase Analytics, and Facebook from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.VLLO)

    dependsOn(
        restoreStartupPatch,
        removePairipProtectionPatch,
        disableAnalyticsCollectionPatch,
    )

    availability(requireArm64)

    execute {
        AppsFlyerStartFingerprint.method.returnEarly()
    }
}
