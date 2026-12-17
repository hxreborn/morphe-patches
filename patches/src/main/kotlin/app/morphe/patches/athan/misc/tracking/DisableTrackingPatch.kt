/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.athan.misc.tracking

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.athan.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData

private val disablePerformanceMonitoringPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_performance_collection_deactivated", "true")
        }
    }
}

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops usage events from reaching Firebase and Facebook, and disables Crashlytics and " +
        "Firebase performance monitoring.",
) {
    compatibleWith(AppCompatibilities.ATHAN)

    dependsOn(
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
        disablePerformanceMonitoringPatch,
        spoofSignaturePatch,
    )

    execute {
        AnalyticsTrackerFingerprint.matchAll(18..18).forEach { it.method.returnEarly() }
        FacebookActivateAppFingerprint.method.returnEarly()
    }
}
