/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audiomack.misc.tracking

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.disableAppsFlyerPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Crashlytics, Firebase Sessions and AppsFlyer from collecting usage data.",
) {
    compatibleWith(AppCompatibilities.AUDIOMACK)

    dependsOn(
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
        disableAppsFlyerPatch,
        spoofCertificateHeaderPatch,
    )
}
