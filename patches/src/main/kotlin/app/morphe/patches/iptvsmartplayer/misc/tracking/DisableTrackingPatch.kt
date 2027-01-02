/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iptvsmartplayer.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.BillingLoggerSendFingerprint
import app.morphe.patches.shared.misc.analytics.disableAppsFlyerPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseCollectionPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops AppsFlyer, Firebase and Play Billing from collecting usage data and crash reports.",
) {
    compatibleWith(AppCompatibilities.IPTV_SMART_PLAYER)

    dependsOn(disableAppsFlyerPatch, disableFirebaseCollectionPatch)

    execute {
        BillingLoggerSendFingerprint.method.returnEarly()
    }
}
