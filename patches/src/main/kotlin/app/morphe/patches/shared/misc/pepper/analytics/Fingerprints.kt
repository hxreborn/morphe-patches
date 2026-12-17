/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

internal const val ANALYTICS_REPORT_ANNOTATION_PREFIX = "analytics-event-report"
internal const val ITERABLE_ENDPOINT = "https://api.iterable.com/api/"
internal const val USERCENTRICS_SESSION_PIXEL = "https://app.usercentrics.eu/session/1px.png"
internal const val USERCENTRICS_SESSION_PIXEL_EU = "https://app.eu.usercentrics.eu/session/1px.png"
internal const val USERCENTRICS_EVENTS_ENDPOINT = "https://uct.service.usercentrics.eu"
internal const val USERCENTRICS_EVENTS_ENDPOINT_EU = "https://uct.eu.usercentrics.eu"

internal object AdjustInitFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

internal object AnalyticsReportFingerprint : Fingerprint(
    custom = { method, _ ->
        method.annotations.any { annotation ->
            annotation.elements.any { element ->
                (element.value as? StringEncodedValue)?.value?.startsWith(ANALYTICS_REPORT_ANNOTATION_PREFIX) == true
            }
        }
    },
)

internal fun analyticsWorkerFingerprint(successType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(newInstance(successType)),
)

internal object UsercentricsSessionPixelFingerprint : Fingerprint(
    strings = listOf(USERCENTRICS_SESSION_PIXEL),
)

internal object UsercentricsEventsFingerprint : Fingerprint(
    strings = listOf(USERCENTRICS_EVENTS_ENDPOINT),
)

internal object IterableEndpointFingerprint : Fingerprint(
    strings = listOf(ITERABLE_ENDPOINT),
)
