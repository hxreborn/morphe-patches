/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.tracking

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.duolingo.misc.settings.markPatchApplied
import app.morphe.patches.duolingo.misc.settings.patchesSettingsPatch
import app.morphe.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions

private const val FACEBOOK_AUTO_INIT_FLAG = "com.facebook.sdk.AutoInitEnabled"

private val advertisingPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.AD_SERVICES_CONFIG",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val trackingManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use {
            it.removeUsesPermissions(advertisingPermissions)
            it.putApplicationMetaData(FACEBOOK_AUTO_INIT_FLAG, "false")
        }
    }
}

@Suppress("unused")
val disableTrackingPatch: Patch = patch(
    name = "Disable tracking",
    description = "Stops analytics, crash reports and ad attribution. " +
        "Covers Adjust, Sentry, Firebase Analytics and Facebook, and removes the advertising ID and " +
        "install attribution permissions.",
) {
    compatibleWith(AppCompatibilities.DUOLINGO)

    dependsOn(
        disableLoginIntegrityPatch,
        patchesSettingsPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        trackingManifestPatch,
    )

    execute {
        markPatchApplied("disableTracking", disableTrackingPatch)

        AdjustInstanceInitSdkFingerprint.method.returnEarly()
        SentryOptionsIsEnabledFingerprint.method.returnEarly(false)
    }
}
