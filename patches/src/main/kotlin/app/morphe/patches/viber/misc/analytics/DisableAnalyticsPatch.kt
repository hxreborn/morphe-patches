/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.analytics

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.patches.viber.shared.returnWhenEnabled
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FIREBASE_ANALYTICS_KEY = "firebase_analytics_collection_enabled"
private const val ADID_COLLECTION_KEY = "google_analytics_adid_collection_enabled"
private const val DISABLE_ANALYTICS = "$VIBER_SETTINGS_CLASS->disableAnalytics()Z"
private const val COLLECTION_FILTER = "$VIBER_SETTINGS_CLASS->analyticsCollectionEnabled(Ljava/lang/Boolean;)Ljava/lang/Boolean;"
private val ADID_COLLECTION_SITES = 2..2

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops Viber's own analytics, Mixpanel, Adjust, Braze, Firebase, Crashlytics and Snap Kit from " +
        "collecting and sending usage data, and stops Meta Audience Network from starting with the app.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)
    execute {
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
        TrackerAllowedFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        EventManifestFetchFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        DataSdkOutputFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        SnapKitInitFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        AudienceNetworkInitFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        FirebaseSessionsEnabledFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        CrashlyticsEnabledFingerprint.method.returnWhenEnabled(DISABLE_ANALYTICS)
        TrackerConsentFingerprint.match().apply {
            val (setEnabled, _, _) = instructionMatches
            val reference = setEnabled.instruction.getReference<MethodReference>()!!
            method.returnWhenEnabled(
                DISABLE_ANALYTICS,
                """
                    const/4 t0, 0x0
                    invoke-interface { p1, t0 }, $reference
                    return-void
                """,
            )
        }
        val metadataReader = FirebaseMetadataFingerprint.method
        val collectionFlags = listOf(metadataFlagFingerprint(FIREBASE_ANALYTICS_KEY, metadataReader).match()) +
            metadataFlagFingerprint(ADID_COLLECTION_KEY, metadataReader).matchAll(ADID_COLLECTION_SITES)
        collectionFlags.forEach { match ->
            val (_, _, result) = match.instructionMatches
            match.method.addFilterCallAfter(result.index, COLLECTION_FILTER)
        }
    }
}
