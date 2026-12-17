/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.myscriptnotes.misc.tracking

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.myscriptnotes.misc.pairip.restoreStartupPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Firebase Sessions and Survicate surveys from " +
        "collecting usage data.",
) {
    compatibleWith(AppCompatibilities.MYSCRIPT_NOTES)
    dependsOn(removePairipProtectionPatch, restoreStartupPatch)
    availability(requireArm64)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_data_collection_default_enabled", "false")
            document.putApplicationMetaData("firebase_sessions_enabled", "false")
        }
    }
}
