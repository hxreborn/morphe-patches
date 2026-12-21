/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.wattpad.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAppsFlyerPatch
import app.morphe.patches.shared.misc.analytics.disableComScorePatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Crashlytics, Firebase Sessions, AppsFlyer, comScore and Play Billing logging " +
        "from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.WATTPAD)

    dependsOn(
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
        disableAppsFlyerPatch,
        disableComScorePatch,
    )

    execute {
        PlayBillingLogFingerprint.method.returnEarly()
    }
}
