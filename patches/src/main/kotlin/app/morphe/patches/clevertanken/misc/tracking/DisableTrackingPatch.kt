/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.clevertanken.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.manifest.disableApplicationComponents
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private val NETCHECK_BROADCAST_RECEIVERS = setOf(
    "de.mobilesoftwareag.mqlib.MQboot",
    "de.mobilesoftwareag.mqlib.MQCall",
)

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops Firebase Analytics, Crashlytics, Facebook and Netcheck from collecting " +
        "usage and network data. Skips the consent screen without accepting anything, " +
        "and hides the Netcheck request and switch.",
) {
    compatibleWith(AppCompatibilities.CLEVER_TANKEN)

    dependsOn(
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        FacebookActivateAppFingerprint.method.returnEarly()
        NetcheckPrepareFingerprint.method.returnEarly()
        NetcheckStartFingerprint.method.returnEarly()
        WasAskedForNetcheckFingerprint.method.returnEarly(true)
        ParticipatesInNetcheckFingerprint.method.returnEarly(false)
        ShouldShowConsentFingerprint.method.returnEarly(false)

        NetcheckToggleFingerprint.match().let { match ->
            match.method.removeInstruction(match.instructionMatches.last().index)
        }

        document("AndroidManifest.xml").use { document ->
            document.disableApplicationComponents(NETCHECK_BROADCAST_RECEIVERS)
        }
    }
}
