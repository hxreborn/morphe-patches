/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weeklycalendar.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.BillingLoggerSendFingerprint
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.requireStandardInstall

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Firebase Sessions and Play Billing diagnostics " +
        "from sending usage data.",
) {
    compatibleWith(AppCompatibilities.WEEKLY_CALENDAR)
    availability(requireStandardInstall)

    dependsOn(
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        BillingLoggerSendFingerprint.method.returnEarly()
    }
}
