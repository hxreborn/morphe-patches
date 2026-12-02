/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.analytics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.pepper.replaceStringConstants
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch

private const val BLOCKED_ANALYTICS_REPORT_URL = "http://127.0.0.1:1/pepper-analytics"
private const val BLOCKED_ITERABLE_ENDPOINT = "http://127.0.0.1:1/iterable-api/"
private const val BLOCKED_USERCENTRICS_SESSION_PIXEL = "http://127.0.0.1:1/usercentrics-session/1px.png"
private const val BLOCKED_USERCENTRICS_EVENTS_ENDPOINT = "http://127.0.0.1:1/usercentrics-events"
private const val EXPECTED_ANALYTICS_REPORT_COUNT = 4

private val analyticsWorkerTypeSuffixes = listOf(
    "/AnalyticsEventTransmissionWorker;",
    "/DeprecatedAnalyticsEventTransmissionWorker;",
    "/ExternalTrackingPixelTransmissionWorker;",
    "/RecombeeEventTransmissionWorker;",
    "/LeafletTrackingTransmissionWorker;",
)

internal fun MutableMethod.returnWorkSuccess(successType: String) {
    addInstructions(
        0,
        """
            new-instance v0, $successType
            invoke-direct { v0 }, $successType-><init>()V
            return-object v0
        """,
    )
}

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops usage, crash and engagement reports.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(
        patchesSettingsPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        AdjustInitFingerprint.method.returnEarly()

        val successType = WorkSuccessFingerprint.match().classDef.type
        analyticsWorkerTypeSuffixes
            .mapNotNull { suffix -> classDefByOrNull { it.type.endsWith(suffix) } }
            .ifEmpty { throw PatchException("No Pepper analytics worker found") }
            .forEach { analyticsWorkerFingerprint(successType).match(it).method.returnWorkSuccess(successType) }

        AnalyticsReportFingerprint.matchAll(
            EXPECTED_ANALYTICS_REPORT_COUNT..EXPECTED_ANALYTICS_REPORT_COUNT,
        ).forEach { match ->
            val annotationValue = match.method.annotations
                .flatMap { it.elements }
                .mapNotNull { it.value as? MutableStringEncodedValue }
                .single { it.value.startsWith(ANALYTICS_REPORT_ANNOTATION_PREFIX) }
            annotationValue.setValue(BLOCKED_ANALYTICS_REPORT_URL)
        }

        IterableEndpointFingerprint.matchAll().forEach { match ->
            match.method.replaceStringConstants(ITERABLE_ENDPOINT, BLOCKED_ITERABLE_ENDPOINT)
        }

        UsercentricsSessionPixelFingerprint.method.replaceStringConstants(
            listOf(USERCENTRICS_SESSION_PIXEL, USERCENTRICS_SESSION_PIXEL_EU),
            BLOCKED_USERCENTRICS_SESSION_PIXEL,
        )
        UsercentricsEventsFingerprint.method.replaceStringConstants(
            listOf(USERCENTRICS_EVENTS_ENDPOINT, USERCENTRICS_EVENTS_ENDPOINT_EU),
            BLOCKED_USERCENTRICS_EVENTS_ENDPOINT,
        )
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
    }
}
