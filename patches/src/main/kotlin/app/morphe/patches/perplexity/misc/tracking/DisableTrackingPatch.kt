/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.perplexity.misc.tracking

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.kotlin.returnUnitEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.SingularInitFingerprint
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private val disableFirebaseSessionsAndPerformancePatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            document.putApplicationMetaData("firebase_sessions_enabled", "false")
            document.putApplicationMetaData("firebase_performance_collection_enabled", "false")
        }
    }
}

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops usage events, crash reports and performance data from reaching Perplexity, " +
        "Singular and Firebase.",
) {
    compatibleWith(AppCompatibilities.PERPLEXITY)

    dependsOn(
        disableAnalyticsCollectionPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsAndPerformancePatch,
        spoofCertificateHeaderPatch,
    )

    execute {
        val payloadBuilder = AnalyticsEventPayloadFingerprint.method
        val dispatch = analyticsEventDispatchFingerprint(payloadBuilder).matchOrNull()

        if (dispatch == null) {
            returnUnitEarly(payloadBuilder)
        } else {
            val (_, dispatchToSink) = dispatch.instructionMatches
            val sinkType = dispatchToSink.methodReference.definingClass

            analyticsEventSinkFingerprint(sinkType).matchAll().forEach { returnUnitEarly(it.method) }
        }

        SingularInitFingerprint.method.returnEarly(false)
    }
}
