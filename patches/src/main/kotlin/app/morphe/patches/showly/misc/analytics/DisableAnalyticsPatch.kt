/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.analytics

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.BillingLoggerSendFingerprint
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.extension.showlyAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.showly.misc.settings.markPatchApplied
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Document

private val removedPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.CHANGE_NETWORK_STATE",
)

private fun Document.hideElementWithId(id: String) =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")
        .setAttribute("android:visibility", "gone")

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops analytics, crash reports and Play Store update checks. Purchases still connect to " +
        "Qonversion. Removes the Privacy switches from Settings.",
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
        BillingLoggerSendFingerprint.method.returnEarly()
        InAppUpdateCreateFingerprint.method.returnEarly()
        InAppUpdateDestroyFingerprint.method.returnEarly()
        NetworkStatusStartFingerprint.match().apply { method.removeInstruction(instructionMatches.single().index) }

        document("res/layout/fragment_settings_privacy.xml").use { it.hideElementWithId("settingsContent") }
        document("res/layout/view_settings_filters.xml").use { it.hideElementWithId("privacyChip") }

        document("AndroidManifest.xml").use { it.removeUsesPermissions(removedPermissions) }
    }
}
