/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.botim.misc.tracking

import app.morphe.patcher.Fingerprint

private const val NO_APPLICATION_CONTEXT = "Application Context cannot be null"

internal object MoEngageInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    strings = listOf("MoEngage SDK is disabled by configuration."),
)

internal object AmplitudeInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    strings = listOf("Amplitude SDK is disabled by Configuration."),
)

internal object TrackEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L", "L"),
    strings = listOf("PI-FT-ENTRYPOINT", "ft_add_extra_event_and_upload"),
)

internal object CrashlyticsEnableCollectionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("firebase_crashlytics_collection_enabled"),
)

internal object HuaweiAnalyticsInitFingerprint : Fingerprint(
    definingClass = "Lcom/huawei/hms/utils/HMSBIInitializer;",
    name = "initHaSDK",
    returnType = "V",
    parameters = listOf(),
)

internal object OpenMeasurementActivateFingerprint : Fingerprint(
    name = "activate",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/iab/omid/library/") && classDef.type.endsWith("/Omid;")
    },
)

internal object ObfuscatedOpenMeasurementActivateFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(NO_APPLICATION_CONTEXT),
)

internal object GoogleOpenMeasurementActivateFingerprint : Fingerprint(
    isStatic = false,
    strings = listOf(NO_APPLICATION_CONTEXT, "android.media.action.HDMI_AUDIO_PLUG"),
)
