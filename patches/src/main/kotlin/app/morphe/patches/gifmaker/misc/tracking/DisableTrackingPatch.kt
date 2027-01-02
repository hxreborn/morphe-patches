/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gifmaker.misc.tracking

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.gifmaker.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableFirebaseCollectionPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Firebase Sessions and Firebase performance monitoring " +
        "from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.GIF_MAKER)

    dependsOn(spoofSignaturePatch, disableFirebaseCollectionPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_performance_collection_deactivated", "true")
        }
    }
}
