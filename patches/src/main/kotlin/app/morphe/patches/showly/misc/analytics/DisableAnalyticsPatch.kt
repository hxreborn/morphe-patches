/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.showly.misc.analytics

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.extension.showlyAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.showly.misc.settings.markPatchApplied

private val advertisingIdPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops Firebase Analytics, Crashlytics and Sessions, Qonversion crash reports and " +
        "Facebook attribution, and advertising ID collection.",
) {
    compatibleWith(AppCompatibilities.SHOWLY)
    dependsOn(
        showlyAppliedPatchesExtensionPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
        CrashlyticsCollectionEnabledFingerprint.method.returnEarly(false)
        QonversionCrashReporterFingerprint.method.returnEarly()
        QonversionFacebookAttributionFingerprint.method.returnEarly()
        QonversionKidsModeFingerprint.method.returnEarly(true)
        document("AndroidManifest.xml").use { it.removeUsesPermissions(advertisingIdPermissions) }
    }
}
